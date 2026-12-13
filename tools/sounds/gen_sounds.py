#!/usr/bin/env python3
"""Sintetiza los 9 sonidos originales de GOMV (WAV mono 44,1 kHz, 16 bit) sin muestras de terceros.
Estilo: transientes limpios, timbre cristalino/orgánico (parciales armónicos suaves + ligero desafinado de coro),
envolvente ADSR sin clics, cola de reverberación corta (retardos con realimentación) y limitador sin saturación.
Mapa de eventos: docs/gomv/MAPA_SONORO.md."""
import wave, pathlib
import numpy as np
SR = 44100
out = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/res/raw"
rng = np.random.default_rng(7)  # determinista: mismo resultado en cada ejecución

def adsr(n, a, d, s, r):
    e = np.ones(n); na, nd, nr = int(a*SR), int(d*SR), int(r*SR)
    e[:na] = np.linspace(0, 1, max(na, 1))
    e[na:na+nd] = np.linspace(1, s, max(nd, 1))[: max(0, n-na)]
    e[na+nd:] = s
    e[-nr:] *= np.linspace(1, 0, nr) if nr else 1
    return e

def tone(freq, dur, vol=0.5, a=.004, d=.08, s=.35, r=.12, partials=((1, 1.0), (2, .28), (3, .12), (4.01, .05)), detune=1.003, bend=0.0):
    n = int(SR*dur); t = np.arange(n)/SR
    f = freq*(1 + bend*np.exp(-t*30))          # pequeño “golpe” de pitch al inicio (orgánico)
    ph = 2*np.pi*np.cumsum(f)/SR
    y = np.zeros(n)
    for k, amp in partials:
        y += amp*(np.sin(k*ph) + np.sin(k*detune*ph + .7)*.5)
    y *= adsr(n, a, d, s, min(r, dur/2))
    return vol*y/ (sum(p[1] for p in partials)*1.5)

def place(parts, total):
    m = np.zeros(int(SR*total))
    for start, b in parts:
        o = int(SR*start); e = min(len(m), o+len(b))
        m[o:e] += b[: e-o]
    return m

def reverb(x, wet=.22, tail=.35):
    y = np.concatenate([x, np.zeros(int(SR*tail))]); w = np.zeros_like(y)
    for delay, g in ((0.029, .5), (0.037, .42), (0.043, .36), (0.061, .3)):
        d = int(delay*SR); buf = y.copy()
        for k in range(1, 5):
            w[k*d:] += buf[: len(y)-k*d] * (g**k)
    return y + wet*w

def finish(name, x, peak=.72):
    x = np.tanh(x*1.1)                      # saturación suave, nunca recorta
    n = int(.004*SR); x[:n] *= np.linspace(0, 1, n); x[-int(.02*SR):] *= np.linspace(1, 0, int(.02*SR))
    x = x/np.max(np.abs(x))*peak
    with wave.open(str(out/f"sfx_{name}.wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((x*32767).astype("<i2").tobytes())

N = {"A3": 220.0, "C4": 261.63, "E4": 329.63, "G4": 392.0, "C5": 523.25, "D5": 587.33, "E5": 659.25, "G5": 783.99,
     "A5": 880.0, "B5": 987.77, "C6": 1046.5, "E6": 1318.5, "G6": 1568.0, "E3": 164.81, "G3": 196.0, "C3": 130.81}

# tap: gota de cristal amortiguada
finish("tap", place([(0, tone(1480, .07, .55, a=.001, d=.03, s=.0, r=.03, partials=((1, 1), (2.7, .25)), bend=.04))], .08))
# key: percusivo sutil (el pitch concreto lo varía el motor con `rate` según el dígito)
finish("key", place([(0, tone(980, .06, .5, a=.001, d=.025, s=.0, r=.03, partials=((1, 1), (2, .2)), bend=.03))], .07))
# swipe tick: micro-tick mecánico seco
tk = rng.standard_normal(int(.012*SR))*np.exp(-np.arange(int(.012*SR))/(.0025*SR))*.5
finish("swipe_tick", place([(0, tone(2400, .02, .3, a=.0005, d=.01, s=0, r=.01, partials=((1, 1),))), (0, tk)], .03))
# save: dos notas cálidas ascendentes con cola corta
finish("save", reverb(place([(0, tone(N["G5"], .22, .45)), (.08, tone(N["C6"], .3, .45))], .42), .22, .3))
# success: tríada mayor cristalina
finish("success", reverb(place([(0, tone(N["C5"], .5, .38)), (.07, tone(N["E5"], .5, .38)), (.14, tone(N["G5"], .6, .4)), (.14, tone(N["C6"], .6, .22))], .8), .26, .4))
# trophy: fanfarria minimalista de 4 notas arpegiadas con brillo
finish("trophy", reverb(place([(0, tone(N["C5"], .5, .38)), (.11, tone(N["E5"], .5, .38)), (.22, tone(N["G5"], .55, .4)), (.34, tone(N["C6"], .9, .45, partials=((1, 1), (2, .4), (3, .22), (5, .1)))), (.34, tone(N["E6"], .9, .2))], 1.3), .3, .5))
# levelup: progresión armónica ascendente profunda
finish("levelup", reverb(place([(0, tone(N["C4"], .7, .35)), (0, tone(N["G4"], .7, .25)), (.18, tone(N["E4"], .7, .35)), (.18, tone(N["C5"], .7, .25)), (.36, tone(N["G4"], .8, .35)), (.36, tone(N["E5"], .8, .28)), (.56, tone(N["C5"], 1.1, .4)), (.56, tone(N["G5"], 1.1, .3)), (.56, tone(N["C6"], 1.1, .2))], 1.8), .32, .5))
# unlock: doble pulso tonal suave y seguro
finish("unlock", reverb(place([(0, tone(N["E5"], .16, .4)), (.1, tone(N["B5"], .4, .45))], .55), .18, .25))
# error: doble golpe grave y apagado
finish("error", place([(0, tone(N["E3"], .14, .5, a=.002, d=.06, s=.1, r=.06, partials=((1, 1), (2, .15)))), (.13, tone(N["C3"], .22, .5, a=.002, d=.08, s=.1, r=.1, partials=((1, 1), (2, .15))))], .4))
print("OK")
