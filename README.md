# multiplexsieve

## Parallele Zählung in der nahen Todeszone

Für eine Runde n untersucht ZoneCensus die Zahlen von n²+1 bis einschließlich n³.
Im Projektverzeichnis mit JDK 21 oder neuer starten (auch unter WSL)

```sh
java -Xmx1g src/main/java/multiplex_sieve/ZoneCensus.java 1000 18 > runde-1000.csv
```

Der erste Parameter ist n (5 bis 100000). Der zweite gibt die maximale Zahl
der Threads an (1 bis 128). Ohne Angabe bleibt nach Möglichkeit ein Prozessor
frei und es laufen höchstens 18 Threads. Der optionale dritte Parameter gibt
die Paare pro Segment an (1 bis 4194304, Standard 262144).
Bei Standardgröße belegen die beiden Faktorarrays 2 MiB pro Thread.
Größere Segmente und mehr Threads können mehr Heap erfordern.
Die Arbeit wächst mit dem Zahlenbereich. Zuerst kleine Runden messen.
Die CSV-Ausgabe enthält eine Kopfzeile und eine Datenzeile.

### Zählweise

Ein Segment enthält ganze Paare (6j−1, 6j+1). Jeder Thread bestimmt die
kleinsten Primfaktoren seiner beiden Spalten durch ein eigenes segmentiertes
Sieb. Nur die Basisprimzahlen bis zur Quadratwurzel werden gemeinsam gelesen.
Der neue Modus berechnet die Momentaufnahme direkt. Er erzeugt keine
Kopiergeschichte der drei Bänder.

* M hat einen Faktor bis n. P ist prim. S ist zusammengesetzt mit
  kleinstem Faktor über n und daher in dieser Zone semiprim.
* PP, PS, SP und die beiden SS-Spalten zählen offene a. Bei SS steht der
  erste Treffer auf der Seite mit dem kleineren ersten Primfaktor.
* bP und bS zählen links offene Paare, cP und cS rechts offene. d ist MM.
* edgeP und edgeS erfassen einzelne offene Randstellen ohne vollständiges
  Paar. Nur P_total und S_total enthalten diese zusätzlich zu den Paarseiten.
* S_forced_by_5 zählt S mit durch 5 teilbarem Partner. S_in_a und P_in_a
  zählen offene Seiten in a. S_first zählt spätere Erstverluste, je SS nur einen.

Für n=1000 ergeben sich 10929267 Primseiten und 6604933 Semiprimseiten in a.
Die Ergebnisse der neun Vergleichsrunden stehen in checks/expected.csv.

## Klassischer Automat

Die drei Bänder verwenden in CellList je ein int pro Platz (vier Bits Symbol,
28 Bits Trefferzahl). Beim Weiterrücken rotiert der Lesekopf. Kopieren
vergrößert das Array, Streichen springt direkt zu den Treffern.
size() zählt die aktiven Plätze. Nach dem letzten Platz meldet ein weiterer
Leseversuch ein verbrauchtes Band. addCell erwartet fortlaufende Nummern,
die übergebene Zelle wird als Wert übernommen. Ein Band muss in ein
Java-Array passen. Main sammelt die Registerausgaben weiter im Speicher.

Tests und Voraussetzungen stehen in [checks/README.md](checks/README.md).

MIT-license
