# Changes to WoW Forever Touch

One section per version, newest on top. Format: `## <Version> – <Date>`, followed by `### New`, `### Improved` and `### Fixed` with
bullet points in plain language. The launcher reads this file (copy in `app/src/main/assets/CHANGELOG.md`) and shows it as the change list;
when an update is offered, the text for the new versions comes from the update feed. German readers get
`CHANGELOG.de.md` when the app language is German.

## 2.3.3-touch9.43 – 28.11.2026

### New
- Experimental browser login (Game files, Automatic login: switch "Browser login (experimental)"), off by default. You sign in on the Battle.net page in a window of the app, with codes and authenticator there, and the game then starts already signed in. It is meant for accounts whose sign-in in the game is refused with BLZ51914400. If a start fails, do not repeat it again and again
- With the switch on, the levels "Fill in" and "Sign in automatically" write no login file and type nothing, because there is no password field to fill. With the switch off everything works as before
- "Forget login" now also signs out of the Battle.net page of the browser login, so another account can sign in at the next start. A saved password stays on the device until you forget it; the page says so
- In a build without the helper program the switch is shown locked ("Not included in this build"); nothing is started then
- The browser login never runs in the Battle.net lab

## 2.3.3-touch9.42 – 28.11.2026

### Fixed
- Questie can be installed from the addon list again. The list said "The archive contains the unexpected folder 'QuestieTrace'" and refused it
- Addons may bring extra folders along, for example a second folder next to the main one with its own .toc file. Such folders belong to that addon and are removed with it; a folder that belongs to another addon in the list is still refused
- Your own .zip files are refused when they contain a folder of an addon from the list, and the message says that this addon is installed from the list

## 2.3.3-touch9.41 – 17.11.2026

### New
- Battle.net page (Advanced, Technology): new switch "Close Battle.net after the game has started", off by default. When on, Battle.net is closed once, 60 seconds after the game window has appeared; the update agent and the game stay. If the connection drops afterwards, turn it off
- Battle.net page: every test run now also measures, every 5 seconds, how much processor time and memory Battle.net, the update agent and the game use, before the game window, with it open and after Battle.net was closed; the numbers are in the test report

### Improved
- Battle.net page: new switch "Adjust Battle.net settings", on by default. Before each test start, two entries in the existing Battle.net settings file of the test area are set (hardware acceleration off, launcher stays open when the game starts); nothing else is changed, nothing is created, and a backup copy is made once
- Battle.net page: the step "Play" now says that starting through Battle.net takes about 2 minutes on a phone until the game window appears (experience of another user)

## 2.3.3-touch9.40 – 16.11.2026

### Improved
- Battle.net page: the download list now links each package to the place where its publisher offers it, in a fixed version; the short notes beside each package are shorter and clearer
- Project page: the README and the license notes now describe the experimental Battle.net way and the packages it downloads on request

## 2.3.3-touch9.39 – 15.11.2026

### Improved
- Battle.net page, "Simple" view, step "Sign in": new order in five steps for the case that the sign-in in the game is refused (Battle.net app on Android, browser, Battle.net program with e-mail code, then "Install" once if needed, then start the game directly once)

## 2.3.3-touch9.38 – 15.11.2026

### Improved
- Start: the game now starts directly by default; sign in once in the Battle.net program and the game starts directly afterwards (as before, quick, with autostart)
- Start: the choice under "Play" reads "Start directly" and "Start via Battle.net" (small note "fallback"); the mark "recommended" and the warning when switching to "Start directly" are gone
- Start: "Start via Battle.net" can only be picked once part B of the guide is set up; otherwise the guide opens at part B and says what is missing
- Home screen: while the one-time sign-in is not marked as done, a quiet tip says to sign in to Battle.net once if the sign-in in the game is refused
- Battle.net page, "Simple" view: the guide now has two parts – "Part A: Sign in once" (steps 1 to 4, afterwards "Start the game directly") and, folded away, "Part B: If the direct start is refused" (steps 5 to 7: game copy, game installed in Battle.net, play via Battle.net; needs about 50 GB extra)
- Home screen: the button next to "Play" is now called "Set up Battle.net"

## 2.3.3-touch9.37 – 15.11.2026

### Improved
- Settings: the page now starts with "Simple" – game (region, resolution, frame rate, graphics, game folder) and start and updates (autostart, updates) are always in view
- Settings: everything else sits behind a new row "Advanced" (controls, voice control, icons, app, help, game settings in the game); it is closed every time you open the page
- Voice control: "Umlauts as real characters" and "Recognition log" are now switches instead of a button; your saved choice stays as it was

## 2.3.3-touch9.36 – 15.11.2026

### Fixed
- Crash "The app has crashed" fixed that could happen while a Windows program closed a window (simultaneous access to shared image memory)

## 2.3.3-touch9.35 – 15.11.2026

### New
- Home screen: a small button "Battle.net launcher" right next to "Play" opens the Battle.net page, where you set up and start the launcher; it replaces the "Set up" entry under the start choice
- Battle.net page: a new "Simple" view with one sentence on what to do next, one "Continue" button, the seven steps with check marks (tap a step to see its button) and "Help, it does not work"
- Battle.net page: a new row "Advanced" with five groups (Troubleshooting, Sign-in, Game folder and space, Technical, Development); it is closed every time the page opens, and a switch "Always open Advanced" keeps it open

### Improved
- Battle.net page: everything that used to be a long list of cards now sits in the five groups of "Advanced"; every action is still there, only buttons that did the same thing twice were merged (installer, setting for signing in, copy of the game, status line)
- Battle.net page: all yes/no choices are switches; "Reset all settings" now asks first
- Battle.net page: plain wording in the "Simple" view; technical terms only appear under "Advanced", each with a short explanation

