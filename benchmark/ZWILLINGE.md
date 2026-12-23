# LILA für Primzwillinge

[Projekt herunterladen](https://github.com/cerebrummi/loopinloop/archive/refs/heads/main.zip), vollständig entpacken und unter Windows **ZWILLINGE.cmd** öffnen. Ein JDK ab 21 genügt. Die Startdatei zeigt die verwendete Java-Version an. Sie nimmt zuerst Java aus PATH und ersatzweise aus JAVA_HOME. Das Programm läuft in einer einzigen JVM mit bis zu 256 MiB Java-Heap. Es lädt keine Programme herunter.

| Taste | Beide Primzahlen höchstens | Referenzzahl der Paare |
|---|---:|---:|
| 1 | 10 Milliarden | 27.412.679 |
| 2 | 100 Milliarden | 224.376.048 |
| 3 | 1 Billion | 1.870.585.220 |
| 4 | 10 Billionen | 15.834.664.872 |
| 5 | 100 Billionen | 135.780.321.665 |

Für die zweite Auswahl gilt **4** für vier, **8** für acht und **S** für sechzehn Rechenthreads. Die Windows-Startdatei fordert niedrige Priorität an. Die JVM kann zusätzliche Hilfsthreads verwenden.

Mit **PAUSE.cmd** die Rechnung nach dem aktuellen Arbeitspaket unterbrechen. Die Bestätigung abwarten. Bei erneutem Start dieselbe Grenze wählen. Die Threadzahl darf sich ändern. Der Ordner bleibt am selben Ort. Bei einem Stromausfall lässt sich ab dem letzten gespeicherten Stand weiterrechnen. Das Zeitlimit beträgt 21 Kalendertage je Ziel einschließlich Pausen. Für einen frischen Versuch den zugehörigen Ordner bei beendetem Programm umbenennen.

## Ergebnis

Für Taste 3 liegt die Fortschrittsdatei in `messungen/zwillinge-10hoch12/stand.csv`. Sie enthält die kumulierte Paarzahl, das letzte Paar und den Index der nächsten zu prüfenden Mitte. Erst die bestätigte Endmeldung bezieht sich auf die komplette Zielgrenze. Zum Lesen während des Betriebs eine Kopie öffnen. Die Ausgabe hält die Zahl der Dateizugriffe klein und speichert keine Milliarden Einzelpaare. Für eigene kleine Listen übergibt man der Methode bereich einen LongConsumer für die linke Seite. Dann ist (3,5) separat zu ergänzen.

## Wie die Paarzählung funktioniert

Das erste Paar (3,5) wird genau einmal addiert. Alle übrigen Paare liegen um eine Mitte 6k. Pro k speichert das Programm ein Bit, das eine ausgeschlossene Paarposition markiert. Jeder Thread übernimmt ganze Mitten. So kann an einer Speichergrenze kein Partner verloren gehen.

Das wiederverwendbare Muster der Filter 5, 7, 11, 13 und 17 hat 85.085 Mitten pro Periode. Die ersten drei Mitten bleiben ausdrücklich erhalten, da dort diese kleinen Primzahlen selbst vorkommen. Für größere Filter p streicht der Automat die rechte Seite ab p² und die linke ab dem kleinsten Vielfachen von p ab p² mit Rest 5 modulo 6. Beide Trefferreihen haben Schrittweite p in k. Ihre nächsten Positionen wandern von Puffer zu Puffer. Ein Arbeitspuffer umfasst 524.288 Paarpositionen auf 64 KiB, hinzu kommen die Filter und ihre Positionslisten.

Die Filter bis zur Quadratwurzel stammen aus FensterLabor, einschließlich der bereits am Kopf ausgegebenen Primzahlen. Die Zählung selbst ist ein spezialisiertes segmentiertes Paarsieb. Sie unterscheidet sich vom Vergleich einzelner Primzahlen in TEST.cmd.

## Kontrolle

Die Referenzen stammen aus [OEIS A007508](https://oeis.org/A007508). In der Linux-Testumgebung mit OpenJDK 21 und neun verfügbaren logischen Prozessoren wurden 16 Rechenthreads angefordert. Einzelmessungen einschließlich Aufbau, ohne Start der JVM, keine Geschwindigkeitsgarantie.

| Grenze | Laufzeit | Letztes Paar |
|---|---:|---|
| 10¹¹ | 6,06 s | (99.999.999.761, 99.999.999.763) |
| 10¹² | 67,67 s | (999.999.999.959, 999.999.999.961) |

Bis 10¹² stimmen die Zählungen mit der Tabelle überein. Bei 10¹³ und 10¹⁴ wurde keine vollständige Auszählung durchgeführt. Der Selbsttest vergleicht die konkrete Paarliste bis sieben Millionen mit einem einfachen Sieb und prüft einzelne Fenster bis 10¹⁴ per Probeteilung. Pause und Fortsetzen wurden mit wechselnder Threadzahl getestet. Windows und Java 26 wurden hier nicht ausgeführt.

## Terminal ohne Windows-Startdatei

Im Projektordner mit installiertem JDK kompilieren und testen. Die Argumente im letzten Befehl sind der Exponent der Zehnerpotenz und die Threadzahl.

```sh
javac -encoding UTF-8 -d out src/*.java
java -Xmx256m -cp out Zwillinge test
java -Xmx256m -cp out Zwillinge 12 16
```
