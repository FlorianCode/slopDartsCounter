# slopDartsCounter

Native Android-Darts-Counter im Material-You-Design des Google-Calculators. Die App ist werbefrei, benötigt keine gefährlichen Berechtigungen und speichert weder Namen noch Spielerprofile oder Spielstände dauerhaft.

## Funktionen

- 301, 501 und frei wählbarer Startscore von 1 bis 2000
- 1 bis 8 Spieler mit Namenseingabe zu jedem neuen Spiel
- Nochmal spielen am Spielende mit denselben Namen, Startscore, Finish-Regel, Eingabemethode und Match-Konfiguration; Namen ändern führt zum Setup
- Live-3-Dart-Average unter jedem Spieler-Score
- Endscreen-Statistiken mit 3-Dart-Average, First 9, Double-Quote, 180ern, bestem Finish, Busts sowie Darts, Legs und Sets
- Configure Sets: First to Y Sets sowie First to X oder Best of X Legs pro Set; standardmäßig nur ein Leg
- Straight Out, Single Out, Double Out, Triple Out und Master Out
- Zwei während des Spiels umschaltbare Eingabemethoden
- Stabiler Tastaturbereich unter der Checkout-Kachel mit einheitlichem 8-dp-Abstand und ohne Größenänderung während des Spiels; Undo und Zugende integriert
- Kurzer Dart-Aufprall-Sound bei jeder Wurf-Eingabe, gesteuert über die Medienlautstärke
- Wurfanzeige und Finish-Vorschläge passend zum aktiven Spieler auf eigenen Kacheln
- Kürzeste Checkout-Vorschläge für die noch verfügbaren Darts des laufenden Zugs
- Einzelne Darts mit Single, Double, Triple, outer Bull, Bull und Miss
- Automatischer Spielerwechsel nach drei Darts
- Bust bei zu vielen Punkten, ungültigem Finish und nicht auscheckbarem Restscore
- Dynamische Material-You-Farben sowie helles und dunkles Design

## Finish-Regeln

| Variante | Erlaubter letzter Dart |
| --- | --- |
| Straight Out | Single, Double oder Triple |
| Single Out | Nur Single, outer Bull zählt als Single 25 |
| Double Out | Nur Double, Bull zählt als Double 25 |
| Triple Out | Nur Triple |
| Master Out | Double oder Triple, Bull zählt als Double |

Bei Double Out und Master Out ist ein verbleibender Score von 1 ein Bust. Bei Triple Out sind die Restscores 1 und 2 ein Bust.

## Bedienung

Die Eingabemethode kann im Setup und während des Spiels über das **⇄-Symbol** oben links gewechselt werden.

### Zahl → S/D/T

Zuerst die geworfene Zahl eingeben und danach **S**, **D** oder **T** antippen. Beispielsweise ergeben `2`, `0`, `T` einen Triple 20. Über `25` und anschließend `S` oder `D` werden outer Bull beziehungsweise Bull eingegeben.

### Direkt · S/D/T

**Single ist der Standard:** Eine Zahl allein wird als Single gewertet. Für genau den nächsten Wurf kann optional **D** oder **T** davor gedrückt werden. Die aktive Taste ist deutlich farbig markiert und umrandet; erneutes Drücken schaltet zurück auf Single. Nach jedem Wurf wird ebenfalls automatisch auf Single zurückgeschaltet. Die Zahlentasten für **1–20** und **25** sind sonst immer nutzbar; nur **Triple 25** ist ausgegraut.

In beiden Modi zählt **Miss** einen Dart mit null Punkten und löst ebenfalls den Sound aus. Bei **Zahl → S/D/T** ertönt der Sound erst mit der Bestätigung durch **S**, **D** oder **T**, im Direktmodus sofort mit dem Zahlen-Button. **↶** nimmt die letzte Aktion zurück und **Zug vorzeitig beenden** wechselt vor dem dritten Dart zum nächsten Spieler; beide Aktionen bleiben stumm.

### Legs & Sets

Standardmäßig wird genau **ein Leg** gespielt. Über **Configure Sets** lässt sich ein Match mit **First to Y Sets** konfigurieren. **Y** und **X** sind standardmäßig 3. Pro Set gilt wahlweise **First to X Legs** oder **Best of X Legs**. Bei Best of muss X ungerade sein; bleibt es in einer Mehr-Spieler-Partie trotzdem unentschieden, werden weitere Legs bis zu einem eindeutigen Führenden gespielt. Der Startspieler wechselt nach jedem Leg. Nach einem Leg erscheint der Endscreen mit **Nächstes Leg**, nach einem Set mit der Set-Anzeige und nach dem Match mit **Nochmal spielen**.

### Statistiken

- **3-Dart-Average:** erzielte Punkte × 3 ÷ geworfene Darts. Ein Bust-Zug zählt mit allen Darts, aber mit null Punkten.
- **First 9:** Average der ersten neun Darts des Matches; vor neun Darts wird kein Wert angezeigt.
- **Double-Quote:** getroffene Doubles ÷ versuchte Doubles × 100. Auch Double-Misses zählen als Versuch. Im Direktmodus zählt **D/T + Miss** mit der gewählten Wertung.
- **Weitere Werte:** 180er, höchstes Finish, Busts sowie geworfene Darts, gewonnene Legs und Sets. Alle Werte aggregieren den bisherigen Match-Verlauf und berücksichtigen Undo.

## Build

Voraussetzungen sind JDK 17 und Android SDK 35.

```bash
./gradlew testDebugUnitTest assembleDebug
```

Die installierbare Debug-APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`. Eine gebaute APK für diese Version liegt zusätzlich unter `artifacts/slop-darts-counter.apk`. Die Debug-Signatur eignet sich für die direkte Installation, nicht für eine Veröffentlichung im Play Store.

## Datenschutz

Die App hat keine Internetberechtigung, enthält keine Werbung und verwendet keine Datenbank, keine Analytics und kein Persistent Storage. Namen und Spielstand verschwinden beim Beenden des Prozesses oder beim ausdrücklichen Start eines neuen Spiels.
