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
6. **Listas en píldora, detalle y entrenar en cartel.** Lo que va en una lista cabe en una píldora que se abre; lo que se mira o se hace solo, ocupa la pantalla con su color y el cuerpo en grande.
7. **Nada tiembla.** Lo que aparece o cambia no empuja lo que se está tocando.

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
| Cada pieza | `tokens.card`, `poster`, `blocks`, `button`, `actions`, `toggle`, `check`, `field`, `sheet`, `menu`, `notice`, `data`, `slide`, `hold`, `confetti`, `topBar`, `header`, `swap`, `island`, `frost`, `edges` |

Un token nuevo lleva su mando en `ui/screens/admin/Knobs.kt`: `AdminTest` falla si a uno le falta o le sobra. `ProjectRulesTest`
vigila colores, letra, esquinas y separaciones. Siguen con número propio, porque son dibujo y no medida: los discos, las gráficas en
Canvas, las ilustraciones y la coreografía de deslizar para confirmar.

**Administración** se abre desde Ajustes › Acerca de, con cinco toques en el nombre de la app o manteniéndolo pulsado. Tiene una
página por familia de piezas con su muestra, un catálogo, un laboratorio para probar vibraciones y animaciones, y la configuración
actual para copiarla, pegarla o volver a la de fábrica. Es para quien hace la app: lo que elige cualquiera está en Ajustes.

El **catálogo** (`CatalogPieces.kt`) enseña todas las piezas del kit en ocho grupos —botones, elegir, campos, avisos, datos, tarjetas y
listas, hojas y menús, movimiento— y todas funcionan. Se busca por nombre o por lo que hacen. **Una pieza nueva entra ahí con su muestra.**

## Color (`ui/theme/Colors.kt`)

| Uso | Token |
|---|---|
| Fondo / tarjeta / celda / hoja / menú | `Background`, `CardBackground`, `Cell`, `Sheet`, `Menu` |
| Acento, lo que va encima y el acento como texto | `Primary`, `OnPrimary`, `AccentText` |
| Relleno neutro, el mismo presionado, borde de contorno y opción elegida | `Neutral`, `Hover`, `Separator`, `Segment` |
| Texto | `TextPrimary`, `TextSecondary`, `TextTertiary` |
| Texto con significado | `PositiveText`, `NegativeText`, `WarningText`, `InfoText`, `PurpleText`, `GoldText` |
| Gráficas | `Chart`, `ChartSecond` cuando se comparan dos |
| De qué va una rutina | `RoutinePush`, `RoutinePull`, `RoutineLegs`, `RoutineCore`, `RoutineFull`, `RoutineOther`, por `RoutineKind.color`; sobre una tarjeta, `LionColors.markOf`. Llevan blanco encima. Con el acento en todo son tonos suyos |
| Rango de un músculo | `RankIron`, `RankBronze`, `RankSilver`, `RankGold`, `RankDiamond`, `RankLion`. No cambian con el acento, y siempre van con su nombre o su medalla |
| Relleno de "hecho" y de borrar sin vuelta | `SuccessFill`, `DangerFill` |
| Completar una serie | `Complete`, `OnComplete`: verde y, con el acento en todo, el acento vivo |

**El acento lo elige cada persona** en Ajustes › Apariencia: uno de los ocho (`Accent`; cian si no toca nada) o el que quiera,
arrastrando un punto (`LionColorPicker`). `withAccent` pone encima negro o blanco, el que se lea mejor, y oscurece o aclara
`AccentText` lo justo; el propio, además, se ajusta en cada tema para que se vea. Nunca se pinta texto con `Primary`.

También se elige **hasta dónde llega** (`AccentReach`). *Solo donde hay que tocar*, la de fábrica: botones, lo elegido, enlaces, isla y fondos; los
datos llevan sus colores. *En todo*: `withAccentEverywhere` pasa a **tonos suyos** (`Color.tone`: más claros, más oscuros y apenas girados) las
rutinas, los widgets, las insignias, las gráficas, el calendario, el cuerpo y el entreno; tiñe un poco las superficies y junta los tonos del fondo
(`backdropReach`). Los cinco colores de rutina que suelen ir juntos son los que más se separan. Un amarillo se oscurece hacia el ámbar, que si no sale
verdoso. Nunca cambia lo que se entiende por su color: bien, mal, aviso, récord, borrar, discos y rangos, ni la marca de un gimnasio. Lo que se guarda
es el color de fábrica (`AccentTones.behind`): al quitarlo, cada rutina vuelve al suyo. Una pantalla no pregunta por esto: usa `Chart`,
`RoutineLook.color`… y le llega ya resuelto.

**Ahorro de batería** (Ajustes › Aspecto): todo el fondo en negro, que en una pantalla OLED está apagado, y el mismo diseño. Fondo, tarjetas, hojas,
menús e isla van en negro (`onBlack`) y se distinguen por un borde fino; un cartel (`Modifier.poster(color, shape)`) pasa su color al borde y al
cuerpo que lleva (`posterColors(tone)`); y se quitan el resplandor y el desenfoque (`Appearance.inEffect`). Lo que dice algo por su color (gráficas,
barras, discos, botones) se queda igual. Una pieza nueva rellena de color usa `poster` o `asGround`, y una lisa, `solid`: `background(color)` a secas
se quedaría encendida. Lo que se comparte y los widgets del teléfono no cambian. El reloj tiene su interruptor y las mismas
reglas con sus piezas (`Dial`, `Modifier.plate`, `asGround`): lo blanco, que es lo que se toca, se queda blanco.

El oscuro es negro puro, así que también sirve a pantallas OLED. Los `*Text` cumplen contraste AA sobre la tarjeta;
los `Accent*` son para rellenos e iconos.

## Degradados, fondo y Frost

Vienen de CeroFiao: son lo que hace que las apps de la casa se reconozcan entre sí.

- **Degradados** (`LionGradients`): agua para la rutina y lo de hoy, brote para la semana, brasa para el programa y el
  resumen. Los `…Deep` son los de tarjetas grandes con texto blanco. Uno por pantalla, y solo en su pieza principal.
