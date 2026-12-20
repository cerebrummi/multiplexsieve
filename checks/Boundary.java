import multiplex_sieve.automatonP2.AutomatonP2;
import multiplex_sieve.enums.Symbol;

public class Boundary {
    public static void main(String[] args) {
        AutomatonP2 sq = new AutomatonP2();
        sq.init();
        for (int n = 2; n <= 39; n++) {
            int count = 0;
            for (int d : new int[]{2, 3, 5, 6})
                if (n % (d*d) == 0) count++;
            if (sq.getFirstPunch() != count) throw new AssertionError(n);
            sq.step(n, sq.getFirstCellSymbol() == Symbol.U ? Symbol.F : Symbol.S, 3);
        }
        try {
            sq.getFirstPunch();
            throw new AssertionError("Reused an exhausted square tape");
        } catch (IllegalStateException expected) {
            System.out.println("PASS freeze 3 ends at 39 and rejects a read at 40");
        }
    }
}
