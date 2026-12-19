// Run sh checks/run.sh from the repository root with JDK 21 and Python 3.10+.
// not the full linked-list implementation. The small run tests both.
import multiplex_sieve.MultiplexSieve;
import multiplex_sieve.register.RegisterE;
import multiplex_sieve.enums.Symbol;

public final class Verify {
    static final int PREFIX = 13000;
    static final int LIMIT = 1500000;

    static String[] linkedOutput() {
        MultiplexSieve sieve = new MultiplexSieve();
        sieve.initStep();
        int steps = PREFIX - 1;
        sieve.steps(steps, steps, steps, steps, 13, 6, 5);
        String[] output = sieve.getRegisterData().split("\n");
        if (output.length != PREFIX) throw new AssertionError(output.length);
        return output;
    }

    // Sieve-independent reference. Trial division, including repeated factors.
    record Reference(int first, int square, int cube, int omega, Symbol label) {}
    static Reference reference(int n) {
        int rest = n, distinct = 0, total = 0, h2 = 0, cubeCount = 1;
        for (int d = 2; d * d <= rest; d++) {
            if (rest % d != 0) continue;
            int exponent = 0;
            do {
                rest /= d;
                exponent++;
            } while (rest % d == 0);
            distinct++;
            total += exponent;
            if (exponent >= 2) h2++;
            cubeCount *= 1 + exponent / 3;
        }
        if (rest != 1) {
            distinct++;
            total++;
        }
        Symbol label = total == 1 ? Symbol.P : total == 2 ? Symbol.S : Symbol.C;
        return new Reference(total == 1 ? 0 : distinct, (1 << h2) - 1, cubeCount - 1, total, label);
    }

    // Each base is selected only from earlier marks on the same channel.
    // Avoid forming a cube for large bases by testing square <= LIMIT/n.
    static void markFuture(int n, int[] p, int[] s, int[] c) {
        if (p[n] == 0)
            for (int j = 2 * n; j <= LIMIT; j += n) p[j]++;
        long square = (long)n * n;
        if (s[n] == 0 && square <= LIMIT)
            for (int j = (int)square; j <= LIMIT; j += (int)square) s[j]++;
        if (square <= LIMIT / n) {
            int cube = (int)(square * n);
            for (int j = cube; j <= LIMIT; j += cube) c[j]++;
        }
    }

    public static void main(String[] args) {
        String[] linked = linkedOutput();
        int[] p = new int[LIMIT+1], s = new int[LIMIT+1], c = new int[LIMIT+1];
        int[] extra = new int[LIMIT+1];
        boolean[] parity = new boolean[LIMIT+1];
        RegisterE reg = new RegisterE();
        reg.init();
        int primes = 0, semiprimes = 0;
        for (int n = 2; n <= LIMIT; n++) {
            Reference ref = reference(n);
            reg.stepP(p[n] == 0 ? Symbol.L : Symbol.M, p[n]);
            reg.stepP2(s[n] == 0 ? Symbol.U : Symbol.S, s[n]);
            reg.stepP3(c[n] == 0 ? Symbol.U : Symbol.H, c[n]);
            reg.stepSemiprime();
            if (reg.punchP != ref.first || reg.punchP2 != ref.square ||
                reg.punchP3 != ref.cube || reg.symbolSemiprime != ref.label)
                throw new AssertionError("Indexed at " + n + " " + reg + " vs " + ref);
            if (n <= PREFIX && !linked[n-1].equals(reg + " " + n))
                throw new AssertionError("Linked at " + n + " " + linked[n-1] + " vs " + reg);
            if (ref.label == Symbol.P) primes++;
            if (ref.label == Symbol.S) semiprimes++;
            // Proposed extra progression for each p^k, k>=3.
            int w = p[n]==0 ? 1 : p[n];
            int h = Integer.numberOfTrailingZeros(1+s[n]);
            if (w+h+extra[n]!=ref.omega || (((w+h)&1)!=0 ^ parity[n])!=((ref.omega&1)!=0))
                throw new AssertionError("Omega/parity mismatch at "+n);
            if (p[n]==0 && (long)n*n<=LIMIT/n) {
                for (long power=(long)n*n*n; power<=LIMIT; power*=n) {
                    for (int j=(int)power; j<=LIMIT; j+=(int)power) {
                        extra[j]++;
                        parity[j]=!parity[j];
                    }
                }
            }
            markFuture(n,p,s,c);
        }
        System.out.println("PASS original linked tapes and register, 2.." + PREFIX + ", freeze 13/6/5");
        System.out.println("PASS indexed filters and original register vs trial division, 2.." + LIMIT);
        System.out.println("PASS supplementary higher-power counter and separate parity toggle");
        System.out.println("P = " + primes + ", S = " + semiprimes + ", C = " + (LIMIT-1-primes-semiprimes));
    }
}
