# BLOX – Vergleich der Filterdarstellungen für 23# und 29#

Unter Windows mit einem 64-Bit-JDK ab 21 BLOX.cmd starten. Das Skript berücksichtigt
JAVA_HOME, führt Selbsttests aus und startet den Vergleich bei niedriger Priorität
mit acht Threads und maximal 6 GiB Java-Heap. Bitte etwa 500 MB zusätzlichen
Speicherplatz einplanen, bei fehlendem 19#-Filter etwa 750 MB. Pro Lauf entsteht
ein neuer Unterordner in messungen. Nur Blox.zip mit Bericht.txt und Zeiten.csv
zum Auswerten weitergeben. Bei einem Fehler die Konsolenmeldung aufheben.

## Ablauf

Die Kontrolle verwendet das 19#-Filterrad und das 6er-Paarfenster. Aus den
geprüften 19#-Bits entstehen zwei weitere schreibgeschützt gemappte Filterdateien.
Beim Übergang zu 23# entfallen Vielfache von 23, bei 29# zusätzlich Vielfache von
29. Die Radprimzahlen selbst werden gesondert zugeliefert. Der Aufbau prüft die
Anzahl gegen den Quellfilter. Bei Folgeläufen prüft LILA die CRC32C der Dateien.
Die Dateien werden wiederverwendet. Die zusätzlichen Tabellen im Heap werden
für jede Variante neu aufgebaut und nach Gebrauch zur Speicherbereinigung freigegeben.

In allen Messungen bleibt das Paarrad bei 6. Die vier Namen bezeichnen
Speicherverfahren mit primitiven Arrays. Absolute Adressen bleiben long bzw.
LilaLong. Die Beschreibung der L-Spalten beginnt vor dem ersten Rest 1 bei −1.
Alle zu speichernden Differenzen sind gerade. Der Anfangswert wird je Periode
neu gesetzt.

| Variante | Darstellung |
|---|---|
| LilaShort | Halbe Abstände als vorzeichenlose 16-Bit-Werte |
| LilaByte | Halbe Abstände als vorzeichenlose 8-Bit-Werte |
| LilaGap | Vier Bit pro halbem Abstand, Null verweist auf ein zusätzliches Byte. Absolute Einstiegspunkte alle 4096 Reste |
| LilaFold | Erzeugt die Restfolge beim Lesen aus den 19#-Resten und den weiteren Primfiltern |

Bei Überschreitung der verfügbaren Bitbreite stoppt der Tabellenaufbau.
Für 29# benötigt die Short-Tabelle 2.043.740.160 Nutzbytes. Die Zusatzdaten im
Bericht umfassen die verfahrensspezifischen Nutzdaten ohne Java-Objektverwaltung,
Reservekapazität, gemeinsame 19#-Restliste, Filterdateien oder Ausgabepuffer.
LilaFold spart die zusätzliche Tabelle, berechnet aber die Positionen wiederholt.

## Messung

Vier aufeinanderfolgende Messungen je Variante ergeben insgesamt 36 Läufe.
Jeder Lauf muss dieselben 644.744 Paare aus zehn getrennten Fenstern liefern.
Die SHA-256-Prüfung aller zehn Listen erfolgt nach dem Zeitstopp anhand der
[Referenztabelle](daten/primzwillinge/Fenster.csv). Die Siebzeit umfasst
das Sammeln der Paare. Die einmalige Tabellenzeit steht in jeder zugehörigen
CSV-Zeile und darf nur einmal gezählt werden. Die feste Reihenfolge kann
Aufwärm- und Temperatureffekte enthalten. Der Test untersucht Speicherbedarf
und Geschwindigkeit, eine Beschleunigung ist offen. Die drei Tabellenverfahren
lesen auch Abstände ausgeschiedener Positionen, während der alte 19#-Filter
direkt auf gesetzte Bits springen kann.

Kleiner Test nach dem Kompilieren über `java -cp out BloxVergleich test`.
Dabei entstehen nur verkürzte Tabellen bis 10⁶ für Fenster bis 10¹².
