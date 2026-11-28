# WoW Forever Touch – WoW Forever on Android touch devices

[Deutsch](README.de.md)

Play **World of Warcraft: Forever** on Snapdragon Android handhelds as a normal Android app. You tap the icon, press Play, and the game runs.

This uses Blizzard's own **Windows ARM64** WoW client, so the game itself runs natively on the phone's CPU. Wine translates the Windows calls, and DXVK plus a patched Turnip Vulkan driver render the game on the Adreno GPU. Nothing is emulated as x86.

## Screenshots

![Launcher](screenshots/launcher-home.jpg)

| Touch layout in game | Ring menu | Launcher settings |
| :---: | :---: | :---: |
| ![Touch layout in game](screenshots/ingame-touch-layout.jpg) | ![Ring menu](screenshots/ingame-ring-menu.jpg) | ![Launcher settings](screenshots/launcher-settings.jpg) |
| **Addons** | **Help & diagnostics** | **What's new** |
| ![Addons](screenshots/launcher-addons.jpg) | ![Help and diagnostics](screenshots/launcher-help.jpg) | ![What's new](screenshots/launcher-whats-new.jpg) |

## What this launcher does
- **You need your own official World of Warcraft account** (Battle.net) with an active game license. The app does not include, share or unlock any game content and does not change anything on the game servers.
- WoW is a Windows game. The launcher sets up a **Windows compatibility environment on Android** (Wine plus graphics translation to Vulkan), so the game's official Windows-on-ARM client runs natively on the phone's ARM CPU. The game files are downloaded from Blizzard by the normal client, using your own login.
- **This Touch edition adds touch controls:** on-screen sticks, rings and buttons that send normal keyboard and mouse input, plus a small in-game addon that resizes and repositions the game's own interface (action bars, minimap, quest tracker, target frame) for a touch screen. Addons like this use the game's official addon interface.
- The game client is not modified, and nothing is injected into it or read from its memory. There is no bot or automation: every action comes from your own tap.
- Your optional saved login stays encrypted on your device only. Depending on the level you choose, the launcher either types it into the game's login screen and you tap Login yourself, or hands it to the game through a short-lived local file so the game signs in by itself. It is never sent anywhere else.
- **Experimental Battle.net way:** if the sign-in inside the game is refused on your device, an extra page sets up the real Battle.net program so you can sign in there once, with a fallback that starts the game through it. See [Battle.net page (experimental)](#battlenet-page-experimental).
- Unofficial fan project, not affiliated with or endorsed by Blizzard Entertainment. Use at your own risk; Blizzard's terms of use apply to your account.

---

## Supported devices

| Device | Status |
| :--- | :--- |
| AYN Thor (Snapdragon 8 Gen 2 / Adreno 740) | Tested, reaches the game world with controller support |
| Retroid Pocket 6 (Snapdragon 8 Gen 2 / Adreno 740) | Tested by the original community setup |
| AYN Odin 2 / Mini (Snapdragon 8 Gen 2) | Expected to work |
| OnePlus 15r (Snapdragon 8 Gen 5 / Adreno 829) | Tested in-world by Nathangarl |
| AYN Odin Portal (Snapdragon 8 Elite / Adreno 830) | Supported via bundled Turnip v32 driver |
| RedMagic 11 Pro (Snapdragon 8 Elite / Adreno 840) | Tested in-world by arusiasotto |
| Poco F7 (Snapdragon 8s Gen 4 / Adreno 825) | Tested by gusebus |
| Samsung Galaxy S23/S24/S25 / Z Fold series | Supported (with automatic Samsung UBWC optimization) |

Requirements:

- Snapdragon 8 series (Adreno 7xx or Adreno 8xx). The app bundles both the Adreno 740 driver and the Turnip v32 driver for Snapdragon 8 Elite / Adreno 8xx, automatically detecting the GPU and applying the optimal driver and environment flags.
- Android 10 or newer, 64-bit.
- About **60 GB** free for the game data (internal storage or SD card), plus about 4 GB of internal storage for the app and its Windows environment.
- Wi-Fi. A computer is optional: it only speeds up the first install by copying the game data over instead of streaming it.

---

## Installation

### 1. Install the app

Download `WoW-Forever-Touch-<version>.apk` from the [latest release](https://github.com/dienstag0815/wow-forever-touch/releases/latest) and install it on your device. The app's package name is `app.wowforever`, so it can sit alongside GameNative or Winlator.

This app and the original WoW Forever app share the package name `app.wowforever` but are signed differently, so Android will not install one while the other is installed. Uninstall the other one first; your game files stay on the device.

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

### Manual install (no extra permissions)
You don't have to let the app update itself. To install or update by hand:
1. Open the **Releases** page of this repository in your phone's browser and download the `.apk` file of the version you want.
2. Tap the downloaded file (it is in *Downloads*). Android asks once whether your browser or file manager may install apps – allow it for that app only.
3. Install. An update keeps your settings; your game files stay in place.
The app never needs the "install apps" permission for this. If you deny it inside the app, the update card offers "Download in browser" instead. Only versions with the same signature can be installed over each other; going back to an older version requires uninstalling first (export a backup before).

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
- **Experimental browser login** (Game files › Automatic login, switch **Browser login (experimental)**, off by default): for accounts whose sign-in inside the game is refused with `BLZ51914400`. With the switch on, press **Play**: Battle.net's own sign-in page opens in a window of the app (you enter email, password, codes and authenticator there; the app does not read what you type), and the game then starts already signed in with a one-time session from Battle.net. The levels above then write no `login.txt` and type nothing. Turn the switch off to go back to them. If a start fails, do not repeat it again and again. **Forget login** also signs out of that page. The helper program for this way is built separately (`tools/build_session_bridge.ps1`); a build without it shows the switch locked ("Not included in this build"). The protocol and the helper are adapted from the upstream project (see `THIRD_PARTY_NOTICES`); details and the device-test checklist are in [tools/wow-session-bridge](tools/wow-session-bridge/ANDROID_TESTING.md).
  - Authenticator codes still have to be entered by hand. The game keeps running when you switch apps, so you can grab a code from an authenticator app on the same device.

---

## Battle.net page (experimental)

**What it is for.** On some devices the sign-in inside the game is refused by the provider's servers (an "Are you a robot?" check, error `BLZ51914400`, often right after entering the authenticator code). For this case the app has an extra page that sets up the real **Battle.net program** under Wine on your device, so you can sign in there. It is an **unofficial workaround**, it is marked experimental in this version, and the provider does not support it: you use it at your own risk. On one test device it helped; that is a single report, not a guarantee, and it may not help on yours.

**Where.** Tap **Set up Battle.net** next to **Play** on the home screen. The page opens in a *Simple* view: one sentence on what to do next, one **Continue** button, the steps with check marks and **Help, it does not work**. Everything else sits behind **Advanced** (closed every time the page opens). On request the page downloads a Wine build, the translator (FEX) and the Battle.net setup program, each from its original publisher (about 100 MB in total, see `THIRD_PARTY_NOTICES`).

**Part A: Sign in once (try this first).** Steps 1 to 4 of the page: load the translator, install Battle.net, set up the setting, sign in. Afterwards the home screen offers **Start directly**: the game starts directly, as before, and you do not need the Battle.net program again. If the sign-in in the Battle.net program is refused too, the app suggests this order:

1. Sign in to the Battle.net app for Android (it also holds your authenticator).
2. Sign in to battle.net in the browser on the same device.
3. Sign in in the Battle.net program inside the app, preferably with the e-mail code. If Battle.net is running on your PC, sign out there first.
4. If that does not help: tap **Install** for the game once in the Battle.net program and cancel after the first few hundred MB. This step is only a guess; nobody has checked that it helps, and it uses storage.
5. Then start the game directly from the home screen. One attempt, do not repeat it.

Steps 1 to 3 helped on the test device; step 4 is a guess.

**Part B: If the direct start is still refused (fallback).** Steps 5 to 7: a copy of the game, the game installed in the Battle.net program, play. This needs about 50 GB of extra storage and starting takes longer. Afterwards you can choose **Start via Battle.net** under **Play**; the choice is only available once part B is set up.

**Please do not sign in again and again.** After a rejection, wait. Repeating the attempt may make it worse.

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
| Sign-in fails with `BLZ51914400` ("Are you a robot?") | The provider refuses the sign-in from this device. Try part A of the [Battle.net page](#battlenet-page-experimental): sign in once in the Battle.net program, then start the game directly. This may not help on every device; do not repeat the sign-in again and again. |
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
