#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
PY="${PYTHON:-python3}"

if [ "${1:-}" = "--install" ]; then
  "$PY" -m pip install --disable-pip-version-check -r requirements.txt pyinstaller
fi

if [ ! -f app/assets/icon.png ]; then
  "$PY" scripts/make_icon.py
fi

"$PY" -m PyInstaller --noconfirm --clean --windowed --onedir \
  --name TuneKuo \
  --icon "$ROOT/app/assets/icon.png" \
  --add-data "$ROOT/app/assets:assets" \
  --hidden-import vlc --hidden-import vlcenv --hidden-import mediakeys \
  --hidden-import instance --hidden-import paths --hidden-import applog \
  --hidden-import PIL.Image --hidden-import PIL.ImageTk \
  --distpath dist --workpath build --specpath build \
  app/main.py

BUILD_ROOT="$ROOT" "$PY" - <<'PYEOF'
import glob, os, re, shutil, subprocess
d = os.path.join(os.environ["BUILD_ROOT"], "dist", "TuneKuo", "_internal")
if not os.path.isdir(d):
    raise SystemExit
forced = ("libvlccore.so.9", "libvlc.so.5", "libvlc.so")
bdir = os.path.join(d, "_vlc_conflict_backup")
os.makedirs(bdir, exist_ok=True)
deps = set()
for so in glob.glob("/usr/lib/vlc/plugins/**/*.so", recursive=True):
    try:
        deps.update(re.findall(r"lib[A-Za-z0-9+._-]+\.so[0-9.]*",
                    subprocess.run(["ldd", so], capture_output=True, text=True, timeout=10).stdout))
    except Exception:
        pass
moved = 0
for f in os.listdir(d):
    if ".so" not in f or f.startswith("libpython"):
        continue
    base = re.sub(r"-[0-9a-f]{8}\.so", ".so", f)
    m = re.match(r"^(lib[A-Za-z0-9+._-]+?\.so(?:\.[0-9]+)*)", base)
    if not m:
        continue
    name = m.group(1)
    stem = name.split(".so")[0] + ".so"
    hit = name in forced or any(x == name or x.startswith(stem) for x in deps)
    if hit:
        try:
            shutil.move(os.path.join(d, f), os.path.join(bdir, f))
            moved += 1
        except Exception:
            pass
print(f"vlc-conflict cleanup: moved {moved} libs")
PYEOF

cp "$ROOT/../VERSION" dist/TuneKuo/VERSION

echo
echo "打包完成：$ROOT/dist/TuneKuo/TuneKuo"
echo "装到用户目录（含默认播放器注册）：desktop/linux/install.sh"
