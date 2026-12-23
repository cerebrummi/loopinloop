# LilaTwinStep

Persistent transition table for the 19# twin wheel and the fourteen upper prime registers from 23 through 79. Each distinct gap has a row of unsigned byte deltas. Advancing uses addition and conditional subtraction, without division. A candidate survives a prime p when its left residue is neither zero nor p-2. This is a periodic prefilter, not a primality test.

The Silo/TwinStep/LilaTwinStep-19-79-v1.bin file uses big-endian magic LTS1, version 1, CRC32C as a 64-bit integer, then period and register count (32-bit integers), prime list (32-bit integers), and sorted rows of one byte gap/6 followed by fourteen delta bytes. Loading independently regenerates the small expected table from the wheel and compares every byte; therefore loading is validation, not a demonstrated startup speed optimization. Invalid files fail explicitly. Register arrays belong to individual workers.

Run LILATWINSTEP.cmd twice and publish the validated Silo dataset. Tests traverse a full cyclic wheel near 10^19, compare every register and every prefix survival decision with BigInteger, verify wraparound and reject corrupted data. Full sieve integration and performance measurements are not yet included.
