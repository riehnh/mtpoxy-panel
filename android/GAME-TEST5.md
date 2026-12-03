# Ёкси 1.18-tg-game-test5 — private fix

Fixes the game error reported on a real device in test4. WebView's
loadDataWithBaseURL created an internal data: main-document request; the
offline interceptor returned 403 for it. Now WebView loads the virtual
HTTPS entry directly with loadUrl. The interceptor serves that entry
from APK assets and denies all other requests. Network loading is not
blocked globally before interception. The local response additionally
sets a CSP disallowing external connections/resources.

Game bytes and save origin are unchanged; game/source integrity, entry
routing and rejection of data/file/content/external requests are checked.
No device/emulator execution is claimed for this fix. The game, native
TG WS core, configuration and saved secrets are otherwise unchanged.
VersionCode 23; same signing certificate; no publication or VPS changes.
