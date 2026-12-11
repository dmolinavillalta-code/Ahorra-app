#!/usr/bin/env python3
"""Genera las ilustraciones de trofeos de GOMV Prestige (SVG metálico) para los 58 logros del catálogo.
Cada logro tiene su propia composición (silueta + emblema + ornamento según metal). Es arte vectorial procedural v1,
original, sin referencias a obras de terceros. Salida: tools/trophies/svg/<id>.svg (el WebP se renderiza con render_trophies.py)."""
import re, math, pathlib, sys
root = pathlib.Path(__file__).resolve().parents[2]
out = root / "tools/trophies/svg"; out.mkdir(parents=True, exist_ok=True)

PAL = {  # sombra profunda, sombra, medio, luz, brillo
 "GOLD":     ["#3F2A06", "#8A5F12", "#D1A02A", "#F4CF63", "#FFF2B8"],
 "SILVER":   ["#2E353D", "#69758A", "#AEB9C6", "#DDE4EC", "#FFFFFF"],
 "PLATINUM": ["#2B3846", "#6F879D", "#BCD0DF", "#E6F1F8", "#FFFFFF"],
 "GRAPHITE": ["#07090B", "#262C33", "#4A525C", "#7C8793", "#B9C2CB"],
}
ACCENT = {"GOLD": "#FFF2B8", "SILVER": "#FFFFFF", "PLATINUM": "#9FE3F0", "GRAPHITE": "#C9A24E"}

def defs(metal):
    d0, d1, d2, d3, d4 = PAL[metal]
    pl = PAL["GRAPHITE"]
    return f'''<defs>
<linearGradient id="m" x1="0" x2="1" y1="0" y2="0"><stop offset="0" stop-color="{d1}"/><stop offset=".18" stop-color="{d3}"/><stop offset=".34" stop-color="{d4}"/><stop offset=".55" stop-color="{d2}"/><stop offset=".85" stop-color="{d1}"/><stop offset="1" stop-color="{d0}"/></linearGradient>
<linearGradient id="mv" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stop-color="{d4}"/><stop offset=".35" stop-color="{d3}"/><stop offset=".7" stop-color="{d2}"/><stop offset="1" stop-color="{d1}"/></linearGradient>
<linearGradient id="md" x1="0" x2="1" y1="0" y2="1"><stop offset="0" stop-color="{d2}"/><stop offset="1" stop-color="{d0}"/></linearGradient>
<radialGradient id="rs" cx=".35" cy=".3" r=".85"><stop offset="0" stop-color="{d4}"/><stop offset=".3" stop-color="{d3}"/><stop offset=".65" stop-color="{d2}"/><stop offset="1" stop-color="{d0}"/></radialGradient>
<linearGradient id="pl" x1="0" x2="1" y1="0" y2="0"><stop offset="0" stop-color="{pl[0]}"/><stop offset=".3" stop-color="{pl[3]}"/><stop offset=".5" stop-color="{pl[2]}"/><stop offset="1" stop-color="{pl[0]}"/></linearGradient>
<linearGradient id="plt" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stop-color="{pl[3]}"/><stop offset="1" stop-color="{pl[1]}"/></linearGradient>
<radialGradient id="bg" cx=".5" cy=".42" r=".6"><stop offset="0" stop-color="#26332F"/><stop offset="1" stop-color="#101C19"/></radialGradient>
<radialGradient id="gl" cx=".5" cy=".5" r=".5"><stop offset="0" stop-color="{d3}" stop-opacity=".35"/><stop offset="1" stop-color="{d3}" stop-opacity="0"/></radialGradient>
<filter id="blur" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="6"/></filter>
<filter id="blur2"><feGaussianBlur stdDeviation="1.6"/></filter>
</defs>'''

