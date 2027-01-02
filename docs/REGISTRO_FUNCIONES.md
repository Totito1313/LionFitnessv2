# Registro de funciones

Qué hace LionFitness, qué falta y en qué orden. **Es el plan vigente.** Se actualiza al cerrar cada sesión.
Para qué sirve cada cosa y las ideas que aún no tienen código están en [`MAESTRO.md`](MAESTRO.md).

**Estados:** ✅ hecho · 🟡 hecho a medias o sin comprobar del todo · ⬜ por hacer · 🧊 aplazado a propósito

**Origen:** `App`, estaba en V2 · `V1`, en la primera versión · `Docs`, en los documentos de ideas y planes de LionFitness ·
`Pedido`, dicho en una sesión · `Repaso`, salió al revisar el código o las pantallas

> Nada de lo marcado como ✅ se ha visto aún en un teléfono real: se comprobó con pruebas y capturas. Ver [`BITACORA.md`](BITACORA.md).

## Lo que sigue, en orden

| # | Bloque | Códigos | Por qué ahora |
|---|---|---|---|
| 1 | La 1.0 en Google Play | LF-801 a LF-805 | El autor la probó en su teléfono: «la mayoría de las cosas funcionan muy bien». [Qué falta](PUBLICACION.md) |
| 2 | Reloj | LF-701 a LF-720 | Ya hay un Galaxy Watch9 para probar. Va a la par que la prueba cerrada. [El plan](RELOJ.md) |
| 3 | Suscripción | LF-606 | Necesita la Play Console y los precios |

## 1xx · Entrenar

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-100 | Registrar peso, reps y RPE; tipos de serie; marcas anteriores a la vista | ✅ | App, Docs | Sin plan ni última vez, la serie siguiente parte de la que se acaba de hacer (`carriedFrom`) |
| LF-101 | El entrenamiento sobrevive al cierre de la app | ✅ | Docs | Borrador en cada cambio y retomar al abrir |
| LF-102 | Notificación en vivo con serie, descanso y botones, que cambia de forma con cada momento | 🟡 | Docs, Pedido | `LivePlan`: una forma al entrenar (músculo con las series que faltan, de fábrica; o tres cifras) y otra al descansar (descanso que se llena, por tramos o reloj). Se eligen en Ajustes › Al entrenar. El chip de arriba en un Samsung es un interruptor, apagado de fábrica: One UI solo se lo da a las apps de su lista o a lo que se marca como automatización, y eso lo firma como «Gemini Intelligence». Con el ajuste de desarrollador de Samsung saldría a su nombre; sin comprobar. Falta mirar la pantalla de bloqueo |
| LF-103 | Aviso al acabar el descanso: vibra, también en silencio, y suena si se quiere | 🟡 | Docs | Cada cosa con su interruptor. Falta oírlo con música puesta |
| LF-104 | "La última vez" de la misma rutina o de cualquiera; RPE o RIR; discos que recuerda | ✅ | Docs | |
| LF-105 | Cambiar un ejercicio o dejarlo para el final | ✅ | Docs, V1 | Primero salen los del mismo músculo |
| LF-106 | Superseries al entrenar | ✅ | Docs | El descanso llega al cerrar la ronda |
| LF-107 | Superseries en las rutinas | ✅ | Docs | |
| LF-108 | Series por tiempo, por distancia y con el peso del cuerpo | ✅ | Docs, Repaso | Con cronómetro. `Measure` dice en qué se mide cada ejercicio |
| LF-109 | Kilos o libras, y pulgadas en las medidas | ✅ | Docs | Se guarda siempre en kg y cm |
| LF-110 | Qué peso probar la próxima vez | ✅ | Docs, Pedido | Doble progresión, con el motivo a la vista, al entrenar y en la ficha del ejercicio (`NextLoad`) |
| LF-111 | Porcentaje de un máximo de entrenamiento (5/3/1) | ✅ | Docs | `TrainingMax`: ciclo de cuatro semanas con su hoja, y series por porcentaje en cualquier rutina |
| LF-112 | EMOM, AMRAP y Tabata | ✅ | Docs | El reloj se elige por ejercicio en la rutina |
| LF-113 | Descanso flotante fuera de la app (PiP) | 🧊 | Docs | Propuesto descartar: la notificación en vivo ya lo cubre |
| LF-114 | Calculadora de discos, también al revés: se ponen y se quitan a mano, y el peso se lleva a la serie | ✅ | App, Pedido | Busca la forma con menos discos: con de 25 y de 20, 40 por lado son dos de 20 |
| LF-115 | Récords detectados al momento | ✅ | Docs | Peso, repeticiones, tiempo o distancia, según el ejercicio (`Records`) |
| LF-116 | Entrenar de nuevo: serie, descanso y final, en cartel | 🟡 | Pedido | Hecho como A10 a A12 del lienzo. Falta usarlo entrenando de verdad: las ruedas, el gesto de cambiar de ejercicio y el descanso a pantalla completa |
| LF-117 | Entrenar con todo el entreno debajo: al deslizar, el cuerpo se encoge arriba y sale la lista viva, que se reordena; la tarjeta se pliega en pastilla y el cuerpo se toca | 🟡 | Pedido | Hecho como A16 a A23 del lienzo, con «Así queda tu semana» al terminar. Piezas: `WholeWorkout`, `ExerciseTable`, `OrderPill`, `BodyPins`. Falta usarlo entrenando de verdad |
| LF-118 | Calentamiento calculado del peso de hoy, con sus discos | 🟡 | Pedido | Barra, 50 %, 70 % y 85 % (`Warmup`). Se ofrece antes de la primera serie de los ejercicios pesados. Falta usarlo entrenando |
| LF-119 | El descanso se ajusta a las repeticiones que quedaban | 🟡 | Pedido | 30 s más si no quedaba ninguna, 30 s menos si sobraban cuatro (`RestRules`). Se dice por qué y se apaga en Ajustes |
| LF-120 | A cuántas repeticiones está la marca, antes de la serie | 🟡 | Pedido | `Records.toBeat` y `repsNeeded`, sobre lo que hay en las ruedas |
| LF-121 | Reloj de descanso a pantalla entera cuando el teléfono queda quieto | 🟡 | Pedido | `Stillness` escucha el acelerómetro solo mientras se descansa. Falta probarlo en un banco de verdad |

