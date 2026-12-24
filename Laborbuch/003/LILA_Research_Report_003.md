# LILA Research Report 003 — Persistent and compact remainder bands

**December 24, 2026 | Birke Heeren: mathematical research concept; AI-assisted implementation and analysis**

## Abstract
We compare repeated address-based remainder computation with persistent remainder registers and compact remainder registers in complete twin-prime sieving. A completed experiment establishes a modest but reproducible-in-this-dataset performance advantage for the compact representation at 17 workers. An interrupted duration experiment exposes a severe conversion bottleneck in the existing mixed-radix LilaPrimorial implementation. Neither experiment establishes performance across the entire unsigned 96-bit domain.

## Methods
Windows begin at 10^19, have width 100,000,000 and stride 99,999,996. Four-number overlap preserves the six-grid phase; ownership by left endpoint prevents duplicate pairs, except that the last window owns its full tail. The shared prime array contains 151,876,930 unsigned 32-bit entries in the completed compact experiment.

For a fixed stride s and prime p, r = x mod p advances by adding s mod p and subtracting p if necessary. LilaRestband stores both registers as unsigned 32-bit integers. LilaRestbandCompact omits the delta register for p > s, where s mod p = s. Payload sizes are 1,215,015,440 and 630,553,532 bytes respectively, a saving of 584,461,908 bytes (48.10%). These are array payloads, not measured process memory.

The completed compact laboratory used 8, 32, and 128 windows; 1, 8, and 17 workers; four methods; one warmup and three rotated measured trials. It retained full lists and compared them against LilaFenster references. The archived CSV contains 6,048 measured window rows and 128 distinct hashes. Series totals include initialization and exclude reference preparation.

## Completed results
Median series seconds (three trials):

| Windows | Workers | LilaLong | LilaDecimal | LilaRestband | Compact |
|---:|---:|---:|---:|---:|---:|
|8|1|9.273|11.834|7.908|7.743|
|8|8|3.350|3.862|3.112|3.041|
|8|17|2.322|2.646|2.358|2.215|
|32|1|48.617|63.393|30.470|48.810|
|32|8|13.513|15.555|11.983|11.754|
|32|17|9.429|10.670|9.092|8.786|
|128|1|148.195|188.656|113.572|116.100|
|128|8|53.844|61.917|46.520|46.098|
|128|17|37.547|42.378|35.155|33.860|

At 128 windows and 17 workers, compact registers reduce elapsed time by about 9.8% relative to LilaLong and 3.7% relative to full registers. Compact is not universally fastest; the 32-window single-worker measurements are notably variable across methods. No causal memory-bandwidth or garbage-collection attribution is established.

An earlier eight-window full-band experiment reported medians of 2.419 s (LilaLong), 2.664 s (LilaDecimal), and 2.417 s (LilaRestband) at 17 workers. The compact experiment is the primary archived dataset for this report.

## Interrupted duration experiment
The user reported passing 600,000 full remainder checks, 600,000 compact checks, and 100,000 primorial/conversion cases. A two-window, two-worker smoke test passed all five methods. Its measured seconds were 1.644, 1.740, 1.541, 2.078, and 80.909 for Long, full band, compact band, Decimal, and Primorial respectively.

The subsequent 17-worker run prepared 2,048 reference windows, but the user stopped it during the second trial of the 128-window series because of Primorial runtime. Console-reported completed measurements:

| Method | Trial 1 (s) | Trial 2 (s) |
|---|---:|---:|
| LilaLong |33.990|—|
| LilaRestband |31.167|30.520|
| LilaRestbandCompact |28.614|28.700|
| LilaDecimal |38.944|38.790|
| LilaPrimorial |4327.151|—|

All displayed completed series reported PASS. The duration experiment compares counts and SHA-256 digests, not retained full lists. Its timing excludes hashing. The duration CSV files were subsequently archived and inspected. All eight completed 128-window series (1,024 measured window rows) agree in pair counts and SHA-256 digests for every corresponding window. Each series contains 8,828,789 pairs. The run metadata records 151,876,933 shared prime entries. See [duration measurements](../../messungen/LilaDauerLabor-8669758160630543021/) and [smoke-test archive](../../messungen/LilaDauerTest-16330178598691077840/). No medians are inferred from incomplete trials.

LilaPrimorial was about 151 times slower than Compact in the first trial. Inspection of LilaPrimorial.mod shows that moduli outside its radix bases trigger decimal().mod(p), reconstructing the address via BigInteger on each call. This is a concrete implementation bottleneck, not evidence against primorial numeration in general. Direct mixed-radix Horner evaluation and once-per-window conversion are untested alternatives.

## Conclusion
Persistent remainders and compact storage are useful in the tested region. The existing LilaPrimorial remains an unchanged reference. Report 004 begins a separate investigation of LilaLatisses, inspired by Birke Heeren's earlier primorial numeration and multiplication tables of unit groups. No new sieve performance or mathematical novelty is claimed here.

## Reproduction
See [compact laboratory source](../../src/LilaRestbandCompactLabor.java), [completed measurements](../../messungen/LilaRestbandCompactLabor-14971284398090053017/Vergleich.csv), [run metadata](../../messungen/LilaRestbandCompactLabor-14971284398090053017/Bericht.txt), and [duration laboratory](../../LILADAUER.md). Run the corresponding launchers on the lilablox branch with existing prime files. Hardware: Captiva, Windows 11, Java 26.0.1+8-34.
