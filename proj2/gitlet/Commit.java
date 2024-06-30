package gitlet;

import com.sun.source.tree.Tree;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.*;

import static gitlet.Utils.*;
import static gitlet.Utils.sha1;


/** Represents a gitlet commit object.
 *  does at a high level.
 *
 *  @author t0matoOtk
 */
public class Commit implements Serializable, Comparable<Commit> {
    /**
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
    private String message;
    private Date timeStamp;
    private TreeMap<String, String> blobs = new TreeMap<>();
    private String parent1 = null;
    private String parent2 = null;
    private String commitId = "";

    /*Methods of get variables*/
    public String getMessage() {
        return  message;
    }
    public String getTime() {
        SimpleDateFormat format = new SimpleDateFormat("EEE MMM dd HH:mm:ss yyyy Z");
        return format.format(timeStamp);
    }
    public String getCommitId() {
        return commitId;
    }
    public String getFirstParent() {
        return parent1;
    }
    public String getSecondParent() {
        return  parent2;
    }
    public Commit getFirstParentCommit() {
        if (parent1 == null) {
            return null;
        }
        File f = join(COMMITS_DIR, parent1);
        return readObject(f, Commit.class);
    }

    public Commit getSecondParentCommit() {
        if (parent2 == null) {
            return null;
        }
        File f = join(COMMITS_DIR, parent2);
        return readObject(f, Commit.class);
    }

    public TreeMap<String, String> getBlobs() {
        return blobs;
    }
    /*Methods of setting variables*/
    public void setParent(String firstParent, String secondParent) {
        this.parent1 = firstParent;
        this.parent2 = secondParent;
    }
    public void setParent(String firstParent) {
        this.setParent(firstParent, null);
    }

    /*Read Commit from file*/
    public static Commit fromFile(String commitId) {
        File commitFileName = join(COMMITS_DIR, commitId);
        if(!commitFileName.exists()){
            return null;
        }
        return readObject(commitFileName, Commit.class);
    }

    /* Save the commit Object to ".commits/commitHash" and save all reference blobs */
    public void saveCommit(String msg, Date date) {
        this.message = msg;
        this.timeStamp = date;
        this.commitId = generateCommitId();
        for (Map.Entry<String, String> blob : blobs.entrySet()) {
            String fileName = blob.getKey();
            File f = join(CWD, fileName);
            Blob currentBlob = new Blob(fileName);
            currentBlob.save();
        }

        try {
            File commitFile = join(COMMITS_DIR, commitId);
            commitFile.createNewFile();
            Utils.writeObject(commitFile, this);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /* calculate the hash of commit Object*/
    public String generateCommitId() {
        String parent1Str = (parent1 == null) ? "" : parent1.toString();
        String parent2Str = (parent2 == null) ? "" : parent2.toString();
        return sha1(message, timeStamp.toString(), parent1Str, parent2Str, blobs.toString());
    }

    /*All function about blobs*/

    /* Add or Change the blobs **/
    public void addBlob(String fileName) {
        String content = Blob.generateBlobId(fileName);
        blobs.put(fileName, content);
    }

    /* Check if file exists in Commit,return blobHash if exist, NULL if not exists **/
    public String getBlobId(String fileName) {
        return blobs.get(fileName);
    }

    public void removeBlob(String fileName) {
        blobs.remove(fileName);
    }

    public boolean containsBlob(String fileName) {
        return blobs.containsKey(fileName);
    }

    @Override
    public int compareTo(Commit o) {
        return this.timeStamp.compareTo(o.timeStamp);
    }
}
