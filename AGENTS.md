# LionFitness: instrucciones para agentes

App de Android para entrenar fuerza: saber qué toca hoy, registrarlo sin fricción y ver si se progresa.
El método de este archivo viene de CeroFiao, adaptado a este proyecto.

## Antes de tocar nada

1. Lee [`docs/REGISTRO_FUNCIONES.md`](docs/REGISTRO_FUNCIONES.md): qué hay, qué falta y **en qué orden**. Es el plan vigente.
2. Lee la última entrada de [`docs/BITACORA.md`](docs/BITACORA.md): dónde quedó la sesión anterior y qué no se comprobó.
3. Si vas a cambiar una pantalla, lee [`DESIGN.md`](DESIGN.md).
4. Si vas a proponer algo, mira antes [`docs/MAESTRO.md`](docs/MAESTRO.md): propósito, ideas ya habladas y las descartadas.

El resto de documentos está en [`docs/MASTER_INDEX.md`](docs/MASTER_INDEX.md). La memoria de un agente no pasa a otro:
lo que no quede escrito aquí se pierde.

## Reglas que no se rompen

**Producto**
- Nunca se pierde un entrenamiento y nunca se muestra un dato inventado.
- La app sirve entera sin cuenta y sin conexión. La cuenta añade, no desbloquea lo básico.
- Un botón que no hace nada no se publica. Mejor quitarlo que dejarlo de adorno.

**Interfaz** (detalle en `DESIGN.md`)
- Todo color sale de `LionTheme.colors`, todo tamaño de letra de `LionType`, todo texto de `strings.xml` en español **y** en inglés.
- Nada lleva números propios: separaciones de `LionSpace`, tamaños de `LionSize` y `LionIcon`, opacidades de `LionVeil`, tiempos y resortes de `LionTheme.tokens`. Un
  token nuevo lleva su mando en Administración.
- Cada cambio se mira en claro y en oscuro.
- Una sola barra superior (`ConfigureTopBar`) y una sola barra de navegación. La barra de navegación no se toca salvo que se pida.
- Antes de crear una pieza, búscala en `ui/components/kit`. Si sirve para dos pantallas, va ahí.

**Datos**
- Room es la única fuente de verdad. La red solo la alimenta.
- Nada se borra al actualizar. Cada cambio de tabla sube la versión, trae su migración con prueba y deja su esquema en `app/schemas`.
- Lo que son varias escrituras de una misma acción va en una sola transacción.
- Las estadísticas se calculan de las series guardadas; no se guardan aparte.

**Código**
- Las reglas (récords, volumen, orden de superseries, músculos) son funciones puras en `domain/logic`, con prueba.
- Un `StateFlow<UiState>` por pantalla. Un ViewModel no conoce Compose.
- Comentarios en español y solo donde el código no se explica. Nombres de pruebas en inglés.
- Fuera de Compose, los textos cortos usan `inLanguage("es", "en")`.
- El repositorio es **público**: nada de claves privadas, datos personales ni material sin licencia. Las fotos de
  free-exercise-db no son de dominio público; sus textos sí.

`ProjectRulesTest` comprueba solo varias de estas reglas. Si falla, se arregla el código, no la prueba.

## Cómo se trabaja

1. **Un código por función**: `LF-xxxx`. La centena es el área (ver el registro). El commit lo lleva en el título:
   `[LF-107] Superseries en las rutinas`.
2. **Primero la regla, luego la pantalla.** Lógica con prueba, después la interfaz.
3. **Comprobar antes de afirmar.** Pruebas, APK y capturas en los dos temas. Lo que no se pudo comprobar se dice.
4. **Commits pequeños que funcionan solos**, en la rama de trabajo. Sin pull request salvo que se pida.

### Listo significa

- [ ] Funciona sin conexión y sin cuenta.
- [ ] Tiene estado vacío, y de error si puede fallar.
- [ ] Está en español e inglés, en claro y oscuro, y se entiende con TalkBack.
- [ ] La regla tiene prueba y la suite entera pasa.

### APK para probar en el teléfono y en el reloj

Cada versión final, y cada tanda de cambios que haya que probar, termina con los dos APK en **release**. No hay una variante aparte para probar: se prueba lo que se publica, con su nombre.

