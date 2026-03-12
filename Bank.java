import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

// ═══════════════════════════════════════════════════════════
// [CO4] Hash-based Data Structures & Java Collections
//
//   HashMap<Integer, BankAccount>
//     - Key   : accountId (Integer)
//     - Value : BankAccount object
//     - get() / put() : O(1) average via hashing
//     - Much faster than searching a list O(n) for each lookup
//
//   HashSet<String>
//     - Stores lowercase owner names
//     - contains() : O(1) average — instant duplicate detection
//     - Internally uses a HashMap with dummy values
//
//   Java Collections used: HashMap (Map interface), HashSet (Set interface)
//   These leverage open addressing / chaining under the hood.
// ═══════════════════════════════════════════════════════════
public class Bank {

    // [CO4] HashMap — primary account store; O(1) average lookup by accountId
    private final HashMap<Integer, BankAccount> accountMap;

    // [CO4] HashSet — track registered owner names; O(1) duplicate check
    private final HashSet<String> registeredNames;

    // [CO2] Doubly Linked List — ordered account list for traversal + CO1 sort/search
    private final AccountList accountList;

    // [CO3] Circular Queue — FIFO queue for normal pending transfers
    private final TransferQueue transferQueue;

    // [CO3] Priority Queue (Heap) — for VIP/high-priority transfers
    private final PriorityTransferQueue priorityQueue;

    private int nextId = 1001;

    public Bank() {
        accountMap      = new HashMap<>();   // [CO4] HashMap init
        registeredNames = new HashSet<>();   // [CO4] HashSet init
        accountList     = new AccountList(); // [CO2] Doubly Linked List init
        transferQueue   = new TransferQueue();         // [CO3] Queue init
        priorityQueue   = new PriorityTransferQueue(); // [CO3] PriorityQueue init
    }

    // ──────────────────────────────────────────────────────────
    // Account Creation
    // ──────────────────────────────────────────────────────────

    public BankAccount createAccount(String name, double initialBalance) {
        int id = nextId++;
        BankAccount acc = new BankAccount(id, name, initialBalance);

        // [CO4] HashMap PUT — store account; O(1) average
        accountMap.put(id, acc);

        // [CO4] HashSet ADD — register name; O(1) average
        registeredNames.add(name.toLowerCase());

        // [CO2] Doubly Linked List INSERT — add to end of account list
        accountList.insert(acc);

        System.out.printf("  Account created: ID=%04d | Owner=%-15s | Balance=Rs.%.2f%n",
                id, name, initialBalance);
        return acc;
    }

