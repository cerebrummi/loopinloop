# LILA Research Report 004 — LilaLatisses: primorial numeration and hierarchical multiplication boards

**December 24, 2026 | Birke Heeren: mathematical research concept; AI-assisted formalization**

**Revised December 25, 2026 | Status: initial implementation and experimental results; research program ongoing.**

## Origin and terminology
Birke Heeren recalls an earlier primorial number system with increasing digit alphabets from right to left, integer-valued digits, and dots separating digits. The original source has not been recovered; the following is a mathematically consistent reconstruction, not a claim about the exact historical implementation.

A *Latisse* (German neuter: das Latisse; plural: die Latisses) is the multiplication table of the group of units modulo a positive integer m, particularly a primorial. This project term denotes a classical algebraic object, not a newly discovered group. LilaLatisses names the new research direction. The existing LilaPrimorial class, with its combined initial radix 6, remains a separate reference implementation.

## Definition 1 — Primorial numeration
Let p_i be the i-th prime, P_0 = 1, and P_i = product of p_1 through p_i. A nonnegative integer has a unique finite mixed-radix expansion

    x = sum_i d_i P_i,    0 <= d_i < p_(i+1).

Existence and uniqueness follow by successive Euclidean division by the prime radices. Digits are written most significant first, separated by dots. For example, 419 = 1.6.4.2.1, with weights 210, 30, 6, 2, 1. Every prime receives its own radix, including 2 and 3.

The lowest n digits encode x mod P_n. A fixed-width packed digit representation requires ceil(log2(p_(i+1))) bits per digit; unused bit patterns must be rejected. The unsigned 96-bit address domain remains the target, but packed storage may require more than 96 bits. Packing does not imply ordinary binary arithmetic.

## Definition 2 — Latisse
For m >= 2 let G_m = (Z/mZ)^×, represented by residues r in [0,m) with gcd(r,m)=1. Define

    L_m(a,b) = (a*b) mod m,    a,b in G_m.

The Latisse is the finite Cayley table of G_m. Multiplication is associative and commutative, has identity 1, and every element has an inverse. Each row and column is a permutation of G_m. Addition is not closed on G_m (7+11=18 modulo 30). For nonunit residues a full residue-ring table would be a different object.

For m=30, G_m={1,7,11,13,17,19,23,29}; 7*11 maps to 17. See latisse30.csv. A Latisse encodes residue multiplication, not a complete prime factorization or prime multiplicities.

## Definition 3 — Hierarchical extension
For P=P_n and q=p_(n+1), gcd(P,q)=1. The Chinese remainder theorem gives the group isomorphism

    G_(Pq) -> G_P × G_q,
    x -> (x mod P, x mod q).

Multiplication in these coordinates is componentwise. Reduction to G_P is a surjective homomorphism, with kernel isomorphic to G_q. Thus a larger Latisse is the direct-product multiplication table of smaller Latisses, up to relabeling. This is a precise algebraic extension law; it does not assert a separate arithmetic of arbitrary tables.

In primorial digits, a lift is x=r+P*d, 0<=d<q. For r in G_P, exactly one digit d is excluded by q, namely d = -r*P^(-1) mod q. The other q-1 lifts are units. This corresponds to replication and filtering in the prime automaton.

For multiplication of two lifts x=r+P*d and y=s+P*e, write rs=t+P*c, with t=rs mod P and c=floor(rs/P). The resulting lower residue is t and the next digit is

    f = (c + r*e + s*d + P*d*e) mod q.

This exact identity follows by expanding xy and reducing modulo Pq. It also exposes a limitation: the smaller Latisse gives t but not necessarily the carry c. Whether additional carry information can be stored economically or avoided is an open engineering question for this project.

## Definition 4 — Rechenbrett (multiplication board)
A multiplication board stores finite residue tables and reads them to evaluate multiplication. In CRT coordinates it can use separate prime tables rather than a full primorial table. For P=30030, phi(P)=5760, so a full table contains 33,177,600 entries. Separate tables for 3,5,7,11,13 contain 4+16+36+100+144=300 entries; the unit group modulo 2 is trivial. These are entry counts, not measured byte sizes or speedups. Coordinate conversion, indexing and reconstruction have costs.

## Research program
1. Establish exact arithmetic in the reconstructed primorial digits, including carries, addition, subtraction, multiplication and conversion.
2. Investigate the lift identity and whether carry tables or recursive computation enable an efficient Latisse arithmetic in primorial coordinates.
3. Compare a full Latisse, factored CRT boards, and recursive primorial boards, separating construction, conversion, lookup and reconstruction costs.
4. Test packed digit extraction and end-pattern filters; distinguish divisibility by wheel primes from full factorization.
5. Only after correctness tests, compare performance with the existing LilaPrimorial and remainder-band implementations. Store durable mathematical tables in Silo if useful.

## Scope and limitations
The group law, CRT, mixed-radix representation and lift identity are established mathematics or elementary consequences. The research question is their concrete combination with the prime automaton, packed digits and persistent boards. No novelty, performance advantage or full 96-bit sieve capability is claimed. The original opening definitions are retained below and experimental progress is documented in the revision.

## Experimental progress — December 25, 2026

### Implemented representations and correctness
LilaLatisses now implements prime radices and CRT residues for primes 2 through 79, with an unsigned 96-bit address domain. The product 79# exceeds 2^96; CRT reconstruction therefore identifies every address in that domain. Arbitrary CRT tuples can represent values outside it. Componentwise multiplication is exact modulo 79#, not necessarily as an unrestricted integer product. A full 96-bit by 96-bit product requires up to 192 bits. The unit-group Latisses must be distinguished from full residue registers, which also contain zero.

