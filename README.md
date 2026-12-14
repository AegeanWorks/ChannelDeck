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
app/
  smartphone/   phone and tablet app (com.m3u.smartphone)
  tv/           Android TV app (com.m3u.tv)
business/       feature ViewModels and UI state
core/foundation shared UI, theme, and utilities
data/           Room database, repositories, parsers, player, codec packs
extension/      extension API, runtime, and Android transport
parser/         M3U and Xtream parsers (included build)
native-packs/   external codec pack snapshots
i18n/           localized strings
lint/           custom lint rules
testing/        mock server, device benchmarks, reference extension
```

## Cold-Start Quick Reference

- Build phone release: `./gradlew :app:smartphone:assembleRelease`
- Build TV release: `./gradlew :app:tv:assembleRelease`
- Unit tests: `./gradlew test`
- APK output: `app/*/build/outputs/apk/release/`
- Channel ordering follows playlist order; channels are shown numbered (`1 of N`) so a ranked list such as TIAK ratings stays in the order it was authored.
- TV remote key handling lives in `app/tv` and `data/src/main/java/com/m3u/data/tv`.
- `P+` / `P-` (`CHANNEL_UP` / `CHANNEL_DOWN`, plus `PAGE_UP` / `PAGE_DOWN` and the media next/previous keys) zap to the next or previous channel inside the selected playlist while the player is open.
- In the player, typing digits (`0`-`9` or numpad) opens a channel-number overlay and jumps to that position after a short pause.
- Holding `OK`/`DPAD_CENTER` on a channel card adds or removes it from favorites; a short press still plays it.
- Player controls fade out after a few seconds; any key brings them back, and `Back` always closes the player.

## Development

From this workspace:

- `scripts\dev-install-tv.cmd [device]` builds the TV flavor and updates the installed ChannelDeck TV app in place (same signing key, data preserved).
- `scripts\dev-install-phone.cmd [device]` builds and installs the phone flavor.
- `local.properties` points Gradle at the local Android SDK; build/caches are regenerated on demand.

## Build

Release APKs are written to `app/*/build/outputs/apk/release/`; published copies live in `dist/`
(`ChannelDeck-1.0.2-tv.apk`, `ChannelDeck-1.15.2-phone.apk`).

## Extensions

- [Extension documentation (English)](docs/extensions/README.md)
- [插件文档（简体中文）](docs/extensions/README.zh-CN.md)

## License

ChannelDeck is licensed under the [GNU General Public License v3.0](LICENSE). It is a derivative of M3UAndroid; upstream copyright and license notices are preserved. See [NOTICE](NOTICE).