- **Fondo** (`lionBackdrop`): sale del acento, girado un poco en cada sección (`Aura`), y de dos tonos vecinos. Hay uno para toda la app,
  detrás de las pantallas: al cambiar de sección cambia de tono, sin apagarse. Cuatro ocupan solo la parte de arriba (Aura, Marea,
  Pincelada y Brisa) y cinco, la pantalla entera (Aurora, Nebulosa, Malla, Relieve y Ondas): estos siguen al dedo y se corren al
  desplazar. `Limpio` lo quita. Se mueve lento, y se queda quieto si el teléfono tiene las animaciones apagadas.
  Los de pantalla completa tapan como mucho un 30 % en oscuro y un 20 % en claro (`screenBackdropPeak`), porque encima se lee.
- **El fondo acompaña el entreno** (`TrainingBackdrop.kt`), sea cual sea el elegido, y se apaga en Ajustes › Apariencia › Fondo. Sube con
  cada serie; al completarla, una ola sale de donde se tocó; mientras se descansa, un nivel de agua baja hasta vaciarse; un récord lo
  baña en dorado y la última serie, en el acento. **Entre una cosa y otra está quieto** y no pide fotogramas; descansando, unos diez por
  segundo: la pantalla pasa una hora encendida. Al entrenar su color nunca es más fuerte que de costumbre, y lo que va escrito
  directamente sobre él en la cabecera es negro o blanco, no gris. Lo que ocurre lo dice `WorkoutMoments`, que es una regla con prueba.
- **Resplandor** (`Modifier.glow`): un color suave detrás de lo que manda en una tarjeta, como el mapa muscular. Uno por
  tarjeta, y ninguno con el fondo `Limpio`.
- **Frost** (`FrostLevel`): **un solo material**, el de las tarjetas (`frostFill`): su color al 78 %. Lo llevan las tarjetas, los controles
  sueltos (`frostControl`) y todo lo que flota (`frostFloating`): menús, avisos y botones de la barra, que además desenfocan 20 dp lo que
  tapan. Lo gradúa un solo mando, el tinte (0,6). **Una hoja es una tarjeta que flota** (`frostPanel`): el mismo relleno, y desenfoca lo que tapa. Quien la
  pone sobre algo suyo (el cartel de entrenar, el lienzo de compartir) le dice qué hay detrás (`behind`, o `LocalPosterSource` para toda la pantalla); sin
  saberlo va casi opaca, nunca cristalina.
  Dentro de una tarjeta, un control es un velo. El desenfoque cuesta: no se pone uno dentro de otro, y el fondo se pinta a un tercio y a 30 fotogramas.
  **Todo menú se hace con `FrostMenu`**: lleva un filo de medio punto, que lo separa cuando cae sobre una tarjeta, y sus textos de color se
  ajustan solos para leerse sobre un degradado (`onMenu`).
  Se apaga en Ajustes y entonces todo es liso. En Android 11 no hay desenfoque y los paneles van casi opacos.
  Dentro de una hoja, las celdas son más densas y los textos se ajustan solos para leerse encima (`onFrostSheet`).
- Una tarjeta y un control suelto no desenfocan: detrás solo tienen el fondo, que ya es difuso. Una tarjeta con color propio y los campos
  de cifras al entrenar siguen lisos. La isla tiene su propio vidrio, con sus mandos.

## Letra (`LionType`)

Anton para títulos y cifras (`display(tamaño)`), Quicksand para el resto: `title`, `body`, `secondary`, `caption`,
`label`, `button` y `control` (lo que se toca), `number` (cifras que se alinean) y `micro` (solo dentro de un dibujo). Se pueden cambiar en Ajustes.
Frases con mayúscula solo al principio.

> Un título de dos líneas las reparte solo (`LineBreak.Heading` en `display`): nunca una palabra suelta debajo.

> Anton trae mucho aire arriba y abajo. Si una cifra grande no cuadra, es eso: ver `FigureHeader`.

## Piezas (`ui/components/kit`)

