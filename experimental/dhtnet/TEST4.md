# DHTNet test4 (Android ARM64)

Private test build 1.20-dht-test4, versionCode 30. Not a stable release.

Changes: explicitly cache the client/server certificate chains before starting
OpenDHT; record sanitized DHT request, peer answer, ICE and TLS stages in Copy
diagnostics. No certificate checks are disabled and there is no direct fallback.

Validation: exact bridge source compiled for Linux and Android. The Linux client
connected to the existing dnc 0.3.0 server, opened the authenticated channel,
completed SOCKS and received a real Telegram resPQ with the expected nonce.
The diagnostic process used 22.7 MB peak memory and exited normally.
This same-host test does not validate Android Wi-Fi NAT traversal; the reported
phone failure is not yet confirmed fixed. If it persists, Copy diagnostics now
identifies the failing stage. Existing app settings are retained on update.

Builds: Android Actions 47418015405; host Actions 47418015437.
Bridge source commit: 07790c7f6ccd4caa0c16211cc2d1b7190da12863.
