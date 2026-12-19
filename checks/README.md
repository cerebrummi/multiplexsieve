# Multiplex sieve verification

Run `sh checks/run.sh` from the repository root with JDK 21, Python 3.10+
and a POSIX shell. The script compiles into a temporary directory, allocates
up to 1200 MB of Java heap and requires no network access.

* Verify.java compares linked tapes through 13,000 (freeze 13/6/5)
  with indexed marking. It compares indexed filters using the original
  RegisterE with trial division through 1,500,000, including a proposed
  higher-power accumulator and an independent parity toggle.
* Boundary.java checks the default freeze settings through 128 and
  demonstrates the stale square-tape head at 40 for freeze 3. Detecting
  that stale value is expected. The size diagnostic printed by getTapeData
  undercounts cells after a cyclic rotation.
* profiles.py checks exponent-profile reconstruction, the first collision
  for the reduced threshold list, and a proposed Korselt progression
  against direct congruence checks through 1,500,000.

The extra counters and progressions are experimental and live only here.
The original linked implementation is not run through 1,500,000 by this suite.
The checks were developed with ChatGPT for Birke Heeren's multiplex sieve.
