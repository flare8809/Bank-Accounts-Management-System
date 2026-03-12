// ═══════════════════════════════════════════════════════════
// [CO3] Circular Queue (Array-based) — FIFO Pending Transfers
//
// Queue properties demonstrated:
//   FIFO     : First-In First-Out — transfers processed in arrival order
//   enqueue  : O(1) — add transfer to rear
//   dequeue  : O(1) — remove transfer from front
//   circular : rear wraps around using modulo to reuse freed slots
//
// Real-world workflow:
//   "Batch normal transfers and process them in order"
// ═══════════════════════════════════════════════════════════
public class TransferQueue {

    private static final int MAX = 20;

    // [CO3] Circular Queue — internal fixed-size array
    private TransferRequest[] data;

    // [CO3] front → next item to dequeue
    //       rear  → next empty slot to enqueue
    private int front, rear, count;

    public TransferQueue() {
        data  = new TransferRequest[MAX];
        front = 0;
        rear  = 0;
        count = 0;
    }

    // [CO3] Circular Queue — ENQUEUE: add to rear, O(1)
    public boolean enqueue(TransferRequest req) {
        if (count == MAX) return false;       // queue full
        data[rear] = req;
        rear = (rear + 1) % MAX;              // [CO3] circular wrap-around
        count++;
        return true;
    }

    // [CO3] Circular Queue — DEQUEUE: remove from front, O(1)
    public TransferRequest dequeue() {
        if (count == 0) return null;          // queue empty
        TransferRequest req = data[front];
        front = (front + 1) % MAX;            // [CO3] circular wrap-around
        count--;
        return req;
    }

    public boolean isEmpty() { return count == 0; }
    public int size()        { return count; }
}