| Pieza | Para qué |
|---|---|
| `LionCard`, `LionCell`, `StatCell`, `Hairline`, `SectionTitle`, `Eyebrow` | Superficies y orden |
| `LionButton`, `LionIconButton`, `LionChip`, `LionTabs`, `LionSegments`, `LionTag` | Acciones y elección |
| `LionSwitch` + `Modifier.switchRow` | Encender y apagar. La fila entera responde, no solo la perilla |
| `LionSlider` | Elegir un valor de una escala; se pega a sus pasos y vibra en cada uno |
| `LionRangeSlider`, `LionStepper` | De cuánto a cuánto, con dos agarres que no se cruzan; y una cifra que se sube y se baja, corriendo si se deja el dedo |
| `LionSplitButton`, `LionButtonGroup`, `LionToggleButton`, `LionToggleGroup`, `LionToolbar` | Un botón con otro al lado que abre las demás formas de hacerlo; varios pegados; los que se quedan pulsados; y las herramientas en su píldora. El menú de `LionSplitButton` nace de su flecha, no del botón entero |
| `LionCheckbox`, `LionRadio` y sus filas y grupos | Varias a la vez, con una arriba que las marca todas; o una de pocas |
| `LionSlideToConfirm` | Terminar un entrenamiento: no debe pasar por un toque sin querer. Con `SlideState` enseña que se está guardando y, en verde, que quedó guardado |
| `LionHoldToConfirm` | Descartar o borrar sin vuelta. Se mantiene pulsado y el rojo crece **desde el dedo** hacia los dos lados, con una vibración cada vez más fuerte; al llenarse, un golpe seco. Si se suelta antes, se vacía. Con TalkBack es un toque normal |
| `LionDropDownMenu`, `LionDropdownMenuItem` | Menús que se abren desde un botón. La opción elegida lleva su marca |
| `LionActionMenu`, `LionActionButton`, `LionActionDock` | Lo que se puede hacer: cada acción con su ícono de color y una línea que la explica; el botón redondo que lo abre; y las acciones de una pantalla donde va la isla |
| `LionAlert`, `LionToast`, `LionBadge`, `LionTooltip`, `LionPopover` | Un aviso que se queda, uno que flota y se va (`LocalToasts.current.show`), lo que está sin ver y una explicación junto a su botón. El color sale de `LionTone` y siempre lleva ícono |
| `LionSkeleton`, `LionSpinner` | El hueco de lo que está cargando, con la forma de lo que va a salir; y una espera corta y sin forma |
| `LionPill`, `PillHeader`, `ListLabel` | Una fila de lista en píldora (`LionShapes.RowPill`, 36 dp de radio): el círculo, qué es y su cifra con una nota. Al tocarla se abre sin salir de la lista, y solo hay una abierta a la vez. Toda la tarjeta responde, abierta o cerrada, con un toque o al mantenerla; los botones de dentro se quedan con el suyo |
| `RoutineStrip` | Lo que encabeza una rutina abierta en una lista, en lugar de su fila (`cover` de `LionPill`): su color, el cuerpo de cerca y su nombre. Más alta en la que toca |
| `StoryPage`, `StoryEditor` | El lienzo de compartir, de 360 dp de ancho y con sus propios colores: lo mismo sale igual en claro y en oscuro. Lo que se pone va en partes del lienzo (`StoryItem`) y se coloca con `StoryLayout`. Lo que ayuda a editar (marco, guías, papelera) va encima, fuera de lo que se captura |
| `VehicleDrawing` | Un vehículo de lado, por partes (carrocería, sombra, cristal y rueda), dibujado para la app. `vehicleColorsOn` para un cartel y `vehicleColors` para una tarjeta. No se importan dibujos de fuera |
| `LionAccordion`, `LionTimeline`, `LionTable` | Filas que se abren, lo que fue pasando (con un punto o con su dibujo, `mark`) y datos en columnas que se ordenan por su título |
| `LionHint` | Un globo que enseña algo nuevo una sola vez, junto a lo que explica. **Flota: mide cero y no empuja a nadie.** Su clave no se cambia |
| `LionTour` | La guía de una pantalla, la primera vez: todo se oscurece menos lo que se cuenta, que late, con su tarjeta al lado. Lo que se señala lleva `Modifier.tourSpot`; lo que no está a la vista se salta. Pocos pasos, y solo de lo que no se ve solo: gestos, y lo que se mantiene pulsado. Espera a que la pantalla esté quieta y sin hojas ni permisos delante |
| `WatchMock`, `PhoneMock` | Los dos aparatos, dibujados con trazos y del color del tema (`ui/components/watch`). Llevan dentro lo que se les ponga. No son la foto de ninguna marca |
| `LionHeld` | Lo que se mantiene pulsado: se levanta donde está, lo demás se oscurece y a su lado sale una `LionToolbar` |
| `LionCalendar`, `LionWheel`, `LionTimeWheel` | Un día del mes, y elegir girando |
| `LionPhrase`, `LionComboField` | Un formulario que se lee como una frase, y un campo que ofrece lo que hay |
| `LionRow`, `LionRowGroup`, `LionSwitchRow`, `IconCircle` | Listas de opciones; los iconos van sobre un círculo |
| `LionGroup`, `RowDivider` | Varios grupos seguidos, como en Ajustes: el nombre en pequeño y la raya desde donde empieza el texto. El subtítulo de una fila dice cómo está, no qué es |
| `LionTextField`, `LionPickerField` | Entrada de texto y elección en una hoja. 52 dp y radio de 28 (el buscador, en píldora), filo del acento al enfocar; la unidad va en `suffix` y el error, debajo |
| `LionSheet`, `LionSheetCard`, `LionConfirmSheet` | Hojas que flotan con 12 dp de margen y se quedan, como mucho, en tres cuartos de la pantalla: **ninguna la ocupa entera**. Con el teclado suben por encima de él (`sheetBottom`), sin pasar de la barra de estado. Lo que no quepa se desplaza solo, con su sombra; con `scrolls = false` lo hace el contenido (una lista larga, un botón fijo abajo). Borrar se confirma en una, con los dos botones lado a lado si caben |
| `LionDialog` | Corta lo que se estaba haciendo y hay que contestar. Para lo demás, una hoja |
| `LionBarChart`, `LionLineChart`, `LionProgressBar`, `LionRing` | Gráficas en Canvas, sin librerías. La de línea puede llevar una meta, punteada y con su rótulo |
| `LionDonut`, `LionMeter`, `LionPageDots` | De qué se compone un total, cuánto va de algo con tope y por qué página se va |
| `LionRadar` | Seis zonas alrededor de un centro. El borde significa algo y se dice debajo; lo de comparar va de puntos, encima |
| `LionGoalBar` | Cuánto se lleva frente a un tramo con principio y fin: gris el tramo, dos marcas en sus bordes y, si se pasa, en color de aviso |
| `LionSplitBar` | Un total partido en dos: masa magra y grasa, empuje y tirón. Con `middle` marca la mitad, para cuando lo que importa es que vayan parejas |
| `MoodFace`, `MoodPicker` (`ui/components/journal`) | Cinco caras, de muy mal a genial. La misma para decir cómo se ve un músculo, con otros nombres. Para elegir van sin color, y solo se rellena la elegida |
| `TipCard`, `SourceLink` (`ui/components/coach`) | Un consejo: qué, por qué y la fuente, que se abre. Con un botón si se puede hacer algo |
| `PhotoCurtain`, `ProgressPhoto` (`ui/components/photos`) | Dos fotos en el mismo sitio con una cortina que se arrastra |
| `BadgePill`, `BadgeMark`, `NearestBadge` (`ui/components/challenges`), tarjetas de `ui/components/share` | Una insignia en su píldora con su nivel en un globo, la que está más cerca en cartel, y la imagen que se comparte |
| `RankMedal` (`ui/components/muscles`) | El rango: un galón más por cada uno y, en León, la melena |
| `LionMiniBars`, `LionSparkline` | Las mismas en pequeño, sin ejes: la tendencia de una cifra |
| `LionArea`, `LionBlocks` | Las de un widget, que llegan al borde de su tarjeta. Se dibujan solas la primera vez que se ven |
| `LionEmpty` | Estado vacío. A pantalla completa (`hero`), un cartel de color con su dibujo en grande (`EmptyPoster`). Si la pantalla entera está vacía, `EmptyPage`, que lo pone bajo la barra con su botón a lo ancho |
| `Modifier.pressable` | Todo lo que se toca: se encoge un poco y vibra según Ajustes |
| `fadingEdges`, `fadeTop` | Lo que se desplaza se pierde en el borde en vez de cortarse: de fábrica, bajo una sombra del color que hay detrás (`LocalEdgeColor`, que ponen la pantalla, la hoja y la tarjeta). Una pantalla sin isla lo tiene abajo sola (`BarBackdrop`), salvo las que llevan su botón ahí (`fillsBottom`). Una fila de lado llega hasta el borde de la pantalla con `bleed`. En Administración se elige entre sombra de color, desvanecido y desenfoque progresivo |

