# Urmila

Free, open-source snoring detection and gentle nudges with your phone and smartwatch.

![Illustration of a strapless Pebble mounted on a T-shirt in a zip-top bag beside a phone running Urmila](docs/setup.png)

Your phone listens for snoring. Your watch checks whether you’re on your back. When both persist for three minutes, two gentle taps remind you to roll over.

[Get started](docs/setup.md) · [How it works](docs/evidence.md) · [Free and open source](LICENSE)

## From wrist to shirt
Slip the strapless watch into a buttoned breast pocket or [clip it to any tee](docs/setup.md#two-mounts-that-worked-for-me) with a tiny zip-top bag and a magnetic badge holder. Leave your phone by the bed.

## Two nights in my test setup
![Posture, movement, sleep stages and audio detections over time. The Mac flagged 78 minutes with nudges off. The phone flagged 10 minutes with four confirmed nudges.](docs/nights-78-10.png)

The Mac flagged 78 minutes on the first night. The phone flagged 10 on the second and sent four nudges. The two detectors differ.

The watch agreed with camera labels **97.3%** of the time over 12.7 hours used for tuning. The snoring detector scored **0.69 F1** against a separate bedside mic across three held-out nights. [See the results](docs/evidence.md).

## Does your watch have the hardware?

| Watch | Accelerometer | Vibration | Optional mic |
| --- | :---: | :---: | :---: |
| [**Pebble 2 Duo**](https://developer.repebble.com/guides/tools-and-resources/hardware-information/) | ✅ | ✅ | ✅ |
| [Google Pixel Watch 3](https://store.google.com/us/magazine/google_pixel_watch_compare) | ✅ | ✅ | ✅ |
| [Samsung Galaxy Watch7](https://www.samsung.com/uk/business/watches/galaxy-watch/galaxy-watch7-44mm-green-bluetooth-sm-l310nzgaeua/) | ✅ | ✅ | ✅ |
| [Garmin Venu 3](https://support.garmin.com/en-PH/?faq=ptBS8yOfwm8P4D2N728As7) | ✅ | ✅ | ✅ |
| [Amazfit Balance Ultra](https://us.amazfit.com/collections/all-around/products/balance-ultra) | ✅ | ✅ | ✅ |
| [Apple Watch Series 10](https://support.apple.com/en-gb/121202) | ✅ | ✅ | ✅ |
| [Bangle.js 2](https://www.espruino.com/Bangle.js2) | ✅ | ✅ | ❌ |

*Built for Pebble 2 Duo + Android 10+. iOS pending. Want to bring Urmila to your watch? [Contribute a port](docs/release.md#bring-urmila-to-another-watch).*

## How it compares
| Option | Cost | Detects snoring | Tracks pose | Nudges | Quiet back sleep | Data & control |
| --- | --- | :---: | :---: | :---: | :---: | --- |
| **Urmila** | **Free** with your phone + Pebble | ✅ | ✅ | ✅ | ✅ | ✅ **Open source · local processing** |
| [SnoreCoach](https://www.snorecoach.com/pages/faqs) | [$98](https://www.snorecoach.com/products/buy-snorecoach-today) clip | ✅ | ✅ | ✅ | ✅ | ❌ SnoreTrack app |
| [SnoreLab](https://apps.apple.com/us/app/snorelab-record-your-snoring/id529443604) | ~$10/mo¹ | ✅ | ❌ | ❌ | ✅ | ❌ [Full audio · selected clip exports](https://www.snorelab.com/faq) |
| [Anti-snore ball](https://www.amazon.com/dp/B0DP68C7YV) or [side-sleeping pillow](https://www.nitetronic.com/products/nitetronic-z10-side-sleeping-anti-snore-pillow) | ~$26–$99 | ❌ | ❌ | Passive pressure | ❌ | ❌ No data |

¹ $9.99 US monthly Premium plan.

**Safety** · Experimental, with overnight testing of this build pending. Urmila can’t diagnose or treat sleep apnea. [Implanted medical device? Avoid the chest mount.](https://www.fda.gov/radiation-emitting-products/cell-phones/magnets-cell-phones-and-smart-watches-may-affect-pacemakers-and-other-implanted-medical-devices)

---

In a [folk telling of the Ramayana](https://devdutt.com/lakshmans-wife-goes-to-sleep/), Urmila slept for fourteen years so her husband Lakshman could stay awake. *We’d like both of you to get some sleep.*
