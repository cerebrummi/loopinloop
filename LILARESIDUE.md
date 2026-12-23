# LilaResidue

Worker-local mutable residue register for the 22 primes from 2 through 79. It tracks cyclic position modulo 79#, not an absolute integer. Initialization uses LilaDecimal; subsequent prepared steps need no BigInteger arithmetic or object allocation in advance(). Signed steps are supported. The hit mask has one bit per prime; L means no hit, not necessarily primality. The primes themselves are marked M, as in a periodic wheel.

Prepared immutable steps store only nonzero residue increments. A primorial step leaves every register through its final prime unchanged. The absolute address must be maintained separately when needed. The register intentionally wraps periodically and does not enforce the 96-bit address limit after initialization.

Run LILARESIDUE.cmd with JAVA_HOME set. Tests compare 100,000 signed advances with BigInteger and verify primorial jumps, hit masks and wheel-prefix queries. No benchmark or full sieve integration is included yet. Each worker must own its mutable register; prepared steps may be shared.
