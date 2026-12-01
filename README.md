# Phone

A contacts and dialer app for Android, built with Kotlin and Jetpack Compose (Material 3 / Material You).

It replaces both the system Contacts and Phone apps: it can be set as the default dialer and handles calls end to end. It has **no internet permission**: your contacts and call history never leave the device, except for the backups you choose to write to a folder.

<p align="center">
  <img src="docs/screenshots/recents.png" width="200" alt="Recents">
  <img src="docs/screenshots/contacts.png" width="200" alt="Contacts">
  <img src="docs/screenshots/detail.png" width="200" alt="Contact details">
</p>
<p align="center">
  <img src="docs/screenshots/dialer.png" width="200" alt="Keypad with T9 search">
  <img src="docs/screenshots/incall.png" width="200" alt="Incoming call">
  <img src="docs/screenshots/settings.png" width="200" alt="Settings">
</p>

## Features

### Calls
- Default dialer (`ROLE_DIALER`) with its own `InCallService`.
- Full-screen incoming call over the lock screen, and an ongoing call notification (CallStyle) with a timer.
- Mute, keypad (DTMF), speaker / Bluetooth / earpiece, hold, proximity sensor.
- Call waiting: hold and answer, end and answer, add call, swap, and merge into a conference.
- SIM selection on dual-SIM phones.
- Decline with a quick text reply.
- Missed call notification with call back and message actions.
- Long-press 1 to call voicemail.
- Advertising calls: in Spain, sales calls must come from 400 numbers. Those calls are marked as advertising on the call screen, in notifications, Recents and number details, and can be blocked automatically (contacts still get through). Blocked calls stay in Recents as blocked.

### Keypad and Recents
- T9 search: type `4-2` to find "**Ga**rcía", or part of a number.
- Recents grouped by day, with an All / Missed filter.
- Details screen for numbers that aren't contacts: call, message, add, copy, block, delete history.
- Block and unblock numbers using the system blocked-numbers list.

### Contacts
- Every standard Android contact field: structured name and phonetic name, nickname, organization, phones, emails, postal addresses, IM, websites, SIP, events (birthday with or without year, anniversary…), relations, notes and labels (groups), all with custom labels.
- Photo, favorite, custom ringtone and send-to-voicemail per contact.
- Choose the account when creating a contact (device, Google…).
- Favorites row, fast scroller, and sort/display by first or last name.
- Contacts are shown by the name their account gives them ("Grandma Tere", not only first name and surnames) or, if you like, by their nickname; search finds any of their names.
- vCard 3.0 import, export and sharing. Android-specific fields are kept as vCard extensions, so an export → import round trip loses nothing.

### Automatic backup
Pick a folder, for example one synced with [Syncthing](https://syncthing.net/), and the app writes all your contacts to it as a `.vcf` file:

- about 30 seconds after any contact changes, and once a day;
- one file per day (`contacts-2026-11-08.vcf`), keeping the newest 1, 7, 30 or all of them;
- nothing is written if the contacts didn't change, and an empty contact list never overwrites a backup;
- files are written to a temporary name and renamed when complete, so a sync app never picks up a half-written file.

To restore, use **Settings → Import contacts** and pick the newest file.

### Settings
- Theme: system, light or dark, plus wallpaper (dynamic) colors on Android 12+.
- Keypad tones and vibration.
- English and Spanish, with per-app language selection on Android 13+.

## Install

Download the APK from the [latest release](https://github.com/hostyn/phone/releases/latest) and open it on your phone (Android 8.0 or later). Then open the app, grant the permissions and accept the prompt to make it the default phone app.

Releases are signed with this certificate. You can check it with [AppVerifier](https://github.com/soupslurpr/AppVerifier) or `apksigner verify --print-certs`:

```
dev.hostyn.phone
EC:D6:BD:FC:52:58:65:A9:B5:C3:00:A7:60:5F:9F:E3:B6:B7:70:F2:84:50:16:C6:63:8D:06:B8:F0:C5:64:36
```

## Building

Requirements: JDK 17 and the Android SDK.

```bash
./gradlew installDebug         # build and install a debug build on a connected device
./gradlew assembleRelease      # unsigned release build, minified with R8
```

To make a signed release, run `scripts/release.sh`. It builds the release, signs it with the key in `~/keystores/phone-release.p12` (or the path you pass as the first argument), asking for the password, and writes `dist/phone-<version>.apk`.

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Android Telecom (`InCallService`, `CallScreeningService`, `TelecomManager`), `ContactsContract`, `CallLog`, `BlockedNumberContract`
- WorkManager for the automatic backup, Storage Access Framework for the backup folder
- [ez-vcard](https://github.com/mangstadt/ez-vcard) for vCard parsing and writing
- [Coil](https://coil-kt.github.io/coil/) for contact photos

## Project structure

```
app/src/main/java/dev/hostyn/phone/
├── call/        InCallService, call state, in-call UI and notifications
├── data/        Contacts, call log, blocking, settings, vCard and backup
└── ui/          Compose screens: home, recents, contacts, detail, edit,
                 dialer, number details, blocked numbers, settings
```

## License

Copyright (C) 2026 Rubén Martínez Hostyn

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See [LICENSE](LICENSE) for the full text.
