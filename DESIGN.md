# Diseño de LionFitness

Cómo es la interfaz hoy, en el código. Si algo cambia, este archivo cambia con ello.

## Para quién y dónde

De pie, con una mano, con sudor y entre 60 y 90 segundos por delante. Por eso: cifras grandes, toques grandes,
lo importante abajo y nada que lea como un formulario.

## Reglas

1. **La cifra manda.** Cada pantalla de datos abre con un número grande; lo demás lo explica.
2. **Un color, un significado.** Acento: lo elegido, lo encendido y la acción principal. Azul: datos. Verde: hecho o mejor. Dorado: récord. Rojo: borrar. Morado: superserie. Lo demás, negro, blanco y grises.
3. **Tarjeta sobre fondo, celda dentro de tarjeta.** No se anidan más niveles.
4. **Estados vacíos honestos**: qué aparecerá aquí y una acción para que aparezca.
5. **El color nunca va solo**: siempre con texto o icono.
6. **Nada tiembla.** Lo que aparece o cambia no empuja lo que se está tocando.

## Tokens (`ui/theme/DesignTokens.kt`)

**Ninguna pieza lleva números propios.** Lo que mide, tapa o tarda se lee de `LionTheme.tokens`, y Administración lo cambia en
vivo. En el teléfono solo se guarda lo que se aparte de fábrica.

| Qué | De dónde sale |
|---|---|
| Color, letra y formas | `LionTheme.colors`, `LionType`, `LionShapes` |
| Aire entre las cosas y dentro de ellas | `LionSpace.x2` … `x40`; el número es lo que mide con la densidad de fábrica |
| Alto mínimo de lo que se toca y sitio para el botón fijo de abajo | `LionSpace.touch` (48 dp), `LionSpace.action` |
| Íconos junto a un texto | `LionIcon.Tiny`, `Small`, `Medium`, `Row`, `Large` (14 a 24 dp) |
| Círculos, miniaturas, botones redondos y filas | `LionSize.Dot`, `Small`, `Medium`, `Large`, `Thumb`, `Tile`, `Row`, `Loader` |
| Tiempos y resortes | `tokens.motion`: `quick`, `short`, `medium`, `long`; `slide…` para lo que corre por una pista y `pop…` para lo que salta |
| Cada pieza | `tokens.card`, `blocks`, `button`, `toggle`, `field`, `sheet`, `menu`, `slide`, `topBar`, `header`, `island`, `frost`, `edges` |

Un token nuevo lleva su mando en `ui/screens/admin/Knobs.kt`: `AdminTest` falla si a uno le falta o le sobra. `ProjectRulesTest`
vigila colores, letra, esquinas y separaciones. Siguen con número propio, porque son dibujo y no medida: los discos, las gráficas en
Canvas, el calendario, las ilustraciones y la coreografía de deslizar para confirmar.

**Administración** se abre desde Ajustes › Acerca de, con cinco toques en el nombre de la app o manteniéndolo pulsado. Tiene una
página por familia de piezas con su muestra, un catálogo con todos los componentes e íconos, un laboratorio para probar vibraciones y
animaciones, y la configuración actual para copiarla, pegarla o volver a la de fábrica. Es para quien hace la app: lo que elige
cualquiera está en Ajustes.

## Color (`ui/theme/Colors.kt`)

| Uso | Token |
|---|---|
| Fondo / tarjeta / celda / hoja / menú | `Background`, `CardBackground`, `Cell`, `Sheet`, `Menu` |
| Acento, lo que va encima y el acento como texto | `Primary`, `OnPrimary`, `AccentText` |
| Relleno neutro, el mismo presionado, borde de contorno y opción elegida | `Neutral`, `Hover`, `Separator`, `Segment` |
| Texto | `TextPrimary`, `TextSecondary`, `TextTertiary` |
| Texto con significado | `PositiveText`, `NegativeText`, `WarningText`, `InfoText`, `PurpleText`, `GoldText` |
| Gráficas | `Chart`, `ChartSecond` cuando se comparan dos |
| Relleno de "hecho" y de borrar sin vuelta | `SuccessFill`, `DangerFill` |