## 2.3.3-touch9.34 – 15.11.2026

### New
- Home screen: under "Play" you choose whether the game starts "via Battle.net" (recommended) or "directly"; the button shows the chosen way in a small second line
- If you have already set up the Battle.net way it is preselected; everyone else keeps starting directly until they choose themselves
- If something is still missing for the start via Battle.net, "Play" opens the guide and says in one sentence what is missing instead of starting
- Switching to "Start directly" asks first: the provider rejects the direct sign-in on some devices (error BLZ51914400); use it only after starting via Battle.net has worked at least once
- With "Start via Battle.net" chosen, nothing starts by itself when the app opens; the countdown applies to the direct start only
- Guide, step "Sign in": a tip from experience about the authenticator and signing in with the e-mail code in the first runs
- The lab report notes the start mode and where the start came from
- Home screen: next to the start choice there is a "Set up" entry that opens the Battle.net page
- Help page: a new row "Battle.net: guide and settings" opens the Battle.net page directly, without seven taps on the version line

## 2.3.3-touch9.33 – 15.11.2026

### New
- Test area: new switch "Sign-in buttons" (off by default; turning it on asks first) adds the buttons "E-mail" and "Password" to the key bar when Battle.net is started
- Test area: one tap on such a button types exactly one value of the login saved in the game area into the field you tapped before; nothing is sent with Enter or Tab, and nothing is repeated
- Test area: the buttons are greyed out if no login is saved, and a value with characters that cannot be typed is not sent at all
- Test area: the lab report notes whether the buttons were on and each tap with the number of characters, never the value itself

## 2.3.3-touch9.32 – 15.11.2026

### New
- Test area: step-by-step guide at the top of the page, with the state of each step and what that state is based on
- Test area: one "Continue" button runs the next step
- Test area: "Check setup" tests the installation without starting anything; the result goes into the next lab report
- Test area: a line about the last run (duration, how it ended, whether the launcher or the game window was seen)

## 2.3.3-touch9.31 – 15.11.2026

### New
- Test area: a new "Sign-in setup" button at the top of the test page sets bundled Wine, FEX, stage 4 and "game copy off" in one step; it needs the FEX package and loads nothing by itself
- Test area: short hints on signing in: do not retry again and again, the app never types your credentials, and what to do if the first sign-in window is drawn wrongly (marked as experience)
- Test area: if the launcher shows no window for over a minute or shows an error window, the key bar shows a notice with "Restart launcher"; it ends the run cleanly and the test page then offers "Start again" (nothing restarts by itself)
- Test area: the lab report names the sign-in setup and lists the launcher state changes and a restart you asked for

### Improved
- Test area: clearer texts when a package is rejected, a download fails or a start cannot be prepared

## 2.3.3-touch9.30 – 15.11.2026

### New
- Test area: a new "Game" button in the key bar switches on the game controls (touch gestures and on-screen buttons as in the game area); it is off by default, so the launcher is operated as before
- Test area: the game controls switch on by themselves when the game window has the focus and off again when it is gone
- Test area: before a start with the game copy, the game settings and the addon are set up in the copy (never in the original game folder)
- Test area: the lab report says whether the game controls were on and what was set up in the copy

## 2.3.3-touch9.29 – 15.11.2026

### Improved
- Test area: the game copy now sits in a folder named World of Warcraft on drive K:, so the launcher can install over it; an existing copy is moved, not copied again
- Test area: refreshing the copy keeps files the launcher added
- Test area: the lab report lists the files in the copy and what changed during a run

## 2.3.3-touch9.28 – 15.11.2026

### New
- Test area: make a copy of the game folder for the test area; the original folder is never attached
- Test area: switch "Use game copy" attaches the finished copy as drive K:
- Test area: the original game folder is checked before and after every run; the lab report states whether it is unchanged

### Improved
- Test area: a start is refused if any drive of the test area would contain the original game folder

## 2.3.3-touch9.27 – 15.11.2026

### Improved
- Test area: the lab report now records the state of the launcher's update helper during a run
- Test area: the lab report includes more of the helper's own log files
- Test area: error windows are listed in the window section of the lab report

## 2.3.3-touch9.26 – 15.11.2026

### New
- Test area: "Windows" button lists the open windows and brings one to the front
- Test area: the page shows which Wine package and translator the next start uses
- Test area: stability stages for the translator; FEX is the recommended choice once its package is installed
- Test area: crash counter and a list of the last runs

### Improved
- Test area: an already installed package is reported as installed instead of failing
- Test area: hint for signing in when the first sign-in window is drawn incompletely

## 2.3.3-touch9.25 – 15.11.2026

### New
- Test area: key bar with Esc, Tab, Enter, Backspace and arrow keys
- Test area: "Text" button sends typed text to the window as key presses; nothing is stored
- Test area: the lab report shows whether key presses reached the window
- Test area: optional window settings for keyboard focus

## 2.3.3-touch9.24 – 15.11.2026

### Fixed
- Test area: "Start Battle.net" works after the installation (programs in folders with spaces)

## 2.3.3-touch9.23 – 15.11.2026

### Improved
- Test area: programs now start directly, the same way the game starts
- Test area: new step test that checks drive, translator and installer in one run and adds the result to the lab report
- Test area: Wine messages for errors, program starts and library loading are recorded by default
- Test area: saved sign-in details are never typed into a test-area window
- Test area: after a run the app returns to the test-area page

## 2.3.3-touch9.22 – 15.11.2026

### Fixed
- Test area: the installer now starts

## 2.3.3-touch9.21 – 15.11.2026

### New
- Experimental test area for a new login route (hidden, for testers)

## 2.3.3-touch9.20 – 15.11.2026

### Fixed
- The error report now shows when a login is rejected after the authenticator code

## 2.3.3-touch9.19 – 14.11.2026