# ---------- emblemas (dibujados en caja centrada en 0,0, ~ ±22) ----------
def emb(kind, metal):
    d = PAL[metal]; ink = d[0]; hi = d[4]
    def eng(inner):  # grabado: sombra clara desplazada + tinta oscura
        return f'<g transform="translate(0.8,1.2)" opacity=".55" fill="{hi}" stroke="{hi}">{inner}</g><g fill="{ink}" stroke="{ink}">{inner}</g>'
    if kind.startswith("t:"):
        t = kind[2:]; fs = 34 if len(t) <= 2 else (26 if len(t) == 3 else 20)
        tx = f'<text x="0" y="{fs*0.36:.1f}" text-anchor="middle" font-family="DejaVu Sans, Arial, sans-serif" font-weight="800" font-size="{fs}" stroke="none">{t}</text>'
        return eng(tx)
    g = {
     "check": '<path d="M-17 1 L-6 12 L17 -12" fill="none" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>',
     "star": '<path d="M0 -19 L5.5 -6 L19 -5 L8.5 4 L12 18 L0 10.5 L-12 18 L-8.5 4 L-19 -5 L-5.5 -6Z" stroke-width="1.5" stroke-linejoin="round"/>',
     "plus": '<path d="M-14 0H14M0 -14V14" stroke-width="8" stroke-linecap="round" fill="none"/>',
     "heart": '<path d="M0 16 C-24 0 -16 -18 -6 -14 C-2 -12 0 -9 0 -9 C0 -9 2 -12 6 -14 C16 -18 24 0 0 16Z" stroke="none"/>',
     "sprout": '<path d="M0 18 V-2 M0 4 C-14 4 -18 -6 -18 -14 C-8 -14 0 -8 0 4 M0 -2 C10 -2 16 -8 16 -18 C6 -18 0 -12 0 -2" fill="none" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>',
     "arrow": '<path d="M0 18 V-14 M-12 -4 L0 -16 L12 -4" fill="none" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>',
     "person": '<circle cx="0" cy="-8" r="8" stroke="none"/><path d="M-16 18 C-16 4 16 4 16 18Z" stroke="none"/>',
     "tag": '<path d="M-18 -4 L-4 -18 H16 V2 L2 16 Z" stroke-width="2" stroke-linejoin="round"/><circle cx="8" cy="-8" r="3" fill="'+hi+'" stroke="none"/>',
     "book": '<path d="M-18 -12 H-2 V14 H-18Z M2 -12 H18 V14 H2Z" stroke-width="2"/>',
     "pencil": '<path d="M-16 14 L-12 4 L10 -18 L18 -10 L-4 12Z" stroke-width="2" stroke-linejoin="round"/>',
     "sun": '<circle r="8" stroke="none"/><path d="M0 -20V-13M0 20V13M-20 0H-13M20 0H13M-14 -14L-9 -9M14 14L9 9M-14 14L-9 9M14 -14L9 -9" stroke-width="3.5" stroke-linecap="round" fill="none"/>',
     "moon": '<path d="M8 -18 A19 19 0 1 0 18 8 A15 15 0 0 1 8 -18Z" stroke="none"/>',
     "bolt": '<path d="M5 -20 L-12 4 H-1 L-6 20 L14 -6 H3Z" stroke-width="1.5" stroke-linejoin="round"/>',
     "return": '<path d="M12 8 A13 13 0 1 0 -10 -4 M-16 -14 L-10 -4 L-1 -8" fill="none" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>',
     "dots": '<circle cx="-14" r="4" stroke="none"/><circle r="4" stroke="none"/><circle cx="14" r="4" stroke="none"/>',
     "link": '<rect x="-20" y="-9" width="22" height="18" rx="9" fill="none" stroke-width="5"/><rect x="-2" y="-9" width="22" height="18" rx="9" fill="none" stroke-width="5"/>',
     "none": "",
    }[kind]
    return eng(g)

# ---------- siluetas ----------
def M(): return 'fill="url(#m)"'
def rim(c="#FFFFFF", o=.35): return f'fill="none" stroke="{c}" stroke-opacity="{o}" stroke-width="1.6"'
def shine(path, o=.45): return f'<path d="{path}" fill="#fff" fill-opacity="{o}" filter="url(#blur2)"/>'

