package gitlet;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author t0matoOtk
 */
public class Main {

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please enter a command.");
            return;
        }
        String firstArg = args[0];
        /*  TODO: print message "Not in an initialized Gitlet directory."
            if a user inputs a command that requires being in an initialized Gitlet working directory
            (i.e., one containing a .gitlet subdirectory), but is not in such a directory
        */
        switch (firstArg) {
            case "init":
                //handle the `init` command
                if (args.length != 1) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.init();
                }
                break;
            case "add": //handle the `add [filename]` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.add(args[1]);
                }
                break;
            case "commit":
                //handle the `commit [message]` command
                if (args.length == 1) {
                    System.out.println("Please enter a commit message.");
                }else if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.makeCommit(args[1]);
                }
                break;
            case "rm":
                //handle the `rm [file name]` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.remove(args[1]);
                }
                break;
            case "log":
                //handle the `log` command
                if (args.length != 1) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.printLogs();
                }
                break;
            case "global-log":
                //handle the `global-log` command
                if (args.length != 1) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.printGlobalLogs();
                }
                break;
            case "find":
                //handle the `find` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.find(args[1]);
                }
                break;
            case "status":
                //handle the `status` command
                if (args.length != 1) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.status();
                }
                break;
            case "checkout":
                if (args.length == 2) {
                    Repository.checkoutBranch(args[1]);
                } else if (args.length == 3 && args[1].equals("--")) {
                    Repository.checkoutFile(args[2]);
                } else if (args.length == 4 && args[2].equals("--")) {
                    Repository.checkoutCommit(args[1], args[3]);
                } else {
                    System.out.println("Incorrect operands.");
                }
                break;
            case "branch":
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.createBranch(args[1]);
                }
                break;
            case "rm-branch":
                //handle the `rm-branch [branch name]` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.removeBranch(args[1]);
                }
                break;
            case "reset":
                //handle the `reset [commit id]` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                } else {
                    Repository.reset(args[1]);
                }
                break;
            case "merge":
                // TODO: handle the `merge [branch name]` command
                if (args.length != 2) {
                    System.out.println("Incorrect operands.");
                }
                else {
                    Repository.merge(args[1]);
                }
                break;
            default:
                System.out.println("No command with that name exists.");
        }
    }
}
//TODO: log the merge message