- **`scripts/armar_release.sh`** los arma como Google Play (R8, código y recursos, perfil base, sacados del AAB) y los firma. Lo que R8 no puede quitar está en `app/proguard-rules.pro`.
- **Sin cuenta** se entra con «Seguir sin cuenta», como cualquiera.
- **Lo que está en revisión** (Suplementos, LF-434) no va en lo que sube a Google Play. Con `scripts/armar_release.sh salida -Previsar` sale «LionFitness Revisión», que se instala al lado de la de la tienda.
- **Subidos a GitHub** (*Releases*, como versión previa) o a Drive, y con el enlace en el mensaje final. Si la sesión no
  tiene permiso para crear *releases*, se mandan los archivos por el chat.
- **Al instalar por ADB, mirar antes a qué aparato va.** El teléfono y el reloj comparten paquete y firma: Android deja poner la app del reloj encima de la del teléfono sin avisar, y como su
  número de versión es mayor, luego no deja volver.

**En Android Studio:** hace falta Rabbit 2 (2026.2.2) o más nuevo, por la versión del complemento de Gradle (`agp`). Antes de subirla, mirar que la estable la admita. *Run* instala la de depuración con su propio nombre,
`LionFitness Debug` (`.debug`), al lado de la release: con el mismo chocarían las firmas y habría que desinstalar, con los datos dentro. El AAB firmado sale de *Build › Generate Signed App Bundle*, variante `release`.

La llave va en `LION_KEYSTORE` y `LION_KEYSTORE_PASSWORD`, **nunca en el repo**. Tiene que ser siempre la misma: con otra, Android obliga a desinstalar y se pierden los datos.
La de publicar es otra (`LION_UPLOAD_KEYSTORE`, `LION_UPLOAD_PASSWORD`): sin ella, `bundleRelease` sale sin firmar.

### Al cerrar una sesión

- [ ] Suite completa y `assembleDebug` en verde.
- [ ] `REGISTRO_FUNCIONES.md` con los estados al día y lo nuevo que se pidió. Las ideas sin decidir, en el buzón de `MAESTRO.md`.
- [ ] Entrada en `BITACORA.md`: qué se hizo, qué no se comprobó y por dónde seguir.
- [ ] `DESIGN.md` si cambió una pieza o una regla visual.
- [ ] Commit y push.
- [ ] Los dos APK subidos, si hay algo que probar.

## Comandos

```bash
./gradlew :shared:test :wear:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebug # todo
./gradlew :app:testDebugUnitTest --tests '*LogSetTest*' # una clase
scripts/armar_release.sh                                # la release del teléfono y la del reloj, firmadas para instalarlas
python3 scripts/build_exercise_catalog.py               # rehace el catálogo incluido
python3 scripts/build_server_exercises.py               # nombres y repetidos del catálogo del servidor
python3 scripts/capturas/capturas.py                    # todas las pantallas, en claro y oscuro
java scripts/figuras/Figuras.java                       # redibuja las figuras de los ejercicios
python3 scripts/suplementos/arma.py                     # rehace las fichas de suplementos
```

En cada push, GitHub Actions corre lo mismo y deja el APK en la pestaña *Actions*.

## Mapa del código

| Dónde | Qué |
|---|---|
| `domain/logic` | Reglas puras |
| `:shared` | Lo que se dicen el teléfono y el reloj, y las reglas del entreno en el reloj. Kotlin puro |
| `domain/manager/ActiveWorkoutManager` | El entrenamiento en curso: borrador, descansos, superseries, guardar |
| `service` | Notificación en vivo y aviso del descanso |
| `data/local` | Room, migraciones y catálogo incluido |
| `ui/theme` | Tokens: colores, letra, medidas y movimiento |
| `ui/components/kit` | Piezas de interfaz compartidas |
| `ui/components/blocks` | Los bloques de Inicio, Progreso, Cuerpo y Composición |
| `ui/components/muscles` | La ficha de un músculo, su medalla y la escala de los rangos |
| `ui/components/coach`, `journal`, `photos`, `share`, `challenges` | Consejos y su fuente, el Diario, las fotos, la imagen para compartir y las insignias |
| `ui/components/exercises` | La figura de cada ejercicio: las reglas por el nombre y su índice (`figures.bin`) |
| `ui/components/opening` | La apertura: el león del ícono que ruge y descubre la app |
| `ui/components/navigation` | Barra superior, encabezados que se transforman, barra de navegación |
| `ui/screens` | Una carpeta por área; `admin` es Administración |

Las guías de `.agent/skills` son de principios de 2026. Si contradicen a este archivo o al código, manda el código.