**El acento lo elige cada persona** en Ajustes › Apariencia: uno de los ocho (`Accent`; cian si no toca nada) o el que quiera,
arrastrando un punto (`LionColorPicker`). `withAccent` pone encima negro o blanco, el que se lea mejor, y oscurece o aclara
`AccentText` lo justo; el propio, además, se ajusta en cada tema para que se vea. Nunca se pinta texto con `Primary`.

También se elige **hasta dónde llega** (`AccentReach`). *Selección*, la de fábrica: botones, lo elegido, enlaces, isla y fondos; los
datos llevan sus colores. *Forzar acento*: `withAccentEverywhere` tiñe además gráficas, calendario, cuerpo, degradados e insignias con
tonos vecinos. Nunca cambia lo que se entiende por su color: bien, mal, aviso, récord, serie hecha, borrar y discos. Una pantalla no
pregunta por esto: usa `Chart`, `InfoText`… y le llega ya resuelto.

El oscuro es negro puro, así que también sirve a pantallas OLED. Los `*Text` cumplen contraste AA sobre la tarjeta;
los `Accent*` son para rellenos e iconos.

## Degradados, fondo y Frost

Vienen de CeroFiao: son lo que hace que las apps de la casa se reconozcan entre sí.

- **Degradados** (`LionGradients`): agua para la rutina y lo de hoy, brote para la semana, brasa para el programa y el
  resumen. Los `…Deep` son los de tarjetas grandes con texto blanco. Uno por pantalla, y solo en su pieza principal.
- **Fondo** (`lionBackdrop`): sale del acento, girado un poco en cada sección (`Aura`), y de dos tonos vecinos. Hay uno para toda la app,
  detrás de las pantallas: al cambiar de sección cambia de tono, sin apagarse. Cuatro ocupan solo la parte de arriba (Aura, Marea,
  Pincelada y Brisa) y cinco, la pantalla entera (Aurora, Nebulosa, Malla, Relieve y Ondas): estos siguen al dedo y se corren al
  desplazar. `Limpio` lo quita. Se mueve lento, y se queda quieto mientras se entrena o si el teléfono tiene las animaciones apagadas.
  Los de pantalla completa tapan como mucho un 30 % en oscuro y un 20 % en claro (`screenBackdropPeak`), porque encima se lee.
- **Resplandor** (`Modifier.glow`): un color suave detrás de lo que manda en una tarjeta, como el mapa muscular. Uno por
  tarjeta, y ninguno con el fondo `Limpio`.
- **Frost** (`FrostLevel`): hojas y menús (`frostPanel`) y controles sueltos (`frostControl`) dejan ver, desenfocado, lo
  que tapan. Una sola receta para toda la app: tinte 0,6 y desenfoque de 20 dp, sin grano ni borde. Dentro de una tarjeta, un control es un velo.
  Se apaga en Ajustes y entonces todo es liso. En Android 11 no hay desenfoque y los paneles van casi opacos.
  Dentro de una hoja, las celdas son más densas y los textos se ajustan solos para leerse encima (`onFrostSheet`).
- Las tarjetas también lo llevan, sin desenfoque: su color al 78 %, que deja asomar el fondo y se lee igual. Una tarjeta con color
  propio y los campos de cifras al entrenar siguen lisos.

## Letra (`LionType`)

Anton para títulos y cifras (`display(tamaño)`), Quicksand para el resto: `title`, `body`, `secondary`, `caption`,
`label`, `button` y `control` (lo que se toca), `number` (cifras que se alinean) y `micro` (solo dentro de un dibujo). Se pueden cambiar en Ajustes.
Frases con mayúscula solo al principio.

> Anton trae mucho aire arriba y abajo. Si una cifra grande no cuadra, es eso: ver `FigureHeader`.

## Piezas (`ui/components/kit`)

