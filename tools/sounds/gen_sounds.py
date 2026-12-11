#!/usr/bin/env python3
"""Sintetiza los 6 sonidos originales de GOMV (WAV mono 22,05 kHz, 16 bit) sin muestras de terceros.
Tap, Save, Success, Unlock, Trophy, Level Up: tonos breves de timbre metálico suave (parciales armónicos + envolvente exponencial)."""
import wave, struct, math, pathlib
SR = 22050
out = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/res/raw"
def tone(freq, dur, start=0.0, vol=0.5, partials=((1, 1.0), (2, .35), (3.01, .18), (4.2, .08)), decay=6.0):
    n = int(SR*dur); buf = []
    for i in range(n):
        t = i/SR; env = math.exp(-decay*t/dur) * min(1.0, t/0.004)
        s = sum(a*math.sin(2*math.pi*freq*k*t) for k, a in partials)
        buf.append(vol*env*s)
    return start, buf
def mix(parts, total):
    n = int(SR*total); m = [0.0]*n
    for start, b in parts:
        o = int(SR*start)
        for i, v in enumerate(b):
            if o+i < n: m[o+i] += v
    peak = max(1e-9, max(abs(x) for x in m)); k = 0.8/peak if peak > .8 else 1.0
    return [x*k for x in m]
def save(name, samples):
    with wave.open(str(out/f"sfx_{name}.wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, x))*32000)) for x in samples))
N = {"C5": 523.25, "E5": 659.25, "G5": 783.99, "B5": 987.77, "C6": 1046.5, "E6": 1318.5, "G6": 1568.0, "A5": 880.0, "D5": 587.33}
save("tap",     mix([tone(1760, .05, 0, .5, decay=9)], .06))
save("save",    mix([tone(N["G5"], .12, 0, .45), tone(N["C6"], .16, .07, .45)], .26))
save("success", mix([tone(N["C5"], .2, 0, .4), tone(N["E5"], .2, .08, .4), tone(N["G5"], .35, .16, .45)], .55))
save("unlock",  mix([tone(N["E5"], .14, 0, .4), tone(N["B5"], .35, .09, .5)], .5))
save("trophy",  mix([tone(N["C5"], .5, 0, .35), tone(N["G5"], .5, .02, .3), tone(N["C6"], .6, .14, .45), tone(N["E6"], .8, .24, .45)], 1.05))
save("levelup", mix([tone(N[k], .22, .09*i, .4) for i, k in enumerate(["C5", "E5", "G5", "C6"])] + [tone(N["E6"], .7, .4, .5)], 1.1))
print("OK")
