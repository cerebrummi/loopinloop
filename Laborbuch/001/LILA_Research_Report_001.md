# LILA Research Report 001
# From Primorial Folding to Residue-Based Automata

Birke Heeren — research project and mathematical concept; AI-assisted implementation and analysis with ChatGPT. Working report, December 2026.

## Abstract

We investigate computational representations of the periodic states of the Sieve of Eratosthenes. Three complementary Java representations separate absolute addresses, mixed-radix primorial digits, and modular residues. A recursive wheel provides an implicit representation of primorial periods. Preliminary measurements on a 21-core Windows workstation show that prepared residue transitions can outperform repeated modular tests while retaining exact wheel states. A hybrid also maintains an absolute address. These results concern finite wheel-state transitions, not complete primality testing or a proof of any prime distribution conjecture.

## 1. Research question

Can the cost of advancing a sieve automaton be partly decoupled from the magnitude of its absolute address? We investigate whether the nested periodic structure can be exploited by specializing data representations rather than forcing every operation through one general-purpose integer type.

Repository: https://github.com/cerebrummi/loopinloop — branch lilablox. The report records a preliminary experimental stage; the folded-wheel experiment is pending.

## 2. Mathematical model

Let P(p) be the product of all primes q <= p. Define B_p(x) = 1 if gcd(x, P(p)) = 1, and 0 otherwise. We call these states L and M, respectively. If q is the next prime after p, then B_q(x) = B_p(x mod P(p)) times the indicator that x mod q is nonzero. The new exclusions within one q-period are exactly q times the reduced residues of P(p), so their number is phi(P(p)).

The residue vector R(x) = (x mod 2, x mod 3, ..., x mod 79) uniquely specifies x modulo P(79) by the Chinese remainder theorem. For a fixed step s, each component advances by s mod q, with one conditional subtraction. If s = P(p), every component for q <= p remains unchanged. This follows directly from divisibility, not from an empirical hypothesis.

![Figure 1. Active registers (green) for primorial steps. Gray registers remain invariant.](lila_registers.png)

A zero residue indicates a wheel exclusion. It does not distinguish a prime q from a composite multiple of q. Conversely, L is only survival of the finite wheel. Full primality testing requires additional work.

## 3. Implementation

LilaDecimal stores an unsigned 96-bit address in a long and an int, covering 0 through 2^96 - 1. LilaPrimorial stores mixed-radix digits with bases 6, 5, 7, ..., 79, subject to the same address limit. LilaResidue stores 22 byte residues and a long hit mask; it is mutable and worker-local. Prepared immutable steps list only nonzero increments and may be shared. FaltRad recursively references its predecessor and enumerates surviving positions without materializing the full period; its current long-based implementation supports wheels through 47#.

The residue register is cyclic and does not enforce the absolute 96-bit bound after initialization. The hybrid maintains a separate LilaDecimal address. LilaResidue alone cannot provide an unbounded absolute address. The 79# period exceeds the 96-bit address range, whereas 73# fits.

## 4. Correctness and experimental protocol

The project owner reported successful local execution of 100,000 randomized cases each for LilaDecimal, LilaPrimorial and LilaResidue, plus boundary checks. Residue tests compare individual states with BigInteger, including signed steps and primorial jumps. These reports are not independent third-party verification.

Captiva: Windows 11, Java 26.0.1, 21 available cores reported by the project owner, 64 GB RAM. Transition experiment: 65,536 positions starting at 1001; 1, 2, 4, 8, 12 and 17 workers; two warm-ups and three measured trials per method. Work is divided into contiguous ranges. Initialization and step preparation are outside the timed interval. Aggregate hit-mask checksums are compared against BigInteger. There are 792 recorded measured rows.

The absolute-mode sequence must fit within 96 bits. Steps 73# and 79# are therefore evaluated separately in cyclic mode. The 79# case has no changing register and is a control, not a practical sieve workload.

## 5. Preliminary transition results

![Figure 2. Median of three trials, 17 workers. Rates are millions of complete wheel-state observations per second.](lila_transitions.png)

| Step | Decimal | Hybrid | Residue |
|---|---:|---:|---:|
| 1 | 60.23 | 149.28 | 191.12 |
| 2# | 59.56 | 137.51 | 147.47 |
| 3# | 61.87 | 124.03 | 133.77 |
| 5# | 64.66 | 86.23 | 91.33 |
| 7# | 61.87 | 125.19 | 115.04 |
| 19# | 57.94 | 126.71 | 135.83 |
| 29# | 58.08 | 127.73 | 155.56 |
| 47# | 48.63 | 170.09 | 316.90 |

At 47#, the hybrid achieves 170.091 million positions/s versus 48.632 million for Decimal alone (3.50x). Residue alone achieves 316.905 million. Cyclic 73# and 79# rates are 625.941 and 672.854 million positions/s, respectively. These are observed rates, not asymptotic complexity claims.

## 6. Interpretation and limitations

The measurements support further investigation of specialized representations. They do not establish that the hybrid accelerates a full segmented sieve. Short timed runs are sensitive to JVM compilation, scheduling, allocation elimination, and thread synchronization. Aggregate checksums can collide. The nonmonotonic rates and the hybrid outperforming residue alone at 7# warn against interpreting individual ratios as stable performance laws. LilaLong was omitted from this transition benchmark.

A prior modulo-only benchmark found LilaLong faster than LilaDecimal and LilaPrimorial on the tested workload. The transition benchmark changes the workload: it exploits prepared increments and maintains state rather than recomputing residues. A comparison with optimized segmented and bucket sieves is still required.

## 7. Next experiment: folded wheel

LilaFaltLabor compares four methods over one million integers starting at 10^19 + 12345: Direct, FaltModulo, FaltResidue, and FaltActive. The latter maintains only the upper registers after FaltRad enumerates the 19# survivors. Targets are 23#, 29#, 47#, and 79#. All output masks are compared bit for bit; smaller windows are independently checked with BigInteger. Timing includes initialization and output allocation. Results are pending at this report cutoff.

The next research question is whether eliminating lower registers offsets the cost of recursive survivor enumeration. Subsequent work should use longer trials, independent process forks, allocation profiling, and end-to-end twin-prime or prime sieving with independently validated outputs.

## 8. Reproducibility

Clone the repository, check out lilablox, set JAVA_HOME, and run LILADECIMAL.cmd, LILAPRIMORIAL.cmd, LILARESIDUE.cmd, LILASPRUNG.cmd, and LILAFALT.cmd. Raw transition data: messungen/LilaSprungLabor-1798038624708/Vergleich.csv. Transition implementation commit: 010cccc71682fc82d1e961c328dda0406dca11e5. Folded experiment commit: 0178a461b79c59a4adcdb1a7349aaad6717aa0dc. The accompanying CSV contains selected medians, not raw trials.
