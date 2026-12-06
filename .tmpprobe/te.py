# TEMP: for each coordinate from the HBM warnings, show what the saved world has there (block + tile entity)
import sys, re, zlib, gzip, io, os, nbtlib
log = open(sys.argv[1], errors='replace').read()
coords = sorted(set(tuple(map(int, m)) for m in re.findall(r"block at: (-?\d+), (-?\d+), (-?\d+) isn't a logic", log)))
print("unique spam coords:", len(coords))
lvl = nbtlib.File.parse(gzip.open('world/level.dat'))
reg = {}
for e in lvl['FML']['ItemData']:
    k = str(e['K']); reg[int(e['V'])] = k
def chunk(cx, cz):
    p = f"world/region/r.{cx>>5}.{cz>>5}.mca"
    if not os.path.exists(p): return None
    d = open(p, 'rb').read(); i = 4 * ((cx & 31) + (cz & 31) * 32)
    off = int.from_bytes(d[i:i+3], 'big') * 4096
    if off == 0: return None
    ln = int.from_bytes(d[off:off+4], 'big')
    return nbtlib.File.parse(io.BytesIO(zlib.decompress(d[off+5:off+4+ln])))['Level']
for (x, y, z) in coords[:12]:
    c = chunk(x >> 4, z >> 4)
    if c is None: print(x, y, z, "chunk not saved"); continue
    bid = None
    for s in c['Sections']:
        if int(s['Y']) == y >> 4:
            idx = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15)
            bid = int(s['Blocks'][idx]) & 255
            if 'Add' in s:
                a = int(s['Add'][idx >> 1]) & 255
                bid |= ((a >> 4) if idx & 1 else (a & 15)) << 8
    tes = [str(t['id']) for t in c['TileEntities'] if (int(t['x']), int(t['y']), int(t['z'])) == (x, y, z)]
    print(x, y, z, "block:", reg.get(bid, bid), "TE:", tes or "none")
