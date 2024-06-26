package gitlet;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author t0matoOtk
 */
public class Main {

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) {
        // TODO: what if args is empty?
        if (args.length==0){
            System.out.println("Please enter a command.");
            return;
        }
        String firstArg = args[0];
        /*  TODO: print message "Not in an initialized Gitlet directory."
            if a user inputs a command that requires being in an initialized Gitlet working directory
            (i.e., one containing a .gitlet subdirectory), but is not in such a directory
        */
        switch(firstArg) {
            case "init":
                // TODO: handle the `init` command
                if (args.length != 1) {
                    System.out.println("Incorrect operands.");
                }
                else {
                    Repository.init();
                }
                break;
            case "add":
                // TODO: handle the `add [filename]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.add(args[1]);
                }
                break;
            case "commit":
                // TODO: handle the `commit [message]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.makeCommit(args[1]);
                }
                break;
            case "rm":
                // TODO: handle the `rm [file name]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.remove(args[1]);
                }
                break;
            case "log":
                // TODO: handle the `log` command
                if (args.length != 1) {System.out.println("Incorrect operands.");}
                else {
                    Repository.printLogs();
                }
                break;
            case "global-log":
                // TODO: handle the `global-log` command
                if (args.length != 1) {System.out.println("Incorrect operands.");}
                else {
                    Repository.printGlobalLogs();
                }
                break;
            case "find":
                // TODO: handle the `find` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.find(args[1]);
                }
                break;
            case "status":
                // TODO: handle the `status` command
                if (args.length != 1) {System.out.println("Incorrect operands.");}
                else {
                    Repository.status();
                }
                break;
            case "checkout":
                // TODO: handle the `checkout -- [file name]` command
                // TODO: handle the `checkout [commit id] -- [file name]` command
                // TODO: handle the `checkout [branch name]` command
//                if (args.length == 2){
//                    Repository.checkout(args[1]);
//                }
//                if (args.length == 3 && args[1].equals("--")){
//                    Repository.checkout(args[2]);
//                }
//                else if(args.length == 4 && args[2].equals("--")){
//                    Repository.checkout(args[1],args[2]);
//                }
//                else {System.out.println("Incorrect operands.");}

                break;
            case "branch":
                // TODO: handle the `branch [branch name]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.createBranch(args[1]);
                }
                break;
            case "rm-branch":
                // TODO: handle the `rm-branch [branch name]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.removeBranch(args[1]);
                }
                break;
            case "reset":
                // TODO: handle the `reset [commit id]` command
                if (args.length != 2) {System.out.println("Incorrect operands.");}
                else {
                    Repository.reset(args[1]);
                }
                break;
            case "merge":
                // TODO: handle the `merge [branch name]` command
                if (args.length != 1) {System.out.println("Incorrect operands.");}
                break;
            default:
                System.out.println("No command with that name exists.");
        }
    }
}
