// ═══════════════════════════════════════════════════════════
// [CO3] Priority Queue — Transfer Request node
//       Used by both TransferQueue (CO3 circular queue)
//       and PriorityTransferQueue (CO3 max-heap).
// ═══════════════════════════════════════════════════════════
public class TransferRequest implements Comparable<TransferRequest> {

    int    fromId;
    int    toId;
    double amount;
    int    priority;   // higher = processed first (3 = VIP)

    TransferRequest(int fromId, int toId, double amount, int priority) {
        this.fromId   = fromId;
        this.toId     = toId;
        this.amount   = amount;
        this.priority = priority;
    }

    // [CO3] Priority Queue — defines max-heap ordering
    @Override
    public int compareTo(TransferRequest other) {
        return Integer.compare(other.priority, this.priority);
    }

    @Override
    public String toString() {
        return String.format("  From: %04d -> To: %04d | Rs.%.2f | Priority: %d",
                fromId, toId, amount, priority);
    }
}