| Pieza | Para qué |
|---|---|
| `LionCard`, `LionCell`, `StatCell`, `Hairline`, `SectionTitle`, `Eyebrow` | Superficies y orden |
| `LionButton`, `LionIconButton`, `LionChip`, `LionTabs`, `LionSegments`, `LionTag` | Acciones y elección |
| `LionSwitch` + `Modifier.switchRow` | Encender y apagar. La fila entera responde, no solo la perilla |
| `LionSlider` | Elegir un valor de una escala; se pega a sus pasos y vibra en cada uno |
| `LionSlideToConfirm` | Lo que no debe pasar por un toque sin querer: terminar o descartar un entrenamiento. Con `SlideState` enseña que se está guardando y, en verde, que quedó guardado |
| `LionDropDownMenu`, `LionDropdownMenuItem` | Menús que se abren desde un botón. La opción elegida lleva su marca |
| `LionRow`, `LionRowGroup`, `LionSwitchRow`, `IconCircle` | Listas de opciones; los iconos van sobre un círculo |
| `LionTextField`, `LionPickerField` | Entrada de texto y elección en una hoja. 52 dp y radio de 28 (el buscador, en píldora), filo del acento al enfocar; la unidad va en `suffix` y el error, debajo |
| `LionSheet`, `LionSheetCard`, `LionConfirmSheet` | Hojas que flotan con 12 dp de margen, siempre abiertas del todo. Borrar o descartar se confirma en una, con los dos botones lado a lado si caben |
| `LionBarChart`, `LionLineChart`, `LionProgressBar`, `LionRing` | Gráficas en Canvas, sin librerías |
| `LionMiniBars`, `LionSparkline` | Las mismas en pequeño, sin ejes: la tendencia de una cifra |
| `LionEmpty` | Estado vacío. A pantalla completa (`hero`), tres círculos en el acento |
| `Modifier.pressable` | Todo lo que se toca: se encoge un poco y vibra según Ajustes |
| `fadingEdges`, `fadeTop` | Lo que se desplaza se desvanece en el borde en vez de cortarse. En Administración se elige entre sombra de color, desvanecido y desenfoque progresivo |

Los botones miden 36, 40 o 44 dp, con radio de 24 dp y letra mediana; el de acción de una pantalla es el de 44. Sus
estilos: `Primary`, `Secondary` (neutro, con Frost), `Outline` (añadir al final de una lista), `Ghost`, `Link` (lleva a otra
parte), `Danger` (rojo suave) y `DangerSolid` (confirmar lo que no se deshace). Apagados van al 50 %. La excepción es
«Completar serie», de 54 dp: se toca cansado y sin mirar. Chips de 32 dp, etiquetas de 24 e interruptor de 48 × 24.
Pista del deslizador, 20 dp; deslizar para confirmar, 57. Hojas y menús llevan radio de 28 dp, y un menú, 230 dp de ancho
como poco.

Tarjetas y celdas llevan radio de 28 dp, 16 de margen interior (12 si dentro va una foto o el panel de una serie) y 12 entre
una y otra; un cuadro pequeño (`LionShapes.Tile`), 18,7. No tienen borde ni sombra.

## Bloques (`ui/components/blocks`)

Inicio, Progreso y Cuerpo están hechos de bloques (`Block`) que cada persona ordena, quita o pone a media fila.

- **Mantener pulsado** un bloque lo levanta y se arrastra con los demás apartándose. Soltarlo sin moverlo abre sus opciones: media fila
  o entera, y quitarlo. Al final de cada pantalla, «Personalizar» lleva a la lista completa, que es también el camino con TalkBack.
- Un bloque sin nada que contar no sale: `hasContent` lo decide la pantalla. En «Personalizar» se dice que saldrá cuando haya datos.
- `FigureTile` es el bloque de una sola cifra: nombre, cifra, una nota y, si ayuda, una gráfica pequeña. Dos vecinos miden igual.
- El orden de fábrica está en `Block`. Uno que no va de entrada lleva `placed = false` y espera en «Personalizar».

**Inicio** abre con la semana en grande (cuántos entrenos van de los del plan y los siete días), que se encoge en la barra. Debajo: qué
toca hoy, las acciones rápidas, cuatro cifras, las rutinas, los músculos de los últimos siete días y los últimos entrenos. A quien
empieza le sale «Primeros pasos»: cuatro cosas que hacer, con la siguiente en el color de acento. Se va sola al completarla o tras cinco
entrenos, y se puede quitar antes. Sin datos no hay cifras en cero: hay qué hacer para que aparezcan.

## Movimiento (`kit/Motion.kt`)

Con las animaciones del teléfono apagadas no se mueve nada, tampoco el confeti.

- **Tocar**: lo que se presiona se encoge al 93 % y vuelve con un rebote; una tarjeta, al 95 %. El ícono hace un gesto según lo que significa.
- **Entrar**: las filas de una lista caen en cascada (420 ms, 40 entre una y otra) al cargar y al cambiar un filtro. En
  Inicio suben las tarjetas, solo al abrir la app. Lo que aparece al desplazarse ya está en su sitio (`staggerIn`).
