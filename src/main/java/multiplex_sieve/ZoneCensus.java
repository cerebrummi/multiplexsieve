package multiplex_sieve;

import java.util.Arrays;
import java.util.BitSet;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Parallel census of (6j-1,6j+1) in (n^2,n^3] after all filters through n. */
public final class ZoneCensus {
    private static final int SEGMENT = 262144;
    private static final int M = 0, P = 1, S = 2;

    public static final String HEADER =
        "n,pairs,PP,PS,SP,SS_left_first,SS_right_first,bP,bS,cP,cS,d,edgeP,edgeS,"
        + "S_forced_by_5,S_in_a,S_first,S_total,P_total,P_in_a";

    private ZoneCensus() {}

    public static final class Counts {
        private final long[][] pair = new long[3][3];
        private final long[] edge = new long[3];
        private long leftFirst, forced;

        private void add(Counts other) {
            for (int i = 0; i < 3; i++) {
                edge[i] += other.edge[i];
                for (int j = 0; j < 3; j++) pair[i][j] += other.pair[i][j];
            }
            leftFirst += other.leftFirst;
            forced += other.forced;
        }

        public long primeInA() { return 2 * pair[P][P] + pair[P][S] + pair[S][P]; }
        public long semiInA() { return 2 * pair[S][S] + pair[P][S] + pair[S][P]; }
        public long firstHits() { return semiInA() - pair[S][S]; }

        public String csv(int n) {
            long all = 0;
            for (long[] row : pair) for (long v : row) all += v;
            long totalS = semiInA() + pair[S][M] + pair[M][S] + edge[S];
            long totalP = primeInA() + pair[P][M] + pair[M][P] + edge[P];
            return n + "," + all + "," + pair[P][P] + "," + pair[P][S] + "," + pair[S][P]
                + "," + leftFirst + "," + (pair[S][S] - leftFirst)
                + "," + pair[P][M] + "," + pair[S][M] + "," + pair[M][P] + "," + pair[M][S]
                + "," + pair[M][M] + "," + edge[P] + "," + edge[S] + "," + forced
                + "," + semiInA() + "," + firstHits() + "," + totalS + "," + totalP + "," + primeInA();
        }
    }

    private static int[] primes(int limit) {
        BitSet composite = new BitSet(limit + 1);
        for (int p = 2; p * p <= limit; p++)
            if (!composite.get(p))
                for (int i = p * p; i <= limit; i += p) composite.set(i);
        composite.flip(5, limit + 1);
        composite.clear(0, 5);
        return composite.stream().toArray();
    }

    // Only the two relevant residue classes are stored. Start at p^2 to keep p prime.
    private static void strike(int[] factors, int length, long start, int p, int residue, int sign) {
        long lower = Math.max(start, ((long)p * p - sign + 5) / 6);
        long first = lower + Math.floorMod(residue - lower, p);
        for (long i = first - start; i < length; i += p)
            if (factors[(int)i] == 0) factors[(int)i] = p;
    }

    // A surviving composite here has exactly two factors greater than n.
    private static int kind(int factor, int n) {
        return factor == 0 ? P : factor > n ? S : M;
    }

    private static Counts worker(int n, int[] primes, AtomicLong next, long end, int segment)
            throws InterruptedException {
        int[] left = new int[segment], right = new int[segment];
        long square = (long)n * n, cube = square * n;
        Counts counts = new Counts();
        for (long start; (start = next.getAndAdd(segment)) < end;) {
            if (Thread.interrupted()) throw new InterruptedException();
            int length = (int)Math.min(segment, end - start);
            long last = 6 * (start + length - 1) + 1;
            Arrays.fill(left, 0, length, 0);
            Arrays.fill(right, 0, length, 0);
            for (int p : primes) {
                if ((long)p * p > last) break;
                // 6j = +1 or -1 modulo p. All p >= 5 are 1 or 5 modulo 6.
                int inverse = (p % 6 == 1 ? 5 * p + 1 : p + 1) / 6;
                strike(left, length, start, p, inverse, -1);
                strike(right, length, start, p, p - inverse, 1);
            }
            for (int i = 0; i < length; i++) {
                long center = 6 * (start + i);
                int a = kind(left[i], n), b = kind(right[i], n);
                if (center - 1 <= square || center + 1 > cube) {
                    if (center - 1 > square && center - 1 <= cube) counts.edge[a]++;
                    if (center + 1 > square && center + 1 <= cube) counts.edge[b]++;
                    continue;
                }
                counts.pair[a][b]++;
                if (a == S && b == S && left[i] < right[i]) counts.leftFirst++;
                if (a == S && (center + 1) % 5 == 0) counts.forced++;
                if (b == S && (center - 1) % 5 == 0) counts.forced++;
            }
        }
        return counts;
    }

    public static Counts count(int n, int threads, int segment)
            throws InterruptedException, ExecutionException {
        if (n < 5 || n > 100000 || threads < 1 || threads > 128 || segment < 1 || segment > 4194304)
            throw new IllegalArgumentException("n: 5..100000, threads: 1..128, pairs per segment: 1..4194304");
        long square = (long)n * n, cube = square * n;
        long start = square / 6, end = (cube + 1) / 6 + 1;
        int workers = (int)Math.min(threads, (end - start + segment - 1) / segment);
        int[] primes = primes((int)Math.sqrt(cube + 2));
        AtomicLong next = new AtomicLong(start);
        Counts result = new Counts();
        try (ExecutorService pool = Executors.newFixedThreadPool(workers)) {
            var completed = new ExecutorCompletionService<Counts>(pool);
            try {
                for (int i = 0; i < workers; i++)
                    completed.submit(() -> worker(n, primes, next, end, segment));
                for (int i = 0; i < workers; i++) result.add(completed.take().get());
            } finally {
                pool.shutdownNow();
            }
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 3)
            throw new IllegalArgumentException("ZoneCensus n [threads] [pairsPerSegment]");
        int n = Integer.parseInt(args[0]);
        int threads = args.length >= 2 ? Integer.parseInt(args[1])
            : Math.min(18, Math.max(1, Runtime.getRuntime().availableProcessors() - 1));
        int segment = args.length == 3 ? Integer.parseInt(args[2]) : SEGMENT;
        Counts result = count(n, threads, segment);
        System.out.println(HEADER);
        System.out.println(result.csv(n));
    }
}
