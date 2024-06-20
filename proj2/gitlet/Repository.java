package gitlet;

import jdk.jshell.execution.Util;

import java.io.File;
import java.io.IOException;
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
    /*below are variable that should be store*/
    /** All the branches that are tracking*/
    private static TreeMap<String,String> branches = new TreeMap<>();
    /** The branch we're working on*/
    private static String activeBranch;


    /* TODO: fill in the rest of this class. */
    /* init
    1. create a new Repository File ".gitlet"
        - create a ".blobs" to store blobs
        - create a ".commits" to store commits
        - create a ".env" to store working environments
    2. Automatically make the first commit.
    3. create a master branch.
    4. Init the active branch.
    failure case
    1. already init before
    * */
    public static void init(){
        //1. create file for Repository
        File f = GITLET_DIR;
        if (f.exists()){
            System.out.println("A Gitlet version-control system already exists in the current directory.");
            return;
        }
        f.mkdir();
        File blobs = join(GITLET_DIR, ".blobs");
        File commits = join(GITLET_DIR, ".commits");
        File env = join(GITLET_DIR, ".env");
        blobs.mkdir();
        commits.mkdir();
        env.mkdir();


        //2. make first commit
        Calendar calendar = Calendar.getInstance();
        calendar.set(1970, Calendar.JANUARY, 1, 0, 0);
        Date date = calendar.getTime();
        Commit first_commit = new Commit("initial Commit", date);
        first_commit.saveCommit();

        //3. create branch
        branches.put("master",first_commit.getHashCode());
        activeBranch = "master";

        //4. init the active branch
        File active = join(env,"active");
        try{
            active.createNewFile();
            Utils.writeObject(active, first_commit);
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    /* add
    add the current file to staged area
    - if tracked replace the before blob
    - if untracked add it to the tree;

    limit: should run in O(log(n)) time
    how do i know which old file is it when the file is modify and the hashcode has changed
    we should only store a file when the file name is changed and the others are the same?
    we have to store file name in Commit but not in blobs inorder to accomplish all of the above require
    **/
    public static void add(String fileName) {
        File f = join(CWD,fileName);
        if (!f.exists()) {
            System.out.println("File does not exist.");
        }
        Commit env = Commit.FromFile(branches.get(activeBranch));
        env.addBlobs(fileName);
        Utils.writeObject(f, env);
    }
}
