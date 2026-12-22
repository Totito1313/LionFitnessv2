# Diseño de LionFitness

Cómo es la interfaz hoy, en el código. Si algo cambia, este archivo cambia con ello.

## Para quién y dónde

De pie, con una mano, con sudor y entre 60 y 90 segundos por delante. Por eso: cifras grandes, toques grandes,
lo importante abajo y nada que lea como un formulario.

## Reglas

1. **La cifra manda.** Cada pantalla de datos abre con un número grande; lo demás lo explica.
2. **Un color, un significado.** Azul: datos. Verde: hecho o mejor. Dorado: récord. Rojo: borrar. Morado: superserie y programas. Lo demás, negro, blanco y grises.
3. **Tarjeta sobre fondo, celda dentro de tarjeta.** No se anidan más niveles.
4. **Estados vacíos honestos**: qué aparecerá aquí y una acción para que aparezca.
5. **El color nunca va solo**: siempre con texto o icono.
6. **Nada tiembla.** Lo que aparece o cambia no empuja lo que se está tocando.

## Color (`ui/theme/Colors.kt`)

| Uso | Token |
|---|---|
| Fondo / tarjeta / celda | `Background`, `CardBackground`, `Cell` |
| Relleno neutro y opción elegida | `Neutral`, `Segment` |
| Texto | `TextPrimary`, `TextSecondary`, `TextTertiary` |
| Texto con significado | `PositiveText`, `NegativeText`, `WarningText`, `InfoText`, `PurpleText`, `GoldText` |
| Gráficas | `Chart`, `ChartSecond` cuando se comparan dos |
| Relleno de "hecho" | `SuccessFill` |
| Héroes | `HeroStart/End` rutina, `WeeklyStart/End` semana, `ProgramStart/End` programa |

El oscuro es negro puro, así que también sirve a pantallas OLED. Los `*Text` cumplen contraste AA sobre la tarjeta;
los `Accent*` son para rellenos e iconos.

## Letra (`LionType`)

Anton para títulos y cifras (`display(tamaño)`), One UI Sans para el resto: `title`, `body`, `secondary`, `caption`,
`label`, `number` (cifras que se alinean) y `micro` (solo dentro de un dibujo). Se pueden cambiar en Ajustes.
Frases con mayúscula solo al principio.

> Anton trae mucho aire arriba y abajo. Si una cifra grande no cuadra, es eso: ver `FigureHeader`.

## Piezas (`ui/components/kit`)

| Pieza | Para qué |
|---|---|
| `LionCard`, `LionCell`, `StatCell`, `Hairline`, `SectionTitle`, `Eyebrow` | Superficies y orden |
| `LionButton`, `LionOutlineButton`, `LionIconButton`, `LionChip`, `LionTabs`, `LionSegments`, `LionTag` | Acciones y elección |
| `LionRow`, `LionRowGroup`, `LionSwitchRow`, `IconCircle` | Listas de opciones; los iconos van sobre un círculo |
| `LionTextField`, `LionPickerField` | Entrada de texto y elección en una hoja |
| `LionSheet`, `LionSheetCard`, `LionConfirmSheet` | Hojas que flotan con margen, siempre abiertas del todo. Borrar o descartar se confirma en una |
| `LionBarChart`, `LionLineChart`, `LionProgressBar`, `LionRing` | Gráficas en Canvas, sin librerías |
| `LionEmpty` | Estado vacío |
| `Modifier.pressable` | Todo lo que se toca: se encoge un poco y vibra según Ajustes |

## Navegación

- **Barra superior** (`ConfigureTopBar`): una sola, global. Cada pantalla dice su título, acciones y si cierra o vuelve.
- **Encabezado que se transforma** (`MorphingHeaderState` + `FigureHeader`): la cifra ocupa el alto de la pantalla y, al
  desplazar, se encoge hasta quedar en la barra. Lo llevan Progreso, Entrenos y Cuerpo. Viene de CeroFiao. Si se
  suelta a medias, termina solo hacia el lado más cercano.
- **Barra de navegación**: isla de vidrio con Inicio, Progreso, Entrenos, Cuerpo y el menú; se encoge al bajar. Es la pieza que mejor funciona: no se cambia sin pedirlo.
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
