# Primzwillinge in 40 Fenstern

Copyright (c) 2026 Birke Heeren  
SPDX-License-Identifier: MIT

Die [MIT-Lizenz](LICENSE) gilt für die hier bereitgestellte Zusammenstellung und Dokumentation. Jedes Archiv enthält den vollständigen Lizenztext. Bitte den Hinweis bei der Weitergabe beibehalten.

| Zahlen je Fenster | Fenster | Paare in dieser Stufe |
|---:|---:|---:|
| [100.000](Paare-100000.zip) | 10 | 607 |
| [1.000.000](Paare-1000000.zip) | 10 | 6.245 |
| [10.000.000](Paare-10000000.zip) | 10 | 64.554 |
| [100.000.000](Paare-100000000.zip) | 10 | 644.744 |

Jedes Archiv enthält zehn vollständige Paarlisten. Die Fenster 1 bis 9 beginnen bei k × 10¹⁹ mit k von 1 bis 9. Fenster 10 endet bei 10²⁰. Beide Partner liegen im jeweils angegebenen geschlossenen Intervall. Kleinere Fenster sind in den größeren enthalten. Die Stufen dürfen daher nicht addiert werden. Zwischen den zehn größten Fenstern liegen ununtersuchte Bereiche.

[Alle Fenstergrenzen, Paarzahlen und SHA-256-Prüfsummen der unveränderten CSV-Dateien](Fenster.csv). Die Dateien sind UTF-8 mit Semikolon als Trennzeichen. In Excel beide Primzahlspalten als Text importieren, um alle Ziffern zu erhalten.

## Herkunft und Kontrolle

Referenzlauf vom 23. Dezember 2026 mit [LilaSerie](../../src/LilaSerie.java) aus Commit f2d9b51f2db054c2e360aeb2b79e6f6cff3fd638 unter Linux mit OpenJDK 21. Die 607 Paare der ersten Stufe stimmen mit Birke Heerens separatem Windows-Lauf überein. Für alle Listen wurden Reihenfolge, Abstand 2, Fenstergrenzen, Zeilenzahl und vollständige Übereinstimmung der überlappenden Teilintervalle geprüft. Diese Konsistenztests sind keine unabhängige Zweitberechnung der größeren Fenster.

Mit [SERIE.cmd](../../SERIE.cmd) lassen sich die Listen auf Windows neu erzeugen. Das Programm schreibt die einzelnen Dateien in ein neues Unterverzeichnis von messungen. Die lokale Serie.zip enthält nur den Messbericht und die Fenstertabelle.
