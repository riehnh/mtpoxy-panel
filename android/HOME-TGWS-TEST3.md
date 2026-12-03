# Ёкси 1.18-tg-test3 — private test, no publication

- Removed the experimental ByeDPI card from the home screen.
- Kept «Ещё халява» with the working TG WS engine and unchanged native libraries.
- The card has two independent buttons: «Запуск» / «Стоп», and «Настройки».
- The settings button opens the existing TG WS menu, including diagnostics.
- Home and settings share saved port, pool, CF/Worker domains, HTTP preference
  and persistent secret. Updating test2 preserves the existing Telegram link.
- Service broadcasts update the card after home Start/Stop, notification Stop,
  settings actions, reconnect or failure. Start is disabled during transitions;
  after Stop a short settling interval lets the old native process terminate.
- First home Start offers adding the local proxy to Telegram if that link has
  not previously been confirmed from the card. Telegram still confirms it.
- Querying a running service no longer changes it from START_STICKY to
  START_NOT_STICKY.

No GitHub pushes, VPS changes or public update metadata changes. Signed with
the same local app certificate as test2; versionCode is 21.
See TGWS-TEST.md for native component sources, licensing and network limits.
