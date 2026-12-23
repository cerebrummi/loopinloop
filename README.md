# LILA — The Loop-in-Loop Automaton

Read first: https://zenodo.org/records/21783131

LILA is a Java implementation of Birke Heeren’s prime number automaton. It lets you watch a sieve unfold, count primes, and enumerate twin primes in intervals whose endpoints can reach **10²⁰**. The project began with a question about repeating patterns on paper strips. How much of the pattern do we need to unfold to decide which numbers survive?

A twin prime pair is a pair of primes `(p, p + 2)`. For example, `(167, 169)` looks promising until the filter for 13 marks 169 = 13². A surviving candidate becomes a confirmed pair only after both numbers have passed every necessary filter.

**Coverage matters.** The large runs sample separate windows. The largest reported run covers 160 billion integers across 16 windows between 10¹⁹ and 10²⁰. The gaps between those windows remain unexamined by that run. These experiments do not establish the twin prime conjecture.

## Choose a starting point

| Goal | Start here |
|---|---|
| See a sieve unfold | [Paper-strip demonstration](#watch-the-automaton) |
| Count the eight pairs below 100 | [Quick start](#quick-start) |
| Read results without running Java | [Reference data](daten/primzwillinge/README.md) and [window manifest](daten/primzwillinge/Fenster.csv) |
| Reproduce the large runs | [Experiments](#experiments) and [PrimeGap protocol](#primegap-protocol) |
| Parse and check the data | [File formats](#file-formats-and-verification) |
| Back up the entire measurement directory | [Publishing measurements](#publishing-measurements) |

## Quick start

Use the **lilalong** branch and a 64-bit JDK 21 or later. The Java code has no external library dependencies. The optional native benchmark can download primesieve. The Windows launchers and some console messages are in German.

To avoid downloading potentially large measurement files, clone with Git LFS automatic downloads disabled. In PowerShell, run these lines in a new terminal.

```powershell
$env:GIT_LFS_SKIP_SMUDGE = "1"
git clone --branch lilalong https://github.com/cerebrummi/loopinloop.git
Remove-Item Env:GIT_LFS_SKIP_SMUDGE
Set-Location loopinloop
```

For a full data checkout, install [Git LFS](https://git-lfs.com/), then run `git lfs install --local` and `git lfs pull` inside the clone. Until the download completes, large files may be small text pointers. **Use a separate working copy for new experiments** if you want to preserve an archived run. Only use existing filter files after fetching the real LFS objects. For a lightweight run, use the quick start below, which requires no stored filter files.

Compile from the project root. With PowerShell and a JDK installed under `JAVA_HOME`, use the following commands.

```powershell
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
New-Item -ItemType Directory -Force out | Out-Null
$sources = (Get-ChildItem -Path src -Filter *.java).FullName
javac -encoding UTF-8 -proc:none -d out $sources
java -cp out LilaFenster 1 100
```

On Linux or macOS with the JDK on your path, run

```sh
mkdir -p out
javac -encoding UTF-8 -proc:none -d out src/*.java
java -cp out LilaFenster 1 100
```

Arguments are the first integer and the **number of integers**, in that order. The interval is closed at both ends. The example prints the pairs starting at 3, 5, 11, 17, 29, 41, 59, and 71. The last line should read `Paare im Fenster = 8`.

### Run a small end-to-end check

```sh
java -cp out LilaLongTest
java -cp out PrimeGapTest
java -Xmx512m -cp out PrimeGapLauf test
```

Keep the final argument `test` for the small experiment. It creates a separate run under `messungen/GapTest-*/`, uses filter primes up to 10⁶, and exercises the comparison, both measurement stages, CSV export, ZIP packaging, and overlap checks. In the small test the second stage yields 29,499 pairs across 16 windows of one million integers each.

## Watch the automaton

Run `java -cp out Faltband` on a graphical desktop. In Eclipse, import the existing project and run [Faltband](src/Faltband.java) as a Java application. Choose stage 7, offset 0, and click **Auffalten** (Unfold). The first address is 8. Try offset 30. Row F5 repeats while F7 changes. At offset 210, both rows repeat. The extra factor of seven explains the difference.

At stage n, the head of the cyclic tape CP points to n + 1. Its period is the product of the primes up to n, called the primorial. At stage 1 the tape contains a single L. L means the position is still live. M means a filter has marked it.

1. **Shift (S)** reads the head and advances one position.
2. **Expand (X)** repeats the shifted period p times when the head identifies a new prime p.
3. **Filter (F)** marks multiples of p on the forward tape, starting at 2p.

An M at the head triggers only Shift. An L farther along the tape can still be composite. Above n and through n², every composite has a prime divisor at most n. This observation gives [FensterLabor](src/FensterLabor.java) a safe look-ahead range for n ≥ 2. A fixed window in the current sieve state can therefore answer a local question without storing the full period.

| Interface | Addressing | Live position | Marked position |
|---|---|---|---|
| Faltband | Offset from the head, using BigInteger | 1 | 0 |
| FensterLabor | Absolute positive address, using long | 0 | 1 |

Run `java -Djava.awt.headless=true -cp out Faltband test` and `java -cp out FensterLabor test` for additional tests. Earlier runs are documented in [Faltband results](results/faltband.txt), [FensterLabor results](results/fensterlabor.txt), and [initial timings](results/erster-lauf.txt).

## How LILA finds twin primes

Every twin pair after (3, 5) has the form (6k − 1, 6k + 1). The basic pair window uses one bit per candidate center 6k. Either side can disqualify the pair. For a window ending at b, LILA uses prime filters through floor(√b). It preserves the filter prime itself and handles (3, 5) separately. Both members must be inside the window. To partition a continuous search into adjacent closed windows, overlap by exactly two integers so every possible left endpoint is tested once.

A **filter wheel** stores the residue classes used to read the filter primes. A **pair wheel** restricts the possible left endpoints. For example, modulo 30 the eight prime residues are 1, 7, 11, 13, 17, 19, 23, and 29. Only 11, 17, and 29 can begin a pair whose members are both coprime to 30. This example applies above the wheel primes.

[LilaLong](src/LilaLong.java) stores an absolute address as high × 2²⁹ + low, with checked bounds from 0 to 10²⁰. [LilaFenster](src/LilaFenster.java) uses relative bit positions inside each window. [LilaCache](src/LilaCache.java) reads packed, memory-mapped filters. [LilaPrimeGap](src/LilaPrimeGap.java) stores half the gaps between consecutive filter primes starting at 5, using absolute restart positions every 4,096 entries and an escape for large gaps.

## Experiments

Run a Windows launcher from the repository root. Start one at a time. The linked German notes provide implementation details. The current repository-wide publication policy below supersedes older notes about keeping measurements local.

| Launcher | Purpose | Guide |
|---|---|---|
| TEST.cmd | Compare single-prime sieves, optionally including primesieve | [Benchmark](benchmark/README.md) |
| ZWILLINGE.cmd | Count pairs from the beginning with checkpoints | [Counting](benchmark/ZWILLINGE.md) |
| LILALONG.cmd | Count ten separate high windows of 100,000 integers | [High addresses](LILALONG.md) |
| SERIE.cmd | Compare four window widths and reuse a mapped filter | [Series](SERIE.md) |
| RAD.cmd | Compare small wheels | [Wheels](RAD.md) |
| MATRIX.cmd | Vary the filter and pair wheels independently | [Matrix](MATRIX.md) |
| FEIN.cmd | Compare index compression and thread counts | [Indexing](FEIN.md) |
| BLOX.cmd | Compare 23# and 29# representations with the 19# control | [BLOX](BLOX.md) |
| PRIMEGAP.cmd | Compare 19# and prime gaps, then export 16 large windows per stage | [PrimeGap](PRIMEGAP.md) |

Use PAUSE.cmd only with launchers that explicitly support it. An archived PAUSE file or checkpoint can change how a subsequent run starts. Use a clean working directory for a fresh benchmark.

## PrimeGap protocol

The full Windows run needs at least 8 GB of free disk space at startup and allows an 8 GiB Java heap. Allow additional space for Git LFS when publishing. This launcher has no automatic resume. It first compares the two filter readers over four rounds with eight threads. After timing, it checks the ten pair lists against the [reference hashes](daten/primzwillinge/Fenster.csv). The lower median selects the reader for the 16-thread stages. The stage times include writing the pair archives. Compare times only within the same protocol.

For a width W, use the following inclusive boundaries. IDs are local to the run.

| Window ID | First integer | Last integer |
|---|---|---|
| i = 1 through 9 | i × 10¹⁹ | i × 10¹⁹ + W − 1 |
| 10 | 10²⁰ − W + 1 | 10²⁰ |
| i = 11 through 16 | (2i − 19) × 5 × 10¹⁸ | first integer + W − 1 |

The reported Captiva run used Windows 11 and Java 26.0.1. The filter comparison took 4.800 seconds for 19# and 3.925 seconds for LilaPrimeGap, using medians. These are measurements on one machine.

| Integers per window | Distinct integers in stage | Twin pairs | Seconds including export |
|---:|---:|---:|---:|
| 1,000,000,000 | 16,000,000,000 | 10,359,849 | 43.370 |
| 10,000,000,000 | 160,000,000,000 | 103,586,443 | 442.232 |

**Do not add the two totals.** Each larger window contains its smaller counterpart. Ten first-stage windows include a known reference interval. The six intermediate locations have no prior reference. The second stage checks all 16 embedded first-stage lists. These checks establish consistency on the overlaps. They leave the new outer portions without an independent recount.

## File formats and verification

The curated [reference directory](daten/primzwillinge/) contains 40 pair lists in four archives. For raw data, look under `messungen/` in the checked-out commit. The following layout describes generated outputs. Their availability on GitHub depends on which runs have been committed and pushed.

| PrimeGap path relative to the run directory | Contents |
|---|---|
| Bericht.txt | Runtime, OS, filter preparation, winner, and stage totals |
| Vergleich.csv | One comparison per row. Zeit_ns is elapsed time in nanoseconds |
| Fenster.csv | Width, ID, inclusive bounds, count, SHA-256, and overlap status |
| PrimeGap.zip | The three summary files only |
| Paare-{width}-{id}.zip | One complete pair CSV and its license |

Read CSV as UTF-8 with a semicolon delimiter. Preserve addresses as exact integers or decimal strings. JavaScript readers should use BigInt. In Excel, import address columns as text. Large lists may exceed spreadsheet row limits. The column names `Breite`, `Fenster`, `Von`, `Bis`, and `Paare` mean width, window ID, first integer, last integer, and pair count. The pair columns are `p` and `p_plus_2`.

The following Python 3 example checks archived CSV bytes against the recorded digest, validates order and bounds, and counts pairs without loading a whole list into memory. Run it from a completed PrimeGap directory. It does not test primality independently.

```python
import csv
import hashlib
import zipfile

with open("Fenster.csv", encoding="utf-8", newline="") as manifest:
    for row in csv.DictReader(manifest, delimiter=";"):
        stem = f"Paare-{row['Breite']}-{row['Fenster']}"
        lo, hi = int(row["Von"]), int(row["Bis"])
        digest = hashlib.sha256()
        previous, count = lo - 1, 0
        with zipfile.ZipFile(stem + ".zip") as archive:
            with archive.open(stem + ".csv") as pairs:
                header = next(pairs)
                if header.rstrip() != b"p;p_plus_2":
                    raise ValueError(stem)
                digest.update(header)
                for line in pairs:
                    digest.update(line)
                    p, q = map(int, line.split(b";"))
                    if not (previous < p and lo <= p and q == p + 2 <= hi):
                        raise ValueError((stem, p, q))
                    previous, count = p, count + 1
        if count != int(row["Paare"]) or digest.hexdigest() != row["SHA256_CSV"]:
            raise ValueError(stem)
        print(stem, count, "OK")
```

## Publishing measurements

The entire `messungen/` tree is eligible for version control, including caches, complete lists, summaries, checkpoints, and temporary files. Git tracks files, so empty directories are omitted. Git LFS manages .bits, .zip, .part, and .tmp files in this tree. Plain CSV and text files remain readable directly in Git. The repository preserves raw line endings within this tree.

1. Stop all LILA jobs. Check available disk space and your [GitHub LFS storage and bandwidth allowance](https://docs.github.com/en/billing/concepts/product-billing/git-lfs). Each new version of a large file can use additional storage.
2. On the lilalong branch, run **MESSUNGEN.cmd** from the project root. It configures local Git LFS, reports the folder size, and asks whether to stage the whole directory. It requires Git and Git LFS. It does not commit or push.
3. In Sourcetree, review the staged files, including any deletions, machine details, and third-party downloads. Commit the measurement files and push to lilalong. Check that the push completes. A pull alone only retrieves remote changes.
4. To check a backup, use a separate clone with Git LFS installed. Run `git lfs pull` and `git lfs fsck`, then compare the manifests and pair archives with the originals. Keep the originals until verification is complete.

For command-line staging, run `git lfs install --local` followed by `git add -f -- messungen/` and inspect `git status --short`. Git LFS pointer files in a checkout indicate that the corresponding binary contents may still need to be fetched. A .part or .tmp file may be incomplete, even if it is tracked.

## Authorship and license

Birke Heeren developed the automaton. The implementation and experiments were developed with assistance from ChatGPT. See the [MIT License](LICENSE), copyright © 2026 Birke Heeren. Third-party software retains its own license.
