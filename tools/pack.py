#!/usr/bin/env python3
"""
Modpack manager for a packwiz pack driven by mods.toml.

    python tools/pack.py sync            add new mods / remove deleted ones / apply pins (no version bumps)
    python tools/pack.py update [ids..]  bump mods to their newest allowed version (all if no ids given)
    python tools/pack.py check           show available updates, change nothing
    python tools/pack.py list            show what is in the pack

Mods tagged `renderer = "angelica"` / `renderer = "beddium"` in mods.toml only go into that
variant. pack/ is the Beddium pack; pack-angelica/ is generated from it on every sync/update.

GitHub mods are handled here (packwiz's own GitHub support picks releases by date,
which downgrades GTNH mods that publish back-ports, and can pick -dev/-sources jars).
CurseForge / Modrinth mods are delegated to the `packwiz` CLI.

Requires Python 3.11+. Needs `packwiz` on PATH (or $PACKWIZ) for CurseForge/Modrinth
entries and for `packwiz refresh`; GitHub-only work runs without it.
Uses $GITHUB_TOKEN / $GH_TOKEN (or `gh auth token`) when available.
"""
from __future__ import annotations

import argparse
import datetime as _dt
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import time
import tomllib
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODS_TOML = ROOT / "mods.toml"
PACK = ROOT / "pack"
# Renderer variants. "beddium" is the main pack in pack/. Every other variant gets a generated
# pack-<name>/ (= pack/ minus mods tagged for another renderer, plus variants/<name>/).
DEFAULT_VARIANT = "beddium"
VARIANTS = ("beddium", "angelica")
VARIANT_SRC = ROOT / "variants"
# Files in generated variant packs that only seed a default: installed when missing, never
# overwritten afterwards (packwiz `preserve = true`), so players keep their own changes.
# Only honoured for pack-<variant>/ (pack/ is indexed by real packwiz, which drops the flag).
PRESERVE = {
    "angelica": {"config/angelica-options.json"},
}
CHANGELOG = ROOT / "CHANGELOG.md"

GTNH_ORGS = {"gtnewhorizons", "gtnh-museum"}
DAXXL = "GTNewHorizons/DreamAssemblerXXL"

# Release files that are never the "real" mod jar.
EXCLUDE_ASSET = re.compile(
    r"-(?:dev|sources|javadoc|api\d*|preshadow|predowngrade|deploader|deploader_stub|slim|"
    r"forgePatches|multimc|curse|panama)(?=[-.])",
    re.IGNORECASE,
)


# ───────────────────────────── helpers ──────────────────────────────
def log(msg: str = "") -> None:
    print(msg, flush=True)


def die(msg: str) -> None:
    print(f"ERROR: {msg}", file=sys.stderr, flush=True)
    sys.exit(1)


def slugify(name: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "-", name.lower()).strip("-")
    return s or "mod"


_PRE_WORDS = {"alpha", "beta", "rc", "pre", "preview", "snapshot", "dev", "nightly"}


def version_key(tag: str):
    """Natural sort key: '2.10.0' > '2.9.9', 'rv3-beta-1105-GTNH' > 'rv3-beta-999-GTNH',
    '2.0.0' > '2.0.0-beta1', and real version tags beat joke tags like 'MEMEPACK-10'."""
    t = re.sub(r"^[vV](?=\d)", "", tag)
    looks_like_version = 1 if t[:1].isdigit() else 0
    parts = []
    for p in re.findall(r"\d+|[A-Za-z]+", t):
        if p.isdigit():
            parts.append((2, int(p), ""))
        elif p.lower() in _PRE_WORDS:
            parts.append((0, 0, p.lower()))
        else:
            parts.append((1, 0, p.lower()))
    parts.append((1, 0, ""))  # sentinel so '2.0.0' sorts above '2.0.0-beta1'
    return (looks_like_version, parts)


def toml_str(s: str) -> str:
    return json.dumps(s, ensure_ascii=False)  # JSON strings are valid TOML basic strings


