# Urmila contributor notes

- Keep README.md short. Put setup details in docs/setup.md, benchmarks in docs/evidence.md and planned work in docs/release.md.
- The watch sends tilt through PebbleKit JS to the Android loopback relay. Keep messages and keys consistent across pebble/package.json, pebble/src and android/Night.java.
- Keep automatic nudges opt-in. Missing or stale tilt must suppress automatic taps. Test monitoring, manual taps and automatic taps separately.
- Keep recordings, individual logs, personal configuration and signing keys out of Git. Use synthetic fixtures. Never replace the fitted model silently.
- Run ./tests/check.sh and ./android/build.sh with JDK 17, then run pebble build inside pebble/. See docs/setup.md for SDK details.
- Label compiled ports separately from hardware capabilities and overnight validation. Preserve denominators and the distinction between camera tuning and held-out audio results.
