# How Urmila decides

Every minute the [Android scorer](../android/Snore.java) turns 48 kHz audio into 16 kHz samples, then 1,200 non-overlapping 50 ms Hann-windowed spectra. It pools power into 16 bands of 500 Hz, takes log power, subtracts each band's median and combines bands into seven overlapping ranges.

Eleven measurements per range capture repetition at breathing periods, short-term continuity, relative loudness, time active and burst count. Four more capture shared rhythm and correlations between bands. The 81 values for this minute, their three-minute means and their three-minute maxima give **243 inputs**. Missing history at startup uses the current minute.

The bundled 400-tree ExtraTrees model learned from one sleeper's paired Pixel and Mac recordings. It contains splits and leaf probabilities. No training recordings or labeled examples ship with it. The phone flags a minute at a mean tree score of 0.4737101727878484 or above. The score is uncalibrated. Quiet rhythmic sounds can qualify.

The [session](../android/Session.java) averages up to 30 seconds of watch X and Z, then rounds atan2(X, −Z) to degrees. Back means strictly above −28° and below +50°. The last sample must be at most five seconds old and the projected mean at least 200 milli-g. A single fresh sample can qualify at startup. The watch reports orientation at the check, not continuous proof of posture throughout that minute.

Three consecutive flagged minutes with back readings qualify. In monitor mode the app counts what would have happened. With nudges enabled it requests a double pulse. The [rule](../android/Snore.java) spaces requests at least 45 minutes apart and caps them at three per session. A continuing bout gets no extra nudge. A pending command can be delivered for ten seconds, with duplicate IDs suppressed by the watch. Restarting clears the cap and cooldown. Manual tests are separate.

## What the numbers mean

These checks are from the original research prototype. The public build changes the watch relay, adds freshness checks and omits recording. It needs its own field evaluation.

### Chest angle

A camera recorded the bed. A visual review assigned posture to stretches using sampled frames. We excluded obscured, awake, empty and unknown stretches and used full, non-overlapping 30-second windows within labeled stretches with at least 25 one-second watch samples. Applying the rounded angle threshold retrospectively gave the following counts.

| Camera label | Watch back | Watch off back |
| --- | ---: | ---: |
| Back | 362 | 0 |
| Side or front | 41 | 1,124 |

1,486 agreements in 1,527 windows (12.725 hours). Back precision was 89.8% and recall was 100% on this subset. Adjacent windows are correlated. The thresholds were chosen with knowledge of these nights. The camera labels are provisional visual judgments and the results do not validate the magnetic mount or generalize to other people.

### Phone sound

For each test night the model trained on other nights. The cutoff maximized F1 on out-of-fold predictions grouped by training night. Each example used the same minute from both microphones. The separate Mac recording was a reference, with no assumption that its microphone was intrinsically better. Listening votes informed the rules. There was no independent human label for every minute.

| Held-out night | Minutes | Both flagged | Phone only | Mac only | F1 |
| --- | ---: | ---: | ---: | ---: | ---: |
| A | 416 | 57 | 23 | 3 | 0.81 |
| B | 422 | 27 | 21 | 12 | 0.62 |
| C | 464 | 8 | 11 | 12 | 0.41 |
| Pooled | 1,302 | 92 | 55 | 27 | 0.69 |

The large variation is why we report all three nights. The exported model was subsequently fit on all six available training nights. These scores describe the training procedure.

### Selected nights in the chart

The chart shows two selected recordings aligned by elapsed time. The Audio row shows Mac flags with nudges off and live phone flags with nudges on. Each bar represents one flagged minute. Movement marks possible noise from motion. The ring supplied estimated sleep stages. Teal tilt indicates −49° through −28°, an ambiguous watch angle. These extra sensors were used for evaluation only.

The Mac flagged 78/455 minutes with nudges off. The phone flagged 10/402 minutes with nudges on. The separate Mac reference flagged 6/425 minutes that second night. Counts include possible awake time and the two detectors are not directly comparable. All four requests were acknowledged. Only one had a Mac flag in the preceding window. The prototype then used two qualifying minutes, a three-minute cooldown, two retries and a cap of ten. These nights differ in posture, coverage and other conditions. The figure is an observation, not an estimate of benefit.

The [positional therapy review](https://pmc.ncbi.nlm.nih.gov/articles/PMC10715547/) concerns positional obstructive sleep apnea. Evidence for [isolated snoring](https://pmc.ncbi.nlm.nih.gov/articles/PMC8195801/) is more limited.

## Try the reference rules

The optional [offline script](../tools/reference.py) analyzes a 1–5 minute mono 48 kHz clip you own. Install FFmpeg and Python with numpy, scipy and soundfile. From the project root run the following command with your own path.

    python3 tools/reference.py clip.wav

Each JSON line reports a 60-second window every 30 seconds. The rules look for repeated bursts 2.5 dB above a rolling background in the 3.5–7.5 kHz band, similar spectra and evidence of movement at 16–24 kHz. End effects can differ from the full-night reference. This tool is optional and runs separately from the Android app.
