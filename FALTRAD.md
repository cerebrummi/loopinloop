# FaltRad: recursive primorial wheels

## Goal

Explore lossless implicit representations of the periodic L/M tape of Birke Heeren's prime number automaton. This experiment is independent of the existing twin-prime sieve and does not replace it.

## Mathematical representation

The base wheel is 3# = 6, with L at residues 1 and 5. For consecutive primes p and q, the q# tape consists of q copies of the p# tape, with additional exclusions at q times the L positions of the preceding period. Equivalently, L_q(x) = L_p(x) AND (x mod q != 0). L denotes coprimality with the wheel period, not primality.

The implementation stores a chain of immutable wheel objects, one per generation. It does not store explicit difference lists or generate persistent binary files. The difference structure is represented by the recursion itself.

## API

- FaltRad.of(p): construct a wheel for a supported prime from 3 through 47.
- isL(position): query a signed long position without unfolding.
- nextL(position): return the first L at or after position, skipping inherited M positions recursively.
- unfold(start, length): return a BitSet for exactly the requested interval, with set bits representing L. Empty intervals are supported.

Period and position arithmetic use signed long. Periods beyond 47# require a different numeric representation. nextL throws ArithmeticException when the answer exceeds the long range; unfold rejects an interval whose end overflows.

## Reproduce the tests

From the repository root with Java 21 or later:

    javac -d out-faltrad src/FaltRad.java src/FaltRadTest.java
    java -cp out-faltrad FaltRadTest

The tests compare every position of the complete periods from 3# through 19# against an independent Euclidean GCD reference, including enumeration and unfolding. They also compare 100 deterministic random intervals of 1,000 positions per wheel through 47#, including negative positions, and test an interval ending at Long.MAX_VALUE.

The exhaustive tests allocate reference-sized output BitSets deliberately; the wheel itself does not allocate a full period. For wheels above 19#, the printed exhaustive count of zero means that exhaustive counting was skipped, not that there are no L positions.

## Next experiments

Benchmark direct queries, interval reconstruction and enumeration against materialized residue tables. Separate initialization time, query time, memory and disk usage. Explore block caches, compressed difference tables and bucket scheduling only after measuring the baseline. This version does not claim a speedup or integrate with LilaFenster. No large filter files are required.

License: repository MIT license.