### Fixed
- Messages from “Report a problem” now stay in the app language after folding, unfolding or rotating the device.

## 2.3.3-touch9.18 – 14.11.2026

### New
- Help › Report a problem: two more buttons for the zip, “Show in Downloads” and “Save as…”.

### Improved
- Report a problem: the messages follow the language chosen in the app, and the dialogs use the app's colours.

## 2.3.3-touch9.17 – 14.11.2026

### Improved
- Help › Report a problem: the app no longer jumps away on its own. After “Create report” a dialog “Report ready” shows the three steps (zip in Downloads, open the report page, paste the summary and attach the zip) with the buttons Open in browser, Open in app and Share zip. The card on the Help page stays.
- The title of a report is always in English.

## 2.3.3-touch9.16 – 14.11.2026

### New
- Help › Report a problem: a card “Report ready” stays on the Help page (file name, “in Downloads”, time) until you close it or make a new report. Buttons: Open report page, Open in browser, Share zip, Copy summary.
- The report dialog now says what to do: paste the short summary from the clipboard if the text field is empty and attach the zip from Downloads, or use “Open in browser” if the app cannot attach a file.
- Report: `anmeldung.txt` shows more harmless login fields (platform, language, region, SSO), the step at which a login failed and the realm result.

### Improved
- Report: network addresses (IPv4 and IPv6) are blacked out in every file of the report.
- Report: an older game folder after a reinstall is no longer counted as “traces”; the report shows both dates and the difference.

## 2.3.3-touch9.15 – 14.11.2026

### New
- Help › Report a problem: one tap builds the report, saves the zip to Downloads, copies a short summary and opens a new report page in your browser (nothing is sent automatically; the page is public, you attach the zip yourself).
- Four optional questions in that dialog (did the login ever work, another app used before, authenticator, logged in elsewhere); the answers go into the short summary of the report.
- The error report now has a short summary (`kurz.txt`), the recent login attempts read from the game's `Connection.log` (`anmeldung.txt`) and a small journal of the last game starts (`anmeldejournal.txt`: login level, network type, how the game ended, attempts per start; never e-mail, password or addresses).
- The error report also shows a timeline of the installation and whether other launcher apps for this game are installed (yes/no only).

## 2.3.3-touch9.14 – 12.11.2026

### New
- New login level "Fill in" (Game files › Automatic login): the app types email and password into the login window and you tap Login yourself. Adds a "Fill in login" button on the login screen and a "Fill in, do not submit" row in the side menu. "What to type": email and password, or the password only (for "Remember Account").
- The levels are now Off, Fill in and Sign in automatically (as before, through `login.txt`; Battle.net may ask for the authenticator at every login this way). If you already saved a login you stay on "Sign in automatically"; newly saved data starts on "Fill in".
- Switching to "Off" asks before it deletes the saved login.

## 2.3.3-touch9.13 – 12.11.2026

### New
- The Windows ID now also survives a reinstall of the app: it is kept as a copy in the game folder and taken over again at the first start (only from the same device model; a copy from another model is listed under "Earlier IDs"). The backup can be switched off in Help and Diagnostics, which deletes the copy.

### Improved
- The Windows ID is now protected across app updates: a damaged ID file is repaired field by field instead of replaced, a second copy restores it if it is lost, and saving is safe against interruptions. Help and Diagnostics shows "ID unchanged" or a warning for each update and also measures values Wine creates itself in the prefix (short IDs only, never the values).

## 2.3.3-touch9.12 – 12.11.2026

### New
- Help & Diagnostics shows the Windows identity the game reports as a short fingerprint, with a history of every change (new install, save failed, values differ inside the Windows part).
- You can view the identity values, create a new identity after a confirmation that explains the consequences (at most once per 24 hours), and go back to one of up to five earlier identities.
- A "system view" is recorded at each game start (network type, network interfaces, private DNS mode, processor cores, game folder type) as fingerprints only, so you can see what changes between two starts.

### Fixed
- If the identity could not be saved, a new one was created at every start without any notice. It now stays the same while the app runs, and a warning is shown.

## 2.3.3-touch9.11 – 12.11.2026

### New
- Player menu: for a player in your group, "Leave group" replaces "Invite".

### Improved
- Voice input: when the speech service cannot be reached, the app retries up to twice after a short pause before showing the message.

## 2.3.3-touch9.10 – 12.11.2026

### Improved
- The chat filter now has three levels (Off, Low, High). The new default "Low" hides only noise (experience, reputation, professions, money, trade, services); system, loot and achievement messages as well as General and Looking for Group stay visible. "High" is the previous behaviour. If you had the filter on, you are moved to "Low".

## 2.3.3-touch9.9 – 12.11.2026

### Fixed
- "Invite" in the player menu closed the game: its key contained Alt+F4. Invite and the raid window now use other keys, and no key of the app contains Alt+F4 any more.

## 2.3.3-touch9.8 – 11.11.2026

### New
- Hold a finger on a quest in the quest log or the quest tracker: a menu offers to link it in chat, share it with your group, track or untrack it, and "More ..." for the game's own quest menu.

### Fixed
- Voice input tries once more by itself when the speech service cannot be reached; if that fails too, the message now ends with the error number.

## 2.3.3-touch9.7 – 11.11.2026

### New
- Switching between touch layouts no longer turns the touchscreen switch back on or resets your gestures.
- The launcher shows the name of your chosen layout (for example "Touch · Raid") instead of "Touch (My layout)".
- German README now fully explains the launcher in German at the top.

## 2.3.3-touch9.6 – 11.11.2026

