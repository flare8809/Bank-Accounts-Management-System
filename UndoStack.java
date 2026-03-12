// ═══════════════════════════════════════════════════════════
// [CO3] Stack — Array-based Stack for Undo functionality
//
// Stack properties demonstrated:
//   LIFO  : Last-In First-Out — most recent transaction undone first
//   push  : O(1) — save snapshot before every operation
//   pop   : O(1) — retrieve and remove top snapshot on undo
//   peek  : O(1) — view top without removing
//
// Real-world workflow modelled:
//   "Reverse the most recent bank transaction" (like Ctrl+Z)
// ═══════════════════════════════════════════════════════════
public class UndoStack {

    private static final int MAX = 50;

    // [CO3] Stack — internal fixed-size array (index 0 = bottom)
    private UndoRecord[] data;

    // [CO3] Stack — top pointer (-1 = empty stack)
    private int top;

    public UndoStack() {
        data = new UndoRecord[MAX];
        top  = -1;
    }

    // [CO3] Stack — PUSH: save state before a transaction, O(1)
    public void push(String type, double amount, double balanceBefore) {
        if (top == MAX - 1) {
            // Stack full: drop oldest entry (bottom) to make room
            System.arraycopy(data, 1, data, 0, MAX - 1);
            top--;
        }
        // [CO3] Stack PUSH — increment top, store record
        data[++top] = new UndoRecord(type, amount, balanceBefore);
    }

    // [CO3] Stack — POP: retrieve last state and remove (LIFO), O(1)
    public UndoRecord pop() {
        if (top < 0) return null;     // [CO3] empty stack guard
        return data[top--];           // [CO3] return top, decrement pointer
    }

    // [CO3] Stack — PEEK: view top without removing, O(1)
    public UndoRecord peek() {
        if (top < 0) return null;
        return data[top];
    }

    public boolean isEmpty() { return top < 0; }
    public int size()        { return top + 1; }
}
