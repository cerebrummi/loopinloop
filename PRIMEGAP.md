# LilaPrimeGap und 16 unabhängige Fenster

Unter Windows mit einem 64-Bit-JDK ab 21 PRIMEGAP.cmd starten. JAVA_HOME wird
berücksichtigt. Auf dem Projektlaufwerk müssen für den großen Lauf mindestens
8 GB frei sein. Java verwendet bis zu 8 GiB Heap und zusätzliche Dateiabbildungen.
Der Prozess läuft mit niedriger Priorität. Ein Lauf erzeugt einen eigenen Ordner
unter messungen. Keine automatische Wiederaufnahme bei Abbruch. Fertige Archive
bleiben erhalten, Dateien mit der Endung .part sind unvollständig.

## Filter und Kontrolle

LilaPrimeGap erzeugt einmalig aus dem geprüften 19#-Filter die Datei
PrimeGap-v1-10000000000.bits mit ungefähr 456 MB. Ab 5 werden die tatsächlichen
Primzahlen verwendet. Alle 4096 Einträge beginnt ein Block mit einer absoluten
64-Bit-Position. Sonst genügt für den halben Abstand ein vorzeichenloses Byte.
Bei einem halben Abstand über 255 folgt auf das Nullbyte die absolute Position.
Nach dem Aufbau wird die dekodierte Folge vollständig mit der Quelle verglichen.
Eine CRC32C-Prüfung schützt vor versehentlichen Dateifehlern bei Folgeaufrufen.

Vier Runden mit wechselnder Reihenfolge vergleichen 19# und LilaPrimeGap bei
acht Threads und dem 6er-Paarfenster. Jeweils dieselben zehn Referenzfenster
mit je 100 Millionen Zahlen werden berechnet und die 644.744 Paare anhand der
zehn CSV-Prüfsummen kontrolliert. Diese Prüfung und die einmalige Vorbereitung
liegen außerhalb der Messzeit. Der kleinere Median bestimmt das Verfahren
für die beiden großen Stufen. Dies ist eine Auswahl anhand der Referenzgröße.
Die Rangfolge kann sich bei anderen Fensterbreiten ändern.

## Zwei große Stufen

16 Threads bearbeiten 16 getrennte Fenster mit je einer Milliarde und danach
je zehn Milliarden Zahlen. Die ersten neun beginnen bei k × 10¹⁹ für k von
1 bis 9. Fenster 10 endet bei 10²⁰. Fenster 11 bis 16 beginnen bei 1,5, 2,5,
3,5, 4,5, 5,5 und 6,5 mal 10¹⁹. Beide Partner müssen im Fenster liegen.
Die größeren Fenster enthalten die kleineren. Stufensummen nicht addieren.
Zwischen den Fenstern bleiben große Lücken.

Die erste Stufe überprüft in den ersten zehn Fenstern die enthaltenen
Referenzlisten. Für die sechs neuen Positionen existiert keine Referenz.
Die zweite Stufe überprüft alle 16 enthaltenen Listen der ersten Stufe.
Es handelt sich um Konsistenzprüfungen, keine unabhängige Kontrolle der
gesamten neuen Bereiche. Die Stufenzeiten enthalten ZIP-Export und Prüfungen.

## Ergebnisse

Nur die kleine PrimeGap.zip zum Auswerten hochladen. Sie enthält Bericht.txt,
Vergleich.csv und Fenster.csv. Die 32 Paare-*.zip bleiben lokal unter messungen.
Sie enthalten jeweils die vollständige CSV-Liste und die MIT-Lizenz aus dem
Repository. Die SHA-256-Werte beziehen sich auf die entpackten CSV-Dateien.
Große Listen programmatisch lesen, da sie die Zeilenzahl eines Excel-Blattes
überschreiten können. Keine Messdaten werden automatisch nach GitHub übertragen.

Kleiner Test nach dem Kompilieren über `java -cp out PrimeGapLauf test`
mit getrennten Filterdateien bis 10⁶ und Fensterbreiten 200.000 und 1.000.000.
