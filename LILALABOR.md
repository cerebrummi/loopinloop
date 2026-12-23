# LilaLabor: first modulo benchmark

Run LILALABOR.cmd 17 on Windows with JAVA_HOME set. This first experiment compares repeated wheel-prime modulo on identical seeded addresses below 10^20. It includes BigInteger, LilaLong, LilaDecimal, preconverted LilaPrimorial, and conversion from LilaDecimal once per group of 19 modulo operations.

Each thread handles disjoint indices of the same immutable dataset. Total work is fixed across thread counts. Three warm-up runs per method precede five measured trials with rotated method order. Checksums are verified against BigInteger. Timing includes worker release and completion overhead. CSV and text output are saved after each thread level in a new directory under messungen.

This is an exploratory benchmark, not JMH. Preconverted input construction is excluded except in the explicit conversion case. No CPU affinity, allocation or GC measurements are implemented yet. Other arithmetic, native-only baselines, full 96-bit inputs, and actual sieve-window integration require separate experiments. No performance conclusions are assumed.
