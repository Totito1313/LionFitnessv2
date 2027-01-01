#!/usr/bin/env python3
"""Captura todas las pantallas de la app, en claro y en oscuro, sin teléfono ni emulador.

    python3 scripts/capturas/capturas.py                 # todas, en build/capturas/claro y /oscuro
    python3 scripts/capturas/capturas.py --solo D1,D2    # solo las que empiezan así
    python3 scripts/capturas/capturas.py --ahorro        # con el ahorro de batería: solo en oscuro, que es como se ve

Los pasos están en `pasos.kt.txt`: un tramo por cada `//--`, y en cada tramo los pasos van en orden (D2 toca algo
que dejó abierto D1, así que `--solo D2` sin D1 falla). Un tramo que empieza por `//EMPTY` corre sin datos.
Sirve en Windows, macOS y Linux. Necesita el SDK de Android, como cualquier compilación.
"""
import argparse
import glob
import os
import pathlib
import re
import shutil
import subprocess
import sys

AQUI = pathlib.Path(__file__).resolve().parent
RAIZ = AQUI.parent.parent
TMP = RAIZ / "app/src/test/java/com/schwarckstudio/lionfitness/tmp"
RESULTADOS = RAIZ / "app/build/test-results/testDebugUnitTest"


def clases(pasos: str, ahorro: bool) -> str:
    """Dos clases de prueba (claro y oscuro) por cada tramo."""
    kotlin = ""
    for i, tramo in enumerate(pasos.split("//--\n")):
        vacio = str(tramo.startswith("//EMPTY")).lower()
        kotlin += f"private fun pasos{i}(t: Tour): List<Pair<String, () -> Unit>> = with(t) {{ listOf(\n{tramo}\n) }}\n"
        for tema, oscuro in (("Claro", "false"), ("Oscuro", "true"))[ahorro:]:
            kotlin += (
                "@RunWith(RobolectricTestRunner::class)\n@GraphicsMode(GraphicsMode.Mode.NATIVE)\n"
                '@Config(sdk = [35], qualifiers = "es-rES-w411dp-h891dp-xhdpi")\n'
                f"class Recorrido{tema}{i}Test : Tour({oscuro}) {{ "
                f"override val empty get() = {vacio}; override fun steps() = pasos{i}(this) }}\n"
            )
    return kotlin


def main() -> int:
    opciones = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    opciones.add_argument("--salida", default=str(RAIZ / "build/capturas"))
    opciones.add_argument("--solo", help="prefijos separados por comas: B1,F1")
    opciones.add_argument("--ahorro", action="store_true", help="con el ahorro de batería encendido")
    args = opciones.parse_args()

    salida = pathlib.Path(args.salida).resolve()
    pasos = (AQUI / "pasos.kt.txt").read_text(encoding="utf-8")
    base = (AQUI / "Recorrido.kt.txt").read_text(encoding="utf-8")
    entorno = {**os.environ, "CAPTURAS": str(salida)}
    if args.ahorro:
        entorno["AHORRO"] = "1"
    if args.solo:
        entorno["SOLO"] = args.solo

    for viejo in glob.glob(str(RESULTADOS / "*Recorrido*.xml")):
        os.remove(viejo)
    gradle = [str(RAIZ / "gradlew.bat")] if os.name == "nt" else ["sh", str(RAIZ / "gradlew")]
    TMP.mkdir(parents=True, exist_ok=True)
    try:
        (TMP / "Recorrido.kt").write_text(base.replace("//PASOS\n", clases(pasos, args.ahorro)), encoding="utf-8")
        codigo = subprocess.run(
            [*gradle, ":app:testDebugUnitTest", "--rerun", "--tests", "*Recorrido*", "--console=plain", "-Dorg.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8"],
            cwd=RAIZ, env=entorno,
        ).returncode
    finally:
        # No se queda en el repo: la suite normal no debe correrlo
        shutil.rmtree(TMP, ignore_errors=True)

    texto = "".join(pathlib.Path(f).read_text(encoding="utf-8") for f in glob.glob(str(RESULTADOS / "*Recorrido*.xml")))
    fallas = sorted(set(re.findall(r"CAPTURA FALLA [^\n]*", texto)))
    print(f"\n{texto.count('CAPTURA ok')} capturas en {salida}")
    print("\n".join(fallas))
    return 1 if codigo or fallas else 0


if __name__ == "__main__":
    sys.exit(main())
