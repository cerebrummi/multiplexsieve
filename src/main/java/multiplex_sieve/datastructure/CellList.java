package multiplex_sieve.datastructure;

import java.util.StringJoiner;
import multiplex_sieve.entities.Cell;
import multiplex_sieve.enums.Symbol;

/** Ein Band als Ringpuffer. Die vier unteren Bits enthalten das Symbol. */
public class CellList {
    private static final Symbol[] SYMBOLS = Symbol.values();
    private static final int MAX_PUNCH = 0x0fff_ffff;
    private int[] tape;
    private int head;
    private int length;
    private long firstNumber;

    public CellList(Cell initial) {
        if (SYMBOLS.length > 16) throw new IllegalStateException("Mehr als 16 Symbole");
        tape = new int[] { pack(initial.symbol, initial.punch) };
        firstNumber = initial.n;
        length = 1;
    }

    private static int pack(Symbol symbol, int punch) {
        if (punch < 0 || punch > MAX_PUNCH) throw new ArithmeticException("Trefferzähler übergelaufen");
        return (punch << 4) | symbol.ordinal();
    }

    private static Symbol symbol(int value) { return SYMBOLS[value & 15]; }

    private void requireData() {
        if (length == 0) throw new IllegalStateException("Band verbraucht. Freeze-Grenze erhöhen.");
    }

    private int index(int offset) {
        int tail = tape.length - head;
        return offset < tail ? head + offset : offset - tail;
    }

    public int maxSize() { return tape.length; }
    public int size() { return length; }
    public Symbol getFirstValue() { requireData(); return symbol(tape[head]); }
    public int getFirstPunch() { requireData(); return tape[head] >>> 4; }
    public Symbol getLastValue() { requireData(); return symbol(tape[index(length - 1)]); }

    public int count(Symbol target) {
        int result = 0;
        for (int i = 0; i < length; i++)
            if (symbol(tape[index(i)]) == target) result++;
        return result;
    }

    // S: vorderste Zelle ans Ende versetzen, ohne das Band zu kopieren.
    public void shiftS() {
        requireData();
        if (length < tape.length) tape[index(length)] = tape[head];
        head = index(1);
        firstNumber++;
    }

    // S*: nach dem Einfrieren wird der vordere Platz verbraucht.
    public void shiftSStar() {
        requireData();
        head = index(1);
        length--;
        firstNumber++;
    }

    private static long base(int n) {
        if (n < 2) throw new IllegalArgumentException("Basis muss mindestens 2 sein");
        return n;
    }

    public void expandX(int n) { expand(base(n)); }
    public void expandX2(int n) { expand(base(n) * n); }
    public void expandX3(int n) { expand(Math.multiplyExact(base(n) * n, n)); }

    private void copyInto(int[] dest) {
        int first = Math.min(length, tape.length - head);
        System.arraycopy(tape, head, dest, 0, first);
        System.arraycopy(tape, 0, dest, first, length - first);
    }

    private void expand(long copies) {
        requireData();
        int total = Math.toIntExact(Math.multiplyExact(copies, length));
        int[] next = new int[total];
        copyInto(next);
        int filled = length;
        while (filled < total) {
            int amount = Math.min(filled, total - filled);
            System.arraycopy(next, 0, next, filled, amount);
            filled += amount;
        }
        tape = next;
        length = total;
        head = 0;
    }

    // F: Der erste aktive Platz ist n+1. Offset 0 bezeichnet genau diesen Platz.
    public void filterF(int n) { mark(n - 1L, base(n), Symbol.M); }
    public void filterF2(int n) {
        long square = base(n) * n;
        mark(square - n - 1, square, Symbol.S);
    }
    public void filterF3(int n) {
        long square = base(n) * n;
        if (square > (length + (long)n) / n) return;
        long cube = square * n;
        mark(cube - n - 1, cube, Symbol.H);
    }

    private void mark(long offset, long stride, Symbol target) {
        for (long i = offset; i < length; i += stride) {
            int j = index((int)i);
            tape[j] = pack(target, (tape[j] >>> 4) + 1);
        }
    }

    public void addCell(Cell cell) {
        if (length == 0) firstNumber = cell.n;
        if (cell.n != firstNumber + length)
            throw new IllegalArgumentException("Bandnummern müssen fortlaufend sein");
        int value = pack(cell.symbol, cell.punch);
        if (length == tape.length) {
            int[] next = new int[Math.incrementExact(length)];
            copyInto(next);
            head = 0;
            tape = next;
        }
        tape[index(length)] = value;
        length++;
    }

    @Override public String toString() {
        StringJoiner result = new StringJoiner("|", "Tape [", "]");
        for (int i = 0; i < length; i++)
            result.add(symbol(tape[index(i)]).name() + (firstNumber + i));
        return result.toString();
    }
}
