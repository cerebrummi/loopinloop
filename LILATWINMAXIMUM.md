# LILA — largest 2000-digit twin prime pair

Run from the repository root in PowerShell with JAVA_HOME set to JDK 21 or newer.

```powershell
.\LILATWINMAXIMUM.cmd --test
.\LILATWINMAXIMUM.cmd
```

The second command starts or resumes the full search with 17 workers.
The test uses small reference intervals and samples at the real scale.
It does not mark any production windows complete.

## Coverage

Let T = 10^2000. Block one covers [T - 100000000, T). Each worker
scans a window of 100000 left positions in increasing order. Window D
owns [T - D, T - D + 100000). The right partner may cross an internal
boundary but must be strictly below T. If a whole block is empty the next
block ends where that block started. Only 2000-digit pairs are sought.

The prime list and all residues derived from the existing 10^1999 Silo
are checked against a fresh sieve and direct reductions of T. The LILA
filter removes positions for which a prime up to 10000000 divides either
partner. Both partners exceed that bound. Every surviving position
undergoes Java BigInteger.isProbablePrime(128) on the left and, if it
passes, on the right. A false result establishes compositeness.
A true result still requires certification.

## Audit and certification

In messungen/LilaTwinMaximumLabor-v1 each window-D.csv records its
width, survivor count, rejection counts and all surviving pair distances.
Each PAIR,d means (T - d, T - d + 2). The number removed by the sieve is
width minus candidates, including the two clipped positions in the final
window. Files are written atomically with a checksum. After interruption
rerun the same command. If a checksum fails, move that window file aside
and rerun. Keep the remaining files in place.

Only use ProbableMaximum.csv after Status.txt reports SCAN COMPLETE or
REPLAY PASS. The smallest recorded d across all completed blocks gives
the largest probable pair. To independently rerun the primality tests
and compare every window and the final result with the saved data, run
`.\LILATWINMAXIMUM.cmd --verify`. This costs roughly another full run
and uses the same sieve implementation. The counts are a replay log,
not individual compositeness certificates.

Copy prove.gp into a fresh empty directory and run `gp -q prove.gp` there
with PARI/GP. Check for the explicit success message and both .cert files.
Use a fresh directory each time because GP write appends. If either proof
fails, do not claim a maximum. Retain all window logs, the code version,
the CSV and both valid certificates. The certificates establish primality.
Maximality additionally depends on complete coverage and correct exclusions.
