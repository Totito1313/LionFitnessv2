#!/usr/bin/env bash
# Arma la release del teléfono y la del reloj, tal como salen de Google Play (R8 y sacadas del AAB), y firma los APK para instalarlos directamente.
#
#   LION_KEYSTORE=/ruta/llave.jks LION_KEYSTORE_PASSWORD=… scripts/armar_release.sh [salida] [opciones de gradle]
#
# La llave no está en el repo, que es público. Tiene que ser siempre la misma: con otra, Android obliga a desinstalar y se pierden los datos.
# El AAB se queda sin firmar: ese lo firma quien publica, con la suya.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${LION_KEYSTORE:?falta la ruta de la llave}" "${LION_KEYSTORE_PASSWORD:?falta su clave}"
out="${1:-build/release}"
shift || true
sdk="${ANDROID_HOME:-${LOCALAPPDATA:-$HOME}/Android/Sdk}"
signer="$(ls -d "${sdk//\\//}"/build-tools/*/lib/apksigner.jar | sort -V | tail -1)"

./gradlew :app:bundleRelease :app:packageReleaseUniversalApk :wear:bundleRelease :wear:assembleRelease "$@"

commit="$(git rev-parse --short HEAD)"
mkdir -p "$out"
sign() {
  local from
  from="$(ls -t $1 | head -1)"
  java -jar "$signer" sign --ks "$LION_KEYSTORE" --ks-key-alias "${LION_KEY_ALIAS:-lionfitness}" --ks-pass env:LION_KEYSTORE_PASSWORD --out "$2" "$from"
  rm -f "$2.idsig"
  java -jar "$signer" verify "$2" && echo "listo: $2"
}
sign "app/build/outputs/apk_from_bundle/release/*.apk" "$out/LionFitness-$commit.apk"
sign "wear/build/outputs/apk/release/*.apk" "$out/LionFitness-reloj-$commit.apk"