### New
- Testers can pick an older version: Settings → Start and updates → Update source → Tester → "Show versions" lists all releases (newest first, installed one marked). A newer one is a normal update. For an older one the app saves a backup and the old app file to Downloads, then asks you to uninstall; afterwards you install the file and the app offers to import the backup.
- Update without giving the app file or install rights: "Download in browser" opens the APK (or, for tester and private sources, the release page where you sign in). The APK lands in Downloads; tap it to install and Android asks by itself. The app now asks for the install permission only when you tap "Install".

## 2.3.3-touch9.5 – 11.11.2026

### Improved
- Settings: every action is now a real button (gold = main action, outlined = other, red outline = dangerous); values you can change look like input fields, plain values like the version stay quiet text.
- Settings: expandable parts have an arrow and sit in a lighter, indented area; each group is a card with its own heading and more space between groups.
- Update source: pick Official, Tester (code) or Own server on three cards; the active source is shown as a chip. Tester mode shows only its status with "Test connection" and "End tester mode".

## 2.3.3-touch9.4 – 11.11.2026

### New
- Default layout with everything in place: top row ESC, keyboard, Menu, book centred at the edge; target frame next to the player; quest tracker right below the map; tooltip bottom left.
- WoW-style buttons (dark fill, bronze edge, serif font) are now the default, also after a fresh install and backup import.
- Settings > Start and updates has an "Update source" row (Official, Own or Tester with server).

### Improved
- The Battle.net login no longer appears at start. It is optional only, under Settings > Game files > "Automatic login (optional)"; the data stays encrypted on the device.

### Fixed
- The voice button showed "Speech recognition error 13". If the language pack is missing the app retries online, starts the download and shows a clear message.

## 2.3.3-touch9.3 – 11.11.2026

### New
- Standard layout: on first start "Touch (Standard)" is active – two sticks with a key ring, ESC, keyboard and menu at the top. You can create your own layout instead.
- The addon can arrange the WoW interface to fit the standard layout ("Touch Forever" layout, toggle with /tf layout).
- The side menu's Controls tab lets you pick the layout at the top and save the current one as a new layout. When you edit a template in the editor, the app asks whether to keep the changes as your own layout. Rarely used entries moved to "More".
- The backup now also saves the touchscreen switch, gestures, mouse off, gyro, screen effects, FPS limit, the performance display and the chosen own layout.
- If Android refuses an update because of a different signature, the update card now explains that the app has to be reinstalled.
- Settings → Updates → "Update source". Testers can fetch updates from their own Gitea or GitHub repository (private ones too, with an access token), include pre-releases and test the connection; "Back to official" restores the default.

### Improved
- ESC, keyboard and menu in "Touch (WoW complete)" now sit at the top instead of the lower left.
- Backups are now named with date, time to the second and a short device tag, for example `wow-forever-touch-backup-2026-11-11_14-05-09_a1b2c3.zip`. Older backups can still be imported.
- The default layout "Touch (Standard)" is now the layout built on the device; the WoW windows (action bars, chat, unit frames, quest tracker, micro menu, bags) are placed to match it.

### Fixed
- Editor: joysticks and their key rings are shown and editable even while shooter mode is on.
- After installing a second time over the first, new players still get the touch layout with ESC, keyboard and menu.
- The keyboard button closes the keyboard again when it is open. Ring fields with a WoW action that has no key in WoW (e.g. action bars 2 to 8) now show dimmed instead of missing.
- Action bars 2 to 5 now work on touch buttons and rings without your own WoW key bindings: the addon puts fixed replacement keys on them while you have no key of your own.
- After a reinstall and a backup import the game screen looks like before; shooter mode is off by default for WoW (no hidden sticks, no "Enable Mouse" button at the top).
- Shooter button hidden for WoW

## 2.3.3-touch9.2 – 10.11.2026

### New
- Crash screen: if the app crashes, it shows the error report on screen with “Copy” and “Share”, so you can send it to us.

### Improved
- New name “WoW Forever Touch – Launcher” and a new app icon: the WoW Forever emblem with a gauntlet and a “Touch” tag.

### Fixed
- After a reinstall or a switch from another launcher the app closed right away on its first start when the game folder was already there.

## 2.3.3-touch9.1 – 10.11.2026

### New
- Backup: Settings › App › Backup saves your layouts and settings to a file and restores them – for example before a reinstall. Login data and the device ID are deliberately left out.

## 2.3.3-touch9.0 – 10.11.2026

### New
- New name: WoW Forever Touch – runs on the Galaxy Fold just as well as on other tablets and phones.
- Own app icon (a gauntlet that taps), matching notification icon, banner and wallpaper.
- Updates now come from the project's GitHub releases.
- The app is signed with a new key. Uninstall once and install again; after that, updates arrive on their own again.

## 2.3.3-fold8.34 – 11.11.2026

### New
- Standard layout: on first start "Touch (Standard)" is active – two sticks with a key ring, ESC, keyboard and menu at the top. You can create your own layout instead.
- The addon can arrange the WoW interface to fit the standard layout ("Touch Forever" layout, toggle with /tf layout).

### Improved
- ESC, keyboard and menu in "Touch (WoW complete)" now sit at the top instead of the lower left.

### Fixed
- Editor: joysticks and their key rings are shown and editable even while shooter mode is on.
- After installing a second time over the first, new players still get the touch layout with ESC, keyboard and menu.

## 2.3.3-fold8.33 – 10.11.2026

### Fixed
- After a reinstall the app closed right away on its first start when the game folder of the old installation was still there.

## 2.3.3-fold8.32 – 10.11.2026

### New
- Crash screen: if the app crashes, it shows the error report on screen with “Copy” and “Share”, so you can send it to us.

### Improved
- New app icon: the WoW Forever emblem with a gauntlet and a “Touch” tag, brighter and easy to spot on the home screen.

### Fixed
- The graphics detection on first start can no longer close the app.

## 2.3.3-fold8.31 – 10.11.2026

