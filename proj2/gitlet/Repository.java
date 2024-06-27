package gitlet;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

import static gitlet.Utils.*;

/** Represents a gitlet repository.
 *  does at a high level.
 *
 *  @author t0matoOtk
 */
public class Repository {
    /**
     *
     * List all instance variables of the Repository class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided two examples for you.
     */

    /** The current working directory. */
    public static final File CWD = new File(System.getProperty("user.dir"));
    /** The .gitlet directory. */
    public static final File GITLET_DIR = join(CWD, ".gitlet");
    /** The .blobs directory which store blobs*/
    public static final File BLOBS_DIR = join(GITLET_DIR, ".blobs");
    /** The .commits directory which store commits*/
    public static final File COMMITS_DIR = join(GITLET_DIR, ".commits");
    /** The info file*/
    public static final File INFO = join(CWD, "info");


    /** All the branches that are tracking*/
    private static class Info implements Serializable {
        /** File That is staged*/
        private TreeSet<String> staged = new TreeSet<>();
        /** File that is removed*/
        private TreeSet<String> removed = new TreeSet<>();
        /** All the Branches we generate*/
        private TreeMap<String, String> branches = new TreeMap<>();
        /** The branch we're working on*/
        private String activeBranch;

        /** Read Info from file*/
        public static Info fromFile() {
            return readObject(INFO, Info.class);
        }

        /** Save Info to file*/
        public void save() {
           writeObject(INFO, this);
        }

        /*ABOUT branches */

        /** Add or Change Active Branch*/
        public void addBranch(String branchName, String commitHash) {
            branches.put(branchName, commitHash);
        }

        /** Set Active Branch*/
        public void setActiveBranch(String branchName) {
            activeBranch = branchName;
        }

        public String getActiveCommitName() {
            return activeBranch;
        }

        public String getActiveCommitId() {
            return branches.get(activeBranch);
        }

        public Commit getActiveCommit() {
            String branchHash = branches.get(activeBranch);
            return Commit.fromFile(branchHash);
        }
        public String getBranch(String branchName) {
            return branches.get(branchName);
        }
        public void clear() {
            staged = new TreeSet<>();
            removed = new TreeSet<>();
        }
    }



    /* init
    create necessary folders and file and make first commit
    * */
    public static void init() {
        //1. create file for Repository
        if (GITLET_DIR.exists()) {
            System.out.println("A Gitlet version-control system already exists in the current directory.");
            return;
        }
        GITLET_DIR.mkdir();
        BLOBS_DIR.mkdir();
        COMMITS_DIR.mkdir();

        //2. make first commit
        Calendar calendar = Calendar.getInstance();
        calendar.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        Date date = calendar.getTime();

        Commit firstCommit = new Commit();

        firstCommit.saveCommit("initial commit", date);

        //3. create branch
        Info info = new Info();
        info.addBranch("master", firstCommit.generateCommitId()); //not pretty, hash recomputed
        info.setActiveBranch("master");

        //4. create information file for next commit.
        info.save();
    }

    /* Add the the file to staged area **/
    public static void add(String fileName) {
        Info info = Info.fromFile();
        Commit commit = info.getActiveCommit();
        String oldBlobHash = commit.getBlob(fileName);
        String newBlobHash = Commit.generateBlobHash(fileName);

        if (oldBlobHash != null && oldBlobHash.equals(newBlobHash)) {
            if (info.staged.contains(fileName)) {
                info.staged.remove(fileName);
            }
        } else {
            info.staged.add(fileName);
        }
        if (info.removed.contains(fileName)) {
            info.removed.remove(fileName);
        }
        info.save();
    }

    /*
    remove staged file or tracked file
    */
    public static void remove(String fileName) {
        Info info = Info.fromFile();
        boolean inStaged = info.staged.contains(fileName);
        boolean inCommit = info.getActiveCommit().containsBlob(fileName);
        if (inStaged) {
            info.staged.remove(fileName);
        }
        if (inCommit) {
            info.removed.add(fileName);
        }
        if (!inCommit && !inStaged) {
            System.out.println("No reason to remove the file.");
        }
        info.save();
    }

    /* make a commit with given message*/
    public static void makeCommit(String message) {
        Info info = Info.fromFile();
        Commit activeCommit = info.getActiveCommit();
        for (String fileName : info.removed) {
            if (activeCommit.containsBlob(fileName)) {
                activeCommit.removeBlob(fileName);
            }
        }

        for (String key : info.staged) {
            activeCommit.addBlob(key);
        }
        //set parent
        activeCommit.setParent(activeCommit.getCommitId());
        activeCommit.saveCommit(message, new Date()); //will recompute commitHash and save
        info.addBranch(info.activeBranch, activeCommit.getCommitId());
        info.save();
    }

    /*create a new NameTag on current branch*/
    public static void createBranch(String branchName) {
        Info info = Info.fromFile();
        info.branches.put(branchName, info.activeBranch);
        info.save();
    }

    //remove the branch
    public static void removeBranch(String branchName) {
        Info info = Info.fromFile();
        if (info.activeBranch.equals(branchName)) {
            System.out.println("Cannot remove the current branch.");
        } else if (!info.branches.containsKey(branchName)) {
            System.out.println("A branch with that name does not exist.");
        } else {
            info.branches.remove(branchName);
        }
        info.save();
    }

    //print all Log message traced from current message
    public static void printLogs() {
        Info info = Info.fromFile();
        Commit current = info.getActiveCommit();
        while (current != null) {
            System.out.println("===");
            System.out.println("commit " + current.getCommitId());
            System.out.println("Date: " + current.getTime());
            System.out.println(current.getMessage());
            System.out.println();
            current = current.getParentCommit();
        }
    }

