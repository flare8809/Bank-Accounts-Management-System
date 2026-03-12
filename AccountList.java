// ═══════════════════════════════════════════════════════════
// [CO2] Doubly Linked List — Account List
//
// Each BankAccount node has both prev and next pointers.
// Operations covered (CO2 ADT requirements):
//   insert   → insert()           - add at tail, O(1)
//   traverse → traverseForward()  - walk next pointers head→tail
//   traverse → traverseBackward() - walk prev pointers tail→head (DOUBLY advantage)
//   search   → findById()         - linear scan O(n)
//
// [CO1] Merge Sort  — toSortedArrayByBalance() uses Merge Sort O(n log n)
// [CO1] Binary Search — binarySearchById() uses Binary Search O(log n)
// ═══════════════════════════════════════════════════════════
public class AccountList {

    // [CO2] Doubly Linked List — head and tail pointers
    private BankAccount head;  // [CO2] first node
    private BankAccount tail;  // [CO2] last node (O(1) tail insert thanks to this)
    private int size;

    public AccountList() {
        head = null;
        tail = null;
        size = 0;
    }

    // [CO2] Doubly Linked List — INSERT at tail (O(1) using tail pointer)
    public void insert(BankAccount account) {
        if (head == null) {
            // [CO2] first node: both head and tail point to it
            head = tail = account;
        } else {
            // [CO2] link tail → new node, and new node ← tail (doubly linked!)
            tail.next       = account;   // [CO2] forward link
            account.prev    = tail;      // [CO2] backward link (doubly linked)
            tail            = account;   // [CO2] advance tail pointer
        }
        size++;
    }

    // [CO2] Doubly Linked List — FORWARD traversal (head → tail via next)
    public void traverseForward() {
        if (head == null) { System.out.println("  No accounts."); return; }
        System.out.println("  -- Forward Traversal (head to tail) --");
        BankAccount curr = head;
        while (curr != null) {          // [CO2] walk forward via .next
            System.out.println(curr);
            curr = curr.next;
        }
    }

    // [CO2] Doubly Linked List — BACKWARD traversal (tail → head via prev)
    // This is only possible because we store BOTH next AND prev pointers.
    // A singly linked list cannot do this without reversing or extra space.
    public void traverseBackward() {
        if (tail == null) { System.out.println("  No accounts."); return; }
        System.out.println("  -- Backward Traversal (tail to head) --");
        BankAccount curr = tail;
        while (curr != null) {          // [CO2] walk backward via .prev
            System.out.println(curr);
            curr = curr.prev;           // [CO2] backward pointer — doubly linked advantage
        }
    }

    // [CO2] Doubly Linked List — linear SEARCH by ID (O(n))
    public BankAccount findById(int id) {
        BankAccount curr = head;
        while (curr != null) {
            if (curr.accountId == id) return curr;
            curr = curr.next;
        }
        return null;
    }

    // ──────────────────────────────────────────────────────────
    // [CO1] Merge Sort — sort by accountId ascending (for Binary Search)
    // Time Complexity: O(n log n) — better than bubble/selection/insertion O(n²)
    // ──────────────────────────────────────────────────────────
    public BankAccount[] toSortedArrayById() {
        BankAccount[] arr = toArray();
        // [CO1] Merge Sort call — divide and conquer, O(n log n)
        mergeSort(arr, 0, arr.length - 1, true);
        return arr;
    }

    // [CO1] Merge Sort — sort by balance descending (for display)
    public BankAccount[] toSortedArrayByBalance() {
        BankAccount[] arr = toArray();
        // [CO1] Merge Sort call — O(n log n) classical sorting algorithm
        mergeSort(arr, 0, arr.length - 1, false);
        return arr;
    }

    // Helper: snapshot doubly linked list into a plain array
    private BankAccount[] toArray() {
        BankAccount[] arr = new BankAccount[size];
        BankAccount curr = head;
        for (int i = 0; i < size; i++) { arr[i] = curr; curr = curr.next; }
        return arr;
    }

    // ─────────────────────────────────────────────────────────
    // [CO1] MERGE SORT — recursive, O(n log n)
    //
    // Algorithm:
    //   1. Divide array into two halves (log n levels)
    //   2. Recursively sort each half
    //   3. Merge the two sorted halves (O(n) per level)
    //
    // @param byId  true  → sort ascending by accountId
    //              false → sort descending by balance
    // ─────────────────────────────────────────────────────────
    private void mergeSort(BankAccount[] arr, int l, int r, boolean byId) {
        if (l >= r) return;             // [CO1] base case: single element
        int mid = (l + r) / 2;

        // [CO1] Merge Sort — DIVIDE: recurse on left and right halves
        mergeSort(arr, l, mid, byId);
        mergeSort(arr, mid + 1, r, byId);

        // [CO1] Merge Sort — CONQUER: merge two sorted halves
        merge(arr, l, mid, r, byId);
    }

    // [CO1] Merge Sort — MERGE step: combine two sorted sub-arrays
    private void merge(BankAccount[] arr, int l, int mid, int r, boolean byId) {
        int n1 = mid - l + 1, n2 = r - mid;
        BankAccount[] L = new BankAccount[n1];
        BankAccount[] R = new BankAccount[n2];
        System.arraycopy(arr, l,       L, 0, n1);  // copy left half
        System.arraycopy(arr, mid + 1, R, 0, n2);  // copy right half

        int i = 0, j = 0, k = l;
        // [CO1] Compare and place smaller (or higher-priority) element
        while (i < n1 && j < n2) {
            boolean pickLeft;
            if (byId) pickLeft = L[i].accountId <= R[j].accountId;       // ascending by ID
            else      pickLeft = L[i].getBalance() >= R[j].getBalance(); // descending by balance
            arr[k++] = pickLeft ? L[i++] : R[j++];
        }
        while (i < n1) arr[k++] = L[i++];  // remaining left elements
        while (j < n2) arr[k++] = R[j++];  // remaining right elements
    }

    // ─────────────────────────────────────────────────────────
    // [CO1] BINARY SEARCH — O(log n)
    //
    // Precondition: array must be sorted by accountId (use Merge Sort first)
    // Algorithm: repeatedly halve the search space until target is found
    //
    // vs. Linear Search O(n): Binary Search is significantly faster on large data
    // ─────────────────────────────────────────────────────────
    public BankAccount binarySearchById(int targetId) {
        // [CO1] First sort by ID using Merge Sort — prerequisite for Binary Search
        BankAccount[] sorted = toSortedArrayById();

        int lo = 0, hi = sorted.length - 1;
        int comparisons = 0;

        // [CO1] Binary Search — halve search space each iteration
        while (lo <= hi) {
            comparisons++;
            int mid = (lo + hi) / 2;                          // [CO1] find midpoint

            if (sorted[mid].accountId == targetId) {
                System.out.println("  Found in "
                        + comparisons + " comparison(s).");
                return sorted[mid];
            } else if (sorted[mid].accountId < targetId) {
                lo = mid + 1;   // [CO1] discard left half
            } else {
                hi = mid - 1;   // [CO1] discard right half
            }
        }
        System.out.println("  Not found after " + comparisons + " comparison(s).");
        return null;
    }

    public int size()          { return size; }

    // GUI accessors — expose head/tail for direct traversal in BankGUI
    public BankAccount getHead() { return head; }  // [CO2] Doubly LL head pointer
    public BankAccount getTail() { return tail; }  // [CO2] Doubly LL tail pointer
}
