# Ёкси 1.18-dpi-tg-test2 — private test

No GitHub publication, VPS deployment or stable update metadata change.

## DPI

«Халявка по меньше» retains the loopback SOCKS5 + ByeDPI service and expands
to 20 presets. They are strategies of the same engine, not 20 unrelated
technologies. Existing indices 0–5 are unchanged, preserving saved settings.
Some options apply only to TLS/HTTP traffic; they need not affect Telegram's
raw MTProto transport. Availability is operator-dependent.

## Telegram

«Ещё халява» starts EwenLoy/ByeByeDPI-x-tg v2.0.10's actual Rust
`libtgwsproxy.so`, not a substitute engine, via its C API and JNA 5.14.0.
Loopback-only MTProto listener, default port 1082, persistent random secret,
TLS/Cloudflare routing, optional custom CF and Worker domains, connection
pool, stop/reconnect, statistics, and reconnect on default network changes.
Cloudflare domains are refreshed by the native engine. The native engine
can try HTTP/80 as well as TLS/443; the UI explains the metadata exposure.

«Проверить Telegram» sends encrypted req_pq_multi through the local listener
and verifies the resPQ constructor and echoed random nonce for DC1/DC2/DC4.
Listener readiness is displayed separately from end-to-end availability.

TG WS supports ARM64 and ARMv7, matching upstream's published core binaries.
The DPI mode also supports x86_64. This is not a system VPN; root is not needed.
UDP calls and whitelist bypass are not guaranteed. Stop one local mode and
select the other proxy in Telegram when comparing them on the same network.

## Build and source

JDK + Android SDK 35, then:

```powershell
./prepare-dpi.ps1
./prepare-tgws.ps1
./build.ps1 -Sdk PATH
```

TG WS APK SHA256:
`bbdf55cb136ed8e35c9127974f7193bf206a09bb3fe4c3ab8b52d6a0a46cc19f`.
JNA 5.14.0 AAR SHA256:
`81a8b9afc65f9d6b205338c25908af8de0ff8411a00985104c9d83fffdfab380`.

The combined private test app is distributed under GPLv3-or-later with the
corresponding source archive. Original component license notices remain.
`third_party/` contains GPLv3, upstream NOTICE, MIT and JNA license texts.
The source bundle includes this Android integration, the upstream v2.0.10
source snapshot, the pinned ByeDPI core source and the pinned reusable
ByeDPI wrapper source. No private signing keys, credentials or build caches.

Checks: Java compilation, D8 conversion, APK signature, exact upstream library
checksums, C/JNI entry points, ELF alignment, configuration tests and local
encrypted protocol round-trip tests. Actual Android-device/mobile-network
execution remains for the user's test; no emulator result is claimed.
