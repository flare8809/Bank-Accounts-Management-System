// ═══════════════════════════════════════════════════════════
// [CO2] Doubly Linked List — Node (BankAccount itself is the node)
//       prev and next pointers make this a doubly linked node.
//
// [CO3] Stack — each account owns an UndoStack for O(1) undo.
//
// [CO2] Singly Linked List — each account owns a
//       TransactionHistory (singly linked list of past transactions).
// ═══════════════════════════════════════════════════════════
public class BankAccount {

    public int    accountId;
    public String ownerName;
    private double balance;

    // [CO2] Doubly Linked List — forward and backward pointers
    // Managed by AccountList; enables O(1) prev/next navigation
    public BankAccount prev;   // [CO2] doubly linked: backward pointer
    public BankAccount next;   // [CO2] doubly linked: forward pointer

    // [CO2] Singly Linked List — full transaction history for this account
    public TransactionHistory history;

    // [CO3] Stack — undo buffer; push before every balance-changing operation
    private UndoStack undoStack;

    public BankAccount(int accountId, String ownerName, double initialBalance) {
        this.accountId  = accountId;
        this.ownerName  = ownerName;
        this.balance    = initialBalance;
        this.history    = new TransactionHistory();  // [CO2] init singly linked list
        this.undoStack  = new UndoStack();           // [CO3] init stack
        this.prev       = null;                      // [CO2] doubly linked: no prev yet
        this.next       = null;                      // [CO2] doubly linked: no next yet
    }

    public double getBalance() { return balance; }

    // ── Deposit ─────────────────────────────────────────────
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive.");

        // [CO3] Stack PUSH — save current balance before modifying (enables undo)
        undoStack.push("DEPOSIT", amount, balance);

        balance += amount;

        // [CO2] Singly Linked List INSERT — record transaction at head of list
        history.addTransaction("DEPOSIT", amount, balance);
        System.out.printf("  Deposited Rs.%.2f | New Balance: Rs.%.2f%n", amount, balance);
    }

    // ── Withdraw ────────────────────────────────────────────
    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amount > balance) throw new IllegalArgumentException("Insufficient funds.");

        // [CO3] Stack PUSH — save current balance before modifying
        undoStack.push("WITHDRAW", amount, balance);

        balance -= amount;

        // [CO2] Singly Linked List INSERT
        history.addTransaction("WITHDRAW", amount, balance);
        System.out.printf("  Withdrew Rs.%.2f | New Balance: Rs.%.2f%n", amount, balance);
    }

    // ── Transfer credit/debit ───────────────────────────────
    public void creditTransfer(double amount) {
        undoStack.push("TRANSFER_IN", amount, balance);   // [CO3] Stack PUSH
        balance += amount;
        history.addTransaction("TRANSFER_IN", amount, balance);  // [CO2] SinglyLL INSERT
    }

    public void debitTransfer(double amount) {
        if (amount > balance) throw new IllegalArgumentException("Insufficient funds for transfer.");
        undoStack.push("TRANSFER_OUT", amount, balance);  // [CO3] Stack PUSH
        balance -= amount;
        history.addTransaction("TRANSFER_OUT", amount, balance); // [CO2] SinglyLL INSERT
    }

    // ── Undo Last Transaction ───────────────────────────────
    // [CO3] Stack POP — reverses the most recent operation (LIFO)
    // [CO2] Singly Linked List DELETE — removes head node to keep history in sync
    public boolean undoLast() {
        // [CO3] Stack POP: retrieve last saved state
        UndoRecord record = undoStack.pop();
        if (record == null) {
            System.out.println("  [!] No transactions to undo.");
            return false;
        }
        double before = balance;
        balance = record.balanceBefore;        // restore balance from snapshot

        // [CO2] Singly Linked List DELETE head — remove latest transaction record
        history.removeLatest();

        System.out.printf("  Undone: %s of Rs.%.2f | Balance restored: Rs.%.2f -> Rs.%.2f%n",
                record.type, record.amount, before, balance);
        return true;
    }

    @Override
    public String toString() {
        return String.format("  ID: %04d | Owner: %-15s | Balance: Rs.%10.2f",
                accountId, ownerName, balance);
    }
}
