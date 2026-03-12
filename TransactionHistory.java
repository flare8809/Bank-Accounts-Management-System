// ═══════════════════════════════════════════════════════════
// [CO2] Singly Linked List — Transaction History per Account
//
// Operations covered (CO2 ADT requirements):
//   insert   → addTransaction()  O(1) — insert at head
//   traverse → printAll()        O(n) — walk next pointers
//   delete   → removeLatest()   O(1) — remove head node
//   peek     → peekLatest()      O(1) — read head without removing
//
// Why Singly (not Doubly)?
//   History is read front-to-back (most-recent-first).
//   No backward traversal needed, so prev pointer is unnecessary.
// ═══════════════════════════════════════════════════════════
public class TransactionHistory {

    // [CO2] Singly Linked List — head pointer (most recent transaction)
    private TransactionNode head;
    private int size;

    public TransactionHistory() {
        head = null;
        size = 0;
    }

    // ─────────────────────────────────────────────────────
    // [CO2] INSERT at head — O(1)
    // New node's .next = old head, then head = new node
    // ─────────────────────────────────────────────────────
    public void addTransaction(String type, double amount, double balanceAfter) {
        TransactionNode node = new TransactionNode(type, amount, balanceAfter);
        node.next = head;   // [CO2] link new node to existing list
        head = node;        // [CO2] new node becomes the head
        size++;
    }

    // ─────────────────────────────────────────────────────
    // [CO2] PEEK — O(1): read head without removing
    // ─────────────────────────────────────────────────────
    public TransactionNode peekLatest() {
        return head;
    }

    // ─────────────────────────────────────────────────────
    // [CO2] DELETE head — O(1)
    // Called by UndoStack (CO3) to keep history in sync
    // ─────────────────────────────────────────────────────
    public TransactionNode removeLatest() {
        if (head == null) return null;
        TransactionNode removed = head;
        head = head.next;   // [CO2] advance head pointer to next node
        size--;
        return removed;
    }

    // ─────────────────────────────────────────────────────
    // [CO2] TRAVERSE — O(n): walk singly linked list from head → null
    // ─────────────────────────────────────────────────────
    public void printAll() {
        if (head == null) {
            System.out.println("  No transactions found.");
            return;
        }

        System.out.printf("  %-15s | %-18s | %-22s | %s%n",
                "TYPE", "AMOUNT", "BALANCE AFTER", "TIMESTAMP");
        System.out.println("  " + "-".repeat(80));

        TransactionNode curr = head;  // [CO2] start at head
        int idx = 1;
        while (curr != null) {        // [CO2] stop when next == null (end of list)
            System.out.printf("  #%-3d %s%n", idx++, curr);
            curr = curr.next;         // [CO2] advance to next node via pointer
        }

        System.out.println("  Total transactions: " + size);
    }

    public int size()        { return size; }
    public boolean isEmpty() { return size == 0; }
}