def b_cup(metal, em, orn):
    s = f'''<path d="M76 62 C48 62 44 112 86 120" fill="none" stroke="url(#mv)" stroke-width="10" stroke-linecap="round"/>
<path d="M180 62 C208 62 212 112 170 120" fill="none" stroke="url(#mv)" stroke-width="10" stroke-linecap="round"/>
<path d="M72 54 H184 C186 118 160 152 128 156 C96 152 70 118 72 54Z" {M()}/>
<path d="M72 54 H184" stroke="url(#mv)" stroke-width="9" stroke-linecap="round"/>
{shine("M84 62 C84 104 96 134 112 146 C98 126 92 100 92 62Z")}
<path d="M118 154 H138 L140 186 H116Z" {M()}/><ellipse cx="128" cy="154" rx="18" ry="5" fill="url(#mv)"/>
<path d="M92 188 H164 L172 206 H84Z" fill="url(#m)"/>'''
    return s, (128, 98, 1.0)
def b_goblet(metal, em, orn):
    s = f'''<path d="M88 58 H168 C170 108 154 140 128 146 C102 140 86 108 88 58Z" {M()}/>
<ellipse cx="128" cy="58" rx="40" ry="8" fill="url(#mv)"/><ellipse cx="128" cy="58" rx="33" ry="5.2" fill="{PAL[metal][0]}" opacity=".7"/>
{shine("M98 70 C98 100 106 124 118 136 C106 118 102 96 104 70Z")}
<path d="M121 144 H135 L138 184 H118Z" {M()}/><ellipse cx="128" cy="168" rx="14" ry="5" fill="url(#mv)"/>
<path d="M96 186 H160 L168 206 H88Z" fill="url(#m)"/>'''
    return s, (128, 96, .85)
def b_shield(metal, em, orn):
    s = f'''<path d="M128 40 L202 62 V118 C202 160 170 190 128 206 C86 190 54 160 54 118 V62Z" {M()}/>
<path d="M128 52 L190 70 V118 C190 152 164 178 128 193 C92 178 66 152 66 118 V70Z" fill="url(#md)" opacity=".55"/>
<path d="M128 40 L202 62 V118 C202 160 170 190 128 206" {rim()}/>
{shine("M70 72 L126 56 V190 C96 176 74 150 70 118Z", .22)}'''
    return s, (128, 112, 1.1)
def b_star(metal, em, orn):
    pts = []
    for i in range(10):
        r = 84 if i % 2 == 0 else 38; a = -math.pi/2 + i*math.pi/5
        pts.append(f"{128+r*math.cos(a):.1f},{118+r*math.sin(a):.1f}")
    s = f'''<polygon points="{' '.join(pts)}" {M()} stroke="url(#mv)" stroke-width="7" stroke-linejoin="round"/>
<polygon points="{' '.join(pts)}" fill="none" stroke="#fff" stroke-opacity=".25" stroke-width="1.5" stroke-linejoin="round"/>
<circle cx="128" cy="120" r="26" fill="url(#rs)"/><circle cx="128" cy="120" r="26" {rim()}/>'''
    return s, (128, 120, 1.0)
def b_crown(metal, em, orn):
    s = f'''<path d="M58 176 L50 82 L92 124 L128 66 L164 124 L206 82 L198 176Z" {M()} stroke="url(#mv)" stroke-width="5" stroke-linejoin="round"/>
<rect x="56" y="170" width="144" height="22" rx="5" fill="url(#mv)"/>
<circle cx="50" cy="80" r="8" fill="url(#rs)"/><circle cx="128" cy="62" r="9" fill="url(#rs)"/><circle cx="206" cy="80" r="8" fill="url(#rs)"/>
<circle cx="92" cy="181" r="6" fill="{ACCENT[metal]}" opacity=".9"/><circle cx="128" cy="181" r="7" fill="{ACCENT[metal]}"/><circle cx="164" cy="181" r="6" fill="{ACCENT[metal]}" opacity=".9"/>
{shine("M64 170 L58 96 L86 124 L82 170Z", .3)}'''
    return s, (128, 140, .8)
