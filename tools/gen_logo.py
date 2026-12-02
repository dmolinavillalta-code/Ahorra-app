#!/usr/bin/env python3
"""Genera los SVG de docs/brand y el icono vectorial a partir de la geometría del logotipo oficial (lienzo 1024)."""
SW, R, CY, GX, OX, BAR_X, CX = 15.5, 131.5, 512.0, 298.0, 725.5, 280.25, 511.5
PL, PR, PY, VY, TY = 386.0, 637.0, 390.5, 463.5, 635.25
MINX, MAXX, MINY, MAXY = GX - R - SW / 2, OX + R + SW / 2, CY - R - SW / 2, CY + R + SW / 2

def body(color, sw=SW):
    return (f'<g fill="none" stroke="{color}" stroke-width="{sw}">'
            f'<circle cx="{GX}" cy="{CY}" r="{R}"/><circle cx="{OX}" cy="{CY}" r="{R}"/>'
            f'<path stroke-linecap="round" d="M{BAR_X} {CY}H{GX+R}"/>'
            f'<path stroke-linejoin="miter" stroke-miterlimit="10" d="M{CX} {TY}L{PL} {PY}L{CX} {VY}L{PR} {PY}Z"/></g>')

def svg(color, bg=None, pad=60):
    w, h = MAXX - MINX + 2 * pad, MAXY - MINY + 2 * pad
    r = f'<rect x="{MINX-pad}" y="{MINY-pad}" width="{w}" height="{h}" fill="{bg}"/>' if bg else ''
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{MINX-pad} {MINY-pad} {w} {h}" width="{w:.0f}" height="{h:.0f}">{r}{body(color)}</svg>\n')

def vector(color, width=56.0):
    k = width / (MAXX - MINX); X = lambda u: 54 + (u - 511.5) * k; Y = lambda v: 54 + (v - 512) * k
    def circ(cx):
        return f"M{X(cx-R):.2f},{Y(CY):.2f} A{R*k:.2f},{R*k:.2f} 0 1 1 {X(cx+R):.2f},{Y(CY):.2f} A{R*k:.2f},{R*k:.2f} 0 1 1 {X(cx-R):.2f},{Y(CY):.2f}"
    kite = f"M{X(CX):.2f},{Y(TY):.2f} L{X(PL):.2f},{Y(PY):.2f} L{X(CX):.2f},{Y(VY):.2f} L{X(PR):.2f},{Y(PY):.2f} Z"
    bar = f"M{X(BAR_X):.2f},{Y(CY):.2f} L{X(GX+R):.2f},{Y(CY):.2f}"
    sw = f"{SW*k:.2f}"
    def p(d, extra): return f'    <path android:pathData="{d}" android:strokeColor="{color}" android:strokeWidth="{sw}" {extra} />\n'
    return ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Logotipo oficial GOMV (misma geometría que Rings.kt y docs/brand/). Generado por tools/gen_logo.py -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'
            + p(circ(GX) + " " + circ(OX), 'android:strokeLineCap="butt"') + p(bar, 'android:strokeLineCap="round"')
            + p(kite, 'android:strokeLineJoin="miter" android:strokeMiterLimit="10"') + '</vector>\n')

if __name__ == '__main__':
    import os
    b = os.path.join(os.path.dirname(__file__), '..')
    open(f'{b}/docs/brand/gomv-logo.svg', 'w').write(svg('#F4F6F2', '#101C19'))        # sobre fondo oscuro
    open(f'{b}/docs/brand/gomv-logo-light.svg', 'w').write(svg('#101C19', '#F4F6F2'))  # sobre fondo claro
    open(f'{b}/docs/brand/gomv-logo-transparent-light.svg', 'w').write(svg('#F4F6F2'))  # transparente, trazo claro
    open(f'{b}/docs/brand/gomv-logo-transparent-dark.svg', 'w').write(svg('#101C19'))   # transparente, trazo oscuro
    open(f'{b}/app/src/main/res/drawable/ic_launcher_foreground.xml', 'w').write(vector('#FFF4F6F2'))