## 2xx · Rutinas, planes y navegación

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-200 | Rutinas, semanas y programas con fases: crear, editar, borrar y papelera | ✅ | App | |
| LF-201 | Encabezados que se transforman y pantallas que recuerdan su sitio | ✅ | Pedido | Vienen de CeroFiao |
| LF-202 | Inicio dice qué toca hoy | ✅ | App | |
| LF-203 | Compartir un plan con código QR | 🟡 | App | El enlace en línea necesita el servidor |
| LF-204 | Notas fijadas y rangos de repeticiones | ✅ | Docs | |
| LF-205 | Repetir un entrenamiento anterior | ✅ | App | |
| LF-206 | Al repetir, conservar las superseries | ✅ | Repaso | Cada sesión guarda ya su grupo |
| LF-207 | Carpetas de rutinas | ✅ | Docs |  |
| LF-208 | Rutinas de ejemplo para empezar | ✅ | Repaso | Lo cubre LF-213: hace una a la medida, también sin historial |
| LF-209 | Crear una rutina con IA | 🧊 | App, Docs | Necesita servidor; el botón se quitó |
| LF-210 | Inicio nuevo: la semana arriba, primeros pasos, acciones rápidas y bloques de volumen, peso, racha, récords y músculos | 🟡 | Pedido | Falta usarlo unos días en el teléfono |
| LF-211 | Reordenar los bloques de Inicio, Progreso y Cuerpo manteniéndolos pulsados | 🟡 | Pedido | También media fila, quitar y volver a poner. Falta probar el arrastre con el dedo |
| LF-212 | Pasar de Entrenos a Rutinas deslizando, y salir de Rutinas con dos deslizamientos | 🟡 | Pedido | Cuerpo y Composición, con uno. Falta probarlo con el dedo |
| LF-213 | Rutinas recomendadas: reparte las series por lo que falta esta semana y dice por qué va cada ejercicio | ✅ | Pedido | Con lo que se hace, favoritos o sin probar, según el equipo y el rato que haya. Cada ejercicio se cambia, se ajusta o se quita. Reglas en `RoutineCoach` |
| LF-214 | Qué conviene esta semana y este mes, en tarjetas con su fuente, y su página en Administración | ✅ | Pedido | Nueve consejos (`Tips`). En Administración › Recomendaciones se apagan, se cambian sus criterios y se ve qué deciden ahora |
| LF-215 | La cadena de lo que se sigue: el programa pone el plan de cada semana y el plan, la rutina de cada día; se pausa, se retoma y termina solo | ✅ | Pedido | Reglas en `PlanChain`. Nunca impide usar otro plan ni entrenar otra cosa: el programa espera |
| LF-216 | Rutinas, planes y programas de nuevo: listas en píldoras que se abren y detalle en cartel, con si la semana está bien compuesta y qué le falta | ✅ | Pedido | Como R5, S3, P3, R9, S7 y P7 del lienzo. Reglas en `RoutineKind`, `PlanReview` y `PlanWeek`. Crear tocando el cuerpo va aparte, en LF-217 |
| LF-217 | Crear rutinas, semanas y programas tocando el cuerpo | 🟡 | Pedido | Como N1 a N6: tocar un músculo ofrece sus ejercicios, el plan se arma arrastrando a cada día y el programa se dice en una frase. Reglas en `RoutineBuilder`. Falta probarlo con dedos de verdad |
| LF-218 | Rutinas: «Te toca» y las abiertas con franja, «Te conviene» y un carrusel de prearmadas | ✅ | Pedido | Como R17, R13 y R19. Las doce están en `ReadyRoutines`, con los pesos que la persona ya levanta. La recomendada entera (R15) es LF-222 |
| LF-219 | El detalle de una rutina con el cuerpo que se toca: sus ejercicios suben y se marcan; y los kilos de cada vez | ✅ | Pedido | Como R18: `TouchPoster` y `RoutineLines` |
| LF-220 | Semanales plegadas como matriz y el informe dentro de «Equilibrio»; Programas con calendario arriba y, en el detalle, póster, fases y controles | ✅ | Pedido | Como S9 a S11, P9 y P10. Una sola semana puede seguir otro plan (`changeProgramWeek`) |
| LF-221 | Elegir el color de cada rutina, el mismo en toda la app | ✅ | Pedido | Como R16. Columna `color` en la versión 27 de la base; sin elegir, sale de lo que más trabaja (`routineColor`) |
| LF-222 | La rutina recomendada entera, en cartel | 🟡 | Pedido | Como R15 (`RecommendScreen`): por qué toca hoy, el rato que hay y cada ejercicio con lo que falta y su cambio. Compilada y vista en capturas |

