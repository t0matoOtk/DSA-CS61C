package gitlet;

// TODO: any imports you need here

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.*;

import static gitlet.Utils.*;
import static gitlet.Utils.sha1;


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
    public static final File BLOBS_DIR = join(GITLET_DIR, ".blobs");
    /** The message of this Commit. */
    public String message;
    public Date timeStamp;
    private TreeMap<String,String> blobs = new TreeMap<>();
    private String parent1 = "";
    private String parent2 = "";
    public String commitHash ="";
    /*Read Commit from file*/
    public static Commit FromFile(String fileName){
        File CommitFileName = join(COMMITS_DIR, fileName);
        return readObject(CommitFileName, Commit.class);
    }

    /* Save the commit Object to ".commits/commitHash" and save all reference blobs */
    public void saveCommit(String msg, Date date) {
        this.message = msg;
        this.timeStamp = date;
        this.commitHash = generateCommitHash();
        for (Map.Entry<String, String> blob : blobs.entrySet()) {
            saveBlob(blob.getKey(), blob.getValue());
        }

        try {
            File commitFile = join(COMMITS_DIR, commitHash);
            commitFile.createNewFile();
            Utils.writeObject(commitFile,this);
        }
        catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    /* calculate the hash of commit Object*/
    public String generateCommitHash() {
        //hash files and map filename to hash
        StringBuilder hashBlobs = new StringBuilder();
        for (Map.Entry<String, String> blob : blobs.entrySet()){
            String key = blob.getKey();
            hashBlobs.append(key);
            hashBlobs.append(blob.getValue());
        }
        return sha1(message, timeStamp.toString(), parent1, parent2, hashBlobs.toString());
    }

    /*TODO: methods of variable set and get*/
    public String getMessage() {
        return  message;
    }

    public Date getTime() {
        return timeStamp;
    }

    public void setParent(String parent1, String parent2) {
        this.parent1 = parent1;
        this.parent2 = parent2;
    }

    public void setParent(String parent1){
        this.setParent(parent1,null);
    }


    public Commit getParentCommit() {
        File f = join(COMMITS_DIR,parent1);
        return readObject(f,Commit.class);
    }

    public String getParent1() {
        return parent1;
    }
    public String getParent2() {
        return  parent2;
    }

    /*TODO: All function about blobs*/

    /* Add or Change the blobs **/
    public void addBlob(String fileName) {
        File f = join(CWD, fileName);
        String content = readContentsAsString(f);
        blobs.put(fileName,sha1(content));
    }

    /* Check if file exists in Commit,return blobHash if exist, NULL if not exists **/
    public String getBlob(String fileName) {
        return blobs.get(fileName);
    }

    /* Generate Blob Hash*/
    public static String generateBlobHash(String fileName) {
        File f = join(CWD,fileName);
        return sha1(readContentsAsString(f));
    }

    /* */
    public void saveBlob(String fileName, String blobHash){
        File blob = join(BLOBS_DIR,blobHash);
        File file = join(GITLET_DIR,fileName);
        if (!blob.exists()) {
            writeContents(blob, (Object) readContents(file));
        }
    }

    public void removeBlob(String fileName){
        blobs.remove(fileName);
    }

    public boolean containsBlob(String fileName) {
        return blobs.containsKey(fileName);
    }
}
