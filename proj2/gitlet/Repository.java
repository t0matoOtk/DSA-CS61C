package gitlet;

import java.io.File;
import java.io.Serializable;
import java.util.*;

import static gitlet.Utils.*;

// TODO: any imports you need here

/** Represents a gitlet repository.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author t0matoOtk
 */
public class Repository {
    /**
     * TODO: add instance variables here.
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
    public static final File INFO = join(CWD,"info");


    /** All the branches that are tracking*/
    private static class Info implements Serializable {
        /** File That is staged*/
        private TreeSet<String> staged = new TreeSet<>();
        /** File that is removed*/
        private TreeSet<String> removed = new TreeSet<>();
        /** All the Branches we generate*/
        private TreeMap<String,String> branches = new TreeMap<>();
        /** The branch we're working on*/
        private String activeBranch;


        /** Read Info from file*/
        public static Info FromFile() {
            return readObject(INFO, Info.class);
        }

        /** Save Info to file*/
        public void save() {
           writeObject(INFO, this);
        }

        /*TODO: about branches */

        /** Add or Change Active Branch*/
        public void addBranch(String branchName, String commitHash) {
            branches.put(branchName, commitHash);
        }

        /** Set Active Branch
            TODO: What if there's the branchName doesn't exsit?
         */
        public void setActiveBranch(String branchName) {
            activeBranch = branchName;
        }

        public String getActiveCommitName() {
            return activeBranch;
        }

        public Commit getActiveCommit() {
            String branchHash = branches.get(activeBranch);
            return Commit.FromFile(branchHash);
        }

        public void clear() {
            staged = new TreeSet<>();
            removed = new TreeSet<>();
        }
    }



    /* TODO: fill in the rest of this class. */
    /* init
    1. create a new Repository File ".gitlet"
        - create a ".blobs" to store blobs
        - create a ".commits" to store commits
        - create stagingArea
    2. Automatically make the first commit.
    3. create a master branch.
    4. Init the active branch.
    failure case
    1. already init before
    * */
    public static void init(){
        //1. create file for Repository
        if (GITLET_DIR.exists()){
            System.out.println("A Gitlet version-control system already exists in the current directory.");
            return;
        }
        GITLET_DIR.mkdir();
        BLOBS_DIR.mkdir();
        COMMITS_DIR.mkdir();

        //2. make first commit
        Calendar calendar = Calendar.getInstance();
        calendar.set(1970, Calendar.JANUARY, 1, 0, 0);
        Date date = calendar.getTime();

        Commit first_commit = new Commit();

        first_commit.saveCommit("initial Commit", date);

        //3. create branch
        Info info = new Info();
        info.addBranch("master", first_commit.generateCommitHash()); //not pretty, hash recomputed
        info.setActiveBranch("master");

        //4. create information file for next commit.
        info.save();
    }

    /* Add the current file to staged area
    limit: should run in O(log(n)) time
    **/
    public static void add(String fileName) {
        Info info = Info.FromFile();
        Commit commit = info.getActiveCommit();
        String oldBlobHash = commit.getBlob(fileName);
        String newBlobHash = Commit.generateBlobHash(fileName);

        if(oldBlobHash != null && oldBlobHash.equals(newBlobHash)) {
            if (info.staged.contains(fileName)){
                info.staged.remove(fileName);
            }
        }
        else {
            info.staged.add(fileName);
        }
        if (info.removed.contains(fileName)){
            info.removed.remove(fileName);
        }
        info.save();
    }

    /*
    if tracked and staged then unstaged, add to remove
    if tracked and unstaged, remove
    if
    */
    public static void remove(String fileName) {
        Info info = Info.FromFile();
        boolean inStaged = info.staged.contains(fileName);
        boolean inCommit = info.getActiveCommit().containsBlob(fileName);
        if (inStaged){
            info.staged.remove(fileName);
        }
        if (inCommit){
            info.removed.add(fileName);
        }
        if (!inCommit && !inStaged){
            System.out.println("No reason to remove the file.");
        }
        info.save();
    }

