# DSA Reise

Android-App (ursprünglich 2011–2014) für das Pen-&-Paper-Rollenspiel „Das Schwarze Auge" (DSA): Reisezeiten und Etappen berechnen, Gruppen verwalten, Datumsrechnung nach verschiedenen aventurischen Kalendern, Wetter/Klima, Feiertage und Zufallsereignisse. Entfernungen kommen aus einer eingebauten Distanztabelle oder, auf Knopfdruck, als Route von avesmaps.de (einziger Netzwerkzugriff).

## Technik
- Sprache: **Kotlin** (2026 aus Java portiert), Package-Basis `de.joerg_ruedenauer.dsa`, `namespace`/`applicationId` `dsa.suite.reise` (darf sich nicht ändern, sonst kein Update bestehender Installationen)
- Build: Gradle-Wrapper mit Kotlin-DSL und Version-Catalog (`gradle/libs.versions.toml`), Android-Gradle-Plugin mit eingebautem Kotlin, `compileSdk`/`targetSdk` 37, **minSdk 23**, Java 17
- Abhängigkeiten nur AndroidX `core-ktx` und `fragment-ktx` (Spring/Jackson entfernt); Netzwerk über `HttpURLConnection` + das in Android eingebaute `org.json`. Tests mit JUnit 4 und `org.json:json` (in JVM-Tests ist Androids `org.json` nur ein Stub)
- UI bewusst noch im alten Stil (Framework-Activities, `PreferenceActivity`, `ListActivity`, `ProgressDialog`); deshalb gezielte `@file:Suppress("DEPRECATION", …)` mit Begründung in `SearchResultActivity`, `SettingsActivity`, `DistancesActivity`
- Edge-to-Edge (ab targetSdk 35 Pflicht): jede Activity ruft nach `setContentView` `applySystemBarInsets()` aus `util/SystemBars.kt` auf (in `ActivityBase` über `onContentChanged`)

## Struktur
- `app/src/main/kotlin/de/joerg_ruedenauer/dsa/reise/` – Activities/Fragments (`MainActivity`/`MainFragment`, `GroupActivity`, `SearchResultActivity`, `SettingsActivity`), `ActivityBase`, `State`, `SuggestionProvider`, Backup (`ReiseBackupAgent`)
  - `dates/` – Kalender-Berechnung (Standard, Thorwal, Novadi, Gjalsker), Wochentage/Mondphasen
  - `events/` – Ereignis-Datenbank (SQLite, Hintergrund-Executor), Feiertage, Zufallsereignisse
  - `groups/`, `traveltimes/` – Gruppen, Etappen, Reisezeiten (`Times`), Distanztabelle (`Distances`) samt Storage
  - `avesmaps/` – Routensuche über avesmaps.de: `AvesmapsClient` (HTTP, Retry, deutsche Fehlertexte in `Messages`), `Route` (Antwort lesen), `RouteStages` (Abschnitte zu Etappen zusammenfassen)
  - `weather/` – Klima- und Wettermodelle (WdE, WdM)
- `app/src/main/kotlin/de/joerg_ruedenauer/dsa/util/` – Hilfsklassen (`Dice`, `FixedViewFlipper`, `SystemBars`, `Preferences`)
- `app/src/main/res/` – Layouts (inkl. `-large`/`-xlarge`/`-land`), Menüs, Strings (Deutsch), Rohdaten in `res/raw`
- `app/src/test/` – Unit-Tests (siehe unten), Referenzdaten in `app/src/test/resources`
- `output/` – Screenshots und Icons, u. a. `dsa_reise_icon_playstore.png` (512 px, für den Play Store); APKs sind ignoriert
- Launcher-Icon (Kompass auf Holz): Adaptive Icon `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` mit Vektor-Ebenen `app/src/main/res/drawable/ic_launcher_{background,foreground,monochrome}.xml` (Monochrom = Themed Icon ab Android 13), PNG-Fallback `mipmap-*/ic_launcher.png`
  - Alles wird von `tools/icon/gen_icons.py` erzeugt: `python3 tools/icon/gen_icons.py app/src/main/res tools/icon` schreibt die drei Ebenen nach `res/drawable/` und die Vorlagen `ic_launcher_legacy.xml` (48 dp) und `ic_launcher_playstore.xml` (512 dp) nach `tools/icon/`. Die PNGs entstehen aus diesen Vorlagen (z. B. Image Asset Studio); nach Änderungen am Skript neu erzeugen. Die Icon-Dateien nicht von Hand bearbeiten.
  - Kompass innerhalb der sicheren Zone (Radius 33 um die Mitte des 108er-Rasters) halten.

