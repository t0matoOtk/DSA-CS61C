package gitlet;

import java.io.File;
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
    public static final File INFO = join(GITLET_DIR, "info");

    /** All the branches that are tracking*/
    private static class Info implements Serializable {
        /** File That is staged*/
        private TreeSet<String> staged = new TreeSet<>();
        /** File that is removed*/
        private TreeSet<String> removed = new TreeSet<>();
        /** All the Branches we generate*/
        private final TreeMap<String, String> branches = new TreeMap<>();

        /** The branch we're working on*/
        private String head;

        /** Read Info from file*/
        public static Info fromFile() {
            return readObject(INFO, Info.class);
        }

        /** Save Info to file*/
        public void save() {
           writeObject(INFO, this);
        }

        /* clear staged for removal and staged for addition*/
        public void clear() {
            staged = new TreeSet<>();
            removed = new TreeSet<>();
        }

        /*ABOUT branches */

        /** Add or Change Active Branch*/
        public void addBranch(String branchName, String commitHash) {
            branches.put(branchName, commitHash);
        }

        public String getBranchId(String branchName) {
            return branches.get(branchName);
        }

        public Commit getBranchCommit(String branchName) {
            String branchId = getBranchId(branchName);
            if (branchId == null) {
                return null;
            }
            return Commit.fromFile(branchId);
        }

        //  head
        public void setHead(String branchName) {
            head = branchName;
        }

        public Commit getHeadCommit() {
            return getBranchCommit(head);
        }

        public String getHeadCommitId() {
            return getBranchId(head);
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
        info.addBranch("master", firstCommit.getCommitId());
        info.setHead("master");

        //4. create information file for next commit.
        info.save();
    }

    /* Add the the file to staged area **/
    public static void add(String fileName) {
    List<String> allFile = plainFilenamesIn(CWD);
        if (!allFile.contains(fileName)){
            System.out.println("File does not exist.");
            return;
        }
        Info info = Info.fromFile();
        String blobId = info.getHeadCommit().getBlobId(fileName);
        String newBlobId = Blob.generateBlobId(fileName);

        info.removed.remove(fileName);
        if (blobId != null && blobId.equals(newBlobId)) {
            info.staged.remove(fileName);
        } else {
            info.staged.add(fileName);
        }
        info.save();
    }

    /*
    remove staged file or tracked file
    */
    public static void remove(String fileName) {
        Info info = Info.fromFile();
        boolean inStaged = info.staged.contains(fileName);
        boolean inCommit = info.getHeadCommit().containsBlob(fileName);
        if (inStaged) {
            info.staged.remove(fileName);
        }
        else if (inCommit) {
            info.removed.add(fileName);
        } else {
            System.out.println("No reason to remove the file.");
        }
        info.save();
    }

    /* make a commit with given message*/
    public static void makeCommit(String message) {
        Info info = Info.fromFile();
        if (info.staged.isEmpty() && info.removed.isEmpty()) {
            System.out.println("No changes added to the commit.");
            return;
        }
        Commit activeCommit = info.getHeadCommit();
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
        info.addBranch(info.head, activeCommit.getCommitId());
        info.clear();
        info.save();
    }

    /*create a new NameTag on current branch*/
    public static void createBranch(String branchName) {
        Info info = Info.fromFile();
        if (info.branches.containsKey(branchName)) {
            System.out.println("A branch with that name already exists.");
            return;
        } else {
            info.branches.put(branchName, info.getHeadCommitId());
            info.save();
        }
    }

    //remove the branch
    public static void removeBranch(String branchName) {
        Info info = Info.fromFile();
        if (info.head.equals(branchName)) {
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
        Commit current = info.getHeadCommit();
        while (current != null) {
            System.out.println("===");
            System.out.println("commit " + current.getCommitId());
            System.out.println("Date: " + current.getTime());
            System.out.println(current.getMessage());
            System.out.println();
            current = current.getFirstParentCommit();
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
                hasFind = true;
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
            if (branchName.equals(info.head)) {
                System.out.print("*");
            }
            System.out.println(branchName);
        }
        System.out.println();

        //print all Staged file by alphabet order
        List<String> gitletFiles = plainFilenamesIn(CWD);
        List<String> stagedFiles = new ArrayList<>();
        List<String> removedFiles = new ArrayList<>();
        List<String> modificationFiles = new ArrayList<>();
        List<String> untrackedFiles = new ArrayList<>();
        Commit currentCommit = info.getHeadCommit();
        if (gitletFiles != null) {
            for (String fileName : gitletFiles) {
                if (info.staged.contains(fileName)) {
                    stagedFiles.add(fileName);
                } else if (info.removed.contains(fileName)) {
                    removedFiles.add(fileName);
                } else if (currentCommit.containsBlob(fileName)) {
                    String modifyHash = Blob.generateBlobId(fileName);
                    String currentHash = currentCommit.getBlobId(fileName);
                    if (!modifyHash.equals(currentHash)) {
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
        for (String fileName : removedFiles) {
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
        String commitId = info.getHeadCommitId();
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
        String blobId = commit.getBlobId(fileName);
        if (blobId == null) {
            System.out.println("File does not exist in that commit.");
        } else {
            Blob blob = Blob.fromFile(blobId);
            blob.replace(fileName);
        }
    }

    //replace all file in current env with branchName commit
    public static void checkoutBranch(String branchName) {
        Info info = Info.fromFile();
        String branchId = info.getBranchId(branchName);
        if (branchId == null) {
            System.out.println("No such branch exists.");
            return;
        }
        if (info.head.equals(branchName)) {
            System.out.println("No need to checkout the current branch.");
            return;
        }
        List<String> gitletFiles = plainFilenamesIn(CWD);
        Commit branch = info.getBranchCommit(branchName);
        for (String file : gitletFiles) {
            if (branch.containsBlob(file)
                    && !info.staged.contains(file)
                    && !info.removed.contains(file)
                    && !info.getHeadCommit().containsBlob(file)
            ) {
                System.out.println("There is an untracked file in the way; delete it, or add and commit it first.");
                return;
            }
        }

        //replace or create file that is in "branchName"
        assert branch != null;
        for (String file : branch.getBlobs().keySet()) {
            checkoutCommit(branchId, file);
        }

        //change current branch to 'branchName'
        info.setHead(branchName);
    }

    public static void reset(String commitId) {
        Info info = Info.fromFile();
        List<String> commitFiles = plainFilenamesIn(COMMITS_DIR);
        if (commitFiles.contains(commitId)) {
            info.addBranch(info.head, commitId);
            info.clear();
        } else {
            System.out.println("No commit with that id exists.");
        }
    }
}
