# Release checklist

## Before sharing a first build

- Install both packages on spare hardware. Check monitor mode after a fresh install. Test a manual buzz and confirm one acknowledgement per tap.
- Try back, both sides and front in each mount. Check a disconnected watch suppresses automatic taps. Test with screen locked, after reconnecting, and after stopping. Check microphone release, battery and heat overnight.
- Replace the illustrated screens with real idle and monitoring screenshots from a staged awake session. For example, with the app visible run `adb exec-out screencap -p > screen.png` outside this repository. Crop notifications, review all pixels and remove personal details before including any images.
- Review the aggregate figure and model for the intended release. Fitted weights are derived from private data and carry no formal privacy guarantee. No participant recordings, private logs, public dataset archives, signing keys or personal configuration belong in a release.
- Build from a clean checkout and use a dedicated release key. Review the Pebble SDK and companion distribution requirements. Review the local relay before wider distribution.
- Evaluate on other sleepers with consent. Track false nudges per night, missed sustained bouts, sleep interruptions and watch coverage. Compare quiet and enabled nights in randomized order.

## Optional phone-only mode

Keep the existing bedside mode as default. Add a separate, explicitly selected sound-only mode with Android vibration permission and a manual pulse test. Reuse the detector, cooldown and cap. Never fall back to it automatically when watch data disappears. A pocket changes the sound the phone hears. Evaluate fabric noise, heat, battery and whether the wearer feels the pulse before considering overnight use. Do not charge a pocketed phone. This feature is unimplemented.

## Bring Urmila to another watch

Start with the [Pebble relay](../pebble/src/pkjs/index.js). Send one-second tilt averages to the phone, play a double pulse for each new command ID and acknowledge it. Test off-wrist operation with the phone locked. Include your watch model, firmware, angle readings on your back and sides, and overnight battery use in your pull request. Leave out personal recordings.
