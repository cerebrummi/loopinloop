# Vier Filterperioden und vier Paarperioden

Unter Windows mit JDK 21 oder neuer MATRIX.cmd starten. Das Skript nutzt JAVA_HOME,
führt kurze Selbsttests aus und startet den Vergleich bei niedriger Priorität mit
acht Rechenthreads und 512 MiB Java-Heap. Während der Messung möglichst keine
weitere rechenintensive Anwendung starten. Der Lauf hat keine Fortsetzungsfunktion.

Die 2310er-Datei aus RAD.cmd wird nach Prüfung wiederverwendet. Für die drei
neuen Dateien in messungen zusammen etwa 680 MB einplanen, mit allen vier
Dateien etwa 939 MB. Diese schreibgeschützten Abbildungen kommen zum Heap hinzu.
Einmal erstellte Filterdateien bleiben erhalten.

| Periode | Primzahlreste | Paarreste |
|---:|---:|---:|
| 2.310 | 480 | 135 |
| 30.030 | 5.760 | 1.485 |
| 510.510 | 92.160 | 22.275 |
| 9.699.690 | 1.658.880 | 378.675 |

Jede Filterperiode wird mit jeder Paarperiode kombiniert. Pro Runde laufen
16 Kombinationen über je dieselben zehn getrennten Referenzfenster zu
100 Millionen Zahlen. Erwartet werden 644.744 Paare pro Durchlauf.
Alle zehn Listen müssen mit den [SHA-256-Referenzen](daten/primzwillinge/Fenster.csv)
übereinstimmen. Vier Runden ergeben 64 Messungen und 640 Listenvergleiche.
Die Reihenfolge wechselt so, dass jede Kombination einmal in jedem Viertel
der Runde liegt. Der Median ist der Mittelwert der zwei mittleren Messwerte.

RadVergleich misst Sieben und Sammeln der Paare einschließlich Thread-Verwaltung.
Dateiaufbau und Listenprüfung liegen außerhalb der Messzeit. Für den Einfluss
des Filterrads nur Werte mit demselben Paarrad vergleichen und umgekehrt.
Die Diagonale vergleicht Varianten mit identischen Radgrößen. Für den
Vergleich mit 2310/2310 den neuen Lauf als Basis verwenden.

Zum Hochladen dient Matrix.zip im angezeigten Unterordner von messungen.
Bericht.txt enthält die Mediane in Millisekunden, Zeiten.csv enthält alle
Einzelzeiten in Nanosekunden. Bei einem Fehler die Konsolenmeldung aufheben.
Die Referenzarchive bleiben unverändert.

Kleiner Test nach dem Kompilieren über `java -cp out RadVergleich matrix test`.
Er verwendet eigene Filter bis 10⁶ und Fenster bis 10¹².
