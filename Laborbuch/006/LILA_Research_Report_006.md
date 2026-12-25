# LILA Research Report 006 — Closing the LilaLazy experiment

**Date:** December 25, 2026  
**Research project:** Loop-in-Loop Automaton (LILA)  
**Experimental branch:** lilalazy  
**Continuation branch:** lilablox

## Executive conclusion

The purpose of LILA is research on the prime number automaton and twin primes, not the development of a general-purpose arithmetic library. We therefore close active development of LilaLazy and return to lilablox. This is a research prioritization decision, not a finding that LilaLazy is incorrect or universally slower than BigInteger. BigInteger is the preferred candidate for arbitrary-precision address arithmetic in the next integrated experiment; a production migration has not yet been validated.

## Representation and algorithm

LilaLazy represents unsigned 96-bit integers using a 64-bit high word and a 32-bit low word. Its adaptive modulo algorithm processes the address in chunks whose width depends on the positive divisor. For divisor p above 2^32, the width is the number of leading zero bits of p-1 in a 64-bit word. This ensures that the shifted remainder and next chunk fit in an unsigned 64-bit word. Java's unsigned remainder operation then reduces the intermediate value. Smaller divisors use the reference path.

The maximum representable address is 2^96-1. Trial divisors required by an ordinary Eratosthenes sieve over this range are below 2^48. This arithmetic bound does not establish that a full sieve at that scale is computationally practical.

## Experiment 1: wide modulo

[Source](../../src/LilaWideModuloLabor.java) | [Raw results](../../messungen/LilaWideModuloLabor-11807459516899959502/)

The experiment compared adaptive reduction, preconstructed BigInteger operands, and lookup boards with widths 1, 2, 3, 4 and 8 bits. The archived run passed, with 588 measurement rows and 38,535,168 timed operations. At 63-bit divisors and reuse 4096, median milliseconds per 65,536 operations were:

| Method | ms |
|---|---:|
| Adaptive | 20.039 |
| BigInteger | 3.3737 |
| Board 1 | 24.2096 |
| Board 2 | 12.1200 |
| Board 3 | 9.0388 |
| Board 4 | 7.0915 |
| Board 8 | 3.6942 |

Adaptive reduction won the tested 49- and 56-bit configurations; BigInteger won the tested 63-bit configurations. Board initialization was included. The board experiment is retained as a reference, not a proposed production dependency.

## Experiment 2: arithmetic and divisor widths

[Source](../../src/LilaNumberLabor.java)

Six archived Java 26.0.1 runs (three fork labels repeated twice) contained 8,820 rows and 72,253,440 measured operations. Each configuration used 8,192 operands, four warmups and seven rotated trials per process. The fixed seed was 20261225. Correctness was checked against BigInteger before timing. The following are pooled medians in milliseconds per 8,192 operations:

| Operation | BigInteger | LilaDecimal | LilaLazy |
|---|---:|---:|---:|
| Add | .1411 | .0796 | .0802 |
| Subtract | .1725 | .0676 | .0660 |
| Multiply | .1276 | .4890 | .4539 |
| Divide | .2276 | .9313 | .9334 |
| Square root | .9661 | 1.2496 | 1.2516 |
| Compare | .0595 | .0731 | .0743 |
| Add then modulo | .2905 | .0857 | .0852 |
| Modulo 32 bits | .2677 | .0707 | .0739 |
| Modulo 48 bits | .4483 | .7350 | .1238 |
| Modulo 63 bits | .4491 | .7341 | 2.7264 |

LilaLazy was approximately 3.62 times as fast as BigInteger at 48-bit modulo in this benchmark, but slower at 63 bits. Preconstructed BigInteger operands do not represent the cost of converting to BigInteger inside a custom type. An adaptive fallback threshold was discussed but not validated as a production change.

Archived run directory suffixes: 11131491281782984827, 12203919554446874724, 16761737919002556216, 17515111155800612641, 5529501693969759969, 634899075721963152 (prefix LilaNumberLabor-).

## Experiment 3: storage layout

[Source](../../src/LilaLayoutLabor.java) | [Raw results](../../messungen/LilaLayoutLabor-8942451223840575932/)

The comparison tested long+int, three int fields, and three separate int arrays (arrays only for modulo). The archived run passed, with 1,379 rows and 90,374,144 measured operations. The independent boundary and randomized checks covered unsigned 96-bit values; timed layout operands were 95-bit. Median milliseconds per 65,536 operations:

| Operation | long+int | three int |
|---|---:|---:|
| Add | .6441 | .5340 |
| Subtract | .3889 | .4423 |
| Compare | .4600 | .6251 |
| Advance | .3099 | .7022 |

The long+int object won all 63 tested modulo widths against the three-int object. At 48 bits the medians were .7867, .8504 and .7810 ms for long+int, three int and three arrays respectively. These results include differences in extraction code and benchmark allocation behavior; they do not isolate physical hardware layout. Actual object sizes and retained heap were not measured.

## Experiment 4: Graal JIT versus C2

[Launcher](../../LILAGRAAL.ps1) | [Raw results](../../messungen/LilaGraalLabor-d4a049f431254b4e89850ce424cc8fed/)

The same Java 25 target bytecode was run under the existing Java 26 installation, Oracle GraalVM 25.0.5.1 with JVMCI compiler enabled, and the same GraalVM with JVMCI compiler disabled. Three independent processes per configuration and laboratory yielded 18 runs. The launcher checked the JVMCI flags for the two GraalVM configurations. The archived overall status is PASS. All 18 CSV files were read: 25,641 rows and 921,747,456 timed operations.

Pooled medians (21 measurements per configuration), LilaNumberLabor, LilaLazy, milliseconds per 8,192 operations:

| Operation | HotSpot 26 | Graal 25 | C2 25 |
|---|---:|---:|---:|
| Add | .0827 | .1359 | .1296 |
| Subtract | .0655 | .0932 | .1040 |
| Multiply | .4280 | .5773 | .8146 |
| Divide | .9876 | .6797 | .9297 |
| Square root | 1.2649 | 1.7168 | 1.9787 |
| Compare | .0741 | .0969 | .0763 |
| Add then modulo | .0889 | .1672 | .0843 |
| Modulo 16 bits | .0761 | .0770 | .0551 |
| Modulo 32 bits | .0749 | .0789 | .0645 |
| Modulo 40 bits | .0869 | .0991 | .0848 |
| Modulo 48 bits | .1225 | .1258 | .1216 |
| Modulo 63 bits | 2.7108 | 2.6923 | 2.7129 |

Counts of configurations with the lowest pooled median (including marginal differences):

| Type / laboratory | HotSpot 26 | Graal 25 | C2 25 |
|---|---:|---:|---:|
| BigInteger / Number | 6 | 44 | 20 |
| LilaDecimal / Number | 18 | 31 | 21 |
| LilaLazy / Number | 26 | 9 | 35 |
| long+int / Layout | 19 | 39 | 9 |
| three int / Layout | 36 | 29 | 2 |
| three arrays / Layout | 16 | 41 | 6 |

No compiler was universally fastest. Graal improved some configurations but did not produce a decisive LilaLazy modulo improvement. The Java 26 versus Java 25 comparison also changes the JDK version; the two Java 25 configurations are the closer compiler comparison.

## Limits and reproducibility

These are single-worker microbenchmarks, not end-to-end sieve measurements. Fixed seeds provide reproducibility rather than independent input populations. Timing includes result storage and, in NumberLabor, boxing and dispatch. JVM warmup, garbage collection, allocation and system conditions can affect the measurements. Counts of winning configurations do not weight actual sieve workload or establish statistical significance. No retained-heap measurement, SIMD benchmark, native-image comparison, or integrated 17-worker BigInteger versus LilaLazy sieve comparison was completed in this branch. Earlier results are summarized from the recorded laboratory evaluations; the Graal CSV files were read in the immediately preceding evaluation. The report does not assert independent reruns or a new verification of every historical file.

## Decision and continuation

1. Preserve lilalazy, its source, launchers and raw results as an experimental reference.
2. Return to lilablox without merging experimental arithmetic changes or modifying lilalong.
3. Evaluate BigInteger for exact, arbitrary-precision window addresses and initialization.
4. Keep hot sieve loops in bounded primitive arithmetic, using remainder bands and compressed BLOX structures where appropriate.
5. Before replacing existing arithmetic, compare identical sieve windows, exact twin-pair results and hashes, initialization and total elapsed time, memory, and parallel scaling on Captiva. Use 17 workers for the primary workload and single-worker controls.
6. Resume automaton and twin-prime research rather than pursuing new number representations or compiler experiments without a demonstrated end-to-end bottleneck.

BigInteger removes the fixed 96-bit representation limit, subject to implementation and resource limits. It does not remove the computational cost of sieving large ranges. The decision to close this branch is based on research focus and maintainability, not on a claim that BigInteger has already won an integrated benchmark.

**Final status:** experimental development closed; reproducible reference retained; continuation on lilablox.