## 3xx · Ejercicios

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-301 | 333 ejercicios incluidos, con indicaciones en español e inglés | ✅ | Docs | Se generan con `scripts/build_exercise_catalog.py`. Dicen qué partes trabajan y si son compuestos |
| LF-302 | Buscar por nombre, músculo y equipo; recientes | ✅ | Pedido | |
| LF-303 | Ejercicios propios con foto y notas | ✅ | App | |
| LF-304 | Animación de cada ejercicio | 🟡 | App | Son unos 300 MB: cada una se carga al verla y solo se bajan todas desde Ajustes. Falta aclarar su licencia: sin eso no se publica |
| LF-305 | Llegar a 300 ejercicios | ✅ | Docs | 333 |
| LF-307 | Unir el catálogo del servidor (1324) con el incluido | ✅ | Repaso | Sin repetidos y con los nombres rehechos: `scripts/build_server_exercises.py` |
| LF-306 | Vídeo de una serie propia | 🧊 | Docs | Pesa mucho sin una copia fuera del teléfono |
| LF-308 | Pegatinas NFC: grabar un ejercicio, pegarla en la máquina y añadirlo al acercar el teléfono; y una para la puerta | 🟡 | Pedido | `Stickers`, `StickerSheet`. Visto con una pegatina simulada; falta grabar una de verdad |
| LF-309 | Detalle de un ejercicio completo: qué suma cada serie y por qué parte, en qué rutinas está, otros para lo mismo, tres gráficas, lo mejor por repeticiones y totales | ✅ | Pedido | `ExerciseFacts`. Al buscar salen primero los que se hacen |