Los botones miden 36, 40 o 44 dp, con radio de 24 dp y letra mediana; el de acción de una pantalla es el de 44. Sus
estilos: `Primary`, `Secondary` (neutro, con Frost), `Outline` (añadir al final de una lista), `Ghost`, `Link` (lleva a otra
parte), `Danger` (rojo suave) y `DangerSolid` (confirmar lo que no se deshace). Apagados van al 50 %. La excepción es
«Completar serie», de 54 dp: se toca cansado y sin mirar. Chips de 32 dp, etiquetas de 24 e interruptor de 48 × 24.
Pista del deslizador, 20 dp; deslizar para confirmar, 57. Hojas y menús llevan radio de 28 dp, y un menú, 230 dp de ancho
como poco.

Tarjetas y celdas llevan radio de 28 dp, 16 de margen interior (12 si dentro va una foto o el panel de una serie) y 12 entre
una y otra; un cuadro pequeño (`LionShapes.Tile`), 18,7. No tienen borde ni sombra.

## Bloques (`ui/components/blocks`)

Inicio, Progreso, Cuerpo y Composición están hechos de bloques (`Block`) que cada persona ordena, quita o pone en otro tamaño: una celda,
dos de ancho o cuatro (`BlockSize`). **Cuanto más grande, más cuenta: no es lo mismo estirado** (`Widgets.kt`).

- **En Inicio y Progreso, todos tienen los tres tamaños**, sin excepción salvo lo que sale de vez en cuando (los primeros pasos y el resumen del domingo).
  La rejilla respeta el que se elige: no estira uno para tapar un hueco ni lo cambia por otro.
- **Mantener pulsado** un bloque lo levanta y se arrastra con los demás apartándose. Soltarlo sin moverlo saca su hoja (`BlockSheet`): cómo
  queda, su tamaño (`LionTabs`), sus variantes, subirlo, bajarlo y quitarlo. No se cierra al elegir: se prueba y se ve. Al final de cada pantalla, «Personalizar» lleva a la lista completa, que es también el camino con TalkBack.
- **Las variantes** (`BlockLook`) son otras maneras de dibujar un widget en un tamaño: cuentan lo mismo, con los mismos datos. Se enseñan en pequeño
  con los datos de la persona, no con un nombre a secas. Una nueva se añade a `Block.looks`, detrás de la de fábrica, y al `when (look)` de su widget;
  dentro de un widget, una que no es la de fábrica vale para un solo tamaño (hay prueba).
- **Un widget pequeño no es «título, número y rayas»**: lleva un dibujo que ya diga de qué va (`WidgetDraws`: barra cargada, disco de oro, escalera, balanza,
  esfera de horas…). Los colores de los discos son los de competición (`plateColor`), los mismos en toda la app.
- Un bloque sin nada que contar no sale: `hasContent` lo decide la pantalla. En «Personalizar» se dice que saldrá cuando haya datos.
- `FigureTile` es el bloque de una sola cifra: nombre, cifra, una nota y, si ayuda, una gráfica pequeña. Dos vecinos miden igual.
- Un bloque que llega con una versión nueva se pone solo en su sitio aunque la persona haya ordenado los suyos; el que ella quitó no vuelve.
- El orden de fábrica está en `Block`. Uno que no va de entrada lleva `placed = false` y espera en «Personalizar».

**Inicio** abre, si se sigue un plan, con los siete días y la carta del que se mira, en la forma que eligió la persona (`HomeTop`): cartas
que se deslizan, un póster entero hasta el borde de arriba o un mazo. Tocar un día trae su carta, y su botón es lo que tiene sentido hacer
con ese día: empezar, adelantar, recuperar o ver lo hecho. Se cambia viéndolo en pequeño en «Personalizar» o al mantener pulsada la carta.
Sin plan, la semana va en grande en la barra y debajo, qué hacer. Después: las acciones rápidas, lo recomendado, seis cifras, las series de la semana de cada músculo frente a su meta, las rutinas, los músculos de los últimos siete días y los últimos entrenos. A quien
empieza le sale «Primeros pasos»: cuatro cosas que hacer, con la siguiente en el color de acento. Se va sola al completarla o tras cinco
entrenos, y se puede quitar antes. Sin datos no hay cifras en cero: hay qué hacer para que aparezcan.

**Cada pantalla se diseña en tres estados**: recién instalada, con dos entrenos y sin plan, y con meses de datos (`scripts/datos_prueba.py`). Sin
plan, Inicio lleva las mismas cartas: lo que conviene hoy, las rutinas propias empezando por la que más espera y, sin ninguna, las prearmadas
(`openCards`). Un sitio vacío es un cartel de color con lo que habrá (`EmptyPoster`), no un ícono en un círculo. Una cifra que aún no existe no se
enseña con una raya: se dice de dónde se parte o qué falta.

