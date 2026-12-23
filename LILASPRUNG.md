# LilaSprungLabor

Run LILASPRUNG.cmd 17 with JAVA_HOME set. This exploratory benchmark measures 65,536 positions starting at 1001 with constant steps 1, 2#, 3#, 5#, 7#, 19#, 29#, 47#, 73#, and 79#. Each position contributes its complete 22-bit hit mask (primes 2 through 79) to a checksum independently computed with BigInteger.

Absolute mode compares BigInteger, LilaDecimal, LilaPrimorial, LilaResidue alone, and a hybrid maintaining both LilaDecimal and LilaResidue. If the sequence exceeds the unsigned 96-bit domain, cyclic mode compares only BigInteger and LilaResidue. Residue alone does not maintain an absolute address. Worker initialization and prepared-step construction are excluded from timing. All methods use the same fixed total workload, split into contiguous ranges. Two warm-ups and three rotated measured trials are used at each thread count.

The 79# jump is a deliberately degenerate cyclic control: the residue state never changes. It is not a realistic sieve throughput measurement. Checksums are aggregate checks, not independent per-position proofs; LilaResidueTest provides per-position correctness tests. Results are saved under messungen/LilaSprungLabor-<timestamp>. No GC or allocation profiling is included. This is not a complete prime sieve.
