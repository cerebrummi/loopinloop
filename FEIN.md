# Paarräder und Adresstabellen vergleichen

Unter Windows FEIN.cmd mit JDK 21 oder neuer starten. JAVA_HOME wird berücksichtigt.
Die Filterdatei für 9.699.690 aus MATRIX.cmd wird geprüft und wiederverwendet.
Falls sie fehlt, werden rund 214 MB neu erstellt. Der Prozess läuft mit niedriger
Priorität und 512 MiB Java-Heap. Den Lauf ohne Pause abschließen lassen.

## Erste Phase mit acht Threads

Der erste Vergleich beginnt mit 9.699.690/210. Kontrollgruppe ist 9.699.690/2.310
mit unveränderter Tabellengröße. Die Paarräder 30, 210, 2.310, 30.030, 510.510
und 9.699.690 verwenden jeweils drei Arten der Adressierung.

- Packung 1 speichert einen Index je Rest.
- Packung 6 speichert einen Index für jede mögliche linke Seite 6k−1.
- Packung 30 speichert drei Indizes für die linken Reste 11, 17 und 29 modulo 30.
- Das 6er-Fenster verwendet den eigenen Rechenweg ohne Tabelle und trägt die Kennung 0.

Index_Bytes bezeichnet nur die Nutzdaten der Indextabelle. Für 210 sind das
840, 140 oder 84 Byte. Der Vergleich misst auch den zusätzlichen Rechenaufwand
für die Adressumrechnung. Vier Runden mit versetzter Reihenfolge ergeben 76 Messungen.
Bei knappen Abständen ist die Rangfolge vorläufig.

## Zweite Phase mit acht und 16 Threads

Die Variante mit dem niedrigsten Median tritt viermal pro Threadzahl an.
Dazu werden die zehn Fenster in 20 Aufgaben aufgeteilt. Die beiden Hälften
überlappen um zwei Zahlen. So gehört jede linke Seite genau einer Aufgabe an.
Die Teilung erzeugt zusätzliche Filterdurchläufe. Deshalb die Zeiten dieser
Phase nur untereinander vergleichen. Auch ein Vorteil für 16 Threads in dieser
Phase garantiert keine Verbesserung gegenüber den zehn ungeteilten Fenstern.

Jede Messung prüft nach dem Zeitstopp die zehn vollständigen Listen gegen
die SHA-256-Werte der [Referenz](daten/primzwillinge/Fenster.csv). Die
644.744 Paare pro Durchlauf liegen in zehn getrennten Fenstern mit je
100 Millionen Zahlen. Nach Erfolg steht der Pfad zur Fein.zip mit Bericht.txt
und Zeiten.csv in der Konsole. Die Originaldaten bleiben unverändert.

Kleiner Test nach dem Kompilieren über `java -cp out FeinVergleich test`.
