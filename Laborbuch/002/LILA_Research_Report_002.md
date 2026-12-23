# LILA Research Report 002
## Complete twin-prime sieving: persistent wheels and address arithmetic

Birke Heeren — mathematical concept and research project  
AI-assisted implementation and analysis with ChatGPT  
December 23, 2026 | Working research report

### Abstract
Two controlled experiments on Captiva examine a complete twin-prime sieve over 100 million consecutive integers beginning at 10^19. All 108 measured runs returned the same 69,276 ordered twin pairs and matched an archived SHA-256 reference. The 19# twin-gap prefilter achieved a median of 0.276603 s with 17 workers. In a separate arithmetic experiment, LilaLong and LilaDecimal achieved 0.279521 s and 0.300903 s, compared with 3.263145 s for the tested BigInteger implementation. These are warm, in-memory kernel measurements, not disk-to-result timings or comparisons with external sieve software.

### 1. Mathematical model
For a left endpoint x greater than the sieving primes, a twin candidate survives prime p if x mod p is neither 0 nor p-2 (for p >= 3). The 19# wheel has period 9,699,690 and 378,675 admissible left residues, given by the product of (p-2) over odd primes through 19. LilaTwinGap stores cyclic gaps divided by six as bytes. LilaTwinStep stores d mod p for each distinct gap d and each of the fourteen primes from 23 through 79. Registers advance by addition and conditional subtraction. These are periodic prefilters, not primality tests.

### 2. Experimental protocol
The closed interval is [10^19, 10^19 + 99,999,999]. Both members must lie inside it. The complete sieve uses all primes through floor(sqrt(end)); 151,876,930 primes starting at 5 are decoded into a shared unsigned-int array of 607,507,720 bytes. Each worker marks a private BitSet, then the masks are merged by OR. Captiva runs Windows 11 and Java 26.0.1+8-34. Worker counts are 1, 2, 4, 8, 12, 17. Each variant has one warmup and three rotated measured trials per worker count. Setup, prime decoding and verification are excluded; dispatch, marking, merging and result materialization are included. Every measured ordered list is checked against the original LilaFenster and archived digest. The arithmetic experiment also checks every initial remainder against BigInteger before timing.

### 3. Experiment A: persistent twin wheels
Six uses the 6k-1 candidate grid; TwinGap19 initializes it with the stored 19# wheel; TwinStep79 extends the prefilter through 79. All use the same subsequent marking kernel, skipping primes already covered by the prefilter.

| Workers | Six | TwinGap19 | TwinStep79 |
|---:|---:|---:|---:|
| 1 | 1.128827 | 1.119746 | 1.160753 |
| 2 | 0.777196 | 0.760601 | 0.795616 |
| 4 | 0.556570 | 0.542449 | 0.574871 |
| 8 | 0.401805 | 0.391275 | 0.428080 |
| 12 | 0.335769 | 0.322282 | 0.356171 |
| 17 | 0.278568 | 0.276603 | 0.312242 |

Median elapsed seconds (three trials).

![Twin wheel timings](twin_wheels.svg)

At 17 workers, TwinGap19 is only 0.7% faster in elapsed time than Six. TwinStep79 is slower overall: its median serial prefilter costs 61.482 ms, compared with 13.651 ms for TwinGap19. Median marking/merge times are 277.568, 261.715 and 248.781 ms respectively. The observed marking difference is not established as causal: the large-prime marking algorithm is shared, and timing variability may contribute. Phase medians need not sum to the total median.

### 4. Experiment B: address arithmetic
The identical Six kernel varies only the initial remainder implementation: LilaLong (bounded by 10^20, radix 2^29), LilaDecimal (unsigned 96-bit, radix 2^32), or BigInteger with a divisor object constructed per prime. All subsequent marking and output operations are shared.

| Workers | LilaLong | LilaDecimal | BigInteger |
|---:|---:|---:|---:|
| 1 | 1.129605 | 1.460866 | 3.807684 |
| 2 | 1.162174 | 1.386560 | 4.707997 |
| 4 | 0.909617 | 0.985359 | 8.072052 |
| 8 | 0.632887 | 0.697263 | 3.847674 |
| 12 | 0.305209 | 0.358362 | 3.242980 |
| 17 | 0.279521 | 0.300903 | 3.263145 |

Median elapsed seconds (three trials).

![Address arithmetic timings](address_arithmetic.svg)

At 17 workers the measured BigInteger/LilaLong ratio is 11.67 and BigInteger/LilaDecimal is 10.84. LilaDecimal takes 7.65% longer than LilaLong while supporting a much larger address range (2^96-1). The corresponding throughputs are approximately 358, 332 and 30.6 million integers per second. These are interval coverage rates, not prime discovery rates. The 1-to-17-worker speedups are 4.04, 4.85 and 1.17 respectively.

### 5. Interpretation and limitations
The experiments support specialized address arithmetic for this workload. They do not establish that all BigInteger implementations are slower by the same factor. Divisor allocation, garbage collection, JIT compilation and scheduling may affect timings; none was profiled. BigInteger's four-worker trials ranged from 4.180 to 9.171 s. Three trials are insufficient for strong statistical claims. The serial prefilter and unchanged large-prime marking kernel limit the wheel experiment. LilaPrimorial and general LilaResidue are not tested as arbitrary-prime arithmetic in the full sieve. The 96-bit address capacity does not imply a complete sieve to that bound. The archived reference is a regression oracle, not an independent proof of primality. No claim about the twin-prime conjecture follows.

### 6. Next experiments
Parallelize prefilter initialization, compare periodic bitmask copying and larger wheels, and investigate reusable first-hit positions. Profile allocation and garbage collection, increase trial counts, and compare optimized remainder alternatives with the same memory and timing boundaries. Measure setup and peak memory separately. Preserve exact ordered-list checks.

### 7. Reproducibility
Repository: https://github.com/cerebrummi/loopinloop/tree/lilablox

Run LILATWINLABOR.cmd and LILAADRESSLABOR.cmd with existing validated prime files and Silo data. Source: src/LilaTwinLabor.java (8a3da9ed5d03855ffd7285ffd70549c489d2f698), src/LilaAdressLabor.java (97cd673b98beb18ba3a0e2bebff0039ff11a2063).

Raw data: [TwinLabor](../../messungen/LilaTwinLabor-8380434759044394268/Vergleich.csv), [AdressLabor](../../messungen/LilaAdressLabor-11602392375896071201/Vergleich.csv). Each contains 54 rows. The accompanying Bericht.txt files document the environment and timing boundaries.

Reference SHA-256: `9198aa1a2b173818e77d2a86ff28cbd5a8051b59a12d3efc253f42d19639977f`.

The Silo contains reusable mathematical data; messungen contains experimental observations; Laborbuch contains interpretation and reproducibility documentation.
