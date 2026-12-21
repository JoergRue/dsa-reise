# Referenzdaten für die Unit-Tests

Die `*_golden.txt.gz`-Dateien wurden einmalig aus der ursprünglichen Java-Implementierung
(Commit `f90e8cb`, vor der Kotlin-Portierung) erzeugt. Die Tests prüfen, dass die Kotlin-Fassung
exakt dieselben Ergebnisse liefert.

- `times_golden.txt.gz` – `Times`: Gelände, Wege, Wetter-Auswahl und Meilen pro Tag für alle
  Fortbewegungsarten, Gelände 0–11, Wege 0–8, Wetter 0–9
- `dates_golden.txt.gz` – je Tag ausgewählter Jahre: Wochentag, Mondphase, Feiertage, Datum in
  allen Zeitrechnungen, Eingabe-Zeitrechnungen samt Rückumwandlung; dazu ungültige Eingaben

Ändert sich das Verhalten absichtlich, müssen die Dateien (bzw. die Tests) angepasst werden.

## avesmaps.de

`avesmaps/*.json` sind echte Antworten von `https://avesmaps.de/api/v1/route` (Fassung 1, abgerufen
am 21. Dezember 2026), z. B. `route_gareth_punin.json` für `?von=Gareth&nach=Punin`,
`route_nur_land.json` für `?von=Punin&nach=Gareth&wege=land`, `route_kein_zusammenhang.json` für
`?von=Gareth&nach=Thorwal&wege=fluss` und `fehler_ort_unbekannt.json` (Status 404) für
`?von=Gareth&nach=Nirgendwo`. Die Tests rufen avesmaps.de nicht auf.