def b_hourglass(metal, em, orn):
    s = f'''<path d="M82 52 H174 C174 96 146 112 146 124 C146 136 174 150 174 194 H82 C82 150 110 136 110 124 C110 112 82 96 82 52Z" fill="url(#m)" opacity=".92"/>
<path d="M92 60 H164 C162 90 140 104 128 112 C116 104 94 90 92 60Z" fill="{PAL[metal][0]}" opacity=".55"/>
<path d="M128 124 L160 186 H96Z" fill="url(#mv)"/>
<rect x="72" y="44" width="112" height="12" rx="6" fill="url(#mv)"/><rect x="72" y="192" width="112" height="12" rx="6" fill="url(#mv)"/>
<path d="M80 56 V194 M176 56 V194" stroke="url(#mv)" stroke-width="5"/>'''
    return s, (128, 150, .7)
def b_key(metal, em, orn):
    s = f'''<circle cx="128" cy="76" r="38" fill="none" stroke="url(#mv)" stroke-width="18"/>
<circle cx="128" cy="76" r="38" fill="none" stroke="#fff" stroke-opacity=".25" stroke-width="2"/>
<rect x="119" y="110" width="18" height="86" rx="6" fill="url(#m)"/>
<path d="M137 150 H162 V164 H137Z M137 172 H152 V184 H137Z" fill="url(#mv)"/>'''
    return s, (128, 76, .8)
def b_wreath(metal, em, orn):
    s = '<g>'
    for i in range(14):
        a = math.pi*0.12 + i*(math.pi*1.76/13)
        for side in (-1, 1):
            x = 128 + side*math.sin(a)*62; y = 118 + math.cos(a)*(-62) + 0
            ang = side*(math.degrees(a)) 
            s += f'<ellipse cx="{x:.1f}" cy="{y:.1f}" rx="19" ry="8" transform="rotate({ang+ (30 if side>0 else -30):.0f} {x:.1f} {y:.1f})" fill="url(#mv)" stroke="#fff" stroke-opacity=".25"/>'
    s += f'<circle cx="128" cy="118" r="42" fill="url(#rs)"/><circle cx="128" cy="118" r="42" {rim()}/><circle cx="128" cy="118" r="35" fill="none" stroke="{PAL[metal][0]}" stroke-opacity=".35" stroke-width="2"/></g>'
    return s, (128, 118, 1.05)
def b_orb(metal, em, orn):
    s = f'''<circle cx="128" cy="108" r="64" fill="url(#rs)"/><circle cx="128" cy="108" r="64" {rim()}/>
<ellipse cx="108" cy="78" rx="22" ry="11" fill="#fff" fill-opacity=".4" transform="rotate(-32 108 78)" filter="url(#blur2)"/>
<ellipse cx="128" cy="108" rx="64" ry="14" fill="none" stroke="url(#mv)" stroke-width="6" transform="rotate(-16 128 108)" opacity=".9"/>
<path d="M92 186 C96 170 160 170 164 186 L172 206 H84Z" fill="url(#m)"/>'''
    return s, (128, 108, 1.0)
def b_flame(metal, em, orn):
    s = f'''<path d="M128 24 C150 54 176 70 170 104 C166 128 146 140 128 140 C110 140 90 128 86 104 C80 70 112 56 128 24Z" fill="url(#rs)"/>
<path d="M128 70 C140 88 154 96 150 114 C148 126 138 132 128 132 C118 132 108 126 106 114 C102 96 118 88 128 70Z" fill="{ACCENT[metal]}" opacity=".5"/>
<path d="M92 140 H164 L152 160 H104Z" fill="url(#m)"/><path d="M114 160 H142 L138 198 H118Z" fill="url(#mv)"/>
<path d="M96 200 H160 L166 208 H90Z" fill="url(#m)"/>'''
    return s, (128, 104, .7)
