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
    public static final File BLOBS = join(GITLET_DIR, ".blobs");
    /** The .commits directory which store commits*/
    public static final File COMMITS = join(GITLET_DIR, ".commits");
    /** The info file*/
    public static final File INFO = join(CWD,"info");


    /** All the branches that are tracking*/
    private static class Info implements Serializable {
        /** All the Branches we generate*/
        private TreeMap<String,String> branches = new TreeMap<>();
        /** The branch we're working on*/
        private String activeBranch;
        private Staged staged = new Staged();
        private Removed removed = new Removed();
        /** The staged files*/
        public static class Staged implements Serializable{
            private final TreeMap<String,Object> stagingArea = new TreeMap<>();
            /*add*/
            public void add(String fileName, String blobHash){
                stagingArea.put(fileName, blobHash);
            }

            /*remove TODO: some more to implement*/
            public void remove(String fileName){
                stagingArea.remove(fileName);
            }
            public boolean contains(String fileName){
                return stagingArea.containsKey(fileName);
            }
        }

        public static class Removed implements Serializable{
            private final TreeSet<String> stagingArea = new TreeSet<>();
            /*add*/
            public void add(String fileName){
                stagingArea.add(fileName);
            }

            /*remove*/
            public void remove(String fileName){
                stagingArea.remove(fileName);
            }
            /*contains*/
            public boolean contains(String fileName){
                return stagingArea.contains(fileName);
            }
        }
        
        
        Info() {

        }

        /** Read Info from file*/
        public static Info FromFile() {
            return readObject(INFO, Info.class);
        }

        /** Save Info to file*/
        public void save() {
           writeObject(INFO, this);
        }

        public void addBranch(String branchName, String commitHash) {
            branches.put(branchName, commitHash);
        }
        /** Set Active Branch
            TODO: What if there's the branchName doesn't exsit?
         */
        public void setActiveBranch(String branchName) {
            activeBranch = branchName;
        }

        public Commit getActiveCommit(){
            String branchHash = branches.get(activeBranch);
            return Commit.FromFile(branchHash);
        }
        public void clear() {
            staged = new Staged();
            removed = new Removed();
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
        BLOBS.mkdir();
        COMMITS.mkdir();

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
            info.staged.add(fileName,newBlobHash);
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
        Commit env = Commit.FromFile(info.branches.get(info.activeBranch));
        env.saveCommit(message,new Date());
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
}
