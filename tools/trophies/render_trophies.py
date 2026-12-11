#!/usr/bin/env python3
"""Renderiza tools/trophies/svg/*.svg a WebP (512 px) con Playwright/Chromium y, opcionalmente, una hoja de contactos."""
import sys, pathlib, base64
from playwright.sync_api import sync_playwright
here = pathlib.Path(__file__).resolve().parent
out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
sheet = sys.argv[2] if len(sys.argv) > 2 else None
svgs = sorted((here/"svg").glob("*.svg"))
with sync_playwright() as p:
    b = p.chromium.launch(); pg = b.new_page(viewport={"width": 512, "height": 512})
    for f in svgs:
        pg.set_content(f'<body style="margin:0;background:transparent">{f.read_text()}</body>')
        pg.screenshot(path=str(out/f"{f.stem}.png"), omit_background=True, clip={"x":0,"y":0,"width":512,"height":512})
    if sheet:
        cells = "".join(f'<div style="display:inline-block;width:160px;text-align:center;font:11px sans-serif;color:#ccc"><img width="160" src="data:image/png;base64,{base64.b64encode((out/(f.stem+".png")).read_bytes()).decode()}"><br>{f.stem}</div>' for f in svgs)
        pg2 = b.new_page(viewport={"width": 1600, "height": 1500})
        pg2.set_content(f'<body style="margin:0;background:#101C19">{cells}</body>'); pg2.screenshot(path=sheet, full_page=True)
    b.close()
print(len(svgs))
