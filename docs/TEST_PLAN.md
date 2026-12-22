# Verification plan

Do not declare synchronization complete until each test passes on the actual phone and PC.

1. Start recording from Samsung Camera → OBS starts.
2. Stop Samsung Camera recording → OBS stops.
3. Start OBS recording → Samsung Camera starts.
4. Stop OBS recording → Samsung Camera stops.
5. Repeat each test after reconnecting Wi-Fi.
6. Confirm a single action does not cause repeated start/stop commands.
7. Measure phone and OBS start/stop timestamps from logs; report the measured gap, not a claim of frame-perfect sync.

Record for each test: pass/fail, observed phone state, OBS state, operation ID, and timestamp.
