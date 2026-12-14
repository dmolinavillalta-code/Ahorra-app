#!/usr/bin/env python3
"""Escaneo de vulnerabilidades conocidas (OSV.dev) de las dependencias que salen de `gradlew dependencies`.

Uso: python3 tools/osv_check.py deps.txt [más.txt ...]
Lee líneas tipo `+--- group:artifact:version` (incluye transitivas; resuelve `a -> b` y `(*)`), consulta
https://api.osv.dev/v1/querybatch y escribe un informe. Sale con 0 siempre (informativo); imprime 'VULNERABLE' si hay avisos.
Requiere red: se ejecuta en CI. No envía nada del usuario: solo coordenadas Maven públicas.
"""
import json, re, sys, urllib.request

PAT = re.compile(r"[+\\]--- ([\w.\-]+):([\w.\-]+):([^\s]+)(?: -> ([^\s]+))?")

def parse(paths):
    deps = set()
    for p in paths:
        for line in open(p, encoding="utf-8", errors="replace"):
            m = PAT.search(line)
            if not m:
                continue
            g, a, v, forced = m.groups()
            ver = forced or v
            ver = ver.split(" ")[0].strip("{}()*")
            if ver and not ver.startswith("{") and "project" not in ver:
                deps.add((g, a, ver))
    return sorted(deps)

def osv(batch):
    body = json.dumps({"queries": [
        {"package": {"ecosystem": "Maven", "name": f"{g}:{a}"}, "version": v} for g, a, v in batch]}).encode()
    req = urllib.request.Request("https://api.osv.dev/v1/querybatch", body, {"Content-Type": "application/json"})
    return json.load(urllib.request.urlopen(req, timeout=60))["results"]

def main():
    deps = parse(sys.argv[1:])
    print(f"Dependencias únicas (directas + transitivas): {len(deps)}")
    vulns = {}
    for i in range(0, len(deps), 100):
        batch = deps[i:i + 100]
        for d, r in zip(batch, osv(batch)):
            ids = [x["id"] for x in r.get("vulns", [])]
            if ids:
                vulns[d] = ids
    for (g, a, v), ids in sorted(vulns.items()):
        print(f"VULNERABLE {g}:{a}:{v} -> {', '.join(ids)}")
    print(f"Resultado: {len(vulns)} dependencias con avisos conocidos de {len(deps)}")
    print("Lista completa:")
    for g, a, v in deps:
        print(f"  {g}:{a}:{v}")

if __name__ == "__main__":
    main()
