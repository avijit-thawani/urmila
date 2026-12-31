# Build and install

You need an Android 10+ phone, a paired Pebble 2 Duo and a computer. The commands assume macOS or Linux and run from the project root. No private recordings, training environment or API keys are needed.

## Phone

Install JDK 17, Android SDK Platform 35, Build Tools 35.0.0, platform-tools and zip. Set JAVA_HOME to the JDK and ANDROID_HOME to the SDK. Put the JDK bin directory and platform-tools on PATH. Enable USB debugging on your phone, connect it and approve your computer.

    ./tests/check.sh
    ./android/build.sh
    adb install -r android/build/urmila.apk

The build creates a local development key and password under android/build. Keep both for updates. Never publish it or use this debug key for a store release. The application ID is org.urmila.nudge.

## Watch

Use the [Pebble developer tools](https://developer.repebble.com/) with the flint SDK. This project was built with pebble-tool 5.5.1 and SDK 4.44.

    cd pebble
    pebble build

Transfer build/pebble.pbw to your Android phone and open it with the Pebble companion. Allow local network access for the on-phone relay. Open Urmila on the watch and keep it open. Back exits the watch app. The watch microphone is unused.

Follow the [awake checks](#try-it-while-awake). If the angle is missing, check pairing, the open watch app and companion permissions. Check that the watch's X and Z readings change when tilted. Wait for a full minute for the first sound result. Stop from the Android app. Monitoring ends after ten hours, or earlier if reported battery is at most 25%, battery temperature reaches 40°C, thermal status is severe or required power readings are unavailable. Keep the phone clear of bedding.

## Privacy

The Android app uses microphone access and a foreground service with a wake lock. The Internet permission lets the Pebble companion send one-second tilt averages and acknowledgements to 127.0.0.1 on port 48719. This repository's code makes no external network requests. The third-party companion has its own policies.

The relay is local and unauthenticated. Other software on the same phone could spoof readings or see a pending command. Use this as a personal prototype on a trusted phone. The server has no audio endpoint. Session counts disappear when the app process ends. Stop and inspect the summary before starting a new session.

## Try it while awake

1. **Attach the watch.** Remove its straps. Keep the face flat against your upper chest, with the top edge toward your head. Check the orientation below.
2. **Start quietly.** Open Urmila on the watch and phone. Leave nudges unchecked, tap **Start night** and grant microphone access. Keep the phone uncovered on a bedside table.
3. **Check three positions.** Lie on your back, then each side for at least 30 seconds each. Look for **Back** near 0° and **Off back** on both sides. Flip or reposition the watch if needed. Repeat after changing shirts. If it keeps getting a side wrong, leave nudges off.
4. **Test the tap.** Tap **Test watch buzz** and check that you feel it and the confirmation count increases. This manual test works even in monitor mode.
5. **Choose your mode.** Try a quiet night first. To enable automatic taps, stop the session, check **Nudge when snoring on back**, then start again. Read the summary before closing the app.

<img src="preview.png" width="650" alt="Illustrated phone screens showing idle and monitor-only modes">

*Interface previews with example numbers. Device screenshots are pending.*

### Two mounts that worked for me

- **Buttoned breast pocket.** Slip the watch body into a snug pocket and button it shut. Check that it cannot spin or fall out when you turn over.
- **Any tee.** Put the watch body in a tiny clear **zip-top bag** (also called a resealable poly bag or grip-seal bag). Attach a magnetic name-badge holder's flat plate to the outside of the bag with 3M double-sided mounting tape or suitable adhesive. Let it bond, seal the bag and sandwich the shirt between the plate and the magnetic backing. Keep glue off the watch and away from skin. Tug-test it and remove it if anything comes loose.

The shirt can shift under a blanket. The magnetic setup changed my angles enough to miss a long run of suspected snoring. Check the fit every time. Keep loose parts away from children. **If you have an implanted medical device, avoid this chest mount** and follow [FDA guidance on magnets and smartwatches](https://www.fda.gov/radiation-emitting-products/cell-phones/magnets-cell-phones-and-smart-watches-may-affect-pacemakers-and-other-implanted-medical-devices).
