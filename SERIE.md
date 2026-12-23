# Fenstervergleich auf der Captiva

Im Branch lilalong unter Windows SERIE.cmd starten. Das Skript nutzt JAVA_HOME,
falls dort Java liegt, sonst PATH. JDK 21 oder neuer und etwa 500 MB freier
Platz für die erste Serie sind sinnvoll. Das Skript startet kurze Selbsttests
und dann die Messung mit acht Threads, niedriger Priorität und 512 MiB maximalem
Java-Heap. Die Speicherabbildung der Filter kommt außerhalb des Heaps hinzu.

## Was bleibt auf der Festplatte?

- messungen/LILA30-v1-10000000000.bits enthält die Primfilter bis 10¹⁰.
  Die Datei bleibt für alle weiteren Starts von SERIE.cmd liegen.
- Jeder Lauf schreibt in einen neuen Ordner messungen/Serie-… .
  Bericht.txt und Fenster.csv sind zusammen als Serie.zip zum Hochladen verfügbar.
  Die 40 Dateien Paare-Breite-Fenster.csv bleiben lokal. Große Zahlen in Excel
  als Text importieren, damit alle Stellen erhalten bleiben.
- Die alte LILALONG.cmd liefert weiterhin die ursprüngliche Kontrollmessung ohne Cache.

## Was wird verglichen?

Nacheinander werden 100.000, 1 Million, 10 Millionen und 100 Millionen
Zahlen je Fenster untersucht. Die Fenster 1 bis 9 beginnen bei k × 10¹⁹,
das zehnte endet bei 10²⁰. Beide Partner müssen im Fenster liegen. Die
Breiten sind verschachtelt und die übrigen Bereiche bleiben offen.
Stufe_ms ist die gemeinsame Laufzeit aller zehn Fenster einer Breite und
steht in allen zehn Zeilen identisch. Fenster_ms misst ein einzelnes Fenster.
Beide Zeiten enthalten das Schreiben der Paarlisten. Die einmalige Vorbereitung
steht im Bericht. Die erste Stufe prüft die zehn bisherigen Kontrollzahlen.
Für größere Breiten wird zusätzlich geprüft, dass die Paarzahlen nicht sinken.
Der neue Code überspringt bei der Markierung auch aussichtslose Treffer früher.
Ein Vergleich mit dem alten Lauf misst daher mehrere Änderungen zusammen.

## Dateiformat und Kontrolle

Ein Byte pro 30er-Gruppe speichert in den Bits 0 bis 7 die Primzahlindikatoren
für die Reste 1, 7, 11, 13, 17, 19, 23, 29. Die 1 ist ausgeschlossen.
2 und 3 sind in der Paarform enthalten, 5 wird separat angewandt.
Die Datei besteht aus 16 Byte Kopf (Format und Grenze), 333.333.334 Datenbytes,
8 Byte Primzahlanzahl und 4 Byte CRC32C. Beim Aufbau prüft LILA die Anzahl
455.052.511 einschließlich 2, 3 und 5 gegen https://oeis.org/A006880 .
Erst nach abgeschlossenem Schreiben wird die temporäre Datei umbenannt.

Java verwendet FileChannel.map im Nur-Lese-Modus. Windows verwaltet die Seiten.
Die CRC-Prüfung liest bei jedem Start einmal alle Bytes, ohne eine vollständige
Kopie im Java-Heap anzulegen. Jeder Thread liest mit eigenem Cursor. Jedes
Fenster berechnet seine Trefferpositionen neu. Die Reihe läuft bewusst für jede
Breite getrennt. Es gibt keine automatische Wiederaufnahme eines unterbrochenen
Fensters. Keine zwei Serien gleichzeitig starten. Bei fehlerhafter Prüfung
alle LILA-Prozesse beenden, die betroffene .bits-Datei umbenennen und neu starten.
Bei Abbruch übrig gebliebene .part-Dateien werden nicht als Filter verwendet.
Die Dateien liegen unter messungen und sind von Git ausgeschlossen.

## Kleiner Test nach dem Kompilieren

Zweimal `java -cp out LilaSerie test` ausführen. Die eigene Testdatei enthält
Primfilter bis 10⁶, die Fenster reichen bis 10¹². Beim zweiten Aufruf muss
Wiederverwendung erscheinen. Die Paarlisten müssen identisch sein.
