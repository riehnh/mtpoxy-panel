# Last Shift / Последняя смена — game test7

Private APK 1.20-game-test7, versionCode 33. No stable publication.

The game is rebuilt around a new pure state engine, responsive DOM interface,
SVG illustrations, Web Animations, sound feedback, and a bounded fixed-step
physics scene. Existing narrative, 44 collectible entries, tier pools, shop
and skill balances are retained as content tables. Build the offline HTML with
`python build-game.py` from game-src/{template.html,content.js,engine.js,ui.js}.

Main app: full-width mode cards with large labels and inline TG WS start/stop
and settings. DHTNet primary action is now Запустить маршрут. Открыть Telegram
is shown when ready, replacing the ambiguous inactive grey connect button.

Interaction: tap the can, manually collect the revealed fish, then sell.
Auto never collects a revealed fish. Drag/drop collisions are cosmetic and
cannot issue rewards. First discoveries and rare catches get a reveal screen.
The physics scene has at most 18 objects and a capped 120 Hz fixed timestep.
Reduced-motion preferences disable presentation animations. Sound/haptics
can be switched off independently. Vibration also respects system haptic prefs;
its only Android bridge method accepts three bounded feedback patterns.

Save migration reads the old sardoinky_clone_v6 key and writes exclusively to
new yoxy-last-shift-v2. Money, skills, collection, current can and reserve persist.
The old save is never deleted, including a confirmed new game. No user save
is bundled in the APK. Endings and all five original story chapters remain.

Validation: game engine invariants, old-save migration, manual catch gating,
idempotent sale/collection, auto switch, ending requirements, finite bounded
physics/drag, isolated offline asset policy, signed APK, 15 panel/release tests.
Android emulator: title, story, can purchase/tapping, discovery and collection.
Phone testing is still needed for actual vibration strength and frame pacing.
