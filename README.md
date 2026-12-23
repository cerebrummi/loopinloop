# LILA – The Loop-in-Loop Automaton

**LilaPrimeGap und 16 große Fenster.** [PRIMEGAP.cmd](PRIMEGAP.cmd) starten. [Anleitung und Speicherbedarf](PRIMEGAP.md)

**BLOX für 23# und 29#.** [BLOX.cmd](BLOX.cmd) starten. [Anleitung](BLOX.md)

**Filterrad 9.699.690 mit kleinen und großen Paarrädern.** [FEIN.cmd](FEIN.cmd) starten. [Anleitung](FEIN.md)

**16 Kombinationen aus Filterrad und Paarfenster.** [MATRIX.cmd](MATRIX.cmd) starten. [Anleitung](MATRIX.md)

**30, 210 und 2310 vergleichen.** [RAD.cmd](RAD.cmd) starten und [Anleitung](RAD.md) lesen.

[Alle 40 Primzwillingslisten als CSV in vier ZIP-Dateien](daten/primzwillinge/README.md) · MIT License · Copyright (c) 2026 Birke Heeren

**Fenstervergleich mit Bitdatei.** Unter Windows [SERIE.cmd](SERIE.cmd) starten. [Speicher, Filter und Messwerte](SERIE.md)

**Zehn Stichproben zwischen 10¹⁹ und 10²⁰.** [LILALONG.cmd](LILALONG.cmd) mit JDK 21 oder neuer starten. [Anleitung zu Bericht, CSV und ZIP](LILALONG.md)

**Primzwillinge zählen.** Unter Windows [ZWILLINGE.cmd](ZWILLINGE.cmd) öffnen. [Anleitung und geprüfte Ergebnisse](benchmark/ZWILLINGE.md)

**Geschwindigkeit einzelner Primzahlen vergleichen.** Unter Windows mit JDK 21 den entpackten Ordner öffnen und [TEST.cmd](TEST.cmd) starten. [Anleitung, Pausieren und Messmethode](benchmark/README.md)

Wie lässt sich ein 60 Stellen langer Ausschnitt aus einem Band lesen, dessen Periode 39 Dezimalstellen hat? LILA speichert die Anweisungen zur Erzeugung des Bandes und entfaltet das gewünschte Fenster. Die beiden Java-Experimente beruhen auf Birke Heerens Primzahlautomaten. Die Implementierung und die Tests entstanden in Zusammenarbeit mit ChatGPT.

## Einstieg in Eclipse

Ein JDK 21 genügt. Es gibt keine externen Abhängigkeiten.

1. Das Repository klonen und in Eclipse über **File → Import → General → Existing Projects into Workspace** den Ordner mit der Datei `.project` auswählen.
2. Unter `src` die Klasse [Faltband](src/Faltband.java) öffnen und **Run As → Java Application** wählen.
3. Stufe 7 einstellen und mit Versatz 0 auf **Auffalten** klicken. Die erste Adresse ist 8. Jede Zeile zeigt dieselben 60 Positionen nach einem weiteren Filter.
4. Mit Versatz 30 erneut auffalten. Die Zeile F5 ist gleich geblieben, F7 hat sich verändert. Bei Versatz 210 stimmen wieder alle Zeilen mit dem Ausgangsbild überein.

Für die parallele Zählung [FensterLabor](src/FensterLabor.java) starten. Die Ergebnisse erscheinen in der Konsole. Unter **Run Configurations → Arguments → Program arguments** lässt sich etwa `1 2 4 8 12 16 21` als Liste der Threadzahlen eintragen.

## Start im Terminal

Im Projektordner kompilieren und die grafische Ansicht starten.

```sh
javac -encoding UTF-8 -d bin src/Faltband.java src/FensterLabor.java
java -cp bin Faltband
```

Beide Tests funktionieren auch ohne grafischen Desktop.

```sh
java -Xmx96m -Djava.awt.headless=true -cp bin Faltband test
java -Xmx96m -cp bin FensterLabor test
```

Den Zeitvergleich mit je drei Durchgängen starten.

```sh
java -Xmx96m -cp bin FensterLabor 1 2 4 8
```

## Wie das Faltband arbeitet

Im Zustand n liegt am Kopf CP[1] die Adresse n + 1. L bezeichnet eine bislang freie Stelle, M eine markierte. Die Periode ist das Produkt der Primzahlen bis n. Zu Beginn bei n = 1 besteht sie aus einem L.