## Wichtige Hinweise
- **Signing-Key `dsa_keystore` liegt nur lokal und ist absichtlich nicht im Repo** (`.gitignore`). Release-Signing liest `keystore.properties` im Projektroot (ignoriert; Format siehe Kommentar in `app/build.gradle.kts`). Nie Passwörter einchecken.
- `local.properties` (`sdk.dir=$HOME/Android/Sdk`) ist ignoriert und muss lokal existieren.
- Gespeicherte Daten bestehender Installationen müssen lesbar bleiben: Preference-Schlüssel, Preference-Dateinamen (hängen an den Activity-Klassennamen, `getPreferences`) und die Ereignis-Datenbank nicht umbenennen. `StageStorage` migriert zusätzlich Alt-Daten der Version 1.0.
- Routensuche: Knopf `avesmapsButton` in `layout/distances.xml` → `GET https://avesmaps.de/api/v1/route?von=…&nach=…&wege=land,fluss,see` (Entwickler-API Fassung 1, Vertrag in `https://avesmaps.de/api/v1/openapi.json`, Doku im GitHub-Repo `valentin-schwind/avesmaps`, `docs/schnittstellen/entwickler-api.md`). `wege` kommt aus den Einstellungen `allow_land`/`allow_river`/`allow_sea`; `land_movement`, `river_movement`, `sea_movement` bestimmen Fortbewegung bzw. Fahrzeug der erzeugten Etappen (Schlüssel aus der früheren avespfade.de-Anbindung, daher mit Altwerten kompatibel). avesmaps liefert viele kleine Abschnitte ohne Ortsnamen: `routeToStages` fasst sie je Land/Fluss/See zusammen, Stücke unter 3 Meilen gehen im Nachbarn auf, Umsteigeorte heißen „Anleger (Fluss)“ bzw. „Hafen“. Bei 429/503 die Sekunden aus `Retry-After` abwarten (höchstens 2 neue Versuche, höchstens 30 s, sonst Meldung); die Drossel von avesmaps.de liegt bei wenigen Anfragen pro Minute, also beim Testen sparsam abfragen. Ortsvorschläge im Dialog kommen weiter aus `traveltimes/Distances`. Die `INTERNET`-Berechtigung dient nur der Routensuche; jede weitere Netzwerknutzung erfordert eine Anpassung der Datenschutzerklärung.
- Tests der Routensuche laufen ohne Netz gegen echte Antworten in `app/src/test/resources/avesmaps/` und einen Schein-Transport.
- Datenschutzerklärung: `docs/datenschutzerklaerung.md`, veröffentlicht über GitHub Pages (`main`, Ordner `/docs`) unter https://joergrue.github.io/dsa-reise/datenschutzerklaerung; der Menüeintrag „Datenschutz“ (`privacyMenuItem`, in allen drei `menu*/optionsmenu.xml`) öffnet sie im Browser (`ActivityBase.openPrivacyPolicy`). Bei Änderungen an gespeicherten Daten, Backup oder Berechtigungen die Erklärung anpassen.
- Die Historie lag in Subversion (`.svn` wurde nicht übernommen); die Git-Historie beginnt mit dem initialen Commit.
- UI-Texte, Kommentare und Domänenbegriffe sind Deutsch; beibehalten.

## Build & Test
Das System-JDK hat kein `javac`; das JDK von Android Studio verwenden. `gradlew` hat kein Ausführungsrecht, daher über `bash` starten:
- `export JAVA_HOME=/snap/android-studio/current/jbr`
- `bash ./gradlew assembleDebug` – Debug-APK
- `bash ./gradlew testDebugUnitTest` – Unit-Tests (JVM, ohne Gerät)
- `bash ./gradlew lintDebug` – Lint (viele Warnungen stammen aus den alten Layouts)

Tests: Die Fachlogik (Kalender, Feiertage, Reisezeiten, Distanzen, Wetter, Storage) wird gegen Referenzdaten geprüft, die aus der ursprünglichen Java-Fassung (Commit `f90e8cb`) erzeugt wurden (`app/src/test/resources/README.md`). Wetter wird über einen injizierbaren Würfel (`Dice.source`) deterministisch getestet. `FakePreferences` ersetzt `SharedPreferences` in Tests.

## Fallstricke
- Spinner melden programmatische Auswahl (`setSelection`) verzögert, wenn `listen` in `MainFragment` schon wieder `true` ist. `parseDate` ignoriert deshalb Meldungen ohne echte Datumsänderung; sonst würde das Wetter bei jedem Start neu gewürfelt und die Datums-Historie bekäme doppelte Einträge.
- Die Datums-Historie (Zurück-Taste in `MainActivity`) speichert nur Sprünge (Sucheintrag, manuelle Eingabe, Ankunft aus der Reisezeit), nicht „+“/„−“.