**Progreso** contesta si se está mejorando. Cuatro periodos en pestañas fijas que también se pasan deslizando. En los tres primeros, los
widgets que se quieran, con la fuerza delante; en «Todo», lo entrenado desde el primer día: cuánto, cada mes en calor y la historia con
su línea de tiempo.

**Composición** contesta de qué está hecho el peso y si va hacia donde se quiere. El peso con su meta en la gráfica; la meta, con el ritmo por
semana frente al recomendado; qué parte del cambio fue grasa; cintura entre altura, IMC, músculo y agua; la grasa con cinta, que se dice
estimada y no se guarda sola; y los perímetros. Desde un contorno se abre la ficha del músculo que hay detrás.

**Lo recomendado** sale en las cuatro pantallas, dos tarjetas como mucho, y entero en Recomendaciones. Un consejo lleva siempre un dato de la persona y
su fuente; lo que toca a la salud dice cuándo ir a un médico. La **rutina recomendada** pone debajo de cada ejercicio por qué está.

## Movimiento (`kit/Motion.kt`)

Con las animaciones del teléfono apagadas no se mueve nada, tampoco el confeti. **Todo se va más rápido de lo que llega.**

- **Tocar**: lo que se presiona se encoge al 93 % y vuelve con un rebote; una tarjeta, al 95 %. El ícono hace un gesto según lo que significa.
- **Gráficas y barras** (`rememberReveal`): la primera vez que se ven se dibujan solas; al volver ya están hechas.
- **Menos animaciones** (Ajustes › Aspecto): `MotionTokens.calm` quita rebotes, giros y corrimientos, y `LocalMotionEnabled` para los fondos.
- **Entrar**: las filas de una lista caen en cascada (420 ms, 40 entre una y otra) al cargar y al cambiar un filtro. En
  Inicio suben las tarjetas, solo al abrir la app. Lo que aparece al desplazarse ya está en su sitio (`staggerIn`). La cuenta empieza cuando la
  pantalla ya se pintó, y al abrir la app la de carga no se quita hasta entonces (`LocalScreenReady`).
- **Una capa transparente recorta**: por debajo de opacidad 1, Compose dibuja la pieza en un papel de su tamaño y se come lo que sobresale (sombras,
  carteles que sangran). Quien se funda y sobresalga lleva `Modifier.airy`.
- **Lo que nace arriba se ve** (`rememberTopList`): una lista se agarra a lo que ya estaba en pantalla, así que lo nuevo quedaba escondido encima.
- **Cifras** (`FallingFigure`): la de un encabezado y la del resumen caen como una pesa: cada dígito, de izquierda a derecha, sale borroso de arriba,
  acelera y golpea la línea de base. Caen todos la primera vez que se ven con la app abierta; después, solo los que cambian (`DropMotion.turns`), más deprisa y
  sin polvo. Si uno cambia antes de que cayera el anterior, se pone y ya. Se elige en Aspecto (`FigureDrop`): **Hierro**, la de fábrica, no rebota y sacude a las
  demás; **Ladeada** llega torcida y se asienta; y **sin animación**. La cuenta es pura (`DropMotion`), en milisegundos y alturas de cifra: se afinó en un
  artefacto y pasa tal cual. Es para una cifra por pantalla, no para las de una tabla.
- **Cambiar de contenido en el mismo sitio** (`LionSwap`): lo viejo se va en 150 ms y lo nuevo entra por partes, corrido 12 dp y algo
  desenfocado al empezar. Lo que es igual antes y después no se mueve.
- **De tarjeta a cartel** (`Modifier.travels`, `PosterTravel`): al abrir una rutina, su color y su cuerpo crecen desde la tarjeta hasta el cartel, y al
  volver se encogen hasta ella. Las dos dibujan el mismo cuerpo con una sola **pose** (`BodyPose`: tamaño, sitio y esquina) que va de una a otra
  (`rememberPosterMove`): ni se ve doble ni se queda la esquina redonda al llegar. Lo escrito en la tarjeta que no tiene sitio al otro lado se apaga al
  salir (`staysWith`) y lo del cartel (`overTravel`) entra cuando ya casi ha llegado. En una pantalla solo lo lleva una pieza por rutina.
- **Lo que está en las dos pantallas viaja** (`TravelKey`): el nombre (`travelsName`), la figura y el nombre de cada ejercicio (`travelsPart`), de la
  tarjeta a su fila y de la fila a la ficha del ejercicio, y el botón de empezar (`travelsButton`). Una figura pasa por debajo de los nombres.
- **Un solo movimiento por pantalla** (`PosterTravel.away`): cartel, hoja, textos y botones salen de él, y al dar la vuelta a medio camino todo la da a la vez. Un
  fundido con su propio reloj parpadea al entrar y salir deprisa.
- **Lo que viaja se dibuja una vez** (`Meeting`): nunca se apaga uno mientras se enciende el otro, que deja ver el fondo por los dos. Si la letra cambia, se cambian a medio camino.
- **La hoja del detalle sube entera** (`risesOver`), nunca medio transparente: se vería el corte del cartel por debajo. Lo que lleva dentro espera en su sitio (`waitsInside`).
- **Un detalle enseña lo suyo desde el primer fotograma**: un estado por cosa (`ShownById`), y lo que se ve de entrada sale de lo que ya traía la tarjeta (`RoutineLook`).
- **De una pantalla a otra** (`rememberScreenTurn`): primero se monta la nueva con la vieja quieta delante y solo entonces se mueven. Montar cuesta, y
  si el reloj corriera mientras tanto la animación aparecería ya por la mitad.
- **Pasar de página** (`lionPagerFling`): con correrla un 18 % basta. Todo deslizador lo lleva, y se une a lo elegido fuera con `PagerSync`.
- **Abrir una tarjeta** (`LionPill`): la franja nace de la medalla, que lleva su color. Un solo valor mueve todo lo que cambia de alto, leído al medir. En una
  lista, lo que se toca se queda donde está aunque se pliegue otra más arriba (`rememberListHold`).
