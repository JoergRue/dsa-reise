# DSA Reise

Android-App (2011–2014) für das Pen-&-Paper-Rollenspiel „Das Schwarze Auge" (DSA): Reisezeiten und Etappen berechnen, Gruppen verwalten, Datumsrechnung nach verschiedenen aventurischen Kalendern, Wetter/Klima, Feiertage und Zufallsereignisse. Wegberechnung über den Webdienst avespfade.de.

## Stand der Technik (alt!)
- Sprache: **Java** (kein Kotlin), Package-Basis `de.joerg_ruedenauer.dsa`, Manifest-Package `dsa.suite.reise`
- Build: **Gradle 1.11 / Android-Gradle-Plugin 0.9.x**, `compileSdkVersion 19`, `buildToolsVersion 19.0.3`, minSdk 7, targetSdk 14
- Abhängigkeiten: spring-android-rest-template 1.0.1, Jackson 2.3.2, appcompat-v7, support-v4
- Ursprünglich in Android Studio 0.4 (Windows) bzw. Eclipse/ADT entwickelt; `.idea/`, `.classpath`, `.project` sind bewusst nicht im Repo.
- Der Build funktioniert mit aktuellen Android-Studio-/Gradle-Versionen **nicht ohne Migration** (altes `android`-Plugin, `compile`-Konfiguration, `instrumentTest`, flaches Layout mit `src/` + `res/` im Projektroot, kein `src/main`). Eine Modernisierung (AGP, `src/main`-Struktur, AndroidX, https, ggf. Kotlin) ist ein eigenes Vorhaben.

## Struktur
- `src/de/joerg_ruedenauer/dsa/reise/` – Activities/Fragments (`MainActivity`, `TimesActivity`, `StagesActivity`, `DistancesActivity`, `GroupActivity`, `SearchResultActivity`, `SettingsActivity`), `State`, Backup (`ReiseBackupAgent`)
  - `avespfade/` – REST-Client für avespfade.de (`Service`, `Route`, `Strecken`, …)
  - `dates/` – Kalender-Berechnung (Standard, Thorwal, Novadi, Gjalsker)
  - `events/` – Feiertage und Zufallsereignisse
  - `groups/`, `traveltimes/` – Gruppen- und Etappen-Logik samt Storage
  - `weather/` – Klima- und Wettermodelle (WdE, WdM)
- `src/de/joerg_ruedenauer/dsa/util/` – Hilfsklassen (`Dice`, `FixedViewFlipper`)
- `res/`, `assets/` – Layouts (inkl. `-large`/`-xlarge`/`-land`), Menüs, Strings (Deutsch), Rohdaten in `res/raw`
- `output/` – Screenshots und Icons, u. a. `dsa_reise_icon_playstore.png` (512 px, für den Play Store); APKs sind ignoriert
- Launcher-Icon (Kompass auf Holz): Adaptive Icon `res/mipmap-anydpi-v26/ic_launcher.xml` mit Vektor-Ebenen `res/drawable/ic_launcher_{background,foreground,monochrome}.xml` (Monochrom = Themed Icon ab Android 13), PNG-Fallback `res/mipmap-*/ic_launcher.png` für Android < 8
  - Alles wird von `tools/icon/gen_icons.py` erzeugt: `python3 tools/icon/gen_icons.py res tools/icon` schreibt die drei Ebenen nach `res/drawable/` und die Vorlagen `ic_launcher_legacy.xml` (48 dp) und `ic_launcher_playstore.xml` (512 dp) nach `tools/icon/`. Die PNGs entstehen aus diesen Vorlagen (z. B. mit der Vektor-Rasterung des Android-Gradle-Plugins bei `minSdk < 21` oder dem Image Asset Studio); nach Änderungen am Skript neu erzeugen. Die Icon-Dateien nicht von Hand bearbeiten.
  - Kompass innerhalb der sicheren Zone (Radius 33 um die Mitte des 108er-Rasters) halten.

## Wichtige Hinweise
- **Signing-Key `dsa_keystore` liegt nur lokal und ist absichtlich nicht im Repo** (`.gitignore`). In `build.gradle` sind Passwörter leer; nie echte Passwörter einchecken, stattdessen z. B. `keystore.properties` (ignoriert) verwenden.
- `local.properties` (SDK-Pfad, enthielt einen Windows-Pfad) ist ignoriert und muss lokal neu erzeugt werden (`sdk.dir=$HOME/Android/Sdk`).
- Der Webdienst ist per `http://` angebunden (`avespfade/Service.java`); heutige Android-Versionen blockieren Klartext-Verkehr standardmäßig – bei Modernisierung auf https bzw. `networkSecurityConfig` achten. Ob der Dienst noch erreichbar ist, ist ungeprüft.
- Die Historie lag in Subversion (`.svn` wurde nicht übernommen); die Git-Historie beginnt mit dem initialen Commit.
- UI-Texte und Domänenbegriffe sind Deutsch; beibehalten.

## Build & Test (nach Migration)
- `./gradlew assembleDebug` – Debug-APK
- `./gradlew lint` – Lint
- Aktuell existieren keine Tests.
