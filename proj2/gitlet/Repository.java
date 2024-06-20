package gitlet;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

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
    /** All the branches*/
    private static HashMap<String,String> branches = new HashMap<>();
    /** The branch we're working on*/
    private static String activeBranch;
    /** ???*/
    private static String currentEnv;

    /* TODO: fill in the rest of this class. */
    /* init
    1. create a new Repository File ".gitlet"
    2. Automatically make the first commit.
    3. create a master branch.
    failure case
    1. already init before
    * */
    public static void init(){
        //1. create file for Repository
        File f = GITLET_DIR;
        if (!f.exists()){
            File blobs = join(GITLET_DIR, ".blobs");
            File commits = join(GITLET_DIR, ".commits");
            f.mkdir();
            blobs.mkdir();
            commits.mkdir();
        }
        else {
            System.out.println("A Gitlet version-control system already exists in the current directory.");
        }
        //2. make first commit
        Calendar calendar = Calendar.getInstance();
        calendar.set(1970, Calendar.JANUARY, 1, 0, 0);
        Date date = calendar.getTime();
        Commit first_commit = new Commit("initial Commit", date);
        first_commit.saveCommit();
        //3. create branch
        branches.put("master",first_commit.getHashCode());
        activeBranch = "master";
    }
}
