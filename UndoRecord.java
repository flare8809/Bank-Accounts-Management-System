// ═══════════════════════════════════════════════════════════
// [CO3] Stack — Undo Record (snapshot stored on the stack)
//       Captures the account state BEFORE a transaction so
//       UndoStack can restore it in O(1).
// ═══════════════════════════════════════════════════════════
public class UndoRecord {

    String type;           // operation that was performed
    double amount;         // amount transacted
    double balanceBefore;  // balance BEFORE the operation (restore target)

    UndoRecord(String type, double amount, double balanceBefore) {
        this.type          = type;
        this.amount        = amount;
        this.balanceBefore = balanceBefore;
    }
}
