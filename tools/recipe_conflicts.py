"""Crafting-table conflicts: two recipes that can match the same grid but make different items. Minecraft uses the
first matching recipe in its list, so the later one can never be crafted that way ("WINNER first").

    python tools/recipe_conflicts.py yp-recipes.tsv yp-ores.tsv [--protect REGEX]

The two files are written by the CI-only test mod (tools/ci/YPTest.java) on the boot-test server. With --protect the
exit code is 1 if an item matching REGEX (e.g. '^hbm:') loses a conflict.
"""
import re, sys, collections

protect = None
if "--protect" in sys.argv:
    i = sys.argv.index("--protect")
    protect = re.compile(sys.argv[i + 1])
    del sys.argv[i:i + 2]

ores = {}
for l in open(sys.argv[2], encoding="utf-8"):
    n, _, items = l.rstrip("\n").partition("\t")
    ores[n] = [x for x in items.split(",") if x]

def items(spec):
    if spec == "":
        return None
    if spec.startswith("ore:"):
        return set(ores.get(spec[4:], []))
    if spec.startswith("["):
        return set(x for x in spec[1:-1].split(",") if x)
    return {spec}

def overlap(a, b):
    if a is None or b is None:
        return a is None and b is None
    for x in a:
        xi, _, xm = x.rpartition(":")
        for y in b:
            yi, _, ym = y.rpartition(":")
            if xi == yi and (xm == ym or xm == "32767" or ym == "32767"):
                return True
    return False

def trim(r):
    w, h = int(r["w"]), int(r["h"])
    g = [[r["ing"][y * w + x] for x in range(w)] for y in range(h)]
    ys = [y for y in range(h) if any(c is not None for c in g[y])]
    xs = [x for x in range(w) if any(g[y][x] is not None for y in range(h))]
    if not ys or not xs:
        return r
    y0, y1, x0, x1 = ys[0], ys[-1], xs[0], xs[-1]
    r["ing"] = [g[y][x] for y in range(y0, y1 + 1) for x in range(x0, x1 + 1)]
    r["pad"] = (w, h, x0, y0) if (x1 - x0 + 1, y1 - y0 + 1) != (w, h) else None
    r["w"], r["h"] = str(x1 - x0 + 1), str(y1 - y0 + 1)
    return r

rows = []
for l in open(sys.argv[1], encoding="utf-8"):
    f = l.rstrip("\n").split("\t")
    idx, cls, out, typ, w, h, mir = f[:7]
    r = dict(i=int(idx), cls=cls, out=out, typ=typ, w=w, h=h, mir=mir == "1", ing=[items(x) for x in f[7:]], pad=None)
    rows.append(trim(r) if typ == "shaped" and w and int(w) * int(h) == len(r["ing"]) else r)

def mirrored(r):
    w, h = int(r["w"]), int(r["h"])
    return [r["ing"][y * w + (w - 1 - x)] for y in range(h) for x in range(w)]

groups = collections.defaultdict(list)
for r in rows:
    if r["typ"] == "shaped":
        groups[("s", r["w"], r["h"])].append(r)
    elif r["typ"] == "shapeless":
        groups[("l", len(r["ing"]))].append(r)

def shapeless_match(a, b):
    used = [False] * len(b)
    def rec(k):
        if k == len(a):
            return True
        for j in range(len(b)):
            if not used[j] and overlap(a[k], b[j]):
                used[j] = True
                if rec(k + 1):
                    return True
                used[j] = False
        return False
    return rec(0)

def item_of(o):
    return o.rpartition(":")[0]

found = []
for key, rs in groups.items():
    for x in range(len(rs)):
        a = rs[x]
        for y in range(x + 1, len(rs)):
            b = rs[y]
            if item_of(a["out"]) == item_of(b["out"]):
                continue
            if key[0] == "s" and a["pad"] and b["pad"] and a["pad"] != b["pad"]:
                continue
            if key[0] == "s":
                ok = all(overlap(p, q) for p, q in zip(a["ing"], b["ing"]))
                if not ok and (a["mir"] or b["mir"]):
                    ok = all(overlap(p, q) for p, q in zip(a["ing"], mirrored(b)))
            else:
                ok = shapeless_match(a["ing"], b["ing"])
            if ok:
                found.append((a, b))

print(f"{len(rows)} recipes, {len(found)} conflicting pairs (WINNER first)")
for a, b in sorted(found, key=lambda p: (p[0]["out"], p[1]["out"])):
    def show(r):
        return f'#{r["i"]} {r["out"]} [{r["cls"].rsplit(".", 1)[-1]} {r["typ"]} {r["w"]}x{r["h"]}]'
    print(f"{show(a)}  BEATS  {show(b)}")
lost = [b for a, b in found if protect and protect.search(b["out"])]
if lost:
    print("PROTECTED ITEMS THAT CAN'T BE CRAFTED: " + ", ".join(sorted({b["out"] for b in lost})))
    sys.exit(1)
