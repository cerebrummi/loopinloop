# LILA bis 10²⁰

Unter Windows mit JDK 21 oder neuer im PATH die Datei LILALONG.cmd starten.
Sie kompiliert den Code, prüft die Arithmetik und kleine Fenster und untersucht
anschließend die letzten 100.000 Zahlen bis einschließlich 10²⁰.
Die erste Ausgabe der Paare folgt erst nach dem Sieben. Erwartet werden 57 Paare.
Der bisherige Langzeitlauf ZWILLINGE.cmd bleibt unverändert.

Für eigene Fenster nach dem Kompilieren im Projektordner

```
java -Xmx128m -cp out LilaFenster 99999999999999900001 100000
java -Xmx128m -cp out LilaLongTest hoch
```

Die Argumente von LilaFenster sind Start und Anzahl natürlicher Zahlen
(1 bis 100.000.000). Beide Partner müssen im geschlossenen Intervall
[Start, Start + Anzahl − 1] liegen. Bei aufeinanderfolgenden Fenstern zwei
Zahlen überlappen lassen, um Paare an der Grenze genau einmal zu erfassen.

LilaLong speichert x = high × 2²⁹ + low mit 0 ≤ x ≤ 10²⁰.
Für p bis 10¹⁰ passt (high mod p) × 2²⁹ + low in einen vorzeichenbehafteten
long. Damit benötigt der häufige Modulo-Schritt keine BigInteger-Objekte.
Einlesen, Ausgabe, Multiplikation, Division und exakte Quadratwurzel nutzen BigInteger.

LilaFenster prüft (3,5) gesondert. Alle weiteren Paare haben die Form
(6k−1, 6k+1). Ein gesetztes Bit schließt das Paar aus. FensterLabor erzeugt
die Primfilter bis zur abgerundeten Quadratwurzel des Fensterendes abschnittsweise.
Für jede Seite wird das erste Vielfache in ihrer Sechserreihe gesucht.
Die weiteren Treffer liegen jeweils p Bits auseinander. Die Primzahl selbst
wird übersprungen. Jeder zusammengesetzte Partner hat einen Primteiler bis
zur Filtergrenze und wird daher erfasst.

Der Fensterlauf verwendet einen Rechenthread. Jedes neue Fenster erzeugt
die Filter erneut. Die Laufzeit hängt daher auch bei kleinen Fenstern stark
von der Höhe der Startadresse ab. Der Test zählt nur innerhalb des Fensters.
