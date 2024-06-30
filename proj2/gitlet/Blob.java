package gitlet;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;

import static gitlet.Utils.*;

public class Blob implements Serializable {
    /** The current working directory. */
    public static final File CWD = new File(System.getProperty("user.dir"));
    /** The .gitlet directory. */
    public static final File GITLET_DIR = join(CWD, ".gitlet");
    /** The .commits directory. */
    public static final File BLOBS_DIR = join(GITLET_DIR, ".blobs");

    private final String blobId;
    private final String content;
    Blob(String fileName) {
        File f = join(CWD, fileName);
        blobId = generateBlobId(fileName);
        content = readContentsAsString(f);
    }

    //read blob from blob id
    public static Blob fromFile(String blobId) {
        File blobFileDir = join(BLOBS_DIR, blobId);
        if (!blobFileDir.exists()){
            return null;
        }
        else {
            return readObject(blobFileDir, Blob.class);
        }
    }

    //replace file by blob
    public void replace(String fileName) {
        File f = join(CWD, fileName);
        if (!f.exists()) {
            try {
                f.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        writeContents(f, (Object) content);
    }

    //save to .blobs
    public void save() {
        File blob = join(BLOBS_DIR, blobId);
        if (!blob.exists()) {
            writeObject(blob, this);
        }
    }

    public static String generateBlobId(String fileName) {
        File f = join(CWD, fileName);
        if (!f.exists()){
            return null;
        }
        return sha1(readContentsAsString(f));
    }

    public String getContent() {
        return content;
    }
}
