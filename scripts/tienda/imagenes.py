"""El ícono de 512 y el gráfico de 1024 × 500 de Google Play, con el logo y el cuerpo que dibuja la app.

    python scripts/tienda/imagenes.py [ruta de Edge o Chrome]

Deja las imágenes en docs/tienda.
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
OUT = ROOT / "docs/tienda"
STROKES = ROOT / "app/src/main/java/com/schwarckstudio/lionfitness/ui/components/exercises/BodyStrokes.kt"
BROWSER = sys.argv[1] if len(sys.argv) > 1 else r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
GROUND, INK = "#379B9B", "#06282b"
LINES = {"es": "Qué toca hoy,<br>y si vas a más.", "en": "What to train today,<br>and whether you’re gaining."}
WORKED = ("LAT", "TERES", "TRAPS", "RHOMB", "DELT_REAR", "INFRA")
HELPING = ("TRICEPS", "DELT")


def lion():
    """El logo, en el lienzo de 108 del ícono adaptable."""
    xml = (RES / "drawable/ic_launcher_foreground.xml").read_text(encoding="utf-8")
    number = lambda name: float(re.search(rf'{name}="([^"]+)"', xml)[1])
    paths = "".join(
        f'<path d="{re.search(r"pathData=.([^\"]+)", path)[1]}" fill="#fff" fill-opacity="{(re.search(r"fillAlpha=.([0-9.]+)", path) or [0, 1])[1]}"/>'
        for path in re.findall(r"<path[^>]*?/>", xml, re.S)
    )
    to_108 = f"scale({108 / number('viewportWidth')} {108 / number('viewportHeight')})"
    return f'<g transform="{to_108} translate({number("translateX")} {number("translateY")}) scale({number("scaleX")} {number("scaleY")})">{paths}</g>'


def back():
    """El cuerpo de espaldas con el tirón marcado."""
    code = STROKES.read_text(encoding="utf-8")
    code = code[code.index("val manBack = BodySide("):]
    code = code[:code.index("\n    )")]
    both = lambda path, look: f'<path d="{path}" {look}/><path d="{path}" transform="translate(400 0) scale(-1 1)" {look}/>'
    drawn = f'<g opacity=".42">{both(re.search(r"BodySide\(\s*\"([^\"]+)\"", code)[1], f"fill=\"{INK}\"")}</g>'
    for part, path in re.findall(r'BodyStroke\((null|MusclePart\.\w+), "([^"]+)"', code):
        name = part.replace("MusclePart.", "")
        drawn += both(path, 'fill="#fff"' if name.startswith(WORKED) else 'fill="#fff" fill-opacity=".62"' if name.startswith(HELPING) else f'fill="{INK}" fill-opacity=".3"')
    return drawn


def shoot(name, width, height, html):
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        page = Path(folder) / "page.html"
        page.write_text(f'<meta charset="utf-8"><body style="margin:0;background:{GROUND}">{html}', encoding="utf-8")
        subprocess.run([
            BROWSER, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1", "--allow-file-access-from-files",
            f"--window-size={width},{height}", f"--user-data-dir={folder}/profile", f"--screenshot={OUT / name}", page.as_uri()
        ], check=True, capture_output=True, timeout=60)
    print(name)


def graphic(line):
    fonts = "".join(f"@font-face{{font-family:{name};src:url({(RES / 'font' / file).as_uri()});font-weight:300 700}}" for name, file in (("Anton", "anton_regular.ttf"), ("Quicksand", "quicksand_variable.ttf")))
    return f"""<style>{fonts}body{{width:1024px;height:500px;overflow:hidden;position:relative;color:#fff}}svg,div{{position:absolute}}
h1{{font:400 108px/1 Anton;margin:0;letter-spacing:.5px}}p{{font:700 34px/1.25 Quicksand;margin:22px 0 0}}</style>
<svg style="left:572px;top:-118px" width="500" height="1112" viewBox="0 0 400 890">{back()}</svg><div style="left:64px;top:156px"><h1>LionFitness</h1><p>{line}</p></div>"""


OUT.mkdir(parents=True, exist_ok=True)
# De los 108 del ícono adaptable se ven los 72 del medio
shoot("icono-512.png", 512, 512, f'<svg width="512" height="512" viewBox="18 18 72 72" style="display:block">{lion()}</svg>')
for language, line in LINES.items():
    shoot(f"grafico-{language}.png", 1024, 500, graphic(line))
