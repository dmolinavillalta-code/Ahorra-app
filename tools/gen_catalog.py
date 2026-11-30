#!/usr/bin/env python3
"""Genera core/src/main/kotlin/es/ahorra/core/CreatureCatalogData.kt a partir de docs/creatures/ahorra_species_catalog_v1.json.

El JSON es la fuente de verdad del contenido; el núcleo no tiene dependencias (ni parser JSON), así que el catálogo se
incrusta como código y una prueba (CreatureCatalogTest) comprueba 40 familias x 3 etapas = 120 especies.
Orden de desbloqueo por ahorro total: primero las familias cuya forma final es ÉPICA, luego las LEGENDARIAS, alternando
afinidades dentro de cada grupo.
"""
import json, pathlib, collections
root = pathlib.Path(__file__).resolve().parent.parent
data = json.load(open(root / "docs/creatures/ahorra_species_catalog_v1.json", encoding="utf-8"))
fams = collections.OrderedDict()
for s in data["species"]:
    fams.setdefault(s["familyId"], []).append(s)
for f, l in fams.items():
    l.sort(key=lambda x: x["stage"])
    assert [x["stage"] for x in l] == [1, 2, 3], f
assert len(data["species"]) == 120 and len(fams) == 40

def final(f): return fams[f][2]["rarity"]
def interleave(ids):
    by = collections.OrderedDict()
    for i in ids: by.setdefault(fams[i][0]["element"], []).append(i)
    out = []
    while any(by.values()):
        for k in list(by):
            if by[k]: out.append(by[k].pop(0))
    return out
epic = interleave([f for f in fams if final(f) == "EPIC"])
legend = interleave([f for f in fams if final(f) == "LEGENDARY"])
order = epic + legend
assert len(order) == 40
unlock = [0, 25, 60, 110, 180, 270, 390, 540, 730, 960, 1250, 1600, 2000, 2500, 3100, 3800, 4600, 5600, 6800, 8200,
          9900, 11900, 14300, 17200, 21000, 25000, 30000, 36000, 43000, 51000, 61000, 73000, 87000, 104000, 125000,
          150000, 180000, 215000, 260000, 310000]
assert len(unlock) == 40 and unlock == sorted(unlock)

def q(t): return '"' + t.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'
out = ["// GENERADO por tools/gen_catalog.py desde docs/creatures/ahorra_species_catalog_v1.json. No editar a mano.",
       "package es.ahorra.core", "",
       f'internal const val CATALOG_VERSION = {q(data["catalogVersion"])}', "",
       "internal val CATALOG_FAMILIES: List<Species> = listOf("]
for n, f in enumerate(order):
    l = fams[f]
    out.append(f'    Species(id = {q(f)}, familyName = {q(l[0]["familyName"])}, rarity = Rarity.{final(f)}, element = Element.{l[0]["element"]}, unlockMajor = {unlock[n]}L, forms = listOf(')
    for x in l:
        out.append(f'        Form({q(x["speciesId"])}, {q(x["name"])}, {q(x["stageName"])}, Rarity.{x["rarity"]}, {q(x["inspirationAnimal"])}, {q(x["visualDescription"])}),')
    out.append("    )),")
out.append(")")
(root / "core/src/main/kotlin/es/ahorra/core/CreatureCatalogData.kt").write_text("\n".join(out) + "\n", encoding="utf-8")
print("OK", len(order))