    /* Commit

    error: if no staged file "No changes added to the commit."
    **/
    public static void makeCommit(String message) {
        Info info = Info.FromFile();
        Commit activeCommit = info.getActiveCommit();
        for (String fileName : info.removed) {
            if (activeCommit.containsBlob(fileName)) {
                activeCommit.removeBlob(fileName);
            }
        }

        for (String key : info.staged){
            activeCommit.addBlob(key);
        }
        //set parent
        activeCommit.setParent(activeCommit.commitHash);
        activeCommit.saveCommit(message,new Date()); //will recompute commitHash and save
        /*TODO: not intuitive,
           reader might not know we change something before saving commit.
           there is some structure might need to change,
           maybe make the part changing Commit more Visible out side the struct.
        */
        info.addBranch(info.activeBranch,activeCommit.commitHash);
        info.save();
    }

    public static void createBranch(String branchName) {
        Info info = Info.FromFile();
        info.branches.put(branchName,info.activeBranch);
        info.save();
    }

    public static void removeBranch(String branchName) {
        Info info = Info.FromFile();
        if (info.activeBranch.equals(branchName)){
            System.out.println("Cannot remove the current branch.");
        }
        else if (!info.branches.containsKey(branchName)) {
            System.out.println("A branch with that name does not exist.");
        }
        else {
            info.branches.remove(branchName);
        }
        info.save();
    }

    public static void printLogs(){
        Info info = Info.FromFile();
        Commit current = info.getActiveCommit();
        while (current != null){
            System.out.println("===");
            System.out.println("commit " + current.getMessage());
            System.out.println("Date: " + current.getTime());
            System.out.println(current.message);
            System.out.println();
            current = current.getParentCommit();
        }
    }

    public static  void printGlobalLogs(){
        List<String> allCommitNames = plainFilenamesIn(COMMITS_DIR);
        for (String commitName : allCommitNames){
            Commit current = Commit.FromFile(commitName);
            System.out.println("===");
            System.out.println("commit " + current.getMessage());
            System.out.println("Date: " + current.getTime());
            System.out.println(current.message);
            System.out.println();
        }
    }

    public static  void find(String findMessage) {
        List<String> allCommitNames = plainFilenamesIn(COMMITS_DIR);
        boolean hasFind = false;
        for (String commitName : allCommitNames) {
            Commit current = Commit.FromFile(commitName);
            if (current.getMessage().equals(findMessage)) {
                System.out.println(current.commitHash);
            }
        }
        if(!hasFind) {
            System.out.println("Found no commit with that message.");
        }
    }

    public static void status() {
        Info info = Info.FromFile();
        System.out.println("=== Branches ===");
        //print all branches in file and add "*" the branch if (branch == activebranchName)
        for (Map.Entry<String,String> branch : info.branches.entrySet()) {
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
        if (gitletFiles != null){
            for (String fileName : gitletFiles) {
                if (info.staged.contains(fileName)) {
                    stagedFiles.add(fileName);
                }
                else if (info.removed.contains(fileName)){
                    removedFiles.add(fileName);
                }
                else if (currentCommit.containsBlob(fileName)){
                    String modifyHash = Commit.generateBlobHash(fileName);
                    String currentHash = currentCommit.getBlob(fileName);
                    if (modifyHash.equals(currentHash)) {
                        modificationFiles.add(fileName);
                    }
                }
                else {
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

    public static void reset(String commitId) {
        Info info = Info.FromFile();
        List<String> commitFiles = plainFilenamesIn(COMMITS_DIR);
        if (commitFiles.contains(commitId)) {
            info.addBranch(info.activeBranch, commitId);
            info.clear();
        }
        else {
            System.out.println("No commit with that id exists.");
        }
    }
}