    //print all message
    public static  void printGlobalLogs() {
        List<String> allCommitNames = plainFilenamesIn(COMMITS_DIR);
        for (String commitName : allCommitNames) {
            Commit current = Commit.fromFile(commitName);
            System.out.println("===");
            System.out.println("commit " + current.getCommitId());
            System.out.println("Date: " + current.getTime());
            System.out.println(current.getMessage());
            System.out.println();
        }
    }

    //find commit number with specific message
    public static void find(String findMessage) {
        List<String> allCommitNames = plainFilenamesIn(COMMITS_DIR);
        boolean hasFind = false;
        for (String commitName : allCommitNames) {
            Commit current = Commit.fromFile(commitName);
            if (current.getMessage().equals(findMessage)) {
                System.out.println(current.getCommitId());
            }
        }
        if (!hasFind) {
            System.out.println("Found no commit with that message.");
        }
    }

    //print status of files
    public static void status() {
        Info info = Info.fromFile();
        System.out.println("=== Branches ===");
        //print all branches in file and add "*" the branch if (branch == activebranchName)
        for (Map.Entry<String, String> branch : info.branches.entrySet()) {
            String branchName = branch.getKey();
            if (branchName.equals(info.activeBranch)) {
                System.out.print("*");
            }
            System.out.println(branchName);
        }
        System.out.println();

        //print all Staged file by alphabet order
        List<String> gitletFiles = plainFilenamesIn(GITLET_DIR);
        List<String> stagedFiles = new ArrayList<>();
        List<String> removedFiles = new ArrayList<>();
        List<String> modificationFiles = new ArrayList<>();
        List<String> untrackedFiles = new ArrayList<>();
        Commit currentCommit = info.getActiveCommit();
        if (gitletFiles != null) {
            for (String fileName : gitletFiles) {
                if (info.staged.contains(fileName)) {
                    stagedFiles.add(fileName);
                } else if (info.removed.contains(fileName)) {
                    removedFiles.add(fileName);
                } else if (currentCommit.containsBlob(fileName)) {
                    String modifyHash = Commit.generateBlobHash(fileName);
                    String currentHash = currentCommit.getBlob(fileName);
                    if (modifyHash.equals(currentHash)) {
                        modificationFiles.add(fileName);
                    }
                } else {
                    untrackedFiles.add(fileName);
                }
            }
        }
        System.out.println("=== Staged Files ===");
        for (String fileName : stagedFiles) {
            System.out.println(fileName);
        }
        System.out.println();

        //print all Removed file by alphabet
        System.out.println("=== Removed Files ===");
        for (String fileName : stagedFiles) {
            System.out.println(fileName);
        }
        System.out.println();

        //print file not marked
        System.out.println("=== Modifications Not Staged For Commit ===");
        //We should know how to go through all gitletFiles and know which have been changed
        for (String fileName : modificationFiles) {
            System.out.println(fileName);
        }
        System.out.println();

        //print file not hashed
        System.out.println("=== Untracked Files ===");
        //We should go through all file and know which is not in Staged + origin
        for (String fileName : untrackedFiles) {
            System.out.println(fileName);
        }
        System.out.println();
    }

    //replace file with blob in current Commit
    public static void checkoutFile(String fileName) {
        Info info = Info.fromFile();
        String commitId = info.getActiveCommitId();
        checkoutCommit(commitId, fileName);
    }

    //replace file with blob in 'commitId' commit
    public static void checkoutCommit(String commitId, String fileName) {
        File f = join(COMMITS_DIR, commitId);
        if (!f.exists()) {
            System.out.println("No commit with that id exists.");
            return;
        }
        Commit commit = Commit.fromFile(commitId);
        String blobId = commit.getBlob(fileName);
        if (blobId == null) {
            System.out.println("File does not exist in that commit.");
        } else {
            replaceFileWithBlob(fileName, blobId);
        }
    }

    //replace all file in current env with branchName commit
    public static void checkoutBranch(String branchName) {
        Info info = Info.fromFile();
        //if no branch in branches named 'branchName' print 'No such branch exists.'
        String branchId = info.getBranch(branchName);
        if (branchId == null) {
            System.out.println("No such branch exists.");
            return;
        }
        //if current  == branchName print 'No need to checkout the current branch.'"
        if (info.getActiveCommitId().equals(branchId)) {
            System.out.println("No need to checkout the current branch.");
            return;
        }
        List<String> gitletFiles = plainFilenamesIn(GITLET_DIR);
        for (String file : gitletFiles) {
            if (!info.staged.contains(file)
                    && !info.removed.contains(file)
                    && !info.getActiveCommit().containsBlob(file)
            ) {
                System.out.println("There is an untracked file in the way; delete it, or add and commit it first.");
                return;
            }
        }
        //replace or create file that is in "branchName"

        //delete all file in current commit but not in "branchName" commit

        //change current branch to 'branchName'
        info.setActiveBranch(branchName);
    }

    public static void reset(String commitId) {
        Info info = Info.fromFile();
        List<String> commitFiles = plainFilenamesIn(COMMITS_DIR);
        if (commitFiles.contains(commitId)) {
            info.addBranch(info.activeBranch, commitId);
            info.clear();
        } else {
            System.out.println("No commit with that id exists.");
        }
    }

    //replace fileName's content with blob content
    public static void replaceFileWithBlob(String fileName, String blobId) {
        File f = join(CWD, fileName);
        if (!f.exists()) {
            try {
                f.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        File b = join(BLOBS_DIR, blobId);
        String nextContent = readContentsAsString(b);
        writeContents(f, nextContent);
    }
}
