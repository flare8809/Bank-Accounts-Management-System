import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ═══════════════════════════════════════════════════════════
// [CO2] Singly Linked List — Node Definition
// Each TransactionNode is one node in the singly linked list
// of transaction history. It holds a 'next' pointer only
// (no 'prev'), making this a SINGLY linked structure.
// ═══════════════════════════════════════════════════════════
public class TransactionNode {

    public String type;         // DEPOSIT, WITHDRAW, TRANSFER_IN, TRANSFER_OUT
    public double amount;
    public double balanceAfter;
    public String timestamp;

    // [CO2] Singly Linked List — next pointer (one direction only)
    public TransactionNode next;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public TransactionNode(String type, double amount, double balanceAfter) {
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp    = LocalDateTime.now().format(FMT);
        this.next         = null;   // [CO2] new node points to null initially
    }

    @Override
    public String toString() {
        return String.format("  %-15s | Amount: %10.2f | Balance After: %10.2f | %s",
                type, amount, balanceAfter, timestamp);
    }
}
