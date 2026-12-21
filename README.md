# slopDartsCounter

Native Android-Darts-Counter im Material-You-Design des Google-Calculators. Die App ist werbefrei, benötigt keine gefährlichen Berechtigungen und speichert weder Namen noch Spielerprofile oder Spielstände dauerhaft.

## Funktionen

- 301, 501 und frei wählbarer Startscore von 1 bis 2000
- 1 bis 8 Spieler mit Namenseingabe zu jedem neuen Spiel
- Straight Out, Single Out, Double Out, Triple Out und Master Out
- Einzelne Darts mit Single, Double, Triple, outer Bull, Bull und Miss
- Automatischer Spielerwechsel nach drei Darts
- Bust bei zu vielen Punkten, ungültigem Finish und nicht auscheckbarem Restscore
- Zug vorzeitig beenden und letzte Aktion zurücknehmen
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

Zuerst die geworfene Zahl eingeben und danach **S**, **D** oder **T** antippen. Beispielsweise ergeben `2`, `0`, `T` einen Triple 20. Über `25` und anschließend `S` oder `D` werden outer Bull beziehungsweise Bull eingegeben. **Miss** zählt einen Dart mit null Punkten.

## Build

Voraussetzungen sind JDK 17 und Android SDK 35.

```bash
./gradlew testDebugUnitTest assembleDebug
```

Die installierbare Debug-APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`. Eine gebaute APK für diese Version liegt zusätzlich unter `artifacts/slop-darts-counter.apk`. Die Debug-Signatur eignet sich für die direkte Installation, nicht für eine Veröffentlichung im Play Store.

## Datenschutz

Die App hat keine Internetberechtigung, enthält keine Werbung und verwendet keine Datenbank, keine Analytics und kein Persistent Storage. Namen und Spielstand verschwinden beim Beenden des Prozesses oder beim ausdrücklichen Start eines neuen Spiels.