### New
- Backup: Settings › App › Backup saves your layouts and settings to a file and restores them – for example before a reinstall. Login data and the device ID are deliberately left out.

## 2.3.3-fold8.30 – 10.11.2026

### Improved
- The editor now shows WoW action, menu and standard button names in the app language (key picker, “Current”, radial menu presets, button texts). Saved layouts stay untouched, and so do names you typed yourself.
- In English the “Keyboard” button now reads “Keys” and the WoW menu button “Panels”, so nothing gets cut off.

## 2.3.3-fold8.29 – 10.11.2026

### Improved
- Calmer colours across the launcher: antique gold instead of bright yellow gold for titles, lines and the “New” badge, muted wine red instead of signal red for the “Play” button, less glow and softer shadows. All text stays easy to read.

## 2.3.3-fold8.28 – 10.11.2026

### Improved
- Settings regrouped by meaning instead of by space: Game, Start and updates, Controls in the game, App, Help. Rows that jump to another page now read “Open ›”; the error report starts directly; version and client build sit as a quiet footer under “Start and updates”. “Manage addons” is gone – use the “Addons” tile on the home screen.

## 2.3.3-fold8.27 – 11.11.2026

### New
- The app now runs in English – the default on every phone. Choose German in Settings under “More › Language / Sprache”; it applies right away and is remembered.
- The in-game addon (TouchForever) also speaks English or German, following the app language – regardless of the game client's language. Addon build 8.
- Launcher, side menu, start check, dialogs, voice control, cooldowns and the layout editor are fully translated.

### Improved
- What's new: the newest version uses the free card height for whole points instead of cutting them off after three lines; small cards stay small.
- The arrow at the top right of the cards is now a real icon.
- Settings: cards rearranged, no scrolling in portrait. The former “Language” row for voice input is now called “Voice control”.
- Privacy: cloud backup and device transfer of app data are excluded; the error report additionally masks the account folder and your own device ID; voice input prefers on-device recognition.

### Fixed
- With an Arabic, Persian, Hindi or Thai system language the game's Windows ID was regenerated on every start. It now stays stable.
- The subtitle of the “Controls” tile no longer wraps to two lines on the outer display.

## 2.3.3-fold8.26 – 11.11.2026