The initial laboratory used 100,000 addresses, boundary cases, seed 20261224, one warmup and five rotated trials on one worker. The archived report records PASS. Median times per 100,000 conversions (ms): mixed-radix Horner 52.2413; BigInteger to residues 56.4655; Garner reconstruction to digits 56.7436; BigInteger to digits 66.5236.

### Conversion boards
Garner's triangular reconstruction uses updates of the form

    d[j] = ((d[j] - d[i]) * inverse(p[i], p[j])) mod p[j].

A full board indexes both input digits. A compact board indexes only their difference, which ranges from -(p[i]-1) through p[j]-1. This reduces the table for each pair from p[i]*p[j] to p[i]+p[j]-1 entries without changing the result.

| Method | Run 1 median (ms) | Run 2 median (ms) |
|---|---:|---:|
| Garner arithmetic | 57.8107 | 58.0604 |
| Full Garner board | 20.5320 | 20.1058 |
| Compact Garner board | 16.2983 | 17.8209 |
| Horner arithmetic | 55.8292 | 55.0412 |
| Horner board | 40.3794 | 40.9179 |

Each run used one worker, two warmups and seven rotated trials, with 100,000 conversions per measured method and trial. Both archived reports record PASS. Correctness cases include random 96-bit addresses and arbitrary CRT tuples. The repeated seed means the runs are not independent random samples. Compact Garner is 3.26–3.55 times faster than arithmetic Garner in these measurements.

Array payload: full Garner 292,052 bytes; compact Garner 16,380 bytes; Horner 333,629 bytes. Compact Garner saves 94.39% relative to the full Garner board. Initialization was 5.744 and 5.854 ms in the two runs. Object overhead is excluded.

### Modulo arithmetic
For a modulus q, precompute w[i] = P[i] mod q. Then

    x mod q = (sum_i d[i]*w[i]) mod q.

For the tested radices and q < 2^48, the sum fits in a signed 64-bit integer: the sum of maximum digits is less than 1,000, so the sum is below 1,000*2^48 < 2^63. This permits one final remainder operation. The product board instead stores digit-weight products. A native reference uses six unsigned 16-bit limbs.

| Method | 16-bit moduli (ms) | 32-bit moduli (ms) | 48-bit moduli (ms) |
|---|---:|---:|---:|
| LilaDecimal | 1.4507 | 1.4595 | 23.3657 |
| Native 16-bit limbs | 2.9197 | 2.8965 | 2.9158 |
| Primorial Horner | 14.4651 | 14.5181 | 14.5994 |
| Prepared weights | 1.7801 | 1.9310 | 1.8313 |
| Product board | 4.1364 | 3.8700 | 4.4292 |

Each measurement comprises 4,096 preconverted addresses and 64 probable-prime moduli per bit group, with one worker, four warmups and seven rotated trials. All three groups record PASS. Weight payload is 176 bytes per modulus; product payload is 6,328 bytes. Board generation took 10.974, 5.818 and 8.135 ms respectively. The 48-bit weight method is about 12.76 times faster than LilaDecimal in this microbenchmark, not in a complete sieve. Conversion and board construction are excluded from measured operation times.

### Hybrid representation
Birke Heeren proposed retaining LilaDecimal and LilaLatisses simultaneously. CRT coordinates support modular addition, subtraction and multiplication; the decimal representation supports ordering, exact range checks and integer division. Synchronization and overflow handling must be designed and tested before adopting this hybrid. It is a research proposal, not an implemented performance result.

### Research program status
| Original item | Status |
|---|---|
| 1. Exact primorial arithmetic | Conversion and modular multiplication tested; direct digit arithmetic and carries incomplete. |
| 2. Hierarchical multiplication | CRT componentwise multiplication implemented; recursive carry arithmetic remains open. |
| 3. Rechenbrett comparison | Conversion and modulo boards measured; full multiplication architecture comparison incomplete. |
| 4. Packed digits and filters | Residue filters and wheel lifts explored; complete packed digit implementation remains open. |
| 5. Sieve performance and Silo | Microbenchmarks completed; integrated sieve comparison and durable board storage remain open. |

### Related mathematical research
The project has expanded to genealogical wheel lifts, prime-factor birth orders and product-coordinate dynamics. In the archived LilaPOSAll experiment at 23#, all 223,092,870 residue classes were examined; 223,092,869 distinct finite weak-order signatures were obtained after 37 eligible primes through 199. Only residues 0 and P/2 remained indistinguishable. These are first-composite-divisibility orders, not least-prime-factor orders. This experiment is a separate mathematical investigation, not evidence of faster arithmetic or of the twin-prime conjecture. Detailed genealogy and product-coordinate research belong in separate reports.

### Reproduction and evidence
Hardware: Captiva, Windows 11, Java 26.0.1. Source and launchers: [LilaLatisses](../../src/LilaLatisses.java), [LILALATISSES.cmd](../../LILALATISSES.cmd), [conversion board](../../src/LilaConversionBoard.java), [LILABOARD.cmd](../../LILABOARD.cmd), [modulo laboratory](../../src/LilaModuloLabor.java), [LILAMODULO.cmd](../../LILAMODULO.cmd).
Archived measurements: [initial conversion](../../messungen/LilaLatissesLabor-12598668273131859088/), [board run 1](../../messungen/LilaConversionBoardLabor-17323337105041507054/), [board run 2](../../messungen/LilaConversionBoardLabor-10349626371452789260/), [modulo](../../messungen/LilaModuloLabor-9732945142266784794/), [POS](../../messungen/LilaPOSAll-7523871827714874026/).
The December 25 revision rechecked the four conversion/modulo status reports; numerical summaries use previously analyzed archived measurements. No fresh benchmark was executed for this revision. The original definitions and research questions are retained for historical continuity.
