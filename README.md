<div align="center">

# ChannelDeck

**An Android TV-first IPTV player focused on ordered channel lists, remote channel switching, and direct list editing.**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)

</div>

---

ChannelDeck is a GPL-3.0 fork of [M3UAndroid](https://github.com/oxyroid/M3UAndroid), focused on a TV-first channel experience: ordered lineups, remote channel switching, and direct list editing. Maintained by [AegeanWorks](https://github.com/AegeanWorks).

## What's Inside

```text
ChannelDeck/
├── README.md
├── .aikit/ <- project memory: project, guidelines, decisions, ledger, map
├── .claude/
├── .github/
├── .gitattributes
├── .gitignore
├── .gitmodules
├── .idea/
├── AGENTS.md
├── app/
│   ├── AGENTS.md
│   ├── smartphone/ <- phone and tablet app (com.m3u.smartphone)
│   └── tv/ <- Android TV app (com.m3u.tv)
├── assets/ <- brand logo and social preview sources
├── baselineprofile/
├── build.gradle.kts
├── business/ <- feature ViewModels and UI state
├── compose_compiler_config.conf
├── core/ <- shared UI, theme, contracts, and utilities
├── data/ <- Room database, repositories, parsers, player
├── docs/
├── extension/ <- extension API, runtime, and Android transport
├── fastlane/
├── gradle/ <- version catalog and wrapper
├── gradle.properties
├── gradlew
├── gradlew.bat
├── i18n/ <- localized strings
├── jitpack.yml
├── LICENSE
├── lint/ <- custom lint rules
├── lint.xml
├── native-load-gradle-plugin
├── native-load.yml
├── native-packs/ <- external codec pack snapshots
├── NOTICE
├── parser/ <- M3U and Xtream parsers (included build)
├── play_store_512.png
├── renovate.json
├── samples/
├── scripts/ <- dev-install helpers for TV and phone builds
├── settings.gradle.kts
└── testing/ <- mock server, device benchmarks, reference extension```

## Cold-Start Quick Reference

- **Runtime Prerequisites**: JDK 17 or newer; Android SDK with platform 37 and build-tools (installed through Android Studio or `sdkmanager`); Android platform-tools `adb` for device installs. Gradle 9.3.1, AGP 9.1.1, and Kotlin 2.4.10 are resolved automatically through the wrapper and version catalog.
- **Canonical Regression Shield Gate**:
  ```bash
  ./gradlew test
  ```
- Build phone release: `./gradlew :app:smartphone:assembleRelease`
- Build TV release: `./gradlew :app:tv:assembleRelease`
- APK output: `app/*/build/outputs/apk/release/`
- Channel ordering follows playlist order; channels are shown numbered (`1 of N`) so a ranked list such as TIAK ratings stays in the order it was authored.
- TV remote key handling lives in `app/tv` and `data/src/main/java/com/m3u/data/tv`.
- `P+` / Up (`CHANNEL_UP` / `PAGE_UP` / media previous) moves toward channel 1 (the previous entry in the selected playlist) while the player is open; `P-` / Down (`CHANNEL_DOWN` / `PAGE_DOWN` / media next) moves toward channel 2, 3, ... (the next entry).
- In the player, typing digits (`0`-`9` or numpad) opens a channel-number overlay and jumps to that position after a short pause.
- Holding `OK`/`DPAD_CENTER` on a channel card adds or removes it from favorites; a short press still plays it.
- Player controls fade out after a few seconds; any key brings them back, and `Back` closes the channel-list panel when open and otherwise always closes the player.
- The player has a channel-list button that opens a side panel over the video, pre-scrolled to the current channel; select one to zap and close the panel. Toggle it under Settings -> Provider -> "Channel list in player".
- Home's "Now on deck" section switches between a horizontal channel row and a vertical list, and Library/Favorites switch between grid and list layouts, from toggles next to each header.
- Settings includes a Language section with System default, English, and Türkçe on TV (and an Appearance -> Language row on phone); the choice persists and applies app-wide.

## Development

From this workspace:

- `scripts\dev-install-tv.cmd [device]` builds the TV flavor and updates the installed ChannelDeck TV app in place (same signing key, data preserved).
- `scripts\dev-install-phone.cmd [device]` builds and installs the phone flavor.
- `local.properties` points Gradle at the local Android SDK; build/caches are regenerated on demand.

## Build

Release APKs are written to `app/*/build/outputs/apk/release/`; published copies live in `dist/`
(`ChannelDeck-1.15.7-tv.apk`, `ChannelDeck-1.15.7-phone.apk`). Both flavors share versionName
`1.15.7` (versionCode 151) and the same ChannelDeck launcher branding. Stream/playlist HTTP keeps
strict certificate validation first and retries with a permissive TLS client only when certificate
validation fails, matching IPTV provider compatibility.

Release signing: provide a private keystore via `keystore.properties` at the repository root
(`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) or the environment variables
`CHANNELDECK_KEYSTORE_FILE`, `CHANNELDECK_KEYSTORE_PASSWORD`, `CHANNELDECK_KEY_ALIAS`,
`CHANNELDECK_KEY_PASSWORD` (the file path is relative to the repository root). When no release
keystore is configured, local release builds fall back to the debug key.

## Extensions

- [Extension documentation (English)](docs/extensions/README.md)
- [插件文档（简体中文）](docs/extensions/README.zh-CN.md)

## License

ChannelDeck is licensed under the [GNU General Public License v3.0](LICENSE). It is a derivative of M3UAndroid; upstream copyright and license notices are preserved. See [NOTICE](NOTICE).
