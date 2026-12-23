# LILA bis 10²⁰

Unter Windows mit JDK 21 oder neuer im PATH die Datei LILALONG.cmd starten.
Die Datei kompiliert den Code und führt zuerst die kurzen Selbsttests aus.
Dann starten acht Rechenthreads bei niedriger Prozesspriorität mit maximal
512 MiB Java-Heap. Fortschrittsmeldungen erscheinen nach jedem Fenster.
Der Test endet nach zehn Fenstern und hat keine Pausenfunktion.

## Ergebnisse

Jeder Start erhält ein eigenes Unterverzeichnis in messungen. Nach erfolgreicher
Kontrolle zeigt das Programm den Pfad zur Datei LILA.zip an. Sie enthält

- Bericht.txt mit Laufzeit, Java-Version, Fenstergrenzen, Paarzahlen und allen Paaren
- Fenster.csv mit den zehn Einzelmessungen in Millisekunden
- Paare.csv mit einer Zeile pro Paar und der zugehörigen Fensternummer

Alle Dateien liegen auch einzeln im selben Ordner. Nur das ZIP zum Vergleich
hochladen. Die CSV-Dateien verwenden UTF-8 und Semikolon. In Excel über
**Daten → Aus Text/CSV** importieren und die Spalten Von, Bis, p und p_plus_2
vor dem Laden als Text behandeln. Automatische Zahlenerkennung kann Ziffern
verlieren. Der Textbericht lässt sich direkt im Editor öffnen.

## Umfang und Kontrolle

Die ersten neun Stichproben beginnen bei k × 10¹⁹ für k von 1 bis 9.
Die letzte endet bei 10²⁰. Jede umfasst genau 100.000 aufeinanderfolgende
Zahlen. Die Lücken bleiben offen. Die Stichproben sind gezielt gewählt
und erlauben keine Gesamtzählung. Nur vollständig enthaltene Paare zählen.
Die parallelen Fensterzeiten überschneiden sich. Maßgeblich für den gesamten
Messlauf ist die Gesamtzeit im Bericht, ohne Kompilierung und Dateiexport.

Erwartete Paarzahlen in Reihenfolge der Fenster sind 53, 71, 68, 61, 66,
53, 67, 60, 51, 57. Der Start prüft diese Zahlen. Die Kontrollrechnung lief
separat mit Python und SymPy 1.14.0. Oberhalb von 2⁶⁴ ist isprime hier eine
zusätzliche Plausibilitätskontrolle. LILA selbst siebt bis zur Quadratwurzel.

```python
from sympy import isprime
for k in range(1, 11):
    a = k * 10**19 if k < 10 else 10**20 - 99999
    pairs = [(p,p+2) for p in range(a,a+99998)
             if p % 6 == 5 and isprime(p) and isprime(p+2)]
    print(k, len(pairs))
```

## Einzelne Fenster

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