    public void createAccountInteractive(Scanner sc) {
        System.out.print("  Enter owner name  : ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("  [!] Name cannot be empty."); return; }

        // [CO4] HashSet CONTAINS — O(1) duplicate name check
        if (registeredNames.contains(name.toLowerCase())) {
            System.out.println("  [!] An account with this name already exists.");
            // allow continuing (different person, same name)
        }

        System.out.print("  Enter initial deposit: Rs.");
        double amount = readDouble(sc);
        if (amount < 0) { System.out.println("  [!] Amount cannot be negative."); return; }
        createAccount(name, amount);
    }

    // ──────────────────────────────────────────────────────────
    // Core Banking Operations
    // (All use [CO4] HashMap GET for account lookup)
    // ──────────────────────────────────────────────────────────

    public void depositInteractive(Scanner sc) {
        BankAccount acc = getAccount(sc);  // [CO4] HashMap GET
        if (acc == null) return;
        System.out.print("  Enter deposit amount: Rs.");
        double amt = readDouble(sc);
        try { acc.deposit(amt); }          // internally: [CO3] Stack PUSH + [CO2] SinglyLL INSERT
        catch (IllegalArgumentException e) { System.out.println("  [!] " + e.getMessage()); }
    }

    public void withdrawInteractive(Scanner sc) {
        BankAccount acc = getAccount(sc);  // [CO4] HashMap GET
        if (acc == null) return;
        System.out.print("  Enter withdrawal amount: Rs.");
        double amt = readDouble(sc);
        try { acc.withdraw(amt); }         // internally: [CO3] Stack PUSH + [CO2] SinglyLL INSERT
        catch (IllegalArgumentException e) { System.out.println("  [!] " + e.getMessage()); }
    }

    public void checkBalance(Scanner sc) {
        BankAccount acc = getAccount(sc);  // [CO4] HashMap GET O(1)
        if (acc == null) return;
        System.out.printf("  Account : %s%n  Balance : Rs.%.2f%n",
                acc.ownerName, acc.getBalance());
    }

    // [CO2] Singly Linked List — print transaction history (traverse head to null)
    public void showTransactionHistory(Scanner sc) {
        BankAccount acc = getAccount(sc);  // [CO4] HashMap GET
        if (acc == null) return;
        System.out.println("\n  -- Transaction History for "
                + acc.ownerName + " --");
        acc.history.printAll();
    }

    // ──────────────────────────────────────────────────────────
    // Transfer — uses both Queue types (CO3)
    // ──────────────────────────────────────────────────────────

    public void transferInteractive(Scanner sc) {
        System.out.print("  From Account ID: ");
        int fromId = readInt(sc);
        System.out.print("  To   Account ID: ");
        int toId   = readInt(sc);
        System.out.print("  Amount: Rs.");
        double amt = readDouble(sc);
        System.out.print("  Priority (1=normal, 2=high, 3=VIP): ");
        int priority = readInt(sc);

        // [CO4] HashMap GET — O(1) lookup for both accounts
        BankAccount from = accountMap.get(fromId);
        BankAccount to   = accountMap.get(toId);
        if (from == null || to == null) {
            System.out.println("  [!] One or both account IDs not found.");
            return;
        }

        TransferRequest req = new TransferRequest(fromId, toId, amt, priority);
        if (priority >= 2) {
            // [CO3] Priority Queue INSERT — O(log n), will be processed before normal transfers
            priorityQueue.insert(req);
            System.out.println("  High-priority transfer queued (processed first).");
        } else {
            // [CO3] Circular Queue ENQUEUE — O(1), FIFO processing
            transferQueue.enqueue(req);
            System.out.println("  Normal transfer queued (FIFO order).");
        }
        System.out.println("  Use option 10 to process all pending transfers.");
    }

    // [CO3] Process all queued transfers:
    //   Step 1 — PriorityQueue EXTRACT MAX: highest-priority first (O(log n) each)
    //   Step 2 — Circular Queue DEQUEUE: FIFO normal transfers (O(1) each)
    public void processPendingTransfers() {
        int processed = 0;

        // [CO3] Priority Queue — extract highest-priority transfers first
        System.out.println("  -- Processing High-Priority Transfers --");
        while (!priorityQueue.isEmpty()) {
            TransferRequest req = priorityQueue.extractMax();  // [CO3] Heap EXTRACT MAX O(log n)
            executeTransfer(req);
            processed++;
        }

        // [CO3] Circular Queue — process normal transfers in FIFO order
        System.out.println("  -- Processing Normal Transfers (FIFO) --");
        while (!transferQueue.isEmpty()) {
            TransferRequest req = transferQueue.dequeue();     // [CO3] Queue DEQUEUE O(1)
            executeTransfer(req);
            processed++;
        }

        if (processed == 0) System.out.println("  No pending transfers.");
        else System.out.println("  Processed " + processed + " transfer(s).");
    }

    private void executeTransfer(TransferRequest req) {
        // [CO4] HashMap GET — O(1) lookup
        BankAccount from = accountMap.get(req.fromId);
        BankAccount to   = accountMap.get(req.toId);
        if (from == null || to == null) {
            System.out.println("  [!] Transfer skipped — account not found: " + req); return;
        }
        try {
            from.debitTransfer(req.amount);   // [CO3] Stack PUSH + [CO2] SinglyLL INSERT
            to.creditTransfer(req.amount);    // [CO3] Stack PUSH + [CO2] SinglyLL INSERT
            System.out.printf("  Transferred Rs.%.2f : %s -> %s%n",
                    req.amount, from.ownerName, to.ownerName);
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] Transfer failed: " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────
    // Undo — [CO3] Stack POP
    // ──────────────────────────────────────────────────────────

    public void undoLastTransaction(Scanner sc) {
        BankAccount acc = getAccount(sc);   // [CO4] HashMap GET
        if (acc == null) return;
        // [CO3] Stack POP — undoLast() pops from UndoStack inside BankAccount
        acc.undoLast();
    }

    // ──────────────────────────────────────────────────────────
    // [CO1] Binary Search — find account by ID in O(log n)
    // ──────────────────────────────────────────────────────────

    public void searchAccountBinarySearch(Scanner sc) {
        System.out.print("  Enter Account ID to search: ");
        int id = readInt(sc);
        // [CO1] Binary Search — internally: Merge Sort first, then Binary Search
        BankAccount found = accountList.binarySearchById(id);
        if (found != null) System.out.println("  Found -> " + found);
        else               System.out.println("  Account ID " + id + " not found.");
    }

    // ──────────────────────────────────────────────────────────
    // [CO1] Merge Sort — sort all accounts by balance descending
    // ──────────────────────────────────────────────────────────

    public void listAccountsSortedByBalance() {
        System.out.println("\n  -- Accounts by Balance (Descending) --");
        // [CO1] Merge Sort — toSortedArrayByBalance() runs Merge Sort internally
        BankAccount[] sorted = accountList.toSortedArrayByBalance();
        for (int i = 0; i < sorted.length; i++) {
            System.out.printf("  Rank #%d %s%n", i + 1, sorted[i]);
        }
    }

    // ──────────────────────────────────────────────────────────
    // [CO2] Show all accounts using Doubly Linked List traversal
    // ──────────────────────────────────────────────────────────

    public void showAllAccounts() {
        System.out.println("\n  -- All Accounts --");
        accountList.traverseForward();   // [CO2] Doubly LL — forward (head to tail via next)
        System.out.println();
        accountList.traverseBackward();  // [CO2] Doubly LL — backward (tail to head via prev)

        // [CO4] HashMap SIZE — total accounts stored
        System.out.println("  Total accounts in HashMap: " + accountMap.size());
    }

    // ──────────────────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────────────────

    // [CO4] HashMap GET — O(1) average account lookup by ID
    private BankAccount getAccount(Scanner sc) {
        System.out.print("  Enter Account ID: ");
        int id = readInt(sc);
        BankAccount acc = accountMap.get(id);  // [CO4] HashMap GET: O(1) average
        if (acc == null) System.out.println("  [!] Account ID " + id + " not found.");
        return acc;
    }

    private int readInt(Scanner sc) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private double readDouble(Scanner sc) {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