### New
- The home screen now has a "Check for updates" button. You don't have to restart the app or open a menu for it. When expanded it sits at the top right next to the status indicator, when collapsed it is an icon at the bottom right of the footer.
- The button shows what is going on: "Checking ..." (while searching, it can't be triggered twice), "Up to date (Version ...)", "Install update ..." or, if something is wrong, "No connection" with a tap to try again. Results stay on the button for a few seconds, then it shows "Check for updates" again. If an update is already ready, it appears on the button right away, and a tap installs it.

### Improved
- The pages behind the tiles (Settings, Controls, Add-ons, Game files, What's new, Help & diagnostics and About) are now overviews made of cards that use the whole screen on the unfolded Fold and need no scrolling: three columns in landscape, two in portrait. Each card shows only the essentials, for example region, resolution and frame rate right there to switch, or for add-ons status, install and the "Active" switch.
- Everything else opens with a tap on the card (arrow at the top right) into a detail view across the whole page, where you can also scroll: setting descriptions and badges, the list of your own add-ons, the full change lists, the license texts. The Back key or gesture closes the detail view first, then the page. No feature was removed.
- On the outer display the cards stand in one column below each other, as before with scrolling.
- On the "What's new" page the newest version is shown large with New, Improved and Fixed side by side, with the two previous versions briefly next to it; "All changes" opens the full list.

### Fixed
- The minimap now really sits in the top right corner. Until now it stayed about 55 to 65 units away from the edge on the Fold, because the automatic push did not even start at such a large distance. If the minimap is still at the game's default position, it is always moved into the corner (2 units gap), no matter how large the distance was before. A custom position from HUD edit mode is left untouched.
- The square minimap now fills the yellow frame of HUD edit mode at the top and right without empty space. If you drag the frame into the corner, the minimap also sits in the corner. Empty space remains only at the left and bottom of the frame. Saving and reloading change nothing here.
- Under "Show minimap layout" (or in chat with "/tf minimap info") it now shows whether and why the minimap was moved, and how far it is from the edge afterwards.

## 2.3.3-fold8.25 – 11.11.2026

### New
- The "Add-ons" page now has the section "Custom add-ons". You can have a custom add-on installed from a link (GitHub page, WoWInterface page or a direct .zip link) or choose a downloaded .zip file ("From file"). Pasting from the clipboard works with one tap.
- Before installing, the launcher shows what is in the package: the add-on folders it found, with title, version and interface number. If the interface number does not match WoW Forever, it says "Maybe for another WoW version"; you can still install it. Nothing is written until you tap "Install".
- If the folder already exists, the launcher asks whether to replace it and keeps the old version as "<folder>_bak". The checked add-ons (Questie & Co.) and our TouchForever are never overwritten.
- Each custom add-on is listed with its version and source, can be switched on and off, and removed. For GitHub sources there is "Check for update" and "Update". Changes take effect from the next game start.
- CurseForge and Wago do not allow direct downloads. If you paste such a link, the launcher explains this, opens the page in the browser on request, and you then choose the downloaded .zip via "From file".

### Improved
- The home screen is easier to read: titles and lines of the hero and tiles now sit on a dark bar at the bottom edge that fades upward, so they stay legible on every image. The titles are much larger and bolder (hero 40 to 48, tiles 20 to 23), the lines below them brighter and larger (15 to 16), and nothing is smaller than 13.
- The large main image is centered: it fills the space and crops so the figure stays in the middle instead of being cut off at the edge. This applies to the five WoW images and the bundled images, also when collapsed.
- The home screen is calmer: instead of ornate double frames, each tile has a thin, subtle gold line with rounded corners, the card images are slightly darkened and desaturated, and the gaps between the tiles are a bit larger.
- Header and footer are easier to read (subtitle and footer at least 13 to 14, brighter). On the Settings, Help, What's new, About and Add-ons pages, row titles, descriptions and badges are larger and brighter, without changing the layout.

## 2.3.3-fold8.24 – 11.11.2026

### New
- In the editor, every stick (and every trackpad) on the "Behavior" page now has a "Sensitivity" slider. It shows the value that applies to exactly this stick (movement or camera, depending on the assignment) and takes effect immediately for all sticks of this kind. With key or mouse assignments it is greyed out and says that it only applies to gamepad stick assignments. The same value is also in Side menu › Controls › Sticks.
- The side menu in the game is tidier: the "Controls" tab now has collapsible groups – Layout (always open), Sticks, Tap and hold, Click wheel, Swipe, Touch elements and Other input modes. Only one group is open at a time; the menu remembers the one you last opened. When collapsed, each group shows its values on one line, for example "Movement 1.25 · Camera 1.0".
- Everything for controls can now be set in the game and takes effect immediately: 2-finger right-click, click wheel on/off, hold time, double-tap window, the five directions of the click wheel (a tap opens a selection list), "Swipe scrolls lists" including its speed, and "Reset layout to default" (with a confirmation).
- In the "Game" tab, under "Icons and cooldowns", there is the switch "Also global cooldown".

### Improved
- In the add-on (/tf, "Touch" page), the switch "Swipe scrolls lists" is gone. In its place there is a note that you set swipe and touch in Side menu › Controls. The add-on now always reports scrollable lists; only the app decides whether a swipe scrolls. A switch that was turned off in the add-on earlier no longer silently disables swiping.
- The launcher is tidier: what also exists in the game no longer appears twice in the settings. The tile is now called "Controls" and shows the control mode plus a note where to adjust the details in the game (Side menu › Controls).
- If you still want to change the game settings in the launcher, you will find the line "Change game settings here …" at the very bottom of the "Controls" page. After a confirmation, sticks, hiding, appearance, click wheel, layout reset, recognition language and cooldowns expand.
- The rows in the side menu are compact: short title on the left, value on the right; values use "-" and "+" instead of "Title: value" over two lines. Choices such as "Context menu on hold" or "Appearance" are buttons side by side.
- A value set in the game (hold time, double tap, click wheel, 2-finger right-click) is kept at the next start; the "Gestures" gear and the launcher also show the same value.
- The side menu reads its values fresh each time it opens, for example the stick sensitivity when it was changed in the touch editor.

### Fixed
- The official WoW images on the home screen no longer show a white, jagged edge.

## 2.3.3-fold8.23 – 11.11.2026

### New
- The launcher now ships with its own images (fantasy paintings, castles, mountains, caves from free sources): six large images for the home screen that change at every start, and one each for the tiles. So it looks good even without a network. Who painted or photographed them is listed under "About" at "Images".

## 2.3.3-fold8.22 – 11.11.2026

### New
- The launcher's home screen now fits the screen without scrolling, both expanded and collapsed. Header, "Play", tiles and footer share the height; only on very small windows does the page still scroll.
- Headings, the wordmark, tile titles and the "Play" button are now set in the Cinzel typeface (SIL Open Font License 1.1, the license text is under "About").
- The launcher shows pictures: the newest screenshot of your own from the Screenshots folder of your game is shown large on the home screen. If there is none, it shows official WoW artwork that it loads once from the network into app storage (a different one of the five images at every start), and zone maps on the tiles. Without a network, the drawn art remains.
- Two new switches under Settings › Start and updates: "Show my own screenshots in the launcher" and "Real WoW images in the launcher" (both on, both "Here only"). Off means: no images of this kind; for the WoW images nothing is loaded and no storage is used.
- Under Settings › "Start and updates" there is the switch "Install updates automatically" (off at first). When it is on, the launcher downloads a new version in the background and installs it while it is open and the game is not starting or running. Before that, the note "Installing update" with "Cancel" appears for 5 seconds.

### Improved
- Header, status pill, footer and spacing are more compact; the footer is one line.
- The subpages (Settings, Help, Game files and others) are set more densely: smaller line heights and spacing, so much more fits on one screen.
- On the first update after a manual installation, Android asks again; the note now says clearly: from the next update on, without asking.

## 2.3.3-fold8.21 – 10.11.2026

### New
- The launcher now looks like a fantasy game: warm stone and leather instead of navy blue, gold frames with small ornaments in the corners, gold headings in capitals and a red "Play" button with a gold edge. The status pill is a gem, the images are in gold and violet. Everything is drawn by hand; no third-party images or fonts are included.
- On the settings page every row shows where it can be changed: "Here only · from next start" takes effect only at the next game start, "Also in game" names the place, for example "Side menu > Controls". A line at the top explains the badges.
- On the page "Help and diagnostics" there is a new entry "What can I change in the game?" with everything that exists only in the game (side menu, touch editor, add-on options, WoW's own options).

### Improved
- Tappable areas on the home screen are now at least 48 dp high; the text has good readable contrast on all areas.
- Tiles light up gold when pressed; the large button gets brighter when pressed.

## 2.3.3-fold8.20 – 10.11.2026

### New
- New home screen as a tile layout: "Play" large on the left (or what is required beforehand: allow file access, install, update), six tiles on the right – Touch layout, Add-ons, Settings, Game files, What's new and Help and diagnostics. Each tile names its state in the second line and opens its own page with "Back". Collapsed, Play is at the top and the tiles in two columns below.
- At the top right, a status pill shows whether the game is ready (green), something is missing or an update is needed (yellow), something is running (blue), or there is a problem (red). A tap on it opens "Help and diagnostics".
- New pages: "Game files" (status, install or update, choose folder or find an existing copy, change or forget the Battle.net sign-in), "What's new" (the change list), "Help and diagnostics" (readiness list, error report) and "About" (version, license, source code, note that the app is unofficial and contains no game files).
- Footer with app version, licenses, source code and the note "unofficial". Names and images are provisional and will be replaced later.

### Improved
- A launcher update appears as a narrow strip with "Details" and "Install" instead of a large card; the changes for it are on the "What's new" page.
- The long change list and the large readiness list no longer fill the home screen. The Play button is always immediately visible.
- The "Touch layout" tile jumps to the controls settings.

## 2.3.3-fold8.19 – 10.11.2026

### Improved
- Key bar: when you switch to "Custom", the bar starts with a clearly different preset – Enter, Space, Tab, Escape and Backspace – so you can see straight away that the selection was applied. Custom entries you already created remain unchanged.
- Unassigned buttons are completely invisible in the game and let touches pass through. In the editor they stay visible with a faint "+".

## 2.3.3-fold8.18 – 10.11.2026

### New
- In the editor, the top of each element's sheet shows the "Button type" with picture and name (key, D-pad, key bar, stick, trackpad, dynamic sticks, scroll wheel). A tap switches the element; position and size stay.
- When adding, there is the "Key bar" as its own entry; in the sheet it is now also called that and no longer "Elongated button".
- "Entries" page of the key bar: at the top it says "Visible in the bar". There you directly see and change how many of the entries the bar shows at once. If you choose "Custom", the sheet jumps straight to the entries.

### Improved
- Minimap at the edge, fully in the corner: the map is no longer enlarged (that had covered the bag bar, coordinates and quest tracker); instead it is moved only once into the top right corner, leaving a small gap. The game previously held it back with its edge margin; that margin is now open.
- Edit mode and the minimap no longer work against each other: on opening, the map no longer jumps, and you can drag it into the corner yourself there. The add-on only intervenes once after logging in, after closing edit mode and when switching, and no longer keeps pushing it back.
- Bag bar "Backpack + ammo": the bar (frame and background) is now only as long as the visible buttons and sits right-aligned directly under the minimap (below it with "XP bar under the minimap"), without covering coordinates and quest tracker. If the bar is somewhere else in edit mode, it stays there.
- `/tf minimap info` additionally shows the rectangle of the map and cluster, the distance to the picture edge, the clamp distances, anchors, the width of the bag bar and the anchors saved in edit mode, so that you can measure on the device.

### Fixed
- Key bar with custom entries: a bar with fewer than four visible keys now grows when you add an entry, instead of staying at two keys.
- A new, unassigned button no longer shows the text "NONE". In the editor it carries a faint "+"; in the game it stays without text.

## 2.3.3-fold8.17 – 10.11.2026

### New
- Minimap at the edge: the map moves into the top right corner up to a small gap, and becomes slightly larger in the process; its bottom edge stays where it was. This makes it look more finished, and nothing below has to shift. In edit mode the game's default applies again; a custom position far from the corner is left untouched. Under Add-on options > Minimap there is the switch "Minimap at the edge" (also `/tf minimap corner on|off`).
- Chat buttons instead of a fixed chat bar: language, send (Enter), keyboard, switch channel and cancel are now ordinary buttons that you can move, enlarge and style in the editor like all others (style Current, F, G). You find them under "WoW action" > "Chat buttons" when assigning. The fixed bar under the chat and the switch "Chat bar" in the language settings are removed.
- In the editor, every button has the section "Visibility" and the setting "Show": Always, When chat is visible or When the chat line is open. In the editor you see every button.
- "Pin to chat window": the button keeps its distance to a chosen corner of the chat window and moves with it when you move or enlarge the chat. The distance is re-measured when moving in the editor; if the game does not report the chat window, the button stays where you put it.
- Every element has "When windows are open": Automatic (as before, according to the setting), Always visible (stays even with "All except ESC/keyboard") or Hide (disappears as soon as a larger window is open). The last escape or keyboard button always stays visible, so you cannot lock yourself out; the editor points this out. The chat buttons are set to "Always visible".
- The standard profile "Touch (WoW)" comes with two chat buttons (language and send), pinned to the top right corner of the chat window. Your own profiles that were already edited remain unchanged; you add the buttons there yourself in the editor.

### Improved
- Bag bar in three stages: "Full", "Backpack + ammo" (default) and "Off". In the default only the backpack with the number of free slots and, where present, the quiver or ammo pouch stay visible; the other bag slots are hidden. Selectable under Add-on options > Minimap (also `/tf bags full|pack|off`). If you had hidden or shown the bar in fold8.16, you get the new default.

## 2.3.3-fold8.16 – 10.11.2026

### New
- Radial menus open toward the middle of the screen: if the button sits at the top edge, the arc opens downward, at the left edge to the right, at the right edge to the left, and diagonally in the corners. The middle stays on the button; the menu is only shifted when it does not fit the screen in any direction. This applies to all radial menus, including the context menu.
- In the editor, every radial-menu button has the setting "Opens to": Automatic, Up, Down, Left or Right. A fixed direction applies, unless it would run off the screen: then the menu takes the next direction that fits. Old profiles stay on Automatic.
- Chat bar: directly at the chat window there is now a row of large buttons. It needs no keyboard: microphone (voice), Enter, keyboard, switch channel and cancel. When the input field is closed it shows only microphone and Enter to open; when it is open, the other buttons are added. If you have linked an item, you speak the rest and the line is sent with one tap. Under Settings > Language there is the switch "Chat bar".
- The chat window is aligned flush to the left edge when it is close to it, also after editing in the HUD editor. In the game there is more under Chat: "Keep chat flush left" and the button "Dock chat left now".
- The bag bar under the minimap is now hidden. You still open the bags with the key, the self menu or the WoW menu. In the add-on options (Minimap) it can be shown again.

### Improved
- The click wheel and the preview images in the editor now look the same as the other radial menus (ring segments in the selected style). Assignment and hit areas of the click wheel stay as they were.
- The center "Cancel" of the radial menu is opaque: the label of the button below no longer shows through.
- Update in the launcher: the bar shows real progress and ends visibly with "Update done" and a full bar, instead of running endlessly at "App restarting …".

### Fixed
- The world map (also maximized) no longer sticks out at the right edge of the screen: it is scaled down so that it fits completely on the screen and the X is visible. Can be turned off in the add-on options under Touch.

## 2.3.3-fold8.15 – 10.11.2026

### New
- All radial menus now look the same as the stick ring: real ring segments in the selected style (Current, F, G) instead of single tiles or pie slices. This applies to the context menu, the "WoW menu" and the radial menus of your buttons.
- Everywhere the same arc: 270 degrees upward, a piece at the bottom stays free. The assignment and order of the radial menus stay the same; the fields only spread along the arc, and with more than eight fields a second ring is added outside.
- Hold your own character and the self menu opens: bags, character, spellbook, talents and map.
- Hold another player and a mini menu appears: inside whisper by voice, whisper by keyboard, invite, follow, trade and wave; outside add friend, inspect, helpful spells in range and "More …". "More …" opens the game's player menu as before.
- Empty fields of the stick ring and radial menus are hidden in the game and cannot be tapped: fields without an assignment, and fields whose action-bar slot is currently empty. In the editor all fields stay visible (empty ones dashed) so that you can assign them.

### Improved
- The icons in the radial menus are slightly smaller, the name sits small below. The field under the finger lights up and shows its full name next to it.

## 2.3.3-fold8.14 – 10.11.2026

### New
- Change list in the launcher: when an update is offered, you see all changes since your version, large and sorted into New, Improved and Fixed.
- The list stays visible while the update downloads and installs, so you can read it at your leisure.
- After an update the launcher shows "New in this version" once, with a button "Got it".
- Under Settings > Updates there is the entry "Changes" with the complete list.
- The context menu is now a circle around your finger: the entries lie in an arc at the top, a piece at the bottom stays free so the hand covers nothing. The important ones (attacks, use) are inside and at the top; more than eight entries go onto a second ring outside.
- Hold another player and the game's own menu opens (whisper, invite, trade, inspect, follow, focus and more), just like a right-click on their portrait.
- The entries show icons instead of text: spells with their icon from the game, attack, loot, skin, talk to, select target, move, discard and the others with drawn icons and the name small below. If a picture is missing, the name is shown.
- In the bags, every item has "Use" (for equipment "Equip", at a vendor "Sell") as a real right-click.

### Improved
- The menu avoids covering the target window and tooltip where possible and moves inward at the screen edge. Only if the finger would otherwise lie on a tile does the arc turn, as little as necessary.
- The spell lists now contain only spells that can be cast on another unit.
- The command /tf context in the game now also shows whether a unit is attackable, how equipping was detected and what the game's menu did.

### Fixed
- Yellow (neutral) enemies that can be attacked showed "Talk to". Everything attackable now gets the attack menu; "Talk to" appears only for vendors, quest givers and similar.
- For players, spells such as Track Hidden, Find Treasure and Stoneform were in the menu.
- For a cape in the bags, "Equip" was missing.

## 2.3.3-fold8.13 – 10.11.2026

### New
- Context menu on hold: if you hold a unit (player, NPC, living or dead enemy), suitable actions are offered, attacks sorted by range.
- The context menu also works on items in bags, bank and equipment. "Discard" asks yes or no first.

### Improved
- The TouchForever add-on now recognizes what you are pressing (unit, bag, bank, equipment).

## 2.3.3-fold8.12 – 09.11.2026

### New
- Touch buttons show symbols instead of large text (Space, Tab, Shift, Enter, arrows, mouse). The text adapts to the button size.

### Improved
- The touch editor has calmer colors (slate and bronze) and is more clearly structured.

### Fixed
- Labels of buttons in the editor are now displayed reliably.
- Several errors in the touch editor fixed.

## 2.3.3-fold8.11 – 09.11.2026

### New
- Key bar "Custom": you set the entries yourself, assign them like the ring buttons, and sort them by grip or arrow.
- Two more bar styles (F and G) for the key bar.

## 2.3.3-fold8.10 – 09.11.2026

### New
- Style switch for the touch elements: "Current", "F" or "G" for comparing on the device.
- Contrast slider and idle timer: after a pause the touch elements become more subtle.

## 2.3.3-fold8.9 – 09.11.2026

### New
- Swipe in lists: vertical swipes in lists and windows of the game scroll like the mouse wheel.
- Progress bar when installing a launcher update.

## 2.3.3-fold8.8 – 09.11.2026

### New
- Scroll wheel: the speed can be set (with presets).
- On the stick there is a second, outer ring with buttons.
- In the side menu, "Add-on settings" opens the add-on's settings window without tapping.

### Improved
- Square minimap: zone name, day-and-night indicator and search sit neatly in the corners, the zoom buttons are larger.
- The add-on's settings window is organized into seven clear pages.
- The chat window ends flush with the screen edge.
- Touch elements make way for an open window already at 10 percent overlap.

### Fixed
- The scroll speed of a mouse-wheel element could not be changed in the editor.

## 2.3.3-fold8.7 – 09.11.2026

### Fixed
- The add-on was not up to date in versions fold8.2 to fold8.6. Now the current version is always shipped and checked before publishing.
- The game interface is no longer reloaded by itself.
- Touch elements are hidden behind an open world map.
