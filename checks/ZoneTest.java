import java.nio.file.Files;
import java.nio.file.Path;
import multiplex_sieve.ZoneCensus;

public class ZoneTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    private static int first(int number) {
        for (int p = 2; p * p <= number; p++)
            if (number % p == 0) return p;
        return Integer.MAX_VALUE;
    }

    public static void main(String[] args) throws Exception {
        var rows = Files.readAllLines(Path.of("expected.csv"));
        check(rows.size() == 10);
        check(ZoneCensus.HEADER.equals(rows.getFirst() + ",P_in_a"));
        for (String line : rows.subList(1, rows.size())) {
            int n = Integer.parseInt(line.split(",")[0]);
            var counts = ZoneCensus.count(n, 4, 65537);
            check(counts.csv(n).equals(line + "," + counts.primeInA()));
            check(counts.csv(n).equals(ZoneCensus.count(n, 1, 262144).csv(n)));
            if (n == 1000) check(counts.primeInA() == 10929267);
        }
        // Independent trial division, including endpoints, odd segment sizes and single pairs.
        for (int n = 5; n <= 45; n++) {
            long primes = 0, semis = 0, hits = 0;
            for (int r = 7; r <= n*n*n; r += 6) {
                if (r-2 <= n*n) continue;
                int a = first(r-2), b = first(r);
                if (a <= n || b <= n) continue;
                int p = (a == Integer.MAX_VALUE ? 1 : 0) + (b == Integer.MAX_VALUE ? 1 : 0);
                primes += p;
                semis += 2-p;
                if (p < 2) hits++;
            }
            var result = ZoneCensus.count(n, 3, n % 7 + 1);
            check(result.primeInA() == primes && result.semiInA() == semis && result.firstHits() == hits);
        }
        for (int[] bad : new int[][]{{4,1,1},{100001,1,1},{7,0,1},{7,1,0}}) {
            try {
                ZoneCensus.count(bad[0],bad[1],bad[2]);
                throw new AssertionError();
            } catch (IllegalArgumentException expected) {}
        }
        System.out.println("PASS ZoneCensus: 9 reference rows, 41 trial divisions, parameter bounds");
    }
}