def b_compass(metal, em, orn):
    s = f'''<circle cx="128" cy="116" r="76" fill="url(#rs)"/><circle cx="128" cy="116" r="64" fill="{PAL[metal][0]}" opacity=".5"/>
<circle cx="128" cy="116" r="76" {rim()}/><circle cx="128" cy="116" r="64" {rim("#fff",.2)}/>
<path d="M128 46 L140 116 L128 186 L116 116Z" fill="url(#mv)"/><path d="M58 116 L128 104 L198 116 L128 128Z" fill="url(#m)"/>
<circle cx="128" cy="40" r="7" fill="url(#mv)"/>'''
    return s, (128, 116, .0)  # emblema omitido (aguja)
def b_gem(metal, em, orn):
    s = f'''<path d="M72 80 L96 46 H160 L184 80 L128 198Z" fill="url(#rs)"/>
<path d="M72 80 H184 M96 46 L112 80 L128 46 L144 80 L160 46 M112 80 L128 198 L144 80" fill="none" stroke="#fff" stroke-opacity=".45" stroke-width="2" stroke-linejoin="round"/>
<path d="M72 80 L128 198 L112 80Z" fill="#000" opacity=".16"/><path d="M96 46 L112 80 L128 46Z" fill="#fff" opacity=".35"/>'''
    return s, (128, 100, .55)
def b_obelisk(metal, em, orn):
    s = f'''<path d="M106 196 L112 74 L128 40 L144 74 L150 196Z" {M()}/>
<path d="M112 74 H144" stroke="#000" stroke-opacity=".3" stroke-width="2"/><path d="M128 40 L144 74 L150 196 H128Z" fill="#000" opacity=".16"/>
<path d="M96 196 H160 V208 H96Z" fill="url(#mv)"/>'''
    return s, (128, 128, .62)
def b_medal(metal, em, orn):
    pts = []
    for i in range(6):
        a = math.pi/6 + i*math.pi/3
        pts.append(f"{128+70*math.cos(a):.1f},{118+70*math.sin(a):.1f}")
    s = f'''<path d="M96 24 L128 86 L160 24 H140 L128 52 L116 24Z" fill="url(#mv)" opacity=".85"/>
<polygon points="{' '.join(pts)}" {M()} stroke="url(#mv)" stroke-width="6" stroke-linejoin="round"/>
<circle cx="128" cy="118" r="48" fill="url(#rs)"/><circle cx="128" cy="118" r="48" {rim()}/>'''
    return s, (128, 118, 1.0)
def b_book(metal, em, orn):
    s = f'''<path d="M52 66 C84 52 112 58 128 74 C144 58 172 52 204 66 V176 C172 162 144 168 128 184 C112 168 84 162 52 176Z" {M()}/>
<path d="M128 74 V184" stroke="#000" stroke-opacity=".35" stroke-width="3"/><path d="M60 72 C86 62 110 66 122 80 V170 C108 160 86 158 60 168Z" fill="url(#md)" opacity=".35"/>
<path d="M62 176 C90 168 110 172 128 190 C146 172 166 168 194 176" fill="none" stroke="url(#mv)" stroke-width="6"/>'''
    return s, (128, 120, .0)
def b_arch(metal, em, orn):
    s = f'''<path d="M58 198 V108 C58 52 198 52 198 108 V198 H162 V112 C162 88 94 88 94 112 V198Z" {M()}/>
<path d="M58 198 V108 C58 52 198 52 198 108" {rim()}/><circle cx="128" cy="52" r="10" fill="url(#rs)"/>'''
    return s, (128, 150, .0)
def b_podium(metal, em, orn):
    s = f'''<path d="M44 198 V138 H92 V198Z" fill="url(#m)"/><path d="M92 198 V98 H164 V198Z" {M()}/><path d="M164 198 V158 H212 V198Z" fill="url(#m)"/>
<path d="M44 138 H92 M92 98 H164 M164 158 H212" stroke="#fff" stroke-opacity=".5" stroke-width="3"/>
<circle cx="128" cy="68" r="16" fill="url(#rs)"/>'''
    return s, (128, 140, .75)