def github_token() -> str | None:
    for k in ("GITHUB_TOKEN", "GH_TOKEN"):
        if os.environ.get(k):
            return os.environ[k]
    if shutil.which("gh"):
        try:
            t = subprocess.run(["gh", "auth", "token"], capture_output=True, text=True, timeout=10).stdout.strip()
            return t or None
        except Exception:
            return None
    return None


_TOKEN = github_token()


def http_get(url: str, accept: str = "application/vnd.github+json") -> bytes:
    req = urllib.request.Request(url, headers={"Accept": accept, "User-Agent": "modpack-tool"})
    if _TOKEN and url.startswith("https://api.github.com/"):
        req.add_header("Authorization", f"Bearer {_TOKEN}")
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return r.read()
    except urllib.error.HTTPError as e:
        if e.code == 403 and "rate limit" in e.read().decode(errors="ignore").lower():
            die("GitHub API rate limit hit - set GITHUB_TOKEN (or log in with `gh auth login`).")
        raise


def gh_api(path: str):
    return json.loads(http_get(f"https://api.github.com/{path.lstrip('/')}"))


def sha256_of_url(url: str) -> str:
    log(f"      hashing {url.rsplit('/', 1)[-1]} (no digest from GitHub, downloading)")
    h = hashlib.sha256()
    req = urllib.request.Request(url, headers={"User-Agent": "modpack-tool"})
    with urllib.request.urlopen(req, timeout=300) as r:
        for chunk in iter(lambda: r.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def packwiz_bin() -> str | None:
    return os.environ.get("PACKWIZ") or shutil.which("packwiz")


def run_packwiz(args: list[str], stdin: str = "", check: bool = True) -> subprocess.CompletedProcess:
    pw = packwiz_bin()
    if not pw:
        die("`packwiz` not found on PATH (needed for CurseForge/Modrinth mods). "
            "Install it (see README) or just let the GitHub Action do the work.")
    log(f"    $ packwiz {' '.join(args)}")
    p = subprocess.run([pw, *args], cwd=PACK, input=stdin, capture_output=True, text=True)
    out = (p.stdout + p.stderr).strip()
    if out:
        log("\n".join("      " + line for line in out.splitlines()))
    if check and p.returncode != 0:
        die(f"packwiz {' '.join(args)} failed")
    return p


# ───────────────────────────── metafiles ────────────────────────────
def read_meta(path: Path) -> dict:
    try:
        return tomllib.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError:
        return {}


def write_url_meta(path: Path, name: str, filename: str, side: str, url: str, hash_: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        f"name = {toml_str(name)}\n"
        f"filename = {toml_str(filename)}\n"
        f"side = {toml_str(side)}\n\n"
        f"[download]\n"
        f"url = {toml_str(url)}\n"
        f"hash-format = \"sha256\"\n"
        f"hash = {toml_str(hash_)}\n",
        encoding="utf-8",
    )


def set_meta_side(path: Path, side: str) -> None:
    txt = path.read_text(encoding="utf-8")
    if re.search(r'(?m)^side\s*=', txt):
        txt = re.sub(r'(?m)^side\s*=.*$', f'side = "{side}"', txt, count=1)
    else:
        txt = re.sub(r'(?m)^(filename\s*=.*)$', rf'\1\nside = "{side}"', txt, count=1)
    path.write_text(txt, encoding="utf-8")


# ───────────────────────────── model ────────────────────────────────
@dataclass
class Entry:
    raw: dict
    name: str
    source: str  # github | curseforge | modrinth
    ref: str  # repo / slug
    side: str = "both"
    version: str | None = None
    channel: str | None = None
    asset: str | None = None
    tag: str | None = None
    id: str = ""
    folder: str = "mods"
    filename: str | None = None
    renderer: str | None = None  # None = in every variant

    @property
    def base(self) -> Path:
        """Where the metafile lives: pack/ for shared + default-variant mods, else variants/<name>/."""
        if self.renderer and self.renderer != DEFAULT_VARIANT:
            return VARIANT_SRC / self.renderer
        return PACK

    @property
    def meta_path(self) -> Path:
        return (self.base / self.folder / f"{self.id}.pw.toml") if self.folder else (self.base / f"{self.id}.pw.toml")

    @property
    def rel(self) -> str:
        return self.meta_path.relative_to(self.base).as_posix()


def load_entries() -> tuple[dict, list[Entry]]:
    cfg = tomllib.loads(MODS_TOML.read_text(encoding="utf-8"))
    settings = cfg.get("settings", {})
    entries: list[Entry] = []
    seen: set[str] = set()
    for i, m in enumerate(cfg.get("mod", []), 1):
        srcs = [k for k in ("github", "curseforge", "modrinth") if k in m]
        if len(srcs) != 1:
            die(f"mods.toml entry #{i} ({m.get('name', '?')}): needs exactly one of github/curseforge/modrinth")
        src = srcs[0]
        ref = str(m[src]).strip()
        if src == "github":
            ref = re.sub(r"^https?://github\.com/", "", ref).strip("/")
            ref = "/".join(ref.split("/")[:2])
        name = m.get("name") or ref.split("/")[-1]
        if src in ("curseforge", "modrinth"):
            default_id = ref  # packwiz names metafiles after the project slug
        else:
            default_id = slugify(name)
        e = Entry(
            raw=m, name=name, source=src, ref=ref,
            side=m.get("side", "both"),
            version=str(m["version"]) if "version" in m else None,
            channel=m.get("channel"),
            asset=m.get("asset"), tag=m.get("tag"),
            id=m.get("id", default_id),
            folder=m.get("folder", "mods"),
            filename=m.get("filename"),
            renderer=m.get("renderer"),
        )
        if e.side not in ("both", "client", "server"):
            die(f"{name}: side must be both/client/server")
        if e.renderer is not None and e.renderer not in VARIANTS:
            die(f"{name}: renderer must be one of {', '.join(VARIANTS)}")
        if e.renderer and e.renderer != DEFAULT_VARIANT:
            if src != "github":
                die(f"{name}: renderer-only mods outside pack/ must be GitHub mods (packwiz only manages pack/)")
            if e.side == "both":
                die(f"{name}: renderer-only mods must be side = \"client\" (the server runs pack/)")
        if e.rel in seen:
            die(f"duplicate metafile {e.rel} - give one of the entries an explicit id")
        if src in ("curseforge", "modrinth") and e.id != ref:
            die(f"{name}: custom id is not supported for {src} mods (packwiz names them after the slug)")
        seen.add(e.rel)
        entries.append(e)
    return settings, entries


# ───────────────────────────── GTNH manifest ────────────────────────
_gtnh_cache: dict | None = None


def gtnh_stable() -> tuple[str, dict[str, str]]:
    """(release, {repo-name-lower: version}) from the newest stable GT:NH manifest."""
    global _gtnh_cache
    if _gtnh_cache is None:
        files = gh_api(f"repos/{DAXXL}/contents/releases/manifests")
        stable = [f["name"][:-5] for f in files if re.fullmatch(r"\d+(\.\d+)+\.json", f["name"])]  # no RC/beta
        if not stable:
            die("could not find a stable GT:NH manifest")
        newest = max(stable, key=version_key)
        data = json.loads(http_get(
            f"https://api.github.com/repos/{DAXXL}/contents/releases/manifests/{newest}.json",
            accept="application/vnd.github.raw"))
        _gtnh_cache = {"release": newest,
                       "mods": {k.lower(): v["version"] for k, v in data.get("github_mods", {}).items()}}
    return _gtnh_cache["release"], _gtnh_cache["mods"]


# ───────────────────────────── GitHub resolution ─────────────────────
_release_cache: dict[str, list] = {}


def releases(repo: str) -> list:
    if repo not in _release_cache:
        out = []
        for page in (1, 2, 3):
            batch = gh_api(f"repos/{repo}/releases?per_page=100&page={page}")
            out += batch
            if len(batch) < 100:
                break
        _release_cache[repo] = out
    return _release_cache[repo]


def matching_assets(e: Entry, rel: dict) -> list[dict]:
    assets = rel.get("assets", [])
    if e.asset:
        rx = re.compile(e.asset)
        return [a for a in assets if rx.search(a["name"])]
    return [a for a in assets if a["name"].lower().endswith(".jar") and not EXCLUDE_ASSET.search(a["name"])]


@dataclass
class Resolved:
    tag: str
    filename: str
    url: str
    digest: str | None
    why: str


def resolve_github(e: Entry, settings: dict, resolved_tags: dict[str, str]) -> Resolved:
    rels = [r for r in releases(e.ref) if not r.get("draft") and not r.get("prerelease")]
    if e.tag:
        rx = re.compile(e.tag)
        rels = [r for r in rels if rx.search(r["tag_name"])]
    rels = [r for r in rels if matching_assets(e, r)]
    if not rels:
        die(f"{e.name}: no usable releases in {e.ref} (check tag/asset filters)")

    owner = e.ref.split("/")[0].lower()
    channel = e.channel or (settings.get("gtnh_channel", "gtnh-stable") if owner in GTNH_ORGS else "latest")
    chosen, why = None, ""
    if e.version:
        chosen = next((r for r in rels if r["tag_name"] == e.version), None)
        if not chosen:
            die(f"{e.name}: pinned version {e.version!r} not found in {e.ref} releases")
        why = "pinned"
    elif channel == "gtnh-stable":
        rel_name, mods = gtnh_stable()
        want = mods.get(e.ref.split("/")[1].lower())
        if want:
            chosen = next((r for r in rels if r["tag_name"] == want), None)
            why = f"GT:NH {rel_name}"
            if not chosen:
                log(f"    ! {e.name}: GT:NH {rel_name} uses {want}, but no such release - using latest")
        if not chosen:
            why = why or "latest (not in GT:NH)"
    if not chosen:
        chosen = max(rels, key=lambda r: version_key(r["tag_name"]))
        why = why if why.startswith("latest") else "latest"

    files = matching_assets(e, chosen)
    if len(files) > 1:
        die(f"{e.name}: release {chosen['tag_name']} has several matching files "
            f"({', '.join(a['name'] for a in files)}) - add an `asset = '<regex>'` to mods.toml")
    a = files[0]
    digest = a.get("digest") or None
    if digest and digest.startswith("sha256:"):
        digest = digest[7:]
    else:
        digest = None
    return Resolved(chosen["tag_name"], a["name"], a["browser_download_url"], digest, why)


def still_matches(e: Entry, old: dict) -> bool:
    """Does the current file still satisfy repo / tag / asset rules from mods.toml?"""
    m = re.match(r"https://github\.com/([^/]+/[^/]+)/releases/download/([^/]+)/([^/]+)$",
                 old.get("download", {}).get("url", ""))
    if not m or m.group(1).lower() != e.ref.lower():
        return False
    tag, asset = urllib.parse.unquote(m.group(2)), urllib.parse.unquote(m.group(3))
    if e.tag and not re.search(e.tag, tag):
        return False
    if e.asset and not re.search(e.asset, asset):
        return False
    return not e.filename or old.get("filename") == e.filename


def apply_github(e: Entry, settings: dict, bump: bool, dry: bool, changes: list) -> None:
    path = e.meta_path
    old = read_meta(path)
    if old and not bump and not e.version and still_matches(e, old):
        # keep whatever is there, just keep name/side in sync
        if old.get("side") != e.side or old.get("name") != e.name:
            if not dry:
                write_url_meta(path, e.name, old["filename"], e.side, old["download"]["url"], old["download"]["hash"])
        return
    r = resolve_github(e, settings, {})
    target_name = e.filename or r.filename
    old_url = old.get("download", {}).get("url")
    if old_url == r.url and old.get("filename") == target_name and old.get("side") == e.side and old.get("name") == e.name:
        return
    if old_url != r.url or old.get("filename") != target_name:
        changes.append((e.name, old.get("filename"), f"{target_name}", r.why))
        log(f"  {'~' if old else '+'} {e.name}: {old.get('filename', '-')} -> {target_name}  [{r.why}]")
    if dry:
        return
    hash_ = r.digest
    if not hash_ and old_url == r.url:
        hash_ = old.get("download", {}).get("hash")
    if not hash_:
        hash_ = sha256_of_url(r.url)
    write_url_meta(path, e.name, target_name, e.side, r.url, hash_)


# ───────────────────────────── CurseForge / Modrinth ─────────────────
def cf_project(slug: str) -> dict:
    """Look up a CurseForge *mod* by slug via cfwidget (no API key needed)."""
    url = f"https://api.cfwidget.com/minecraft/mc-mods/{slug}"
    for attempt in range(6):
        req = urllib.request.Request(url, headers={"User-Agent": "yaderniy-pizdez-pack"})
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                if r.status == 202:  # cfwidget is fetching it for the first time
                    time.sleep(10)
                    continue
                return json.load(r)
        except urllib.error.HTTPError as ex:
            if ex.code == 404:
                die(f"CurseForge mod '{slug}' not found - copy the slug from the mod's CurseForge URL")
            if attempt == 5:
                raise
            time.sleep(5)
    die(f"cfwidget kept returning 'queued' for {slug}")


def cf_has_1710(p: dict) -> bool:
    return any("1.7.10" in f.get("versions", []) for f in p.get("files", []))


def apply_packwiz_source(e: Entry, dry: bool, changes: list) -> None:
    path = e.meta_path
    old = read_meta(path)
    cmd = "curseforge" if e.source == "curseforge" else "modrinth"
    pinned_ok = True
    if old and e.version:
        cur = str(old.get("update", {}).get(cmd, {}).get("file-id" if cmd == "curseforge" else "version", ""))
        pinned_ok = cur == e.version
    if old and pinned_ok:
        if old.get("side") != e.side and not dry:
            set_meta_side(path, e.side)
        return
    log(f"  {'~' if old else '+'} {e.name} ({cmd}:{e.ref}{' @' + e.version if e.version else ''})")
    if dry:
        changes.append((e.name, old.get("filename"), "(new)", cmd))
        return
    if old:
        path.unlink()
    args = [cmd, "add", e.ref]
    if cmd == "curseforge":
        # resolve the slug to a project id first: `packwiz curseforge add <slug>` falls back
        # to a fuzzy search (and an interactive menu) when the slug is not an exact mod slug
        proj = cf_project(e.ref)
        if not cf_has_1710(proj):
            die(f"{e.name}: CurseForge project '{proj.get('title')}' has no 1.7.10 files")
        args = [cmd, "add", "--addon-id", str(proj["id"])]
    if e.version:
        args += ["--file-id", e.version] if cmd == "curseforge" else ["--version-id", e.version]
    # answer "n" to "add dependencies?" - dependencies must be listed in mods.toml explicitly,
    # otherwise packwiz would pull CurseForge duplicates of GitHub-managed mods.
    run_packwiz(args, stdin="n\n")
    if not path.exists():
        made = sorted((PACK / e.folder).glob("*.pw.toml"), key=lambda p: p.stat().st_mtime)
        die(f"{e.name}: packwiz did not create {e.rel} (newest metafile: {made[-1].name if made else '-'}). "
            f"Is the slug right?")
    set_meta_side(path, e.side)
    if e.version:
        run_packwiz(["pin", e.id], check=False)
    new = read_meta(path)
    changes.append((e.name, old.get("filename"), new.get("filename"), cmd))


# ───────────────────────────── index ────────────────────────────────
def refresh_index() -> None:
    if packwiz_bin():
        run_packwiz(["refresh"])
        return
    index_dir(PACK)
    log("  (index refreshed without packwiz)")


def index_dir(pack_dir: Path, preserve: set[str] = frozenset()) -> None:
    """Minimal re-implementation of `packwiz refresh` for the pack in pack_dir."""
    ignore = {"pack.toml", "index.toml", ".packwizignore"}
    pats = []
    pi = pack_dir / ".packwizignore"
    if pi.exists():
        pats = [l.strip() for l in pi.read_text().splitlines() if l.strip() and not l.startswith("#")]
    import fnmatch
    files = []
    for p in sorted(pack_dir.rglob("*")):
        if not p.is_file():
            continue
        rel = p.relative_to(pack_dir).as_posix()
        if rel in ignore or any(fnmatch.fnmatch(rel, pt.strip("/")) or rel.startswith(pt.strip("/") + "/") for pt in pats):
            continue
        files.append((rel, hashlib.sha256(p.read_bytes()).hexdigest(), rel.endswith(".pw.toml")))
    lines = ['hash-format = "sha256"', ""]
    for rel, h, meta in files:
        lines += ["[[files]]", f"file = {toml_str(rel)}", f"hash = {toml_str(h)}"]
        if meta:
            lines.append("metafile = true")
        if rel in preserve:
            lines.append("preserve = true")
        lines.append("")
    (pack_dir / "index.toml").write_text("\n".join(lines), encoding="utf-8")
    ih = hashlib.sha256((pack_dir / "index.toml").read_bytes()).hexdigest()
    pt = (pack_dir / "pack.toml").read_text(encoding="utf-8")
    pt = re.sub(r'(?ms)(\[index\].*?^hash\s*=\s*)"[^"]*"', rf'\g<1>"{ih}"', pt, count=1)
    (pack_dir / "pack.toml").write_text(pt, encoding="utf-8")


def build_variants(entries: list[Entry]) -> None:
    """Generate pack-<variant>/ for every non-default renderer from pack/ + variants/<name>/."""
    for v in VARIANTS:
        if v == DEFAULT_VARIANT:
            continue
        out = ROOT / f"pack-{v}"
        drop = {e.meta_path.resolve() for e in entries if e.renderer and e.renderer != v and e.base == PACK}
        if out.exists():
            shutil.rmtree(out)
        for src_dir in (PACK, VARIANT_SRC / v):
            if not src_dir.exists():
                continue
            for p in sorted(src_dir.rglob("*")):
                if not p.is_file() or p.name == "index.toml" or p.resolve() in drop:
                    continue
                dst = out / p.relative_to(src_dir)
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(p, dst)
        pt = (out / "pack.toml").read_text(encoding="utf-8")
        pt = re.sub(r'(?m)^name\s*=\s*"([^"]*)"', lambda m: f'name = "{m.group(1)} ({v.capitalize()})"', pt, count=1)
        (out / "pack.toml").write_text(pt, encoding="utf-8")
        missing = PRESERVE.get(v, set()) - {p.relative_to(out).as_posix() for p in out.rglob("*") if p.is_file()}
        if missing:
            die(f"PRESERVE lists files that are not in {out.name}/: {', '.join(sorted(missing))}")
        index_dir(out, PRESERVE.get(v, set()))
        n = sum(1 for _ in out.rglob("*.pw.toml"))
        log(f"  built {out.name}/ ({n} metafiles)")


# ───────────────────────────── commands ─────────────────────────────
def managed_dirs(entries: list[Entry]) -> set[Path]:
    dirs = {(e.base / e.folder) if e.folder else e.base for e in entries} | {PACK / "mods"}
    return dirs | {VARIANT_SRC / v / "mods" for v in VARIANTS if v != DEFAULT_VARIANT}


def remove_orphans(entries: list[Entry], dry: bool, changes: list) -> None:
    wanted = {e.meta_path.resolve() for e in entries}
    for d in managed_dirs(entries):
        for p in sorted(d.glob("*.pw.toml")):
            if p.resolve() not in wanted:
                m = read_meta(p)
                log(f"  - {m.get('name', p.stem)} (removed from mods.toml)")
                changes.append((m.get("name", p.stem), m.get("filename"), None, "removed"))
                if not dry:
                    p.unlink()


def write_changelog(changes: list, title: str) -> None:
    if not changes:
        return
    today = _dt.date.today().isoformat()
    lines = [f"## {today} — {title}", ""]
    for name, old, new, why in changes:
        if new is None:
            lines.append(f"- **removed** {name} (`{old}`)")
        elif not old:
            lines.append(f"- **added** {name} → `{new}`")
        else:
            lines.append(f"- {name}: `{old}` → `{new}`")
    lines.append("")
    prev = CHANGELOG.read_text(encoding="utf-8") if CHANGELOG.exists() else "# Changelog\n\n"
    head, _, rest = prev.partition("\n\n")
    CHANGELOG.write_text(f"{head}\n\n" + "\n".join(lines) + "\n" + rest, encoding="utf-8")


def cmd_sync(bump: bool, only: set[str] | None, dry: bool) -> int:
    settings, entries = load_entries()
    if bump and settings.get("gtnh_channel", "gtnh-stable") == "gtnh-stable":
        rel, _ = gtnh_stable()
        log(f"GTNH-org mods follow GT:NH {rel} (stable)")
    changes: list = []
    sel = [e for e in entries if not only or e.id in only or e.name in only]
    if only and not sel:
        die(f"no mods match {', '.join(only)} (use the id/name from mods.toml)")
    log("GitHub mods:")
    for e in sel:
        if e.source == "github":
            apply_github(e, settings, bump, dry, changes)
    log("CurseForge / Modrinth mods:")
    for e in sel:
        if e.source != "github":
            apply_packwiz_source(e, dry, changes)
    if not only:
        remove_orphans(entries, dry, changes)

    if bump and any(e.source != "github" for e in sel):
        if dry:
            run_packwiz(["update", "--all"] if not only else ["update", *[e.id for e in sel if e.source != "github"]],
                        stdin="n\n", check=False)
        else:
            before = {p: read_meta(p).get("filename") for p in PACK.rglob("*.pw.toml")}
            targets = [e for e in sel if e.source != "github"]
            if only:
                for e in targets:
                    run_packwiz(["update", e.id, "-y"], check=False)
            else:
                run_packwiz(["update", "--all", "-y"], check=False)
            for p in PACK.rglob("*.pw.toml"):
                new = read_meta(p).get("filename")
                if before.get(p) and new != before[p]:
                    changes.append((read_meta(p).get("name", p.stem), before[p], new, "packwiz"))

    if dry:
        log(f"\n{len(changes)} change(s) available." if changes else "\nEverything is up to date.")
        return 0
    refresh_index()
    build_variants(entries)
    write_changelog(changes, "update" if bump else "sync")
    log(f"\nDone: {len(changes)} change(s).")
    return 0


def cmd_lookup() -> int:
    """Validate every CurseForge slug in mods.toml (id, title, newest 1.7.10 file)."""
    _, entries = load_entries()
    bad = 0
    for e in entries:
        if e.source != "curseforge":
            continue
        try:
            p = cf_project(e.ref)
        except SystemExit:
            bad += 1
            continue
        files = sorted((f for f in p.get("files", []) if "1.7.10" in f.get("versions", [])),
                       key=lambda f: f.get("uploaded_at", ""), reverse=True)
        top = files[0] if files else {}
        ok = "ok " if files else "NO-1.7.10"
        bad += 0 if files else 1
        log(f"{ok:9} {e.ref:28} id={p.get('id'):<8} {p.get('title', '')[:34]:34} "
            f"{top.get('name', '-')} ({top.get('uploaded_at', '')[:10]}, {top.get('type', '')})")
    return 1 if bad else 0


def cmd_list() -> int:
    _, entries = load_entries()
    for e in entries:
        m = read_meta(e.meta_path)
        tag = f"[{e.renderer}]" if e.renderer else ""
        log(f"{e.side:6} {e.source:10} {e.name + ' ' + tag:40} {m.get('filename', '(not synced)')}")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("sync", help="add/remove mods to match mods.toml, no version bumps")
    up = sub.add_parser("update", help="update mods (all, or the given ids/names)")
    up.add_argument("mods", nargs="*")
    sub.add_parser("check", help="show available updates without changing anything")
    sub.add_parser("list", help="list mods and their current files")
    sub.add_parser("lookup", help="validate CurseForge slugs (needs internet access to cfwidget)")
    a = ap.parse_args()
    if sys.version_info < (3, 11):
        die("Python 3.11+ required")
    if a.cmd == "sync":
        return cmd_sync(bump=False, only=None, dry=False)
    if a.cmd == "update":
        return cmd_sync(bump=True, only=set(a.mods) or None, dry=False)
    if a.cmd == "check":
        return cmd_sync(bump=True, only=None, dry=True)
    if a.cmd == "lookup":
        return cmd_lookup()
    return cmd_list()


if __name__ == "__main__":
    sys.exit(main())