- **Lo que cuesta dibujar se dibuja una vez** (`Modifier.drawnOnce`): los cuerpos, los vehículos y los dibujos fijos de los widgets se guardan ya
  pintados. Recorta a sus bordes: no vale para lo que se sale de su sitio, como los discos de oro.
- **Un trazo que se mueve se pinta antes en una imagen**: la melena del león se dobla como imagen (`LionArt`). Trazar una figura en cada fotograma obliga al
  teléfono a prepararla entera cada vez, y es lo que más se nota a 120 Hz. Por lo mismo, un recorte con forma propia se hace con un rectángulo redondeado.
- **Lo pesado entra de uno en uno**: en la hoja de un widget cada variante aparece un momento después de la anterior, con su hueco ya puesto, para que la hoja suba
  sin tirones.
- **El fondo se para cuando algo lo tapa** (`LocalBackdropCovered`): la apertura o una hoja. Moverlo debajo obliga a desenfocarlo todo de nuevo sin que se vea.
- **Vibraciones** (`LionHaptics`): cada una cuenta algo, y no se confunden: serie, ejercicio, entreno y récord, que es una ola que sube y baja (`roarWave`).
- **Hojas y menús**: una hoja sube con un resorte y baja al cerrarse; el velo la acompaña. Un menú nace del punto de su botón, recortado,
  sin estirar las letras (`menuReveal`), y nunca se sale de la pantalla (`placeMenu`). Mientras se cierran ya no oyen toques.
- **Confeti** (`LionConfetti`): papeles, cintas y discos salen de las dos esquinas de abajo en dos golpes, frenan arriba y caen
  meciéndose y dando vueltas, con el acento, los colores de los datos y el dorado. Una vez por pantalla: al dar la bienvenida y en el
  resumen de un entrenamiento.

### La apertura (`ui/components/opening`)

El ícono crece, el león ruge y desde su boca se descubre la app, ya montada debajo. Dos versiones: entera (2,6 s, con el nombre) la primera vez y corta (0,95 s) a diario.

- La pantalla de carga de Android lleva el mismo color y el mismo dibujo que el ícono, y `LionOpening` empieza en ese mismo sitio: no se nota el relevo.
- El león sale de `ic_launcher_logo`, doblado punto a punto por `OpeningPlan` (`domain/logic`). Si cambia el logo, cambia solo.
- Espera quieto a que la app esté montada (`awaitCalm`): moverse mientras carga daría tirones. Un fotograma que llega tarde la frena, no la salta.
- Tocar la apura, y lo que ya se ve se puede usar.
- No sale al entrar por una notificación, un widget o un acceso, con un entreno a medias, ni con las animaciones quitadas.
- Cada persona la quita o la pone en Ajustes › Aspecto. Cuál de las dos sale se cambia en Administración › Movimiento › Al abrir la app.

## Navegación

- **Barra superior** (`ConfigureTopBar`): una sola, global. Cada pantalla dice su título, acciones y si cierra o vuelve. Mide 56 dp.
  Su fondo desenfoca del todo arriba y cada vez menos hacia abajo, sin línea: 5 dp, tinte 0,3 y grano 0,05 a lo largo de 200 dp. **Con
  algo pasando por debajo tapa más** (12 dp y 0,72) y se alarga un poco, para que nunca se lean dos textos a la vez; arriba del todo
  vuelve a ser casi transparente. **Al cambiar de pantalla** se releva por piezas: el título, el subtítulo, cada botón y lo fijo entran y
  salen por su cuenta, y lo que las dos pantallas comparten (volver, un botón igual) se queda quieto. El título va a 26 sp y las acciones de la derecha comparten una pastilla. El menú de los tres puntos
  crece desde su botón y lo cubre. Botones y menú llevan el material de las tarjetas.
- **Sobre un cartel** (`PosterBar`): mientras se ve, la barra no lleva fondo ni título y sus botones van en blanco; al subir el panel, vuelve a ser la de siempre.
- **Lo que queda fijo bajo la barra** (`rememberPinnedHeader`): las pestañas de Rutinas, el buscador de Ejercicios. Lo dibuja la
  barra sobre su propio fondo, así la lista pasa desenfocada por detrás. Puede recogerse en la barra (`folded`): al bajar por Ejercicios, el campo se acorta
  a la derecha, los filtros pasan a un botón a su lado y el «+» se va. Al tocarlo vuelve entero.
- **Editar y Compartir van dentro de los tres puntos** si ya los hay: con tres botones, el título recogido no cabía.
- **El menú de la isla se arma** en Ajustes › Inicio y barra: qué pantallas lleva y en qué orden (`MenuLayout`). Lo que está en la isla no se repite en él.
- **Encabezado que se transforma** (`FigureHeader`): la cifra ocupa el alto de la pantalla y, al desplazar, se encoge hasta quedar en la
  barra. Lo llevan Inicio, Progreso, Entrenos, Cuerpo y Composición. Puede llevar un dibujo a la izquierda de la cifra, que se encoge con ella. Si se suelta a medias, termina solo hacia el lado más cercano. El título y los
  botones se van a medida que llega. Lo dibuja la barra, no la pantalla: al pasar de una sección a otra, una cifra se convierte en la
  otra.
- **Barra de navegación**: isla de vidrio que se encoge al bajar. En Ajustes › Inicio y barra se elige qué secciones lleva, en qué orden y
  si enseña sus nombres; lo que se saca queda en el menú. Los nombres se ocultan solos si no caben. Al entrar en una sección con dos
  caras (Entrenos y Rutinas, Músculos y Composición) hay tres maneras de alternar, a elegir en Administración › Barra de navegación:
  - **Encima**: la píldora de las dos caras y el botón de la acción, en una fila sobre la isla.
  - **Píldora dentro de píldora** (de fábrica, ancha): la sección se abre dentro de la propia isla y las caras nacen de su ícono. Ancha o delgada; la acción va en un círculo encima.
  - **Mitosis**: la sección se separa de la isla como una célula que se divide, y vuelve a unirse al salir.
