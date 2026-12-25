# LILA Research Report 005 — Compact CRT conversion boards

**December 25, 2026 | Birke Heeren: mathematical research concept; AI-assisted implementation and analysis**

## Abstract
We investigate table-based conversion between residue registers and primorial digits. A compact difference-indexed Garner board reduces array payload by 94.39% compared with a full two-input board and improves conversion throughput in two archived single-worker experiments. This is a conversion microbenchmark, not a complete sieve benchmark.

## Mathematical basis
Let p[0], ..., p[21] be the primes from 2 through 79. CRT residues identify an integer modulo their product, which exceeds 2^96. Garner reconstruction converts residues into mixed-radix digits using successive updates:

    d[j] = ((d[j] - d[i]) * inverse(p[i], p[j])) mod p[j], i < j.

At each update d[i] lies in [0,p[i]) and d[j] in [0,p[j]). The difference lies in [1-p[i],p[j]-1]. Therefore a table indexed by the difference plus p[i]-1 needs only p[i]+p[j]-1 entries instead of p[i]*p[j]. Both tables implement the identical modular map. The compact table does not discard information required by this update.

For the reverse conversion, mixed-radix Horner evaluation reduces intermediate values modulo each target prime. A Horner board replaces selected arithmetic updates by lookup. These conversion tables are not themselves the unit-group Cayley tables called Latisses.

## Experimental design
Captiva, Windows 11, Java 26.0.1; one worker, two warmups, seven rotated measured trials per method, 100,000 conversions per trial. Correctness cases include random unsigned 96-bit addresses, boundaries, and arbitrary full CRT tuples. Both runs use seed 20261224; repeated runs are not independent random samples. Timing excludes table initialization.

## Results
| Method | Run 1 median (ms) | Run 2 median (ms) |
|---|---:|---:|
| Garner arithmetic | 57.8107 | 58.0604 |
| Full Garner board | 20.5320 | 20.1058 |
| Compact Garner board | 16.2983 | 17.8209 |
| Horner arithmetic | 55.8292 | 55.0412 |
| Horner board | 40.3794 | 40.9179 |

Both archived status reports record PASS. Compact Garner is 3.55 and 3.26 times faster than arithmetic Garner, respectively. Horner lookup is about 1.38 and 1.35 times faster than arithmetic Horner.

| Board | Array payload (bytes) |
|---|---:|
| Full Garner | 292052 |
| Compact Garner | 16380 |
| Horner | 333629 |

Compact Garner saves 275,672 bytes (94.39%) relative to full Garner. Initialization took 5.744 and 5.854 ms in the two runs. Payload excludes Java object overhead. No cache or garbage-collection causation is established.

## CRT arithmetic and hybrid representation
Componentwise addition, subtraction and multiplication are exact modulo 79#. They are not unrestricted integer arithmetic. A product of two 96-bit integers can require 192 bits; the current CRT modulus is insufficient to reconstruct every such product. Birke Heeren proposed retaining LilaDecimal and LilaLatisses simultaneously. A future implementation must maintain consistency, reject out-of-range results, and handle division and ordering using exact integer semantics. This hybrid has not been benchmarked or implemented as a complete arithmetic type.

## Conclusions and next research steps
The compact conversion board is a promising implementation of established CRT arithmetic. Direct mixed-radix carry arithmetic, packed digits, persistent Silo tables, multi-worker scaling and integrated twin-prime sieve comparisons remain open. No mathematical novelty or full-domain sieve performance is claimed.

## Reproduction
Source: [LilaLatisses](../../src/LilaLatisses.java), [LilaConversionBoard](../../src/LilaConversionBoard.java), [laboratory](../../src/LilaConversionBoardLabor.java), [launcher](../../LILABOARD.cmd).
Data: [run 1](../../messungen/LilaConversionBoardLabor-17323337105041507054/), [run 2](../../messungen/LilaConversionBoardLabor-10349626371452789260/).
This report uses previously analyzed timing data and recently rechecked archived PASS reports. No new experiment was executed.
