import java.util.Scanner;

/**
 * ============================================================
 *  BANK ACCOUNT MANAGER - Core Java Console Application
 * ============================================================
 *  [CO1] Algorithmic Efficiency & Sorting/Searching:
 *        - Binary Search : find account by ID in O(log n)
 *        - Merge Sort    : sort accounts by balance in O(n log n)
 *
 *  [CO2] Abstract Data Types (ADTs):
 *        - Singly Linked List : transaction history (insert/traverse/remove)
 *        - Doubly Linked List : account list (forward + backward traversal)
 *
 *  [CO3] Stacks, Queues & Priority Queues:
 *        - Array Stack      : undo last transaction (O(1) push/pop)
 *        - Circular Queue   : FIFO pending transfer requests
 *        - Min-Heap PriorityQueue : VIP/high-priority transfer processing
 *
 *  [CO4] Hash-based Structures & Java Collections:
 *        - HashMap  : O(1) average account lookup by ID
 *        - HashSet  : O(1) duplicate owner-name detection
 * ============================================================
 */
public class BankApp {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner sc = new Scanner(System.in);

        // Seed demo accounts
        bank.createAccount("Alice",   10000.0);
        bank.createAccount("Bob",     5000.0);
        bank.createAccount("Charlie", 15000.0);
        bank.createAccount("Diana",   3000.0);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     WELCOME TO JAVA BANK SYSTEM      ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            int choice = readInt(sc);

            switch (choice) {
                case 1  -> bank.createAccountInteractive(sc);          // [CO4] HashMap.put + HashSet.add
                case 2  -> bank.depositInteractive(sc);                // [CO4] HashMap.get
                case 3  -> bank.withdrawInteractive(sc);               // [CO4] HashMap.get
                case 4  -> bank.checkBalance(sc);                      // [CO4] HashMap.get
                case 5  -> bank.showTransactionHistory(sc);            // [CO2] Singly Linked List traverse
                case 6  -> bank.transferInteractive(sc);               // [CO3] Enqueue → Queue / PriorityQueue
                case 7  -> bank.undoLastTransaction(sc);               // [CO3] Stack pop → undo last op
                case 8  -> bank.searchAccountBinarySearch(sc);         // [CO1] Binary Search O(log n)
                case 9  -> bank.listAccountsSortedByBalance();         // [CO1] Merge Sort O(n log n)
                case 10 -> bank.processPendingTransfers();             // [CO3] Dequeue Queue + PriorityQueue
                case 11 -> bank.showAllAccounts();                     // [CO2] Doubly Linked List fwd+bwd
                case 0  -> running = false;
                default -> System.out.println("  [!] Invalid option.");
            }
        }
        System.out.println("\n  Thank you for using Java Bank. Goodbye!");
        sc.close();
    }

    static void printMenu() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│                  MAIN MENU                   │");
        System.out.println("├──────────────────────────────────────────────┤");
        System.out.println("│  1. Create Account                           │");
        System.out.println("│  2. Deposit                                  │");
        System.out.println("│  3. Withdraw                                 │");
        System.out.println("│  4. Check Balance                            │");
        System.out.println("│  5. Transaction History                      │");
        System.out.println("│  6. Transfer Funds                           │");
        System.out.println("│  7. Undo Last Txn                            │");
        System.out.println("│  8. Search Account                           │");
        System.out.println("│  9. List by Balance                          │");
        System.out.println("│  10.Process Transfers                        │");
        System.out.println("│  11.Show All Accounts                        │");
        System.out.println("│  0. Exit                                     │");
        System.out.println("└──────────────────────────────────────────────┘");
    }

    static int readInt(Scanner sc) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