- **Cifras** (`RollingFigure`): la de un encabezado y la del resumen giran como un rodillo; dan la vuelta entera solo la
  primera vez. Es para una cifra por pantalla, no para las de una tabla.

## Navegación

- **Barra superior** (`ConfigureTopBar`): una sola, global. Cada pantalla dice su título, acciones y si cierra o vuelve. Mide 56 dp.
  Su fondo desenfoca del todo arriba y cada vez menos hacia abajo, sin línea: 5 dp, tinte 0,3 y grano 0,05 a lo largo de 200 dp. **Con
  algo pasando por debajo tapa más** (12 dp y 0,72) y se alarga un poco, para que nunca se lean dos textos a la vez; arriba del todo
  vuelve a ser casi transparente. El título va a 26 sp y las acciones de la derecha comparten una pastilla. El menú de los tres puntos
  crece desde su botón y lo cubre; es liso, sin Frost, porque suele caer sobre un degradado.
- **Lo que queda fijo bajo la barra** (`rememberPinnedHeader`): las pestañas de Rutinas, el buscador de Ejercicios. Lo dibuja la
  barra sobre su propio fondo, así la lista pasa desenfocada por detrás.
- **Encabezado que se transforma** (`FigureHeader`): la cifra ocupa el alto de la pantalla y, al desplazar, se encoge hasta quedar en la
  barra. Lo llevan Inicio, Progreso, Entrenos y Cuerpo. Si se suelta a medias, termina solo hacia el lado más cercano. El título y los
  botones se van a medida que llega. Lo dibuja la barra, no la pantalla: al pasar de una sección a otra, una cifra se convierte en la
  otra.
- **Barra de navegación**: isla de vidrio que se encoge al bajar. En Ajustes › Isla de navegación se elige qué secciones lleva, en qué orden y
  si enseña sus nombres; lo que se saca queda en el menú. Los nombres se ocultan solos si no caben. Al entrar en una sección con dos
  caras (Entrenos y Rutinas, Cuerpo y Composición) hay tres maneras de alternar, a elegir en Administración › Isla de navegación:
  - **Encima**: la píldora de las dos caras y el botón de la acción, en una fila sobre la isla.
  - **Píldora dentro de píldora** (de fábrica, ancha): la sección se abre dentro de la propia isla y las caras nacen de su ícono. Ancha o delgada; la acción va en un círculo encima.
  - **Mitosis**: la sección se separa de la isla como una célula que se divide, y vuelve a unirse al salir.
- **Paso lateral** (`FacePager`): entre las dos caras se pasa deslizando, y la píldora, el encabezado y lo fijo van con el dedo. Salir de
  Rutinas pide **dos deslizamientos** cuando ya no quedan pestañas a ese lado: el primero cede un poco y avisa, porque dentro de Rutinas
  también se desliza entre pestañas.
- **Volver** deja cada pantalla como estaba: posición, pestaña y tarjetas abiertas.

## Mapa muscular (`ui/components/exercises`)

`BodyShapes` es el dibujo (propio, vectorial, 200 × 430); `BodyMap` lo enseña de frente y de espaldas con más color
cuanto más trabajo, y `MuscleCloseUp` recorta una zona para las miniaturas. Lo usan el catálogo, el detalle de
ejercicio, las rutinas, los informes y Progreso. Los músculos que acompañan cuentan media serie.

## Entrenar

- Una serie activa grande (dos cifras con − y +), las demás en una línea. Confirmar sin cambios cuesta un toque.
- Las dos cifras salen de `Measure`: kg y reps, reps y lastre, tiempo y lastre, o km y minutos. El texto de una serie lo
  escribe siempre `setText` («62,5 kg × 9», «1:30», «5,2 km · 28:10»).
- Las series de tiempo llevan un cronómetro junto a «Completar serie», que también lo para.
- El descanso es una isla oscura abajo (`RestDock`): no tapa la serie siguiente y se puede sumar, restar o saltar.
- Las superseries se marcan con una línea morada a la izquierda y el descanso llega al cerrar la ronda.
- Lo raro (tipo de serie, esfuerzo, nota, cambiar, dejar para el final) va en menús, no a la vista.
