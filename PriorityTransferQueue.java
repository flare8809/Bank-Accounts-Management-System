// ═══════════════════════════════════════════════════════════
// [CO3] Priority Queue — Max-Heap for VIP Transfer Processing
//
// Heap properties demonstrated:
//   insert      : O(log n) — sift up after insertion
//   extractMax  : O(log n) — replace root with last, sift down
//   max-heap    : highest-priority transfer always at root (index 0)
//
// Performance vs sorted array:
//   Sorted array insert  = O(n)    vs   Heap insert  = O(log n)
//   Sorted array extract = O(1)    vs   Heap extract = O(log n)
//   Heap wins when insert + extract are both frequent.
//
// Real-world workflow:
//   "VIP customers' transfers processed before regular ones"
// ═══════════════════════════════════════════════════════════
public class PriorityTransferQueue {

    private static final int MAX = 50;

    // [CO3] Priority Queue (Heap) — array-based binary max-heap
    private TransferRequest[] heap;
    private int size;

    public PriorityTransferQueue() {
        heap = new TransferRequest[MAX];
        size = 0;
    }

    // [CO3] Priority Queue — INSERT: add to end, sift up O(log n)
    public void insert(TransferRequest req) {
        if (size == MAX) throw new RuntimeException("Priority queue full.");
        heap[size] = req;
        siftUp(size);   // [CO3] restore heap property by bubbling up
        size++;
    }

    // [CO3] Priority Queue — EXTRACT MAX: remove highest-priority O(log n)
    public TransferRequest extractMax() {
        if (size == 0) return null;
        TransferRequest max = heap[0];          // [CO3] root = max priority
        heap[0] = heap[--size];                 // [CO3] move last element to root
        if (size > 0) siftDown(0);              // [CO3] restore heap property
        return max;
    }

    // [CO3] Heap — SIFT UP: restore heap after insert
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;           // [CO3] parent index in array heap
            if (heap[parent].compareTo(heap[i]) > 0) break; // parent higher: done
            swap(parent, i);                     // [CO3] swap child and parent
            i = parent;
        }
    }

    // [CO3] Heap — SIFT DOWN: restore heap after extractMax
    private void siftDown(int i) {
        while (true) {
            int largest = i;
            int l = 2 * i + 1;   // [CO3] left child index
            int r = 2 * i + 2;   // [CO3] right child index
            if (l < size && heap[l].compareTo(heap[largest]) > 0) largest = l;
            if (r < size && heap[r].compareTo(heap[largest]) > 0) largest = r;
            if (largest == i) break;  // heap property restored
            swap(i, largest);         // [CO3] swap with larger child
            i = largest;
        }
    }

    private void swap(int a, int b) {
        TransferRequest tmp = heap[a];
        heap[a] = heap[b];
        heap[b] = tmp;
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }
}
