"""Offline comparison on a short mono 48 kHz recording. Requires numpy, scipy, soundfile, ffmpeg."""
import json
import sys
from pathlib import Path
import subprocess
import numpy as np
import soundfile as sf
from scipy.signal import stft
from scipy.ndimage import median_filter

FPS = 20
ON_DB = 2.5
RULES = dict(rhythm=.10, rhythm2=.10, active=(.03,.50), longest=3., bursts=(6,40),
             peak=2.9, peak_alone=5., same=.7, high_max=1.5, high_loud=3., loud_db=9, loud_n=8)

def window(rel, bands, high_level=None):
    """Features of one 60 s window of the relative level (and the same window in 500 Hz bands).
    high_level: the same window of the 16-24 kHz level, when available (gives the "high" feature)."""
    if np.isnan(rel).any():
        return None
    on = rel > ON_DB
    edges = np.flatnonzero(np.diff(np.concatenate([[0], on.astype(int), [0]])))
    starts, ends = edges[::2], edges[1::2]
    lens = (ends - starts) / FPS
    e = np.clip(rel, 0, 12)
    e = e - e.mean()
    rhythm = rhythm2 = period = 0.0
    if e.std() > 0:
        ac = np.correlate(e, e, "full")[len(e) - 1:] / (e @ e)
        lo, hi = int(2.8 * FPS), int(7 * FPS)
        k = lo + int(np.argmax(ac[lo:hi + 1]))
        if lo < k < hi and ac[k] >= ac[k - 3] and ac[k] >= ac[k + 3]:      # a true peak, not the edge of the range
            rhythm, period = float(ac[k]), k / FPS
            rhythm2 = float(ac[2 * k - 3:2 * k + 4].max())
    heights = [float(rel[a:b].max()) for a, b in zip(starts, ends)]
    # shape of each burst: how many of the 14 bands it lights up (at least half its strongest band, in dB)
    # Shape of the bursts across pitch (14 bands). A snore puts its sound in one or two bands, the
    # same ones every breath; movement and clicks light up every pitch (user, 2026-12-12).
    #   peak   strongest band of the typical burst minus its middle band, dB
    #   same   how alike the bursts' shapes are (median correlation with the typical burst)
    peak = same = 0.0
    if len(starts) >= 3:
        ex = np.array([bands[:, a:b].mean(axis=1) for a, b in zip(starts, ends)])
        typical = np.median(ex, axis=0)
        peak = float(typical.max() - np.median(typical))
        same = float(np.median([np.corrcoef(x, typical)[0, 1] if x.std() > 0 and typical.std() > 0 else 0 for x in ex]))
    # high: how much the 16-24 kHz level rises during the bursts, dB (None when not measured)
    top = None
    if high_level is not None and len(high_level) == len(rel) and on.sum() >= 5 and (~on).sum() >= 5 and not np.isnan(high_level).any():
        top = round(float(np.median(high_level[on]) - np.median(high_level[~on])), 2)
    return {"high": top, "n_loud": int(sum(h >= RULES["loud_db"] for h in heights)), "rhythm": round(rhythm, 2), "rhythm2": round(rhythm2, 2), "period": period, "active": round(float(on.mean()), 3),
            "longest": round(float(lens.max()) if len(lens) else 0.0, 2), "bursts": int(len(lens)),
            "loud": round(float(np.median(heights)), 1) if heights else 0.0,
            "peak": round(peak, 1), "same": round(same, 2)}


def judge(w, r=RULES):
    tests = [w["rhythm"] >= r["rhythm"], w["rhythm2"] >= r["rhythm2"], r["active"][0] <= w["active"] <= r["active"][1],
             w["longest"] <= r["longest"], r["bursts"][0] <= w["bursts"] <= r["bursts"][1],
             # concentrated in pitch, as before; or (v3) spread over pitch but with nothing at 16-24 kHz: a broad snore
             (w["peak"] >= r["peak"] and (w["peak"] >= r["peak_alone"] or w["same"] >= r["same"]))
             or (w.get("high") is not None and w["high"] <= r["high_max"])
             # or (v4) a little up there, but many loud breaths in the minute: loud broad snoring
             or (w.get("high") is not None and w["high"] <= r["high_loud"] and w.get("n_loud", 0) >= r["loud_n"])]
    failed = [n for n, ok in zip(("no steady rhythm", "rhythm does not keep going", "too little or too much sound", "a long unbroken sound (movement?)",
                                  "too few or too many bursts", "sound spread over all pitches and reaching above 16 kHz (movement or clicks?)"), tests) if not ok]
    score = float(np.clip((w["rhythm"] - 0.15) / 0.45, 0, 1) * (0.5 + 0.5 * np.clip(w["rhythm2"] / 0.4, 0, 1))) if not failed else 0.0
    return not failed, round(score, 2), failed

def envelopes(x, rate, bands):
    hop = rate // 100
    f, _, z = stft(x, rate, nperseg=2*hop, noverlap=hop, boundary=None, padded=False)
    power = np.abs(z)**2
    levels = [10*np.log10(power[(f>=lo)&(f<hi)].mean(0)+1e-18) for lo,hi in bands]
    return median_filter(np.array(levels), (1,25), mode='nearest')[:,::5]

def analyse(path):
    info = sf.info(path)
    if info.samplerate != 48000 or info.channels != 1 or not 60 <= info.duration <= 300:
        raise ValueError("Provide a mono 48 kHz clip between one and five minutes")
    x, _ = sf.read(path, dtype='float32')
    high = envelopes(x,48000,[(16000,24000)])[0]
    raw = subprocess.run(['ffmpeg','-v','error','-i',str(path),'-ac','1','-ar','16000',
                          '-f','f32le','-'],capture_output=True,check=True).stdout
    signals = envelopes(np.frombuffer(raw,'<f4'),16000,
                        [(3500,7500)]+[(lo,lo+500) for lo in range(500,7500,500)])
    signals -= median_filter(signals,(1,601),mode='nearest')
    for start in range(0,min(len(high),signals.shape[1])-1199,600):
        span = slice(start,start+1200)
        w = window(signals[0,span],signals[1:,span],high[span])
        w['snore'], _, w['failed'] = judge(w)
        w['start_seconds'] = start/FPS
        print(json.dumps(w))

if __name__ == '__main__':
    analyse(Path(sys.argv[1]))