def b_chart(metal, em, orn):
    s = ''
    for i, h in enumerate([40, 68, 98, 134]):
        x = 52 + i*42
        s += f'<rect x="{x}" y="{198-h}" width="32" height="{h}" rx="4" {M()}/><rect x="{x}" y="{198-h}" width="32" height="7" rx="3" fill="url(#mv)"/>'
    s += f'<path d="M54 120 L96 98 L138 70 L190 36" fill="none" stroke="{ACCENT[metal]}" stroke-width="5" stroke-linecap="round" opacity=".9"/><path d="M174 34 L192 34 L192 52" fill="none" stroke="{ACCENT[metal]}" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>'
    return s, (128, 70, .0)
def b_sprout(metal, em, orn):
    s = f'''<path d="M122 198 C122 150 124 130 128 104" fill="none" stroke="url(#mv)" stroke-width="12" stroke-linecap="round"/>
<path d="M126 124 C70 130 56 84 62 56 C110 58 130 84 126 124Z" {M()}/><path d="M130 100 C176 100 198 66 196 36 C150 36 128 64 130 100Z" fill="url(#rs)"/>
<path d="M70 62 C98 70 114 96 124 120" fill="none" stroke="#000" stroke-opacity=".3" stroke-width="2.5"/>'''
    return s, (128, 160, .0)
def b_coins(metal, em, orn):
    s = ''
    for i in range(5):
        y = 188 - i*17
        s += f'<ellipse cx="128" cy="{y+9}" rx="62" ry="17" fill="url(#mv)" opacity=".7"/><rect x="66" y="{y-6}" width="124" height="15" fill="url(#m)"/><ellipse cx="128" cy="{y-6}" rx="62" ry="17" fill="url(#rs)"/>'
    s += f'<ellipse cx="128" cy="{188-4*17-6}" rx="46" ry="11" fill="none" stroke="#fff" stroke-opacity=".35" stroke-width="2"/>'
    return s, (128, 188-4*17-6, .0)
def b_flag(metal, em, orn):
    s = f'''<rect x="82" y="38" width="9" height="164" rx="4" fill="url(#mv)"/><circle cx="86" cy="36" r="9" fill="url(#rs)"/>
<path d="M91 54 C120 40 142 72 176 58 C190 52 200 56 206 58 V126 C198 122 188 120 176 126 C142 140 120 108 91 122Z" {M()}/>
<path d="M91 54 C120 40 142 72 176 58 C190 52 200 56 206 58" {rim()}/>'''
    return s, (146, 90, .8)
def b_calendar(metal, em, orn):
    s = f'''<rect x="52" y="62" width="152" height="136" rx="16" {M()}/><rect x="52" y="62" width="152" height="38" rx="16" fill="url(#mv)"/>
<rect x="62" y="112" width="132" height="76" rx="8" fill="{PAL[metal][0]}" opacity=".35"/>
<rect x="82" y="46" width="12" height="30" rx="6" fill="url(#rs)"/><rect x="162" y="46" width="12" height="30" rx="6" fill="url(#rs)"/>'''
    return s, (128, 150, .95)
def b_wings(metal, em, orn):
    s = ''
    for side in (-1, 1):
        for k in range(4):
            s += f'<path d="M{128+side*30} {110+k*13} C{128+side*(70+k*8)} {70+k*10} {128+side*(100-k*4)} {60+k*14} {128+side*(108+k*5)} {52+k*22} C{128+side*(98)} {90+k*14} {128+side*60} {110+k*16} {128+side*30} {122+k*13}Z" fill="url(#{"m" if k%2==0 else "mv"})" stroke="#fff" stroke-opacity=".25"/>'
    s += f'<circle cx="128" cy="116" r="40" fill="url(#rs)"/><circle cx="128" cy="116" r="40" {rim()}/>'
    return s, (128, 116, .8)