- **Shift (S)** liest das Kopfsymbol und rückt um eine Stelle weiter.
- **Expand (X)** wiederholt bei einem gelesenen L die verschobene Periode p-mal. Dabei ist p die gerade erkannte Primzahl.
- **Filter (F)** markiert die Vielfachen von p, beginnend bei 2p rechts vom bereits gelesenen p.

Ein M am Kopf löst nur Shift aus. Die periodische Darstellung gilt auch über den Bandrand hinweg. Sie stellt den aktuellen Siebzustand dar. Bereits ausgegebene Primzahlen können daher bei Rückblick auf frühere Adressen als M erscheinen.

**Faltband** verknüpft jede Filterstufe mit ihrem Vorgänger. Bei einem lebenden Kopf erhält der Kern die nächste Primzahl als kleinste Zahl ab 2, die zur bisherigen Breite teilerfremd ist. Für ein Fenster der Länge m genügen vom Vorgänger mit Breite w genau min(m, w) Stellen als Ausgangsmuster. Dasselbe Arbeitsfeld wird beim Entfalten wiederholt und gefiltert.

**FensterLabor** speichert nur die selbst erzeugte Filterliste und verwendet beim Aufbau einen Schrittzähler. Ab Stufe n ≥ 2 darf es bis n² vorauslesen. Jede zusammengesetzte Zahl in diesem Abschnitt hat einen Primteiler bis n. Die einzelnen Schritte werden in Reihenfolge verarbeitet. Anschließend bearbeiten mehrere Threads unabhängige Fenster mit je einem wiederverwendbaren Puffer von 524.288 Bytes. Die Zählung erfasst die bereits gespeicherten Primzahlen und die freien Stellen oberhalb von n bis zur gewünschten Grenze.

| Eigenschaft | Faltband | FensterLabor |
|---|---|---|
| Adressierung | Versatz ab CP[1], BigInteger | absolute Adresse ab 1, long |
| Rückgabe von fenster | 1 für L, 0 für M | 0 für L, 1 für M |
| Grenzen der Demo | Stufen 1 bis 101, 60 sichtbare Stellen | Stufen 1 bis 1.000.000, Zählgrenze höchstens n² |

## Was getestet wurde

- Die [Faltband-Prüfung](results/faltband.txt) vergleicht die Stufen 1 bis 19 vollständig mit einem expliziten Band. Bei 29 und 101 prüft sie jeweils 100 Fenster mit 257 Stellen per ggT. Die Swing-Komponenten wurden ohne Bildschirm getestet.
- [FensterLabor](results/fensterlabor.txt) vergleicht die beiden Implementierungen einschließlich Periodenüberläufen. Bei Stufe 1.000.000 enthält die Liste 78.498 Filter. Die letzte Primzahl ist 999.983. Die 313.992 Bytes beziehen sich nur auf die int-Werte. Die letzten 1.024 Stellen bis einschließlich 10¹² wurden per Probeteilung geprüft. Eine vollständige Auszählung bis 10¹² steht aus.
- Die Zählung bis 10⁸ liefert 5.761.455 Primzahlen. Für 10⁹ genügt Stufe 31.623. Alle zwölf Durchläufe lieferten 50.847.534 Primzahlen.

### Messungen bis 10⁹

Mediane in Sekunden aus je drei Läufen mit OpenJDK 21 und maximal 96 MiB Java-Heap in der Testumgebung. Die Zeit umfasst die parallele Zählung und das Erzeugen der Threads. Der Filteraufbau ist separat. Diese Werte hängen von Hardware, JVM und Systemlast ab.

| Threads | [Erster Lauf](results/erster-lauf.txt) | [Wiederholung](results/fensterlabor.txt) |
|---:|---:|---:|
| 1 | 1,252 | 1,218 |
| 2 | 0,623 | 0,611 |
| 4 | 0,329 | 0,315 |
| 8 | 0,166 | 0,169 |

LILA ist ein Arbeitsname. Das fensterweise Sieben ist mit dem segmentierten Sieb des Eratosthenes verwandt. Zum Vergleich siehe die [Algorithmen von primesieve](https://github.com/kimwalisch/primesieve/blob/master/doc/ALGORITHMS.md).

[MIT-Lizenz](LICENSE)
