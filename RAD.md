# Vergleich der Filter und Paarfenster

Unter Windows mit JDK 21 oder neuer im Branch lilalong **RAD.cmd** starten.
Das Skript berücksichtigt JAVA_HOME. Die bisherigen Startdateien bleiben verfügbar.
Das Programm läuft mit niedriger Priorität, acht Rechenthreads und 512 MiB maximalem Heap.
Die drei schreibgeschützten Dateiabbildungen liegen außerhalb des Heaps.

## Festplatte

Unter messungen bleibt die bisherige 30er-Datei erhalten. Der erste Start erzeugt die
fehlenden Filter bis 10¹⁰ und prüft ihre Primzahlanzahl und CRC32C. Die 210er- und
2310er-Dateien benötigen zusammen rund 546 MB zusätzlich. Für alle drei Dateien
zusammen etwa 879 MB einplanen. Den Vergleich nur einmal gleichzeitig starten.

## Messung

Jede Variante untersucht die gleichen zehn Fenster zu 100 Millionen Zahlen aus
[der Referenztabelle](daten/primzwillinge/Fenster.csv). Die erste Zahl ist die
Periodenlänge der Primfilterdatei, die zweite die des Paarfensters.

| Variante | Bytes pro Filterperiode | Paarbits pro Arbeitsperiode |
|---|---:|---:|
| 30/6 | 1 | 1 |
| 30/30 | 1 | 3 |
| 210/210 | 6 | 15 |
| 2310/2310 | 60 | 135 |

Die Bitpositionen folgen den zulässigen Resten in aufsteigender Reihenfolge.
Für die Paarfenster müssen beide Seiten teilerfremd zur Periode sein. Diese
Variante ist für Fenster oberhalb 11 bestimmt. Jede Stufe muss dieselben 644.744
Paare finden. Die Paare werden zur Kontrolle im Speicher gesammelt. Der SHA-256-
Vergleich verwendet dieselbe CSV-Darstellung wie die Referenzarchive.

Vier Runden mit rotierender Startposition. Gemessen werden Sieben und Sammeln der
Paare. Filteraufbau, Prüfsummenvergleich und Dateiexport liegen außerhalb dieser
Messzeiten. Die frühere Serie schrieb zusätzlich alle Paare auf die Platte.
Der Vergleich misst ganze Varianten. Bei 210 und 2310 ändern sich beide Perioden.
Die Zeiten sind keine isolierte Messung der Dateigeschwindigkeit.

## Ergebnisse

Nach Erfolg steht der vollständige Pfad zu **Rad.zip** im Fenster.
Das Archiv enthält Bericht.txt mit den Medianen und Zeiten.csv mit 16 Messungen.
Bei Abweichung bricht der Lauf ab. Die bisherigen Paarlisten bleiben unverändert.
Ein kleiner Entwicklungsdurchlauf ist nach dem Kompilieren über
`java -cp out RadVergleich test` möglich. Er verwendet eigene Filter bis 10⁶.