def b_target(metal, em, orn):
    s = f'''<circle cx="128" cy="116" r="76" fill="url(#rs)"/><circle cx="128" cy="116" r="56" fill="{PAL[metal][0]}" opacity=".45"/>
<circle cx="128" cy="116" r="38" fill="url(#m)"/><circle cx="128" cy="116" r="18" fill="{PAL[metal][0]}" opacity=".6"/><circle cx="128" cy="116" r="76" {rim()}/>
<path d="M128 116 L192 52" stroke="url(#mv)" stroke-width="7" stroke-linecap="round"/><path d="M178 38 L206 40 L204 68 Z" fill="url(#mv)"/>'''
    return s, (128, 116, .0)
def b_pillar(metal, em, orn):
    s = f'''<rect x="72" y="46" width="112" height="14" rx="4" fill="url(#mv)"/><rect x="82" y="60" width="92" height="9" fill="url(#m)"/>
<rect x="92" y="69" width="72" height="118" {M()}/>'''
    for x in (104, 120, 136, 150):
        s += f'<rect x="{x}" y="72" width="3" height="112" fill="#000" opacity=".22"/>'
    s += '<rect x="82" y="187" width="92" height="10" fill="url(#m)"/><rect x="72" y="196" width="112" height="12" rx="3" fill="url(#mv)"/>'
    return s, (128, 128, .0)
def b_chain(metal, em, orn):  # infinito de anillos
    s = f'''<g fill="none" stroke="url(#mv)" stroke-width="16"><circle cx="92" cy="116" r="38"/><circle cx="164" cy="116" r="38"/></g>
<g fill="none" stroke="#fff" stroke-opacity=".3" stroke-width="2"><circle cx="92" cy="116" r="38"/><circle cx="164" cy="116" r="38"/></g>
<circle cx="128" cy="116" r="12" fill="url(#rs)"/>'''
    return s, (128, 116, .0)

BASES = dict(cup=b_cup, goblet=b_goblet, shield=b_shield, star=b_star, crown=b_crown, hourglass=b_hourglass, key=b_key, wreath=b_wreath,
             orb=b_orb, flame=b_flame, compass=b_compass, gem=b_gem, obelisk=b_obelisk, medal=b_medal, book=b_book, arch=b_arch,
             podium=b_podium, chart=b_chart, sprout=b_sprout, coins=b_coins, flag=b_flag, calendar=b_calendar, wings=b_wings,
             target=b_target, pillar=b_pillar, chain=b_chain)

# id: (base, emblema)
SPEC = {
 "first_goal": ("flag", "none"), "first_contribution": ("coins", "none"), "name_your_pet": ("medal", "tag"), "say_your_name": ("medal", "person"),
 "streak_2": ("calendar", "t:2"), "streak_3": ("flame", "t:3"), "streak_6": ("hourglass", "t:6"), "streak_12": ("wreath", "t:12"), "streak_24": ("crown", "t:24"),
 "contribs_10": ("calendar", "t:10"), "contribs_50": ("chart", "none"), "contribs_100": ("obelisk", "t:100"), "days_30": ("hourglass", "t:30"),
 "goal_25": ("flag", "t:25"), "goal_50": ("compass", "none"), "goal_75": ("arch", "t:75"), "goal_done": ("cup", "check"),
 "goals_done_3": ("podium", "t:3"), "goals_done_5": ("wings", "star"),
 "extra_contribution": ("gem", "plus"), "note_added": ("book", "none"), "early_bird": ("orb", "sun"), "three_in_a_month": ("medal", "t:3"),
 "two_goals": ("podium", "t:2"), "own_icon": ("gem", "star"), "describe_goal": ("book", "none"), "three_categories": ("shield", "t:3"),
 "add_friend": ("wreath", "heart"), "custom_milestones": ("target", "none"),
 "collect_5": ("orb", "t:5"), "collect_15": ("medal", "t:15"), "collect_40": ("wreath", "t:40"), "collect_80": ("wings", "t:80"), "collect_120": ("crown", "t:120"),
 "first_scout": ("key", "none"), "first_guardian": ("shield", "star"), "family_complete": ("wreath", "t:3"), "guardians_3": ("podium", "star"), "families_complete_5": ("wings", "t:5"),
 "challenge_accepted": ("target", "none"), "challenge_done": ("goblet", "check"), "challenges_done_3": ("goblet", "t:3"), "challenges_done_10": ("goblet", "t:10"),
 "level_3": ("star", "t:3"), "level_5": ("medal", "star"), "level_8": ("obelisk", "t:8"),
 "rest_is_progress": ("orb", "moon"), "year_together": ("arch", "t:1"),
 "leap_day": ("calendar", "t:29"), "new_year": ("flame", "t:1"), "comeback": ("wings", "return"), "tidy_up": ("book", "check"),
 "first_milestone": ("medal", "t:5%"), "discipline": ("pillar", "none"), "achievement": ("cup", "star"),
 "growth": ("sprout", "none"), "consistency": ("chain", "none"), "prestige": ("crown", "star"),
}

