# WoW Forever Touch – WoW Forever auf Android-Touchgeräten

Spiele **World of Warcraft: Forever** auf Android-Handhelds mit Snapdragon als ganz normale Android-App. Du tippst das Symbol an, drückst Spielen, und das Spiel läuft.

Die App nutzt den **Windows-ARM64**-Client von Blizzard, das Spiel selbst läuft also nativ auf der CPU des Geräts. Wine übersetzt die Windows-Aufrufe, DXVK und ein angepasster Turnip-Vulkan-Treiber stellen das Spiel auf der Adreno-GPU dar. Es wird nichts als x86 emuliert.

## Bilder

![Launcher](screenshots/launcher-home.jpg)

| Touch-Layout im Spiel | Ringmenü | Launcher-Einstellungen |
| :---: | :---: | :---: |
| ![Touch-Layout im Spiel](screenshots/ingame-touch-layout.jpg) | ![Ringmenü](screenshots/ingame-ring-menu.jpg) | ![Launcher-Einstellungen](screenshots/launcher-settings.jpg) |
| **Addons** | **Hilfe & Diagnose** | **Neuigkeiten** |
| ![Addons](screenshots/launcher-addons.jpg) | ![Hilfe und Diagnose](screenshots/launcher-help.jpg) | ![Neuigkeiten](screenshots/launcher-whats-new.jpg) |

