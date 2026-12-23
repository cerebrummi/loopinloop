# Wie schnell zählt LILA Primzahlen?

## Unter Windows mit einem Doppelklick starten

1. [Projekt als ZIP laden](https://github.com/cerebrummi/loopinloop/archive/refs/heads/main.zip). **Alle extrahieren** wählen. Eine bisherige Arbeitskopie bleibt so erhalten. In einem lokalen, beschreibbaren Ordner bleiben, solange die Messung läuft.
2. JDK 21 oder neuer verwenden. Es genügt ein normales Benutzerkonto. **TEST.cmd** starten. Ein bloßes JRE ohne Compiler reicht nicht. Wenn Java fehlt, den Pfad zum JDK unter JAVA_HOME eintragen.
3. Zum Einstieg **2**, **4**, **J** wählen. Damit zählen vier Programme bis zu einer Milliarde, jeweils mit einem und bis zu vier Rechenthreads. Ein Durchlauf des Profils umfasst 32 Einzelmessungen. Die Programme laufen nacheinander. Das Fenster offen lassen.
4. Zum Unterbrechen **PAUSE.cmd** doppelklicken. Die Bestätigung im Testfenster abwarten. Die laufende Einzelmessung wird verworfen. Abgeschlossene Punkte bleiben gespeichert. Zum Fortsetzen **TEST.cmd** mit derselben Auswahl starten. Das funktioniert auch nach einem Neustart. Ein zweiter Test wird durch eine Dateisperre verhindert.
5. In `messungen/probe-4t-4programme` stehen **vergleich.csv** (Median, Minimum und Maximum), **messwerte.csv** (Einzelzeiten) und **system.txt** (Java, Betriebssystem, logische Prozessoren, Profil und Version). CSV-Trennzeichen ist Semikolon, Dezimalzeichen der Punkt. Zum Auswerten eine Kopie öffnen, damit Excel nicht das Schreiben blockiert.

Das Skript fordert niedrige Windows-Prozesspriorität an. Die Auswahl begrenzt die Rechenthreads. JVM und Betriebssystem können weitere Hilfsthreads benutzen. Pro Java-Prozess sind 128 MiB Heap eingestellt. Es gibt keine Änderung der Energieoptionen, keine Autostart-Aufgabe und keinen Upload. Mit der Taste S können bis zu 16 Rechenthreads angefordert werden. Bei störender Last pausieren und auf 2 Threads wechseln. Das ergibt eine eigene Messreihe.

### Programme und Download

- **LILA** verwendet den unveränderten Kern [FensterLabor](../src/FensterLabor.java) mit der kleinsten ganzzahligen Stufe n mit n² ≥ Grenze.
- **UngeradeByte** und **UngeradeBit** sind zwei eigens geschriebene Java-Varianten des segmentierten Siebs von Eratosthenes. Beide überspringen gerade Zahlen und streichen ab dem Quadrat. Die zweite verwendet gepackte Bits und Long.bitCount. Alle drei Java-Programme verarbeiten Abschnitte von 524.288 Zahlen. Die benötigten Puffer unterscheiden sich.
- **J** erlaubt zusätzlich den Download und Start der [offiziellen Windows-x64-Ausgabe von primesieve 13.0](https://github.com/kimwalisch/primesieve/releases/tag/v13.0) von Kim Walisch. Java prüft die vom Release übernommene SHA-256-Prüfsumme vor jedem Start. Es erfolgt keine Installation. Für einen manuellen Download die Datei `primesieve-13.0-win-x64.zip` unverändert in `messungen` legen. Der Download ist nur unter Windows x64 mit x64-Java vorgesehen.
- **N** führt ausschließlich die drei Java-Programme offline aus. Bei fehlgeschlagenem Download oder abweichender Prüfsumme kann man damit unabhängig fortfahren.

## Umfang

| Taste | Profil | Obergrenzen | Wiederholungen je Konfiguration |
|---|---|---|---|
| 1 | kurz | 100 Millionen | 1, Funktionstest |
| 2 | probe | 1 Milliarde | 4 mit C++, sonst 3 |
| 3 | standard | 1, 10 und 100 Milliarden | 4 mit C++, sonst 3 |
| 4 | lang | wie Standard, zusätzlich 1 Billion | 4 mit C++, sonst 3 |

Jede Grenze wird mit einem und mit der gewählten Höchstzahl an Threads getestet. Bei einer Billion läuft nur die gewählte Höchstzahl. Alle Programme erhalten dieselbe Grenze. Die Threadzahl ist eine Vorgabe, die interne Auslastung kann abweichen.

Jedes Profil mit seiner Thread- und Programmauswahl hat einen eigenen Ordner. Der Zeitrahmen endet spätestens 21 Kalendertage ab Beginn dieser Reihe, einschließlich Pausen. Nach dem letzten geplanten Messpunkt beendet sich die Reihe von selbst. Der Rechner kann schlafen. Dabei wird eine laufende Zeitmessung verfälscht. Vor dem Ruhezustand am besten pausieren. Für eine frische Wiederholung den bisherigen Profilordner bei beendetem Test umbenennen. Bei geänderten Programmdateien unbedingt eine neue Reihe beginnen.

## Was die Zahlen aussagen

Gezählt wird die Zahl der Primzahlen von 2 bis einschließlich der Grenze. Die Programme schreiben keine Primzahlliste. Jeder Zählwert muss mit [OEIS A006880](https://oeis.org/A006880) übereinstimmen. Bei einer Abweichung stoppt die Messung. Nach jedem erfolgreichen Lauf wird ein einzelner Prüfpunkt unter `punkte` gespeichert. Aus diesen Dateien werden die CSV-Dateien beim Neustart wieder aufgebaut.

Die Hauptgröße **Gesamt_s** ist die verstrichene Zeit vom Start des jeweiligen Kindprozesses bis zu seinem Ende. Kompilieren und Downloads sind ausgeschlossen. JVM-Start, Filteraufbau und Zählung sind enthalten. Bei jedem Durchlauf wechselt das erste Programm. **Intern_s** ist ergänzend die Java-Zeit für Aufbau und Zählung oder die von primesieve selbst gemeldete Zeit. Die internen Messgrenzen sind verschieden. Die früheren Messungen im Haupt-README verwendeten eine bereits laufende JVM und vorab erzeugte Filter.

Die Java-Vergleiche zeigen, wie sich unterschiedliche Darstellungen in derselben Laufzeitumgebung verhalten. Das optimierte C++-Programm dient als praktischer Maßstab für die gesamte Anwendung. Unterschiede lassen sich nicht allein der Automatentheorie oder der Programmiersprache zuschreiben. Für eine belastbare Messung möglichst ähnliche Hintergrundlast wählen und auffällige Streuung beachten. Während des Tests am Rechner weiterzuarbeiten ist möglich.

## Kontrolllauf in der Linux-Testumgebung

[Alle Einzelwerte](linux-probe/messwerte.csv) · [Zusammenfassung](linux-probe/vergleich.csv) · [Umgebung](linux-probe/system.txt)

Median der Gesamtzeit bis 1.000.000.000 in Sekunden, je vier Läufe. Alle 32 Ergebnisse waren 50.847.534. Der Test wurde nach Punkt 24 pausiert und mit Punkt 25 fortgesetzt. Linux, OpenJDK 21, primesieve v13.0 aus dem Quellcode mit g++ -O3, keine Windows-Priorisierung.

| Programm | 1 Thread | 4 Threads |
|---|---:|---:|
| LILA | 1,369 | 0,428 |
| UngeradeByte | 0,938 | 0,337 |
| UngeradeBit | 0,989 | 0,342 |
| primesieve | 0,068 | 0,023 |

Die Windows-Startskripte und das Windows-Programm wurden hier nicht ausgeführt. Die Testumgebung prüfte das Zurückweisen einer falschen Prüfsumme und das Entpacken eines synthetischen Testarchivs. Für die Zählung bis zehn Milliarden ergab ein zusätzlicher Einzeltest aller vier Programme 455.052.511. Ein kompletter Standard- oder Langlauf wurde hier nicht durchgeführt.

## Direktaufruf mit JDK 21 aus dem Projektordner

```sh
javac -encoding UTF-8 -d out src/*.java benchmark/Grenztest.java
java -cp out Grenztest
java -cp out Siebvergleich probe 4
```

Für den externen Vergleich als drittes Argument den Pfad zur vertrauenswürdigen primesieve-Programmdatei angeben. Der Direktaufruf übernimmt keine Installation und keine Prüfung dieser lokalen Datei.

```sh
java -cp out Siebvergleich probe 4 /usr/bin/primesieve
```