- **Paso lateral** (`FacePager`): entre las dos caras se pasa deslizando, y la píldora, el encabezado y lo fijo van con el dedo. Salir de
  Rutinas pide **dos deslizamientos** cuando ya no quedan pestañas a ese lado: el primero cede un poco y avisa, porque dentro de Rutinas
  también se desliza entre pestañas.
- **Volver** deja cada pantalla como estaba: posición, pestaña y tarjetas abiertas.

## Tu año y fuera de la app

- **«Tu año»** (`YearScreen`) va como una historia: una cifra por página, cada una de un color de las rutinas, con el dibujo arriba y la frase
  debajo. Pasa sola cada siete segundos; un toque a la derecha sigue, a la izquierda vuelve y mantener pulsado la para. Con TalkBack o sin
  animaciones no pasa sola. Compartir manda la página tal como se ve, sin los botones. Una página sin nada que contar no sale.
  Sale en Inicio nunca, a final de año o siempre, como se elija en Ajustes; en Progreso está todo el tiempo.
- **Compartir**: el lienzo llena lo que haya, también en una pantalla con más puntos que la imagen. Solo tira la papelera, y solo lo que se lleva hasta ella.
- **Widgets del teléfono** (`PillArt`): son ocho (`PhonePiece` y «Lo que toca»), con el mismo dibujo que los del reloj: del color de la rutina de hoy, la cifra en grande y el cuerpo. **En una fila son una píldora; en dos o más,
  una tarjeta** ancha o cuadrada con las esquinas de los demás widgets del teléfono, para que casen con ellos. Son imágenes: todo se coloca en un lienzo de medida fija y se pinta al tamaño del hueco. Van siempre sobre su
  propio color, también con el teléfono en claro. Lo que se toca de «Lo que toca» va encima, del tamaño del botón dibujado (`layout/widget_next.xml`).
- **Los accesos del ícono y la notificación** los dibuja `PhoneArt`.
- **El pulso de un entreno** (`PulseCards`): dos tarjetas que se pasan de lado, la curva y las zonas, con el borde que se pierde y los puntos debajo. Donde no se midió, la línea se corta: no se inventa lo de en medio. Un toque
  dice el de ese momento; arrastrar pasa de tarjeta. En el reloj van las dos en la misma, una debajo de otra.
- Las vistas previas que enseña el teléfono salen de `PillArtTest` (`app/build/phone_art`): si cambia el dibujo, se copian otra vez.

## Mapa muscular (`ui/components/exercises`)

El dibujo es propio, con las fibras de cada parte, en hombre (musculoso) y en mujer. Sale de `scripts/build_body.py`, que escribe
`BodyStrokes.kt`: **no se edita a mano**. Qué figura se ve lo dice `LocalBodyForm`: la de Ajustes › Apariencia o, si no se eligió, la del
perfil.

Hay tres niveles, y cada uno parte al anterior: grupos (`BodyZone`), músculos (`Muscle`) y partes (`MusclePart`, como el pecho superior).
Una serie cuenta entera para lo que trabaja a fondo, media para lo que acompaña, y nunca dos veces en el mismo grupo. De un ejercicio
sin partes, como uno propio, se sabe el músculo pero no la parte: el dibujo tiñe el músculo entero y ninguna cifra se inventa.

| Pieza | Para qué |
|---|---|
| `BodyAtlas` | El cuerpo grande de la pantalla Cuerpo: se toca y se acerca a lo elegido, con un filo, y apaga lo demás. Con `tint` cada parte lleva su color, y al cambiar de lectura se funden |
| `BodyMap` | De frente y de espaldas, en tarjetas: Inicio, Progreso, rutinas e informes |
| `MiniBody` | Uno pequeño, mitad de frente y mitad de espaldas: un día de la semana |
| `MuscleCloseUp` | Recorta una zona para las miniaturas de los ejercicios |
| `BodyMedal`, `RoutineMedal` | Lo que trabaja una rutina, en un círculo de su color y en blanco. Sin color si falta por hacer; con la marca verde si ya está. El color es el de la rutina (`RoutineLook.color`): el que le puso la persona o, si no eligió, el de lo que más trabaja. Es el mismo en listas, planes, entreno, resumen e imagen para compartir |
| `RoutineMiniBody`, `ProgramGrid`, `WeekPanes` | El cuerpo de cada día con el color de su rutina: en fila, en rejilla de semanas o como un vitral |
| `TouchPoster` | El mismo, que se toca: el músculo elegido se queda encendido, los demás se apagan y el cuerpo se da la vuelta si por ese lado no se ve |
| `BodyPoster` | El cuerpo a tamaño de cartel. Enseña el lado que le da nombre a la rutina (`RoutineKind.face`) y, con `filled`, se llena desde los pies |
| `ExerciseMark` | Un ejercicio en su círculo: alguien haciéndolo (`exerciseFigure`, por el nombre) o, si es uno creado por la persona y ninguna figura lo enseña bien, el músculo que trabaja. **Una figura equivocada es un dato falso: ante la duda, ninguna** |

El tono va en cuatro pasos, no en continuo: así se compara a simple vista y la leyenda dice la verdad.

**Cuerpo** (`ui/screens/muscles`) es la primera cara de su sección; la otra es Composición. Un mismo dibujo con tres lecturas, que se
eligen en el encabezado:

- **Semana**: las series, con el detalle de lo elegido por grupos, músculos o partes.
- **Rango**: el de cada músculo, con su color. Tocarlo abre su ficha.
- **Descanso**: los días que lleva sin entrenarse. No es un porcentaje de recuperación, que no se puede saber.

Debajo: la semana en calor, un cuerpo por día, que se puede ir sumando; el ranking, con lo que va delante y detrás; el equilibrio entre
empuje y tirón y entre cuádriceps e isquios; y las series hasta la meta, con tres ejercicios para llegar. Una semana que ya pasó no propone
nada. Las metas de fábrica son una sugerencia (`SetGoals`) y se cambian ahí mismo.

