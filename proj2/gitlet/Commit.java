package gitlet;

// TODO: any imports you need here

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

import static gitlet.Utils.*;


/** Represents a gitlet commit object.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author t0matoOtk
 */
public class Commit implements Serializable {
    /**
     * TODO: add instance variables here.
     *
     * List all instance variables of the Commit class here with a useful
     * comment above them describing what that variable represents and how that
     * variable is used. We've provided one example for `message`.
     */
    /** The current working directory. */
    public static final File CWD = new File(System.getProperty("user.dir"));
    /** The .gitlet directory. */
    public static final File GITLET_DIR = join(CWD, ".gitlet");
    /** The .commits directory. */
    public static final File COMMITS_DIR = join(GITLET_DIR, ".commits");

    /** The message of this Commit. */
    private String message;
    private Date timeStamp;
    private TreeMap<String,Object> blobs = new TreeMap<>();
    private String parent1 = "";
    private String parent2 = "";
    private String hashCode;
    /* TODO: fill in the rest of this class. */
    //create the commit object with basic information
    public Commit(String msg, Date date){
        message = msg;
        timeStamp = date;
    }

    public static Commit FromFile(String name){
        File CommitName = join(COMMITS_DIR,name);
        return readObject(CommitName, Commit.class);
    }

    /*Save the commit to file*/
    public void saveCommit() {
        hashCode = generateHash();
        File commitFile = join(COMMITS_DIR,hashCode);
        try {
            commitFile.createNewFile();
        }
        catch (IOException e){
            System.out.println("error when create a commit");
            throw new RuntimeException(e);
        }
        Utils.writeObject(commitFile,this);
    }

    private String generateHash() {
        //hash files and map filename to hash
        StringBuilder hashBlobs = new StringBuilder();
        for (Map.Entry<String, Object> blob : blobs.entrySet()){
            String hashBlob = sha1(blob.getKey());
            blobs.put(blob.getKey(),hashBlob);
            hashBlobs.append(hashBlob);
        }
        return sha1(message, timeStamp.toString(),parent1, parent2, hashBlobs.toString());
    }

    /* Add file to Staged **/
    public void addBlobs(String fileName) {
        File f = join(CWD, fileName);
        String content = readContentsAsString(f);
        blobs.put(fileName,sha1(content));
    }

    public String getHashCode() {
        return hashCode;
    }
}