def plinth(metal):
    return '''<ellipse cx="128" cy="226" rx="86" ry="12" fill="#000" opacity=".45" filter="url(#blur)"/>
<path d="M64 206 H192 L202 222 H54Z" fill="url(#pl)"/><rect x="54" y="222" width="148" height="10" rx="3" fill="url(#plt)"/>
<path d="M64 206 H192" stroke="#B9C2CB" stroke-opacity=".5" stroke-width="1.5"/>'''

def ornament(metal, tid, rarity_level):
    a = ACCENT[metal]; o = ""
    if rarity_level >= 2:  # oro: destello
        o += f'<path d="M206 40 l3 9 9 3 -9 3 -3 9 -3 -9 -9 -3 9 -3z" fill="{a}" opacity=".9"/>'
    if rarity_level >= 3:  # platino: gemas y segundo destello
        o += f'<path d="M48 70 l2.5 7 7 2.5 -7 2.5 -2.5 7 -2.5 -7 -7 -2.5 7 -2.5z" fill="{a}" opacity=".9"/><circle cx="128" cy="219" r="4" fill="{a}"/><circle cx="108" cy="219" r="2.6" fill="{a}" opacity=".8"/><circle cx="148" cy="219" r="2.6" fill="{a}" opacity=".8"/>'
    return o

def build(tid, metal, level):
    base, em = SPEC[tid]
    body, (ex, ey, es) = BASES[base](metal, em, level)
    emblem = ""
    if es > 0 and em != "none":
        emblem = f'<g transform="translate({ex},{ey}) scale({es})">{emb(em, metal)}</g>'
    return f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 256 256" width="512" height="512">{defs(metal)}
<circle cx="128" cy="124" r="118" fill="url(#gl)"/>
{plinth(metal)}
<g>{body}</g>{emblem}{ornament(metal, tid, level)}</svg>'''

def main():
    k = (root/"core/src/main/kotlin/es/ahorra/core/AchievementCatalog.kt").read_text(encoding="utf-8")
    items = re.findall(r'\ba\("([a-z_0-9]+)", cat\("(\w+)"\), AchievementRarity\.(\w+)', k)
    ids = [i for i, _, _ in items]
    if set(ids) != set(SPEC): print("ids distintos:", set(ids) ^ set(SPEC)); sys.exit(1)
    metal_of = {"COMMON": ("GRAPHITE", 0), "UNCOMMON": ("SILVER", 1), "RARE": ("GOLD", 2), "EPIC": ("PLATINUM", 3), "LEGENDARY": ("PLATINUM", 3)}
    for tid, _, r in items:
        m, lvl = metal_of[r]
        (out/f"{tid}.svg").write_text(build(tid, m, lvl), encoding="utf-8")
        # versión bloqueada: misma silueta en grafito apagado, se genera al renderizar
    print(f"OK: {len(items)} trofeos SVG en {out}")
main()