**El rango** (`Ranks`) es el máximo estimado del mejor ejercicio de los últimos seis meses entre lo que se pesa, en seis escalones: Hierro,
Bronce, Plata, Oro, Diamante y León. Es una escala propia: «Cómo se mide» la enseña entera con los kilos de cada quien. Sin dato se dice
«Sin rango todavía» y qué ejercicio lo da.

**La ficha de un músculo** (`MuscleSheet`) es la misma se abra desde donde se abra: rango y cuánto falta para el siguiente, series de la
semana, último día, su contorno si se mide y sus mejores ejercicios.

## Entrenar

- La pantalla es un cartel del color de la rutina (`TrainingPoster`), con lo que trabaja el ejercicio en blanco. Abajo, un solo panel
  (`TrainingPanel`) con lo que toca ahora; las series van en fichas y los demás ejercicios, en la pastilla de arriba (`OrderPill`).
- El panel tiene un asa: plegado es una pastilla con la serie y su botón, y el cuerpo entero señala dónde da cada ejercicio (`BodyPins`).
- Debajo del cartel está todo el entreno (`WholeWorkout`): el cuerpo encogido con lo que se lleva, la tabla del ejercicio (`ExerciseTable`)
  y los que siguen, que se mueven manteniéndolos. Su barra marca la serie y, al descansar, es el reloj.
- **Un solo material en toda la pantalla**: la barra de arriba, la pastilla de ejercicios, la de series, el panel, las tarjetas y las hojas son el
  mismo Frost, que desenfoca el cartel que tiene detrás. La pastilla de series mide lo mismo que su botón ⋮.
- Los discos (`PlateCalculatorSheet`): la barra dibujada, con los que entran y salen al girar la rueda. Tocar uno lo pone, tocar uno de la barra lo quita, y lo que
  haya se lleva a la serie. Lo que hay en el gimnasio va plegado: se dice una vez.
- En un teléfono bajo o con la letra grande quedan el nombre, las series y el reloj; lo demás está deslizando.
- Una serie activa grande: dos ruedas (`WheelInput`) que se tocan, se arrastran o se escriben. Confirmar sin cambios cuesta un toque.
- Las dos cifras salen de `Measure`: kg y reps, reps y lastre, tiempo y lastre, o km y minutos. El texto de una serie lo
  escribe siempre `setText` («62,5 kg × 9», «1:30», «5,2 km · 28:10»).
- Las series de tiempo llevan un cronómetro junto a «Completar serie», que también lo para.
- El descanso ocupa la pantalla: el reloj en grande (`LionType.clock`) y el cuerpo llenándose. Ahí se pregunta cuántas repeticiones quedaban y
  se dice qué hacer con el peso (`loadChange`). «Ver las series» vuelve a ellas sin parar el reloj, que se queda arriba.
- Con el teléfono quieto unos segundos, el reloj llena la pantalla (`BigRest`) y el color sube con el tiempo. Se va al levantarlo o al tocarlo.
- Lo que la app propone (calentar, probar un peso) va en una fila del panel con su botón y una ✕: se acepta o se quita sin salir de la serie.
- Un récord cae sobre la pantalla en dorado y ruge (`RecordRoar`): no tapa los botones ni hay que cerrarlo.
- Como el cartel tapa el fondo animado, las olas de una serie o de un récord se pintan encima con `trainingWaves`.
- Al acabar, el mismo cartel cuenta los kilos y, deslizando, los récords, cómo queda la semana de cada músculo y las insignias.
- Las superseries se marcan con una línea morada a la izquierda y el descanso llega al cerrar la ronda.
- Lo raro (tipo de serie, esfuerzo, nota, cambiar, dejar para el final) va en menús, no a la vista.

## Comunidad

- Es un feed. Arriba, una fila de widgets de una celda (`CommunityTile`): el gimnasio lleva su color y lo que queda de membresía; los demás, el material de las tarjetas.
- Un entreno o una rutina se publican en su cartel (`WorkoutPoster`, `RoutinePoster`), del color que tienen en toda la app y con el cuerpo dibujado. Un récord, en dorado.
- El «me gusta» es un rugido (`UiIcons.Lion`): se enciende en dorado y vibra como el de un récord.
- Cada persona es su inicial sobre su color (`Avatar`). No hay fotos de perfil.
- La semana entre amigos (`WeekCard`) son barras del color de cada quien, y sale a partir de dos personas. Un evento lleva «Me apunto» y cuántos van.
- Con amigos y gimnasio, `LionTabs` deja ver solo un lado. Tirar de la lista la pone al día (`LionRefresh`).
- Un reto (`GroupChallengeCard`) lleva el color de lo que mide y, a la derecha, lo que queda. Quien compite ve los tres primeros y su puesto; quien suma, una sola barra.
- Llevar un gimnasio no está aquí: es un ajuste (Ajustes › Comunidad).

## Iconos propios

- Los de `UiIcons` que no trae la referencia se dibujan en su misma rejilla de 94, con trazo de 5,88 de puntas redondas y **un detalle macizo** (`drawn`).
  Así son Herramientas, Discos, Gimnasio y Comunidad. Nada de juegos de iconos de fuera.
- **Si ninguno dice bien lo que es, se dibuja otro**, en vez de usar uno prestado. Los de elegir cómo se ve algo o cómo se entrena (`BodyShown`, `BigNumber`, `Cards`, `Carousel`, `OnePage`,
  `CountReps`, `Goal`, `NextExercise`) mezclan ese trazo con las figuras de los ejercicios, en una rejilla de 24 con trazo de 1,7.
- **Ninguno acaba en punta.** Play, el rayo, la estrella, las flechas: toda esquina va redondeada. `scripts/figuras/redondea.py` redondea un trazo ya hecho.
- **Cada ejercicio tiene su figura** (`exerciseFigure`): una persona haciéndolo, con la cabeza siempre entera y por delante de los brazos. Se escriben como posturas en
  `scripts/figuras/figuras.txt` y se dibujan con `java scripts/figuras/Figuras.java`: ni los `fig_*.xml` ni `ExerciseFigure.kt` se editan a mano.
