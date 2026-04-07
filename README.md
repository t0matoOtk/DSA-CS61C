# Gitlet: A Distributed Version Control System(Project 2)
[Note](https://hackmd.io/@UVDBF0TOR4uSkq00h3t9DQ/SyAGbwMnWg)\
A high-performance, light-weight version control system written in **Java**. This project replicates the core logic of **Git**, focusing on data integrity, persistence, and complex branching.

## 🌟 Core Features
- **Snapshot-based Commits**: Tracks file states at specific points in time.
- **Efficient Storage**: Uses **SHA-1 hashing** and **Content-Addressable Storage** to avoid redundant data.
- **Branch Management**: Supports full branching, switching (`checkout`), and history traversal (`log`).
- **Conflict Resolution**: Implements a **3-way merge** algorithm to reconcile differences between branches.

---

## 🛠️ Technical Architecture

### 1. Data Persistence (Serialization)
Since the CLI terminates after each command, I implemented **Object Serialization** to convert Java objects (Commits, Staging Area) into **Byte Streams**. These are saved as binary files in the `.gitlet/` directory, ensuring the repository state persists across sessions.


### 2. Content-Addressable Storage
Files are not stored by name, but by their **SHA-1 hash**. 
- **Blobs**: Store raw file content as byte arrays.
- **Commits**: Act as nodes in a **Directed Acyclic Graph (DAG)**, mapping filenames to Blob IDs.
- **De-duplication**: If two files are identical, only one Blob is stored, drastically reducing the disk footprint.


### 3. The Merge Logic (3-Way Merge)
The most complex challenge was the `merge` command:
- **BFS Traversal**: Used to find the **Split Point** (Latest Common Ancestor) between two branches.
- **State Matrix**: Evaluates files based on their status in the *Head*, *Target*, and *Split Point* to automate merging or trigger conflict markers.

---

## 📂 System Structure
- **`Main.java`**: Command-line interface and argument parsing.
- **`Repository.java`**: The "Engine" handling file I/O and internal logic.
- **`Commit.java`**: Immutable data model representing a repository snapshot.
- **`StagingArea.java`**: Manages files "staged" for addition or removal