## Was dieser Launcher macht
- **Du brauchst einen eigenen offiziellen World-of-Warcraft-Account** (Battle.net) mit aktiver Spiellizenz. Die App enthält keine Spielinhalte, gibt keine weiter, schaltet nichts frei und ändert nichts an den Spielservern.
- WoW ist ein Windows-Spiel. Der Launcher richtet auf Android eine **Windows-Kompatibilitätsumgebung** ein (Wine plus Grafikübersetzung nach Vulkan), damit der offizielle Windows-on-ARM-Client des Spiels direkt auf der ARM-CPU des Geräts läuft. Die Spieldateien lädt der normale Client mit deinem eigenen Login bei Blizzard.
- **Die Touch-Edition ergänzt Touch-Steuerung:** Sticks, Ringe und Knöpfe auf dem Bildschirm senden normale Tastatur- und Mauseingaben. Dazu kommt ein kleines Addon im Spiel, das die Spieloberfläche (Aktionsleisten, Minimap, Questtracker, Zielrahmen) für den Touchscreen in Größe und Position anpasst. Solche Addons nutzen die offizielle Addon-Schnittstelle des Spiels.
- Der Spielclient wird nicht verändert. Es wird nichts eingeschleust und kein Speicher ausgelesen. Es gibt keinen Bot und keine Automatik: Jede Aktion kommt von deinem eigenen Tippen.
- Die freiwillig gespeicherte Anmeldung bleibt verschlüsselt nur auf deinem Gerät. Je nach gewählter Stufe tippt der Launcher sie in den Anmeldebildschirm des Spiels und du drückst selbst auf Login, oder er übergibt sie dem Spiel über eine kurzlebige lokale Datei, damit es sich selbst anmeldet. Sie wird nirgendwohin gesendet.
- **Experimenteller Battle.net-Weg:** Wird die Anmeldung im Spiel auf deinem Gerät abgelehnt, richtet eine zusätzliche Seite das echte Battle.net-Programm ein, damit du dich dort einmal anmelden kannst, mit einem Ausweichweg, der das Spiel darüber startet. Siehe [Battle.net-Seite (experimentell)](#battlenet-seite-experimentell).
- Inoffizielles Fanprojekt, nicht mit Blizzard Entertainment verbunden oder von Blizzard unterstützt. Nutzung auf eigenes Risiko; für deinen Account gelten Blizzards Nutzungsbedingungen.

---

## Unterstützte Geräte

| Gerät | Status |
| :--- | :--- |
| AYN Thor (Snapdragon 8 Gen 2 / Adreno 740) | Getestet, erreicht die Spielwelt mit Controller-Unterstützung |
| Retroid Pocket 6 (Snapdragon 8 Gen 2 / Adreno 740) | Vom ursprünglichen Community-Aufbau getestet |
| AYN Odin 2 / Mini (Snapdragon 8 Gen 2) | Sollte laufen |
| OnePlus 15r (Snapdragon 8 Gen 5 / Adreno 829) | In der Spielwelt getestet von Nathangarl |
| AYN Odin Portal (Snapdragon 8 Elite / Adreno 830) | Unterstützt über den mitgelieferten Turnip-v32-Treiber |
| RedMagic 11 Pro (Snapdragon 8 Elite / Adreno 840) | In der Spielwelt getestet von arusiasotto |
| Poco F7 (Snapdragon 8s Gen 4 / Adreno 825) | Getestet von gusebus |
| Samsung Galaxy S23/S24/S25 / Z Fold series | Unterstützt (mit automatischer Samsung-UBWC-Optimierung) |

Voraussetzungen:

- Snapdragon der 8er-Reihe (Adreno 7xx oder Adreno 8xx). Die App bringt den Adreno-740-Treiber und den Turnip-v32-Treiber für Snapdragon 8 Elite / Adreno 8xx mit, erkennt die GPU automatisch und wählt den passenden Treiber samt Umgebungseinstellungen.
- Android 10 oder neuer, 64-Bit.
- Etwa **60 GB** frei für die Spieldaten (interner Speicher oder SD-Karte), dazu etwa 4 GB interner Speicher für die App und ihre Windows-Umgebung.
- WLAN. Ein Computer ist optional: Er beschleunigt nur die erste Installation, weil die Spieldaten kopiert statt geladen werden.

---

## Installation

### 1. Install the app

Download `WoW-Forever-Touch-<version>.apk` from the [latest release](https://github.com/dienstag0815/wow-forever-touch/releases/latest) and install it on your device. The app's package name is `app.wowforever`, so it can sit alongside GameNative or Winlator.

Diese App und die ursprüngliche WoW-Forever-App haben dieselbe App-Kennung `app.wowforever`, sind aber unterschiedlich signiert; Android installiert die eine nicht, solange die andere installiert ist. Deinstalliere vorher die andere App, die Spieldateien bleiben auf dem Gerät.

### 2. Install the game

Open **WoW Forever** and grant **All files access** when asked; the app needs it to read and write the game folder. The launcher then shows **Install World of Warcraft** with the install location, which defaults to `/storage/emulated/0/WoW Forever/`. Tap **Change Install Location** to use another folder, such as one on an SD card (picking a folder that isn't empty, like the card's root, installs into a new `WoW Forever` folder inside it), then tap **Download & Install**.

The app downloads the Windows ARM64 client and the CASC archive indexes (about 250 MB) from Blizzard's CDN, checking every hash. The rest of the game data isn't downloaded up front: the game client streams it from Blizzard's CDN as you play and keeps it on disk. Expect longer loading screens the first time you visit a zone. The data grows to about 50 GB once you've been everywhere.

#### Optional: copy the game from a computer instead

If you have WoW Forever installed through Battle.net on a Mac or PC, copying its data skips the streaming. Copy two things from the install root (on a Mac that's `/Applications/World of Warcraft/`) into a `WoW Forever` folder at the root of internal storage or an SD card, where the launcher finds it automatically. Any other folder works too: tap **Locate Existing Files** and pick it.

```
WoW Forever/
├── .build.info                   <- from the install root
└── Data/                         <- the whole Data folder
```

- `Data/` is the same on every platform, so a Mac, Windows, or ARM install all work.
- `.build.info` is a hidden file. Copy it too. Without it the game fails with *"CAS system was unable to initialize"*.
- You don't need `Wow-ARM64.exe`. Mac and x86 installs don't ship it, so the app downloads the matching Windows ARM64 client from Blizzard's CDN when you press Play, and checks its hashes.
- **Change Location** switches folders later.

Ways to get the files onto the device:

- **SD Card:** Insert the microSD card into your computer and copy the files over (make sure your file manager shows hidden files so `.build.info` is included).
- **USB File Transfer:** Connect your device to your computer via USB (in File Transfer / MTP mode) and copy the files directly to internal storage (default: `/storage/emulated/0/WoW Forever/`).
- **ADB Script:** If you have ADB installed and this repo checked out, you can use the sync script to copy initial files easily over USB:

```bash
WOW_SRC="/Applications/World of Warcraft" tools/sync_wow_to_device.sh
```

#### Upgrading from the WoW Forever beta

Blizzard replaced the beta (`wow_classic_beta`, in `_classic_beta_/`) with the full release (`wowf`, in `_forever_/`). Both use the same game archives, so there's nothing to copy again. When the launcher finds a beta install it shows **WoW Forever Has Launched**. Tap **Upgrade Now** and the app:

- downloads the full-release ARM64 client (about 100 MB) into `_forever_/`
- adds a `wowf` entry to `.build.info`
- carries over your settings from `_classic_beta_/WTF/Config.wtf`

Your existing `Data/` folder is reused. The `_classic_beta_/` folder can be deleted afterwards.

### Manuell installieren (ohne zusätzliche Rechte)
Die App muss sich nicht selbst aktualisieren. So installierst oder aktualisierst du von Hand:
1. Öffne die Seite **Releases** dieses Repositorys im Browser des Handys und lade die `.apk`-Datei der gewünschten Version herunter.
2. Tippe die heruntergeladene Datei an (sie liegt in *Downloads*). Android fragt einmal, ob dein Browser oder Dateimanager Apps installieren darf – erlaube es nur für diese App.
3. Installieren. Ein Update behält deine Einstellungen, die Spieldateien bleiben erhalten.
Die App selbst braucht dafür kein Recht „Apps installieren“. Lehnst du es in der App ab, bietet die Update-Karte stattdessen „Im Browser herunterladen“ an. Übereinander installieren lassen sich nur Versionen mit gleicher Signatur; zurück zu einer älteren Version geht nur nach dem Deinstallieren (vorher Backup exportieren).

### 3. Play

Once your game files and Battle.net credentials are configured, the app automatically launches straight into the game. If credentials are not yet configured, the launcher stops at the setup screen so you can enter them before playing. The first launch downloads the ARM64 game client and installs the Windows environment, which takes a few minutes and needs an internet connection.

- **Setup screen:** to access folder settings, forget credentials, check environment status, or view updates, hold **Start + Select + L2 + R2** (or tap the back button) during the loading splash to cancel boot and return to the setup screen.
- The app creates a basic `WTF/Config.wtf` on first run and always sets `gxApi "D3D11"`, the renderer that works with DXVK.
- **Region:** tap **Region** on the setup screen to choose Americas, Europe, Korea or Taiwan. The game logs straight into that region without showing its region picker. New installs default to a guess based on the phone's country.
- **Resolution:** tap **Resolution** on the setup screen to choose 720p or 1080p. Adreno 740 devices default to 1080p and Adreno 8xx devices to 720p, which runs much smoother there. The game's resolution is set from this on every launch and reshaped to fit non-16:9 screens.

### Controls and signing in

- **Controller:** built-in handheld controllers work in-game. WoW's own gamepad mode handles the mapping.
- **In-game menu:** press Back (the button or the back swipe gesture) to open the sidebar. It has **Keyboard**, on-screen controls, performance overlay and **Exit**.
- **Keyboard:** the sidebar's **Keyboard** opens the Android keyboard. On dual-screen devices like the Thor it appears on the bottom screen. Symbols like `@` work, and so does pasting.
- **Battle.net login, three levels** (Game files › Automatic login): **Off** saves nothing. **Fill in** types your saved email and password into the game's login window when you tap the button on the login screen, and you tap Login yourself. **Sign in automatically** writes `_forever_/login.txt` at game start, which the WoW client reads to sign in by itself; Battle.net may ask for the authenticator at every login this way. Credentials are saved encrypted on-device via Android Keystore. Switching to Off asks first, then clears the saved login and removes the login file.
- **Experimentelle Browser-Anmeldung** (Spieldateien › Automatische Anmeldung, Schalter **Browser-Anmeldung (experimentell)**, ab Werk aus): für Konten, deren Anmeldung im Spiel mit `BLZ51914400` abgelehnt wird. Bei eingeschaltetem Schalter tippst du auf **Spielen**: Die Anmeldeseite von Battle.net öffnet sich in einem Fenster der App (E-Mail, Passwort, Codes und Authenticator gibst du dort ein; die App liest nicht mit, was du tippst), danach startet das Spiel angemeldet mit einer Einmal-Sitzung von Battle.net. Die Stufen davor schreiben dann keine `login.txt` und tippen nichts. Schalter aus, und alles ist wie vorher. Schlägt ein Start fehl, nicht mehrfach hintereinander wiederholen. **Anmeldung vergessen** meldet auch von dieser Seite ab. Das Hilfsprogramm für diesen Weg wird getrennt gebaut (`tools/build_session_bridge.ps1`); ein Bau ohne es zeigt den Schalter gesperrt („In diesem Bau nicht enthalten“). Protokoll und Hilfsprogramm sind aus dem Ursprungsprojekt übernommen (siehe `THIRD_PARTY_NOTICES`); Einzelheiten und die Prüfliste fürs Gerät stehen in [tools/wow-session-bridge](tools/wow-session-bridge/ANDROID_TESTING.md).
  - Authenticator codes still have to be entered by hand. The game keeps running when you switch apps, so you can grab a code from an authenticator app on the same device.

---

## Battle.net-Seite (experimentell)

**Wofür.** Auf manchen Geräten lehnt der Anbieter die Anmeldung im Spiel ab (Abfrage „Are you a robot?“, Fehler `BLZ51914400`, oft gleich nach dem Eingeben des Authenticator-Codes). Für diesen Fall hat die App eine zusätzliche Seite, die das echte **Battle.net-Programm** unter Wine auf dem Gerät einrichtet, damit du dich dort anmelden kannst. Das ist ein **inoffizieller Umweg**, in dieser Version als experimentell gekennzeichnet, und der Anbieter unterstützt ihn nicht: Nutzung auf eigene Verantwortung. Auf einem Testgerät hat es geholfen; das ist eine einzelne Rückmeldung, keine Zusage, und auf deinem Gerät kann es ohne Wirkung bleiben.

**Wo.** Auf dem Startbildschirm neben **Spielen** auf **Battle.net einrichten** tippen. Die Seite öffnet sich in der Ansicht *Einfach*: ein Satz, was als Nächstes zu tun ist, ein Knopf **Weiter**, die Schritte mit Häkchen und **Hilfe, es klappt nicht**. Alles andere liegt hinter **Erweitert** (bei jedem Öffnen der Seite zugeklappt). Auf Wunsch lädt die Seite einen Wine-Build, den Übersetzer (FEX) und das Battle.net-Setup, jedes von seinem ursprünglichen Herausgeber (zusammen etwa 100 MB, siehe `THIRD_PARTY_NOTICES`).

**Teil A: einmal anmelden (zuerst probieren).** Schritte 1 bis 4 der Seite: Übersetzer laden, Battle.net installieren, Einstellung vornehmen, anmelden. Danach bietet der Startbildschirm **Direkt starten** an: Das Spiel startet wie bisher direkt, das Battle.net-Programm brauchst du dafür nicht mehr. Wird die Anmeldung im Battle.net-Programm ebenfalls abgelehnt, schlägt die App diese Reihenfolge vor:

1. In der Battle.net-App für Android anmelden (dort ist auch dein Authenticator).
2. Im Browser auf diesem Gerät bei battle.net anmelden.
3. Im Battle.net-Programm in der App anmelden, am besten mit dem Code per E-Mail. Läuft Battle.net am PC, dort vorher abmelden.
4. Hilft das nicht: im Battle.net-Programm beim Spiel einmal auf **Installieren** tippen und nach den ersten paar hundert MB abbrechen. Dieser Schritt ist nur eine Vermutung; ob er hilft, ist nicht geprüft, und er belegt Speicher.
5. Danach das Spiel auf dem Startbildschirm direkt starten. Ein Versuch, nicht wiederholen.

Die Schritte 1 bis 3 haben auf dem Testgerät geholfen, Schritt 4 ist eine Vermutung.

**Teil B: wenn der Direktstart weiter abgelehnt wird (Ausweichweg).** Schritte 5 bis 7: eine Kopie des Spiels, das Spiel im Battle.net-Programm installieren, spielen. Das braucht etwa 50 GB zusätzlichen Speicher, und der Start dauert länger. Danach kannst du unter **Spielen** die Auswahl **Über Battle.net starten** nutzen; sie ist erst möglich, wenn Teil B eingerichtet ist.

**Bitte nicht immer wieder anmelden.** Nach einer Ablehnung warten. Wiederholte Versuche können es verschlimmern.

---

## Updating the game

WoW Forever v2.0 features a native in-app game updater connected directly to Blizzard's public edge CDNs. **You no longer need a computer or USB cables to keep your game updated.**

Whenever Blizzard patches the game:
1. **Live Version Check:** The launcher automatically checks the live version against Blizzard's public patch service on startup.
2. **Update Gate:** If an update is detected, auto-launch cancels and displays the update card with the remote build version, plus a secondary *Launch Anyway (Outdated)* override.
3. **One-Tap Update:** Tapping **UPDATE TO {version}** downloads the new ARM64 client binaries (`Wow-ARM64.exe` and companion DLLs), saves remote configs to `Data/config/`, syncs new CASC index archives to `Data/indices/`, and atomically updates `.build.info` on disk over Wi-Fi.
4. **Instant Boot:** Once the update completes, the launcher automatically transitions into booting World of Warcraft at 60 FPS.
5. **In-Game Streaming:** The game engine's internal streaming client seamlessly streams any newly introduced assets from Blizzard's edge CDNs during gameplay.

*(Optional fallback: If you ever want to re-seed or mirror your full PC installation over USB, `tools/sync_wow_to_device.sh` is still available.)*

---

## Troubleshooting

| Symptom | Fix |
| :--- | :--- |
| *CAS system was unable to initialize: no active install info entries* | `.build.info` or `_forever_/.flavor.info` is missing on the device. |
| *No realms available* / no servers listed | The device client is out of date. Tap **Update** on the launcher setup screen, or restart the app with Wi-Fi enabled. |
| Keyboard doesn't appear | Force-stop Gboard (Settings → Apps → Gboard → Force stop) and open **Keyboard** again. It can get stuck on the second screen. |
| Returns to the launcher after "Launching Game…" | Check the files under `_forever_/Errors/` on the device. |
| Anmeldung scheitert mit `BLZ51914400` („Are you a robot?“) | Der Anbieter lehnt die Anmeldung von diesem Gerät ab. Probiere Teil A der [Battle.net-Seite](#battlenet-seite-experimentell): einmal im Battle.net-Programm anmelden, danach das Spiel direkt starten. Das hilft nicht auf jedem Gerät; die Anmeldung nicht immer wieder wiederholen. |
| Handheld frontend (e.g. Cocoon) shows the wrong icon | The frontend cached an old icon. Set it with the frontend's "Edit App Artwork", or reinstall the app. |

---

## Building from source

Requirements: JDK 17 and the Android SDK (with build-tools and platform-tools).

```bash
tools/fetch_components.sh           # Wine/Proton, DXVK and Turnip archives (~130 MB, not in git)
./gradlew assembleModernRelease     # app/build/outputs/apk/modern/release/app-modern-release.apk
./gradlew assembleModernDebug       # unminified debug build, faster to iterate on
```

Release builds are signed with `app/keystores/keystore.properties` when it exists (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Otherwise they fall back to the debug key. Builds signed with different keys can't update each other, so switching between them means uninstalling first.

`fetch_components.sh` downloads the three runtime archives from this repo's `components-v1` release and checks them against `tools/components.sha256`. If you already have them, pass a folder instead: `tools/fetch_components.sh /path/to/components`.

---

## Credits and how it works

This project packages other people's work into a single-purpose app. None of it would exist without:

- **[GameNative](https://github.com/utkarshdalal/GameNative)** by Utkarsh Dalal and contributors (GPL-3.0). The Android app, the Wine container management and the X server are all GameNative, based on v1.2.1. GameNative in turn builds on **[Pluvia](https://github.com/oxters168/Pluvia)**, **[Winlator](https://github.com/brunodev85/winlator)**, **[Winlator Cmod](https://github.com/coffincolors/winlator)** and the **[Bionic Vulkan wrapper](https://github.com/leegao/bionic-vulkan-wrapper)**.
- **The WoW Forever RP6 community bundle**, which first got the beta running on a Retroid Pocket 6 in GameNative and supplied the three custom runtime components:
  - **Proton 11 ARM64EC** built from [The412Banner/proton-wine](https://github.com/The412Banner/proton-wine/tree/e5fa703ed7f7329e20d7ede481ab185cf8b1a8b2) with an ARM64 copied-syscall fix and an NLS fallback allocation patch.
  - **DXVK 2.4.1 (aarch64)** built from [doitsujin/dxvk](https://github.com/doitsujin/dxvk/tree/0cf05780abd7250c2cd713b7749cf32180157cf5).
    - **Mesa Turnip (Adreno 740)** built from Mesa [`fe067b17d9`](https://github.com/mirror/mesa/tree/fe067b17d9) with a patch limiting barycentric waits to the current block, which fixes a shader scheduler assertion on Adreno 740.
  - **Mesa Turnip (Adreno 8xx / Snapdragon 8 Elite)** built by **[arusiasotto](https://github.com/arusiasotto/wow-forever-a840)** from **[whitebelyash/mesa-unified](https://github.com/whitebelyash/mesa-unified)** (`turnip/gen8` v32) with the barycentric scheduler fix and ICD exports.
- **[Wine](https://www.winehq.org/)**, **[Proton](https://github.com/ValveSoftware/Proton)**, **[DXVK](https://github.com/doitsujin/dxvk)**, **[Mesa](https://mesa3d.org/)**, **[FEX-Emu](https://github.com/FEX-Emu/FEX)**, **[box64](https://github.com/ptitSeb/box64)** and **[PulseAudio](https://www.freedesktop.org/wiki/Software/PulseAudio/)**.
- **Blizzard Entertainment** for World of Warcraft and its Windows ARM64 client. The app icon and splash art come from Blizzard's official [WoW Forever page](https://worldofwarcraft.blizzard.com/en-us/forever). Blizzard owns them and the World of Warcraft marks.

Full third-party license details are in [`THIRD_PARTY_NOTICES`](THIRD_PARTY_NOTICES).

### What this fork changes from GameNative

GameNative is a general game library with Steam, GOG, Epic, Amazon, EA and Rockstar stores, mod management, VR support and per-game container settings. This fork turns it into a launcher for one pre-configured container:

- **Standalone identity:** package `app.wowforever`, WoW name, icons, banners and splash screen, installable next to GameNative.
- **Direct launch & instant boot:** the app opens to a WoW splash screen (`ui/screen/wow/WoWForeverScreen.kt`) and automatically boots straight into the game once configured. Holding **Start + Select + L2 + R2** or pressing Back on the loading screen cancels boot to return to the setup screen.
- **Pre-configured container:** bionic, Proton 11 ARM64EC, Turnip through the Vulkan wrapper, DXVK 2.4.1 aarch64, WINEESYNC off, all 8 cores, 1920x1080, and `G:` mapped to `/storage/emulated/0/WoW Forever`.
- **Native ARM64 launch:** GameNative wraps every Windows program in `winhandler.exe`, an x86-64 helper that needs x86 emulation. ARM64 executables now launch directly, so the game never goes through FEX, and the working directory is set from the mapped drive.
- **Game file setup:** the launcher installs the client from Blizzard's CDN or upgrades a beta install in place, writes `_forever_/.flavor.info` and a basic `WTF/Config.wtf` if they're missing, forces `gxApi "D3D11"` (so a copied Mac config that says Metal can't break it), and refuses to start without `.build.info`.
- **Package-name fixes:** several paths were hard-coded to `app.gamenative`: the bionic library path rewrite (`WINEMU_HOST_PKG` / `HOST_PKG`), the gamepad shared-memory files, the DXVK state cache and the default drives. The controller path was the reason controllers didn't work.
- **Small robustness fixes:** non-numeric container IDs no longer crash the ID parser, and the bionic redirect library is copied in if it's missing.
- **Keyboard fixes:** GameNative's on-screen keyboard dropped shifted symbols (`@` came through as `2`), because it sent key codes without the character or the Shift key. The fix is in `Keyboard.java` and `IMEInputReceiver.kt`. The keyboard now always goes through the IME receiver, so it appears on the Thor's bottom screen.
- **Battle.net login:** Keystore-encrypted credentials (`ui/screen/wow/BattleNetSignIn.kt`) with three levels (`LoginLevel.kt`): off, fill in (keys typed through the X server into the login window, never submitted; `LoginTyping.kt`, `LoginFill.kt`) and automatic sign-in through the client's native `login.txt`.
- **Native In-App Game Updater (v2.0):** Live version check against Blizzard patch services, direct-from-CDN ARM64 binary and manifest downloads, CASC index synchronization, and atomic `.build.info` updates on-device over Wi-Fi without any PC dependency.
- **Lean runtime & startup:** eliminated continuous background accelerometer polling during gameplay in favor of native OS window management, removed cold-boot bitmap allocations, guarded background performance metric collection loops, and switched DNS to native platform resolution.
- **Removed:** every store backend (Steam and JavaSteam, GOG, Epic, Amazon, EA, Rockstar), library, login, settings, custom game scanner, and downloads screens, ExoPlayer and browser dependencies, `DownloadService`, `ContainerMigrator`, Nexus mod management, the Meta Quest/XR build, PostHog analytics, Play Integrity, the self-updater, the Room database, the notification prompt, extra bundled Box64/FEX/DXVK versions and the legacy (Android 9) build. That's roughly 135k lines of code and about half the APK size.
- **Tooling:** `tools/download_wow_arm64.py` fetches the ARM64 client from Blizzard's CDN, `tools/sync_wow_to_device.sh` handles updates, and `tools/fetch_components.sh` downloads the runtime archives.

## License

GPL-3.0, the same as GameNative. See [`LICENSE`](LICENSE). The bundled runtime components carry their own licenses (LGPL, MIT and others). See `THIRD_PARTY_NOTICES` and the notices inside each component archive.
