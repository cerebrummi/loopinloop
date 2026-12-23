# LilaFaltLabor

Run LILAFALT.cmd (default 17 workers) or LILAFALT.cmd test. Compare exact wheel masks over one million integers starting at 10^19 + 12345, for wheel primes 23, 29, 47, and 79. These are wheel survivors, not proven primes.

Direct checks divisibility using local offsets. FaltModulo enumerates 19# survivors using FaltRad and checks upper primes by modulo. FaltResidue advances the full residue register across survivor gaps. FaltActive is an experimental specialized upper-register implementation using prepared gap increments and a modulo fallback for gaps >=256. The lower wheel uses the absolute start reduced modulo 19#; upper registers use the original absolute start. No full primorial period is allocated.

Tests compare all four methods with BigInteger over 20,000 positions per target. Every timed result is compared bit for bit with Direct. Timing includes worker dispatch, initialization, gap table construction and output BitSet creation, but excludes validation. Two warmups and three measured trials per method and thread count. CSV is saved under messungen/LilaFaltLabor-<timestamp>. This is not a full sieve benchmark; recursive FaltRad enumeration may dominate runtime.
