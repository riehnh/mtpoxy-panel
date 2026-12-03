# Ёкси 1.18-tg-game-test4 — private test

Tapping the upper-left header logo opens the bundled «Открыватель банок»
HTML5 game in a separate Android WebView activity. The supplied index.html
is copied byte-for-byte into assets/game/index.html; no external resources
are needed. The game is bundled with aapt -A assets and works offline.

A stable local HTTPS base origin and DOM storage preserve the game's own
localStorage saves and sound preference. File/content access, external network
loads, popup windows and external navigation are disabled. No JavaScript
interface to Android is exposed. Leaving the game requests a save and
suspends Web Audio; returning resumes the WebView. Destroying the game releases
its WebView. The TG WS foreground service continues independently.

Build remains signed with the same certificate; versionCode is 22.
No publication, public update metadata or VPS changes.