## 4xx · Progreso y cuerpo

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-400 | Volumen, tiempo, constancia, 1RM estimado y mejores series | ✅ | App, Docs | Todo se calcula de lo guardado |
| LF-401 | Mapa muscular de frente y de espaldas | ✅ | Docs | Los músculos que acompañan cuentan media serie |
| LF-402 | Medidas del cuerpo con historial y composición | ✅ | App | Las dos pantallas pasan a ser una, Composición |
| LF-403 | Equilibrio empuje/tirón y cuádriceps/isquios | ✅ | Docs | Las series de cuatro semanas; con menos de ocho no opina |
| LF-404 | Imagen para compartir: entreno, mes, ejercicio, músculos, rangos o «mi gimnasio» | ✅ | Docs, V1, Pedido | El editor es ahora el de LF-428. Falta probar el guardado en un teléfono |
| LF-405 | Fotos de progreso, solo en el teléfono, con antes y después | ✅ | Docs, Pedido | En la carpeta privada, sin los datos de dónde se hizo y fuera de la copia de Google. Sí van en la copia que hace la persona. Falta probar la cámara en un teléfono |
| LF-406 | Mapa muscular femenino | ✅ | Docs, Pedido | Según el perfil; se puede elegir en Ajustes › Apariencia |
| LF-407 | Calendario de volumen y rachas | ✅ | App, Docs | |
| LF-408 | Tu fuerza: el máximo estimado de cada ejercicio y si sube, sigue igual o está parado | ✅ | Pedido | Solo ejercicios con peso |
| LF-409 | Lo que ha pasado en frases, constancia y el volumen comparado con algo real | ✅ | Pedido | |
| LF-410 | El mapa del cuerpo con tres lecturas: semana, rango y descanso | ✅ | Pedido | |
| LF-411 | Rango por músculo, de Hierro a León, con su ranking y la escala a la vista | ✅ | Pedido | Escala propia (`Ranks`): conviene revisarla con datos reales |
| LF-412 | Ficha de cada músculo: rango, mejores ejercicios, series, su medida y el antes y ahora | ✅ | Pedido | Se abre desde Cuerpo y desde los perímetros |
| LF-413 | Meta de peso, con el ritmo por semana y cuándo se llegaría | ✅ | Pedido | |
| LF-414 | Qué parte del cambio de peso fue grasa, y cintura entre altura | ✅ | Pedido | |
| LF-415 | Grasa estimada con cinta métrica | ✅ | Pedido | Fórmula de la Marina de Estados Unidos |
| LF-416 | Retos del mes e insignias | ✅ | Pedido | Se calculan de lo entrenado (`Challenges`): no se guardan aparte |
| LF-417 | Brazo, muslo y pantorrilla, izquierdo y derecho | ✅ | Pedido | Medir cada lado no rompe la historia: el sitio entero es la media (`Sides`) |
| LF-418 | Progreso por repeticiones de los ejercicios con el peso del cuerpo | ✅ | Repaso |  |
| LF-419 | Compararse con competidores en sentadilla, banca y peso muerto | ✅ | Pedido | `Competitors`: 7 KB de percentiles por sexo y peso, hechos con `scripts/build_competitors.py` |
| LF-420 | «Compartir con tu IA»: los datos, enteros o por partes, en un JSON que se explica solo, y traer las rutinas que responda | ✅ | Pedido | No lleva nombre, correo ni fotos |
| LF-421 | Herramientas: porcentajes de 1RM, peso para un RPE, DOTS, Wilks e IPF GL, IMC, FFMI, grasa con cinta y ritmo | ✅ | Pedido | Los coeficientes se comprobaron con ejemplos publicados (`Calculators`) |
| LF-422 | Cómo te fue en cada entreno y ejercicio, el Diario que lo junta y comparar dos ejercicios | ✅ | Pedido | |
| LF-423 | Series de la semana por músculo en Inicio, radares, objetos y más bloques en Cuerpo y Composición | ✅ | Pedido | Lo nuevo llega también a quien ya ordenó sus bloques |
| LF-424 | Entrada y salida del gimnasio | 🟡 | Pedido | `GymVisits`: se apunta desde Inicio, el Diario o una pegatina en la puerta. No usa la ubicación |
| LF-425 | Descansar y volver: molestias, parones, poca energía y no perder el hábito | ✅ | Pedido | Con su fuente. No sustituye a un médico y lo dice |
| LF-426 | Widgets de Inicio y Progreso en pequeño, ancho y grande, sobre una rejilla de celdas | 🟡 | Pedido | `BlockSize` y `Widgets.kt`. Cuanto más grande, más cuenta; se cambian al mantener pulsado o en «Personalizar» |
| LF-427 | Progreso de un vistazo: deslizar entre periodos y ver todo el historial | 🟡 | Pedido | Cuatro periodos que se pasan deslizando y, en «Todo», lo entrenado desde el primer día con su historia (`WholeHistory`) |
| LF-428 | Compartir como una historia: piezas que se arrastran, texto, figuras, fotos, fondo, cartel y formato, y trece vehículos para comparar | 🟡 | Pedido | Como C1 a C6 del lienzo. Reglas en `ShareStory`; los gestos, en `StoryEditor`. Una sola papelera, girar y agrandar con un dedo desde la esquina, y comparar por entreno, mes o siempre El lienzo llena también las pantallas de 1440 puntos, y la papelera solo tira lo que se lleva a ella. |
| LF-429 | Entrenos con calendario de calor que se abre, por kilos o por RIR, y barra al mantener pulsado | 🟡 | Pedido | `HeatCalendar`, `WorkoutLog` y `LionHeld`. Elegir varios, comparar dos y corregir uno guardado. La foto se guarda con las de progreso |
| LF-430 | Elegir cómo es la parte de arriba de Inicio: deslizar, póster entero o mazo, en Personalizar o al mantener pulsada la tarjeta del día | ✅ | Pedido | Como I5 a I9 (`HomeTop`). Sale cuando se sigue un plan |
| LF-431 | Retos e insignias con lo que está más cerca arriba y cada insignia en su tarjeta | 🟡 | Pedido | Lo que está más cerca en cartel, los retos del mes en barras y cada insignia en su píldora, con el nivel en un globo |
| LF-432 | Resumen de la semana, los domingos y hasta el lunes, con una sola cosa que mejorar | 🟡 | Pedido | `WeekRecap` y su bloque en Inicio: entrenos, kilos, récords y el músculo que más lejos quedó de su meta, con botón para hacerle una rutina |
| LF-433 | «Tu año»: hasta diez páginas que se deslizan y se comparten | 🟡 | Pedido | `YearRecap` y `YearScreen`. En Inicio del 15 de diciembre al 15 de enero; siempre en Progreso › Todo. Pide ocho entrenos en el año Cuándo sale en Inicio se elige: nunca, a final de año o siempre. |
| LF-434 | Suplementos: catálogo con sus fuentes, lo que se toma cada día y avisos | 🟡 | Pedido | 73 suplementos y, aparte, 51 medicinas y sustancias sin aprobar. En revisión por un profesional: no va en lo que sube a Google Play. [Cómo es](SUPLEMENTOS.md). Al autor no le convence cómo se ve: [tres diseños completos](https://claude.ai/artifact/EMRJM3xtG39weqdTBtjQuB), páginas 1 a 3, y falta elegir |

## 5xx · Tus datos

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-500 | Actualizar la app no borra nada | ✅ | Repaso | Se quitó el borrado de emergencia; hay prueba y esquemas |
| LF-501 | Guardar y recuperar una copia completa | 🟡 | Docs, V1 | Un ZIP con todo; recuperar se puede deshacer. Falta probarlo con Drive en un teléfono |
| LF-502 | Exportar el historial en CSV | ✅ | Docs | Una fila por serie, con el separador de cada región |
| LF-505 | Recuperar una copia al estrenar la app, sin pasar por Ajustes | ✅ | Repaso | En la primera pantalla del onboarding |
| LF-503 | Traer el historial de Strong o Hevy | ✅ | Docs | `HistoryImport`: también desde Entrenos vacío. Lo que no se reconoce se pregunta |
| LF-504 | Health Connect | 🟡 | Docs, Pedido | `HealthSync`: deja los entrenos, comparte peso y grasa en los dos sentidos y lee el pulso de cada entreno. Falta verlo con el permiso dado |
| LF-506 | Entrenador con IA, con la que cada quien elija | 🧊 | Pedido | `ui/screens/trainer`: chat con Claude, ChatGPT, Gemini, OpenRouter u otra, con la clave de cada quien cifrada en el teléfono. **En espera** por decisión del autor: la versión de tienda no lo enseña (`AI_TRAINER` en `app/build.gradle.kts`; con `true` vuelve). «Contárselo a tu IA» sigue: solo copia un texto |
| LF-507 | Un enlace para que otra IA lea los entrenos (servidor MCP) | 🟡 | Pedido | Función [`mcp`](../supabase/functions/mcp/index.ts), probada en el servidor. En la app, Compartir con tu IA, solo con la nube activa. El servidor propio de cada quien queda para más adelante |

## 6xx · Cuenta y servidor

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-600 | Usar la app sin cuenta | ✅ | Repaso | Al crear una, se lleva lo que ya se contó |
| LF-601 | Esquema del servidor en el repo, con permisos por fila | ✅ | Repaso, Pedido | Aplicado, con cada cambio en [`supabase/migrations`](../supabase/migrations) |
| LF-602 | Todo se guarda primero en el teléfono y luego sube solo a la nube | 🟡 | Docs, Pedido | `SyncEngine` y `SupabaseCloud`, probados contra el servidor. Falta verlo entre dos teléfonos: más adelante, por decisión del autor. [Cómo va](FASE_1.md) |
| LF-603 | Recuperar la contraseña y borrar la cuenta | 🟡 | Repaso | Hechos los dos. El correo sale del servidor de Supabase, con tope: falta un SMTP propio |
| LF-604 | Enlaces de compartir con la app cerrada | ✅ | App | Rutina, sala, gimnasio, amigo, ejercicio y puerta (`lionfitness://`) |
| LF-605 | Comunidad: feed, amigos, retos y clasificaciones | 🟡 | Docs | Feed con amigos y gimnasio, rugidos, comentarios, insignias, eventos, la semana entre amigos, **retos en grupo** (gana quien más, o entre todos) y avisos; denunciar y bloquear ([cómo es](FASE_1.md#6-comunidad)). **Hay que pulirla**, Amigos sobre todo: el autor la probó con otra persona y vio detalles que mejorar. Para la 1.1 el autor eligió, y está dibujado junto y enlazado en [el lienzo](https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9), páginas 10 a 91: falta su visto bueno para programarlo. [Lo decidido](FASE_1.md#61-lo-que-cambia-en-la-11) |
| LF-606 | Suscripción a la nube por Google Play: mensual, trimestral, anual y para siempre, con prueba gratis | ⬜ | Docs, Pedido | Precios por decidir. [Cómo sería](FASE_1.md#3-suscripción) |
| LF-607 | Gimnasios: su ficha y su marca, avisos y consejos, y administración propia y oculta | ✅ | Pedido | Página del gimnasio para el socio, y administración en Ajustes › Comunidad. [Cómo es](FASE_1.md#5-gimnasios). Probado entre dos teléfonos el 2 de enero de 2027 |
| LF-608 | Comparar perfiles | ⬜ | Pedido | Dibujado para la 1.1: el marcador y, debajo, los rangos músculo a músculo (pantalla 45 de [el lienzo](https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9)) |
| LF-609 | Entrena en manada: a la vez con otras personas, entrando con un QR, por servidor o sin internet | 🟡 | Pedido | Sala con QR o código por Supabase Realtime, sin cuenta, y rugido para animar. Falta sin internet (Nearby) y entre dos personas de verdad. [Cómo es](FASE_1.md#4-entrena-en-manada) |
| LF-610 | El gimnasio, con su marca: rótulo, sello, color, horario por días y días sueltos | ⬜ | Pedido | Hoy el horario es un texto y solo se elige el color. [Tres versiones dibujadas](https://claude.ai/artifact/EMRJM3xtG39weqdTBtjQuB), páginas 4 y 5: falta elegir |
| LF-611 | Avisos del gimnasio al momento | ⬜ | Pedido | Hoy llegan cuando la app pregunta: al abrirla o cada doce horas. Al momento hace falta Firebase, y una cuenta del autor |
| LF-612 | Las máquinas del gimnasio: cuáles hay, cuánto cargan y cuáles tienen NFC | ⬜ | Pedido | Va con LF-610. De ahí salen la insignia de NFC y la lista para la IA |
| LF-613 | Conoce a tu entrenador, y rutinas de la casa | ⬜ | Pedido | Va con LF-610 |
| LF-614 | Al exportar a la IA, las máquinas y accesorios del gimnasio de uno | ⬜ | Pedido | Necesita LF-612. El socio lo enciende |

## 7xx · Reloj y pantalla de inicio

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-701 | App de reloj, para todos los Galaxy Watch y los demás Wear OS | 🟡 | V1, Docs, Pedido | Se hace por partes, de LF-703 a LF-713. [El plan](RELOJ.md) y [cómo se ve](https://claude.ai/artifact/MBwm3xujJBuNTgKcuf4tyf) |
| LF-702 | Widgets en la pantalla de inicio del teléfono: ocho, en píldora cuando ocupan una fila | 🟡 | Docs, Pedido | `PhoneSurfaces` y `PillArt`, con el dibujo de los del reloj. Desde 2 × 1; en dos filas o más, una tarjeta. La semana lleva kilos, series, minutos y racha. Se ponen desde Ajustes › Inicio y barra y se renuevan a medianoche. Falta verlos puestos en un Samsung |
| LF-703 | Reloj, base: módulo del reloj, módulo común y lo que se dicen con el teléfono | 🟡 | Docs | `:shared`, `:wear`, `WatchSync`, `WatchInbox` y `SaveWatchWorkoutUseCase`, con prueba. El plan llega a un Galaxy Watch9 de verdad; falta ver volver un entreno, y las libras |
| LF-704 | Reloj: entrenar entero en él, también sin teléfono | 🟡 | Pedido | Lo que toca, rutinas, serie, contar, cronómetro, esfuerzo, descanso, discos, todo el entreno, controles y resumen. Sigue con la pantalla apagada: cuenta, avisa del descanso y se ve siempre encendida. Bisel por muescas, tacto y tics. En Ajustes se elige cómo se ve la serie (un número o el cuerpo) y las rutinas (tarjetas, carrusel o una por pantalla). Con favoritas, prearmadas, la semana y los últimos cinco entrenos. Visto en un Galaxy Watch9 de verdad; faltan series reales. **Entreno libre** desde el estante de las rutinas, y a mitad de cualquier entreno, otra serie u otro ejercicio (`WatchWorkout.add` y `oneMore`; el teléfono los recibe con `growing`). Se elige entre los últimos ejercicios y los de las rutinas: el catálogo entero sigue en el teléfono. En libras, si el teléfono está en libras |
| LF-705 | Teléfono y reloj: el mismo entreno a la vez, empezado y seguido en cualquiera de los dos | 🟡 | Pedido | `LiveWorkout`, `LiveLedger` y un `LiveLink` en cada lado: cada dato lleva su hora y gana lo último. Visto entre un S24 Ultra y un Galaxy Watch9: empezar en cualquiera, series, esfuerzo, descanso, deshacer, terminar y descartar, también con la otra app cerrada. Falta un entreno largo de verdad. Con la app del teléfono cerrada, Android no deja poner su aviso fijo hasta que se abre |
| LF-706 | Reloj: pulso y zonas durante el entreno | 🟡 | Pedido | Health Services, en cualquier marca (`Heart`). Se ve junto a la hora con el color de su zona, y en el resumen y el detalle del entreno, cuánto se estuvo en cada una (`PulseZone`, tabla 33). Al entrenar manda LionFitness: si había un entreno abierto en otra app, el reloj lo cierra. Visto en un Galaxy Watch9 y un S24 Ultra. Y su curva, en los dos aparatos (`PulseLine`, tabla 35); la de los entrenos de antes sale de Health Connect si la hay |
| LF-707 | Reloj: el entreno y el descanso en la Now Bar | 🟡 | Pedido | Publicada como notificación en vivo y *Ongoing Activity* (`WorkoutService`): Wear OS 7 la acepta y deja el león en la carátula. Samsung la mete en su Now Bar (visto en el registro de un Watch9) |
| LF-708 | Reloj: widgets Hoy, Semana, Cuerpo, Kilos, Racha y Récord, en tres tamaños | 🟡 | Pedido | Lo que toca, Semana, Cuerpo, Kilos, Racha y Récord, en pequeño y grande; el 1 × 1 son las burbujas. Glance de Wear OS 7, y mosaico en los relojes de antes. Los pinta `Painter` con el cuerpo y las letras de la app |
| LF-709 | Reloj: burbujas para la carátula, iguales en todas: lo que toca, una rutina, la semana, los kilos, la racha, el récord y los músculos | 🟡 | Pedido | Son imágenes (`Bubble`), para que ninguna carátula las pinte a su manera; entrenando, lo que toca enseña la serie. Y tres que se llenan para los bordes (`Gauge`). Vistas en un Watch9 en las nuestras; en las de Samsung, sus huecos las admiten, falta verlas puestas |
| LF-710 | Reloj: carátulas propias: Cuerpo, Tablero, Hierro, Profundidad, Silueta, Anillos, Semana, Mes y Órbita | 🟡 | Pedido | En Watch Face Format, con siete colores, sin logo y con huecos para cualquier app. Se arman y validan con `scripts/caratulas`, se ponen desde Ajustes del reloj (Wear OS 6 o más) y se actualizan solas. Cuerpo, Tablero y Hierro, vistas en un Watch9; las demás, en emulador. Falta el repaso del autor en la muñeca |
| LF-711 | Reloj: composición, oxígeno, pulso al dormir y sueño, de Samsung Health | 🟡 | Pedido | Peso y grasa entran en Composición (LF-504). Sueño, oxígeno, pulso al dormir, VO₂ máximo y gasto en reposo, en su tarjeta «Descanso y forma» (`Vital`, tabla 34), si la persona lo enciende en Ajustes. Se quedan en el teléfono: no van a la copia en la nube. Medir la composición desde LionFitness pide el programa de socios de Samsung. Falta verlo con datos de verdad |
| LF-712 | Reloj: contar las repeticiones con el movimiento | 🟡 | Pedido | `RepCounter` busca el ritmo comparando el movimiento consigo mismo y `RepTally` no olvida lo contado y aguanta un respiro. Afinado con 1.232 series de 21 personas y con las del autor: [cuánto acierta](RELOJ.md#cuánto-acierta-la-cuenta). Falta verlo en el gimnasio |
| LF-713 | Reloj: descanso que espera al pulso y cuánto costó el entreno | ⬜ | Propuesta | Se decide probándolo |
| LF-714 | Teléfono: qué ejercicios sabe contar el reloj, y cuáles repeticiones contó | 🟡 | Pedido | `WatchReps` decide por el ejercicio; el distintivo sale en la ficha y en la lista, y el reloj pequeño junto a cada serie que contó (`countedByWatch`, tabla 32). Solo con un reloj con la app. Falta que el reloj las mande |
| LF-715 | Reloj: pasar solo al descanso al llegar a la meta de la serie | 🟡 | Pedido | Como el «Cambio automático» de Samsung. En Ajustes, apagado de serie. Falta verlo con una serie de verdad |
| LF-716 | Metas por ejercicio: a qué peso o repeticiones se quiere llegar, y cuánto falta | ✅ | Pedido | En el historial de la ficha (`ExerciseGoal`) y en el reloj, bajo la serie. Se comparan por lo que valdrían a una repetición |
| LF-717 | Teléfono: el reloj en Ajustes (cómo se ve, qué hace, si está cerca), indicador al entrenar y módulo para apagarlo | 🟡 | Pedido | `WatchCompanion` y `WatchLooks`: se cambia en cualquiera de los dos y vale lo último. La píldora del entreno enseña el pulso con su zona. Falta verlo con el reloj conectado |
| LF-718 | Invitación al reloj la primera vez, con los dos aparatos dibujados entrenando a la vez | ✅ | Pedido | `TogetherArt`, `WatchMock` y `PhoneMock`: dibujados, con el color de la app. Es el paso `Watch` del comienzo |
| LF-719 | Guías la primera vez que se llega a una pantalla: se oscurece todo menos lo que se cuenta | ✅ | Pedido | Teléfono: Inicio, entrenar, Progreso y Entrenos (`LionTour`). Reloj: inicio, serie y descanso, con el gesto animado (`Guide`). Se vuelven a pedir en Ajustes |
| LF-720 | Reloj: lo que pide la revisión de Wear OS: fondo negro en Inicio, la serie y el resumen, y 48 dp en los botones de arriba de Rutinas | 🟡 | Repaso | [Requisitos](https://developer.android.com/docs/quality-guidelines/wear-app-quality) WO-V13 y WO-V2. Hoy van a todo color y miden 30 × 38 dp. No hace falta para la prueba interna; sí, antes de su revisión. El fondo negro ya existe como ajuste (LF-944), **apagado de fábrica por decisión del autor** (31 de diciembre). Si la revisión lo rechaza por eso, se vuelve a hablar. Faltan los botones |

## 8xx · Publicar y mantener

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-800 | Pruebas y APK en cada push | ✅ | Pedido | |
| LF-806 | La release del teléfono y la del reloj, firmadas para instalarlas sin Google Play | ✅ | Pedido | `scripts/armar_release.sh`. Ya no hay variante de prueba: se prueba lo que se publica. La llave está fuera del repo |
| LF-801 | Firma propia, versión ligera e informes de fallos | 🟡 | Repaso | Informe que envía la persona (`FaultStore`) y número de versión que sube solo. Falta crear la llave de subida: la hace el autor, con `LION_UPLOAD_KEYSTORE` |
| LF-802 | `targetSdk` 36 | ✅ | Repaso | Google Play lo exige a las apps nuevas |
| LF-803 | Licencias de las animaciones, la letra y los datos | 🟡 | Repaso | Página de licencias hecha; iconos, letra y datos, en regla. **Las animaciones de ejercicios no tienen permiso** (son de Gym visual; la licencia MIT del repositorio del que salieron las deja fuera): la versión de tienda sale sin ellas (`EXERCISE_GIFS`) y enseña la figura |
| LF-804 | Repaso con TalkBack en un teléfono | 🧊 | Repaso | Revisadas 25 pantallas con el árbol de accesibilidad: ningún botón sin nombre. El autor decide no dedicarle más tiempo; los nombres de los botones se quedan |
| LF-807 | Compose, Kotlin, Gradle, Haze y el resto, en su última versión | ✅ | Pedido | Salieron las librerías que nadie usaba |
| LF-808 | Lo que Google pide dentro de la app: privacidad, condiciones, aviso de salud y denunciar a la IA | ✅ | Norma de Google Play | Enlaces en *Acerca de*, el acceso, Comunidad, gimnasios y Health Connect; «Denunciar» en las respuestas de la IA y en los avisos de un gimnasio (`private.flags`). Las tres páginas están en `schwarckdev.com/lionfitness` |
| LF-805 | Limpiar la raíz del repo | ✅ | Repaso | Fuera el informe de Android Studio, los iconos y piezas viejos, el registro de un teléfono y lo que cada quien tiene en su IDE |

## 9xx · Interfaz y marca

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-900 | Controles de CeroFiao: interruptor, botones, desplegables, pestañas, chips, deslizador, deslizar para confirmar y hojas | ✅ | Pedido | Igualados en LF-905 |
| LF-901 | Frost en hojas, menús y controles, con su ajuste para apagarlo | 🟡 | Pedido | Falta medir su fluidez en un teléfono |
| LF-902 | Degradados de la marca y nueve fondos de pantalla, cinco de ellos a pantalla completa | 🟡 | Pedido | De fábrica, Marea. Falta medir cuánta batería gasta el fondo en movimiento |
| LF-903 | Color de acento a elegir entre ocho o el que se quiera | ✅ | Pedido | Ampliado en LF-911 |
| LF-904 | Corregir flujo, distribución y diseño de las pantallas | 🟡 | Pedido | Las 79 están capturadas en claro y oscuro; faltan las correcciones |
| LF-905 | Que cada componente sea igual al de CeroFiao: tamaños, opacidades, variantes y movimiento | ✅ | Pedido | |
| LF-906 | Barra de arriba, desenfoque progresivo y encabezados como en CeroFiao, cambiando entre sí | 🟡 | Pedido | Falta medir su fluidez en un teléfono |
| LF-907 | Administración de todos los componentes, desde Acerca de | ✅ | Pedido | Colores, letra, piezas, barras y movimiento, en vivo. La configuración entera, también los ajustes generales, se exporta a un archivo y se abre; ese mismo archivo, en `assets/factory.json`, pasa a ser la de fábrica (sin idioma, unidades, cuerpo ni metas, que son de cada quien) |
| LF-908 | Isla de navegación configurable: qué lleva, en qué orden y con o sin nombres | ✅ | Pedido | |
| LF-909 | Todo con tokens propios: color, letra, formas, separaciones, tamaños, tiempos y resortes | ✅ | Pedido | Lo vigilan `ProjectRulesTest` y `AdminTest`. Los dibujos llevan sus medidas |
| LF-910 | Tres maneras de alternar entre las caras de una sección: encima, píldora dentro de píldora y mitosis | ✅ | Pedido | Elegida: píldora dentro de píldora, ancha y sin nombres. Las otras dos siguen en Administración |
| LF-911 | Acento propio arrastrando un punto, y hasta dónde llega: selección o forzado | ✅ | Pedido | Forzado, también las rutinas, los widgets, el entreno y el fondo, en tonos del acento |
| LF-912 | Cinco fondos a pantalla completa que siguen al dedo y se tiñen del acento | 🟡 | Pedido | Falta verlos en un teléfono: fluidez y batería |
| LF-913 | Barra de arriba: relevo por piezas entre pantallas, sin apagones | 🟡 | Pedido | Falta verlo en un teléfono |
| LF-914 | Apertura y cierre de hojas y menús | 🟡 | Pedido | Falta verlo en un teléfono |
| LF-915 | Descartar manteniendo pulsado, con vibración, y confeti nuevo | 🟡 | Pedido | Falta sentir la vibración |
| LF-916 | Catálogo completo de componentes en Administración | ✅ | Pedido | 60 piezas en ocho grupos, con buscador |
| LF-917 | El cuerpo y sus músculos con más detalle, en hombre y en mujer según el perfil | ✅ | Pedido | Pantalla Cuerpo: dibujo con fibras en tres niveles, la semana en calor y las series hasta la meta. Los ejercicios incluidos están clasificados por partes; los propios, solo por músculo |
| LF-918 | Un fondo que cambie con el entrenamiento: series, descanso y récords | 🟡 | Pedido | Con cualquier fondo, y se puede apagar. Falta ver la fluidez y la batería en un teléfono |
| LF-919 | Avisos propios (`LionToast`) en vez de los del sistema en toda la app | 🟡 | Repaso | Ya no queda ningún aviso del sistema |
| LF-920 | Un solo Frost: menús, avisos y botones de la barra con el material de las tarjetas | ✅ | Pedido | Un solo mando, el tinte. La isla y las hojas conservan el suyo |
| LF-921 | Toda hoja se desplaza sola con su sombra, y las filas horizontales también | ✅ | Pedido | Lo pone `LionSheet`; lo vigila `ProjectRulesTest` |
| LF-922 | Iconos redondeados y una figura propia para cada ejercicio | ✅ | Pedido | 95 iconos sin puntas y 672 figuras, todas con cabeza, para los 1.300 ejercicios en los dos idiomas. Se rehacen con `scripts/figuras`. Los de Samsung ya no están |
| LF-924 | Módulos que se activan y desactivan en Ajustes | ✅ | Pedido | `Modules`: esfuerzo, discos, fuerza, rangos, retos, consejos, Diario, medidas y Comunidad. Apagarlos no borra nada |
| LF-925 | Perfil y Ajustes como en CeroFiao, en tarjetas y con Aspecto en su propia página | 🟡 | Pedido | Como V1 a V3. Ajustes con buscador (`SettingsSearch`) y cinco páginas; el perfil, con foto propia que no sale del teléfono. Trae recordatorio de los días de entreno, menos animaciones y novedades |
| LF-926 | Usar el resto del catálogo donde su función lo pida: globos que enseñan lo nuevo, casillas, frases que se tocan y barra al mantener pulsado | 🟡 | Pedido | Repasada la tabla K3 entera: globos, casillas, radios, frases, línea de tiempo con dibujos y rueda para la hora |
| LF-927 | Vibraciones distintas para la serie, el ejercicio, el entreno y el récord, que ruge | 🟡 | Pedido | `LionHaptics` y `Roar`. Solo se puede juzgar en la mano |
| LF-928 | La tarjeta de una rutina se convierte en su cartel | ✅ | Pedido | `PosterTravel`: el color, el cuerpo, los ejercicios y el botón viajan de la lista, o de Inicio, al detalle y de vuelta; y cada ejercicio, a su ficha. Medido en un Galaxy: la esquina se cuadra al llegar |
| LF-929 | Accesos al mantener pulsado el ícono de la app | ✅ | Pedido | Empezar lo que toca, entreno libre y anotar peso. Con un entreno a medias, los dos primeros llevan a él. Vistos en el lanzador del Pixel, emulado |
| LF-934 | La app recién instalada, sin plan o con pocos datos, tan cuidada como llena | 🟡 | Pedido | Inicio con cartas sin plan (`OpenCards`), primeros pasos y consejos en píldora, y vacíos en cartel (`EmptyPoster`) en Progreso, Entrenos, Rutinas y el resto. Visto en un emulador con Android 17 |
| LF-936 | Todo widget de Inicio y Progreso en tres tamaños, y siete más: racha, a un paso de récord, tiempo, descanso, mes, esfuerzo y equilibrio | ✅ | Pedido | `BlockLayout` y `Insights`. Mantener pulsado ya no los cambia ni los vacía |
| LF-937 | El menú de la barra se arma: qué pantallas lleva y en qué orden | ✅ | Pedido | `MenuLayout`, en Ajustes › Inicio y barra |
| LF-938 | Fluidez a 120 Hz: medida en un S24 Ultra con gfxinfo y atrace | 🟡 | Pedido | Fondo a un tercio, un solo desenfoque por pieza, cuerpos guardados, R8 y perfil base. Falta medirla en un teléfono modesto |
| LF-939 | Cambios de pantalla, tarjetas y listas sin saltos | ✅ | Pedido | `rememberScreenTurn`, `travelsName` y `rememberListHold` |
| LF-940 | Apertura con el logo: el león ruge y descubre la app | ✅ | Pedido | `LionOpening` y `OpeningPlan`. Entera la primera vez y corta a diario; se quita en Ajustes › Aspecto. Medida en un S24 Ultra: a 120 Hz de principio a fin |
| LF-941 | Widgets menos básicos, diez más para llenar Inicio y un selector de variantes | ✅ | Pedido | Los corregidos (W1), sus otras maneras (W2) como variantes (`BlockLook`) y los diez nuevos (W3), en los tres tamaños. Se eligen en la hoja que sale al mantener pulsado (`BlockSheet`) y en «Personalizar». Cinco de los nuevos están también en Progreso. Reglas en `WidgetFacts` y `BlockLooks`, con prueba |
| LF-942 | Onboarding nuevo: siete preguntas que cargan una barra y acaban en un plan hecho | 🟡 | Pedido | `ui/screens/onboarding`. Falta verlo en inglés y en claro en el teléfono |
| LF-943 | Las cifras grandes caen como una pesa, a elegir: hierro, ladeada o sin animación | ✅ | Pedido | `DropMotion` y `FallingFigure`, en Aspecto con su muestra. Afinadas en un artefacto con once versiones |
| LF-935 | Datos de seis meses para probar la app llena | ✅ | Pedido | `scripts/datos_prueba.py` hace una copia que se recupera desde Ajustes › Tus datos. Inventados enteros |
| LF-944 | Ahorro de batería: todo el fondo en negro, con el mismo diseño | 🟡 | Pedido | En Ajustes › Aspecto. Las superficies van en negro con un borde fino y los carteles pasan su color al cuerpo y al borde (`Saver.kt`, `Appearance.inEffect`, `onBlack`). Sin resplandor en movimiento ni desenfoque. No cambia lo elegido: al apagarlo, vuelve. El reloj tiene el suyo (`WatchLooks.saver`), en sus Ajustes («Fondo negro») y en la página Reloj del teléfono. No cambia los widgets del teléfono ni lo que se comparte. Vistas todas las pantallas en capturas (`capturas.py --ahorro`); medido en las imágenes, al entrenar emiten menos de la mitad de luz en el teléfono y la mitad en el reloj. Falta medir la batería de verdad |
