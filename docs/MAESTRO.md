# LionFitness, documento maestro

La app entera en una página: para qué existe, cómo va, qué le da valor y qué ideas hay. **Todo lo nuevo entra por aquí**, en el
[buzón](#buzón-lo-que-se-va-agregando) del final.

| Si buscas… | Está en |
|---|---|
| El estado de cada función y en qué orden se hacen | [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md). Aquí solo se nombran por su código, `LF-xxx` |
| Qué se hizo en cada sesión y qué quedó sin comprobar | [`BITACORA.md`](BITACORA.md) |
| Cómo es la interfaz | [`DESIGN.md`](../DESIGN.md) |
| Los dibujos de las pantallas nuevas | Un lienzo aparte, privado |

**Estados:** ✅ hecho y comprobado · 🟡 programado, falta probarlo · ⬜ por hacer · 🧊 aplazado a propósito · ❌ descartado

## Para qué existe

Que quien entrena fuerza **sepa qué le toca hoy, lo registre sin fricción entre series y vea si progresa**.

Lo que manda sobre lo demás: *nunca se pierde un entrenamiento y nunca se muestra un dato inventado*. Y funciona entera sin cuenta y sin
conexión.

Una función nueva tiene que ayudar a una de esas tres cosas. Si no, espera.

## Cómo va

A 23 de diciembre de 2026, contando las funciones del registro:

| Área | ✅ | 🟡 | ⬜ | 🧊 | En una frase |
|---|---|---|---|---|---|
| Entrenar | 10 | 2 | 3 | 1 | Se entrena entero y la app dice qué peso probar. Faltan libras |
| Rutinas y navegación | 8 | 4 | 2 | 1 | Rutinas, semanas, programas y ahora recomendadas. Faltan carpetas |
| Ejercicios | 5 | 1 | 0 | 2 | 333 incluidos y 1324 en el servidor, sin repetidos. Falta aclarar la licencia de los GIF |
| Progreso y cuerpo | 23 | 0 | 2 | 1 | Progreso, Cuerpo, Composición, Diario, fotos, retos, herramientas y compartir |
| Tus datos | 2 | 1 | 3 | 2 | Copia completa y CSV. Falta traer el historial de otras apps |
| Cuenta y servidor | 1 | 1 | 3 | 5 | La app no la necesita. Es lo que abre todo lo social |
| Reloj y widget | 0 | 0 | 2 | 0 | Sin empezar en esta versión |
| Publicar | 3 | 1 | 4 | 0 | Faltan firma propia, licencias y repaso de accesibilidad |
| Interfaz y marca | 11 | 9 | 1 | 1 | Piezas de CeroFiao, todo configurable |

> ✅ quiere decir probado con pruebas y capturas. En un teléfono falta casi todo.

## Lo que le da valor

Lo que alguien notaría si faltara, de lo que más pesa a lo que menos.

| Qué se lleva la persona | Dónde lo ve | Códigos |
|---|---|---|
| Registrar una serie cuesta un toque, y nada se pierde si se cierra la app | Entrenar | LF-100, LF-101 |
| Saber cuánto hizo la última vez, sin buscarlo | Entrenar | LF-104 |
| Saber si está más fuerte, ejercicio por ejercicio, y en cuáles se ha parado | Progreso | LF-408 |
| Una frase que explica lo que pasó, en vez de otra gráfica | Progreso | LF-409 |
| Ver en su propio cuerpo qué ha entrenado, qué tiene fuerte y qué lleva días parado | Cuerpo | LF-917, LF-410 |
| Un rango por músculo que se gana levantando, con la cuenta a la vista | Cuerpo | LF-411 |
| Saber si el peso que cambia es grasa o no, y cuándo llegaría a su meta | Composición | LF-413, LF-414 |
| Planes de verdad, con semanas, fases y superseries | Rutinas | LF-107, LF-200 |
| Una rutina para hoy hecha con lo que le falta, y por qué cada ejercicio | Rutina recomendada | LF-213 |
| Qué cambiar esta semana, con el artículo en que se apoya | Repartido por la app | LF-214, LF-425 |
| Contar cómo se sintió y ver qué ejercicios le sientan bien | Diario | LF-422 |
| Enseñar lo que ha logrado en una imagen que da gusto compartir | Compartir | LF-404 |
| Que el fondo acompañe el entreno | Entrenar | LF-918 |
| Hacerla suya: color, fondo, letra, isla y orden de los bloques | Ajustes | LF-211, LF-903, LF-908 |

## Qué pregunta contesta cada pantalla

Sirve para decidir dónde va algo nuevo: si contesta otra pregunta, va en otra pantalla.

| Pantalla | Pregunta |
|---|---|
| Inicio | ¿Qué me toca hoy? |
| Entrenos | ¿Qué hice? |
| Rutinas | ¿Qué voy a hacer? |
| Progreso | ¿Estoy mejorando? |
| Cuerpo | ¿Cómo están mis músculos? |
| Composición | ¿De qué está hecho mi peso y voy hacia mi meta? |
| Diario | ¿Cómo me he sentido? |
| Recomendaciones | ¿Qué me conviene cambiar? |
| Herramientas | ¿Cuánto es…? |

## Ideas

### Progreso, Cuerpo y Composición

Las veinte de diciembre de 2026, con el número con el que se hablaron.

| N.º | Idea | Pantalla | Estado | Código |
|---|---|---|---|---|
| 1 | La fuerza primero: máximo estimado de cada ejercicio y si sube, sigue igual o está parado | Progreso | ✅ | LF-408 |
| 2 | Lo que ha pasado, contado en frases | Progreso | ✅ | LF-409 |
| 3 | Constancia: racha, media por semana y calendario | Progreso | ✅ | LF-409 |
| 4 | Resumen del mes con imagen para compartir | Progreso | ✅ | LF-404 |
| 5 | Retos personales con insignias | Progreso | ✅ | LF-416 |
| 6 | Qué peso probar la próxima vez | Progreso | ✅ | LF-110 |
| 7 | El volumen comparado con algo real, como elefantes | Progreso | ✅ | LF-409 |
| 8 | El mapa del cuerpo con tres lecturas: semana, rango y descanso | Cuerpo | ✅ | LF-410 |
| 9 | Rango por músculo, de Hierro a León, pintando el cuerpo | Cuerpo | ✅ | LF-411 |
| 10 | Ranking de músculos: cuáles van delante, cuáles detrás y quién subió este mes | Cuerpo | ✅ | LF-411 |
| 11 | Equilibrio entre empuje y tirón, y entre cuádriceps e isquios | Cuerpo | ✅ | LF-403 |
| 12 | Ficha de cada músculo: rango, mejores ejercicios y su medida | Cuerpo | ✅ | LF-412 |
| 13 | Meta de peso y ritmo por semana | Composición | ✅ | LF-413 |
| 14 | Qué parte del cambio de peso fue grasa | Composición | ✅ | LF-414 |
| 15 | Grasa estimada con cinta métrica, dicha como estimación | Composición | ✅ | LF-415 |
| 16 | Brazo, muslo y pantorrilla, izquierdo y derecho | Composición | ✅ | LF-417 |
| 17 | Fotos de antes y después, solo en el teléfono | Composición | ✅ | LF-405 |
| 18 | Cintura entre altura, junto al IMC | Composición | ✅ | LF-414 |
| 19 | Peso y fuerza cruzados: «bajaste 1,9 kg y estás un 4 % más fuerte» | Progreso | ✅ | LF-409 |
| 20 | Tocar un músculo en Cuerpo o su contorno en Composición abre la misma ficha | Las dos | ✅ | LF-412 |

### Las demás

| Idea | Qué aporta | Estado | Código |
|---|---|---|---|
| Progreso de los ejercicios con el peso del cuerpo, por repeticiones | Dominadas y fondos sin lastre no salen hoy en «Tu fuerza» | ⬜ | LF-418 |
| Compararse con otra gente en sentadilla, banca y peso muerto | Hay datos públicos de competición (OpenPowerlifting). Solo en esos tres, y diciendo que son competidores | ⬜ | LF-419 |
| Ranking entre amigos | Motiva, pero necesita servidor y gente | 🧊 | LF-605 |
| Traer el historial de Strong o Hevy | Quien ya entrena no quiere empezar de cero | ⬜ | LF-503 |
| Porcentajes, EMOM, AMRAP y Tabata | Para quien sigue un método concreto | ⬜ | LF-111, LF-112 |
| Reloj y widget de la semana | Registrar sin sacar el teléfono | ⬜ | LF-701, LF-702 |

### Descartadas, y por qué

| Idea | Por qué no |
|---|---|
| ❌ Puntuar el cuerpo por foto con IA | Es un dato inventado, y puede hacer daño |
| ❌ «% de recuperación» de cada músculo | No se puede medir con lo que la app sabe. En su lugar se dice cuántos días lleva sin entrenar, que sí es cierto |
| ❌ Decir «eres más fuerte que el 80 %» con la escala propia | La escala es nuestra, no una muestra de gente |

## Decisiones que ya están tomadas

- **El rango es una escala propia**: máximo estimado entre peso corporal, en seis escalones. La app la enseña entera y dice qué ejercicio
  falta cuando no hay rango. Sin peso corporal no hay rango.
- **Lo estimado se dice.** La grasa con cinta y las metas de series son orientaciones, y así se escriben.
- **Estar parado no es un error.** Va en gris o ámbar, no en rojo.
- **Cuerpo**: el dibujo es «Atlas», con la semana en calor y las metas con sugerencia. La figura de hombre, musculosa; la de mujer, aparte.
- **Isla**: píldora dentro de píldora, ancha y sin nombres. Las otras dos siguen en Administración.
- **Las hojas flotan y nunca llegan arriba del todo.** Ninguna ocupa la pantalla entera.
- **Una recomendación dice siempre por qué**, con un dato de la persona, y de dónde sale. Si no hay historial, no se dice que falta algo.
- **Los artículos se citan con lo que de verdad dicen.** Un borrador sin revisar se marca como tal en `Studies`.
- **Las fotos de progreso no salen del teléfono** salvo en la copia que hace la persona.
- **«Completar serie» mide 54 dp**: se toca cansado y sin mirar.

## Buzón: lo que se va agregando

Cada idea nueva, una fila, aunque esté a medias. Al decidirla pasa a la tabla de ideas y, si se va a hacer, recibe su código en el
registro. Aquí no se borra nada sin decir en qué quedó.

| Fecha | Idea | Qué resuelve | En qué quedó |
|---|---|---|---|
| 24-dic-2026 | Entrena en manada: entrenar con otros a la vez, entrando con un QR | Quien entrena en compañía no lo deja | En el plan: LF-609, [`FASE_1.md`](FASE_1.md) |
| 24-dic-2026 | Cada gimnasio con su marca, sus avisos y sus consejos, en su propio servidor, y con su administración oculta | Que el gimnasio acompañe a sus socios, y que ellos decidan qué enseñan | En el plan: LF-607 |
| 24-dic-2026 | La nube como suscripción en Google Play: mensual, trimestral, anual y para siempre, con prueba gratis | Paga el servidor sin cobrar por lo básico | En el plan: LF-606. Precios por decidir |
| 24-dic-2026 | Sacar todo el partido a los sensores de los relojes Samsung | Pulso, oxígeno y composición sin sacar el teléfono | En el plan, al final: LF-701 |
| 24-dic-2026 | Animación de apertura con el logo: el ícono crece, el león sacude la melena, ruge y la onda descubre Inicio. Una larga (2,6 s) para la primera vez y una corta (0,95 s) para cada día | La app se abre con carácter y sin añadir espera | Hecho: LF-940 |
| 24-dic-2026 | Limpiar o cambiar el logo: nueve versiones del león, probadas a 48, 28 y 18 píxeles | El de ahora usa cinco tonos y en pequeño la cara se apaga | Se queda el de ahora. Las otras nueve siguen en el artefacto |
| 2026-12-22 | Compartir el progreso en una imagen que se edita, para historia, reel, publicación o pegatina | Enseñar lo logrado y que se conozca la app | Hecho: LF-404 |
| 2026-12-22 | Comparar el volumen con cosas de todos los días y verlo todo en un radar | Entender un número grande de un vistazo | Hecho: LF-423 |
| 2026-12-22 | «Compartir con tu IA»: todos los datos, o por partes, en un archivo JSON que explica qué hay en él y qué sabe hacer la app | Que cualquier IA pueda aconsejar con datos de verdad | Hecho: LF-420 |
| 2026-12-22 | Cómo te sentiste, con números y notas, y una pantalla Diario que lo junta | Lo que se nota y no sale en los kilos | Hecho: LF-422 |
| 2026-12-22 | Comparar un ejercicio con otro, y un músculo antes y después con fotos | Ver si se progresa | Hecho: LF-422 y LF-405 |
| 2026-12-22 | Bloques sueltos en Cuerpo y en Composición | Que cada quien arme su pantalla | Hecho: LF-423 |
| 2026-12-22 | Recomendaciones que salgan de artículos científicos, con su fuente a la vista y comparadas con los datos y la percepción de la persona | Saber qué cambiar y por qué | Hecho: LF-214. Nueve consejos con su fuente; se irán añadiendo |
| 2026-12-23 | Rutinas recomendadas: series repartidas por músculo, con favoritos o con ejercicios sin probar, y una frase que dice por qué va cada uno | Saber qué toca hoy | Hecho: LF-213 |
| 2026-12-23 | Herramientas: 1RM y porcentajes, carga por RPE, DOTS, Wilks, IPF GL, IMC, FFMI, grasa por el método de la Marina y ritmo | Cuentas que hoy se buscan fuera | Hecho: LF-421 |
| 2026-12-23 | Pegatinas NFC: grabar un ejercicio desde su ficha, pegarla en la máquina y añadirlo en el entrenamiento libre al acercar el teléfono, con lo de la última vez como referencia | Registrar sin buscar | A futuro: LF-308. Si la máquina ya trae su etiqueta, se enlaza con el ejercicio la primera vez. Hay que probarlo con etiquetas de verdad |
| 2026-12-23 | Reloj: la app y la composición corporal que mide un Galaxy Watch | Registrar sin sacar el teléfono y medirse sin báscula | A futuro: LF-701 y LF-504, [más abajo](#a-futuro-reloj-y-salud) |
| 2026-12-23 | Entrenador con IA, privado, con la IA que cada persona elija | Un plan que se ajusta con sus datos | A futuro: LF-506, [más abajo](#a-futuro-entrenador-con-ia) |
| 2026-12-23 | Servidor propio y MCP: quien tenga dónde alojarlo pone su dirección y conecta sus datos con Claude, Gemini u otras | Ser dueño de los datos y usarlos donde se quiera | El enlace para la IA, hecho: LF-507. El servidor propio, a futuro, [más abajo](#a-futuro-servidor-propio-y-mcp) |
| 2026-12-23 | Módulos que se activan y desactivan en Ajustes, con conjuntos ya preparados | Que cada quien use solo lo que quiere | A futuro, con todo armado: LF-924, [más abajo](#a-futuro-módulos) |
| 2026-12-23 | Entrada y salida del gimnasio: cuándo se llega, cuándo se sale, qué días se fue | Constancia real y el diario del día | A futuro: LF-424. Va en estadísticas y en el Diario |
| 2026-12-23 | Versión para gimnasios: suscripción por usuario que paga el gimnasio, con su propio servidor | Que la app se sostenga | A futuro: LF-607, [más abajo](#a-futuro-gimnasios) |
| 2026-12-23 | Series de la semana por músculo en Inicio | Ver de un vistazo qué falta esta semana | Hecho: LF-423 |
| 2026-12-23 | Qué conviene esta semana y este mes, en tarjetas repartidas por la app, con su fuente | Saber qué cambiar y por qué | Hecho: LF-214, junto a las rutinas recomendadas |
| 2026-12-23 | Una página en Administración para apagar las recomendaciones, cambiar sus criterios y ver por qué eligen cada cosa | Poder ajustar el algoritmo sin tocar código | Hecho: LF-214 |
| 2026-12-23 | Consejos de descanso y de vuelta: tras una molestia, una lesión o un parón, y cómo no perder el hábito | No dejarlo cuando algo se tuerce | Hecho: LF-425, con el Diario y la racha, [más abajo](#descanso-y-vuelta) |
| 2026-12-23 | Comunidad de un gimnasio o creada por un usuario: retos del mes, publicaciones con las tarjetas de Compartir, insignias y rachas | Entrenar acompañado | A futuro: LF-605, [más abajo](#a-futuro-comunidad) |
| 2026-12-23 | Comparar perfiles, al estilo de Symmetry | Ver los niveles de dos personas lado a lado | A futuro: LF-608, [más abajo](#a-futuro-comunidad) |
| 2026-12-23 | Entrenar a la vez con otra persona: cada quien con su entrenamiento, y la rutina armada entre los dos | Entrenar en pareja | A futuro: LF-609, [más abajo](#a-futuro-comunidad) |
| 2026-12-23 | Que nada parezca una plantilla: píldoras y tarjetas que se abren, el cuerpo como dibujo propio, íconos de CeroFiao y widgets por celdas | Que dé ganas de volver a la app | Inicio, Rutinas, Semanales, Programas, Entrenar y Compartir, hechos (LF-116, LF-117, LF-216, LF-218 a LF-221, LF-428, LF-430). Dibujado y por hacer: LF-222. Por elegir: widgets, Crear, Entrenos y Progreso (LF-217, LF-426, LF-427, LF-429) y los íconos (LF-922) |
| 2026-12-23 | Decir si una semana está bien compuesta: músculos que llegan a su meta, qué añadir y con qué tener cuidado | Arreglar el plan antes de hacerlo | Dibujado dentro de LF-216 |
| 2026-12-23 | Calendario de los programas, arrastrándolos para ponerles fecha | Encadenar varios sin acordarse | Dibujado dentro de LF-216 |
| 2026-12-22 | Un vídeo corto para reel, además de la imagen | Compartir con movimiento | Sin decidir |
| 2026-12-23 | Calentamiento solo: a partir del peso de hoy, las series de calentamiento con sus discos (barra, 50 %, 70 %, 85 %) | No calcular nada antes de la primera serie | Aprobada y hecha: LF-118 |
| 2026-12-23 | Tu año en LionFitness: diez páginas que se deslizan con lo que hiciste en el año, y cada una se comparte | Celebrar lo hecho. Sale en diciembre y luego queda en Progreso | Aprobada y hecha: LF-433 |
| 2026-12-23 | Domingo de resumen: la semana en una tarjeta al abrir la app, con una sola cosa que mejorar | Cerrar la semana sin buscar cifras | Aprobada y hecha: LF-432 |
| 2026-12-23 | El descanso se ajusta solo: si te quedaban 0 repeticiones, 30 s más; si te sobraban 4, 30 s menos | Descansar lo que hace falta. Se puede apagar | Aprobada y hecha: LF-119 |
| 2026-12-23 | La tarjeta que se toca se convierte en el cartel: el cuerpo y el color viajan de la lista al detalle | Que la app se sienta de una pieza | Aprobada y hecha: LF-928 |
| 2026-12-23 | Vibraciones con carácter: la serie, el ejercicio y el entreno terminados se notan distintos, y el récord ruge | Saber qué pasó sin mirar | Aprobada y hecha: LF-927 |
| 2027-01-02 | Comunidad, de nuevo: perfil de cada amigo, compararse, avisos, solicitudes, duelos y el avatar como el ejercicio de cada quien | Que dé ganas de volver con otros | El autor eligió, y está dibujado todo junto: [el lienzo](https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9). [Lo decidido](FASE_1.md#61-lo-que-cambia-en-la-11) |
| 2027-01-02 | El gimnasio con su marca: horario, avisos al momento, su color, insignia de NFC, rutinas y entrenadores sugeridos, conocer al entrenador y lista de máquinas; y que esas máquinas viajen a la IA | Que la página se sienta del gimnasio, y que la IA no ponga una máquina que no hay | En dibujos, tres versiones: [el lienzo](https://claude.ai/artifact/EMRJM3xtG39weqdTBtjQuB). LF-610 a LF-614 |
| 2027-01-02 | Suplementos: qué son, qué dice la ciencia, cuánto se toma y avisos. Con péptidos, SARMs y esteroides aparte, solo para informar | Muchos no saben cómo tomarlos | Hecha y en revisión por un profesional: LF-434, [cómo es](SUPLEMENTOS.md) |
| 2026-12-23 | Atajos al mantener el ícono de la app: empezar lo de hoy, entreno libre y anotar peso | Un toque menos cada día | Aprobada y hecha: LF-929 |
| 2026-12-23 | Los widgets de Inicio, también en la pantalla de inicio del teléfono: lo que toca y la racha (amplía LF-702) | Ver qué toca sin abrir la app | Aprobada y hecha: LF-702 |
| 2026-12-23 | Reloj de descanso a pantalla entera cuando el teléfono queda quieto en el banco | Leerlo desde lejos | Aprobada y hecha: LF-121 |
| 2026-12-23 | Récord a la vista antes de la serie: «a 1 repetición de tu marca» | Una razón para esa repetición | Aprobada y hecha: LF-120 |

### Descanso y vuelta

Sale de lo que la persona apunta en el Diario (molestias, cómo se sintió) y de los días sin entrenar.

- **Cuándo aparece:** molestia apuntada, molestia que se repite, o más de una semana sin entrenar.
- **Qué dice:** cómo descansar sin parar del todo, cuánto se tarda de verdad en perder músculo y fuerza, y con cuánto peso volver.
- **Reglas:** cada consejo lleva su fuente. No diagnostica ni sustituye a un médico, y con un dolor fuerte o que sigue lo primero que dice es ir a
  uno. Un parón no se cuenta como un fallo.

### Comunidad

**Hecha la primera parte** (LF-605): un feed con lo que cuentan los amigos y el gimnasio, y arriba, en widgets, el gimnasio, la manada, los amigos y pasar
una rutina. No es una lista de accesos a otras páginas. Llevar un gimnasio está en Ajustes › Comunidad. [Cómo es](FASE_1.md#6-comunidad).
Lo que sigue es lo pensado para después:

- **Dos clases:** la de un gimnasio, privada, y la que crea un usuario.
- **Dónde vive:** en el alojamiento de quien la crea (LF-507) o en un servicio propio de LionFitness. Lo segundo depende de cómo le vaya a la app.
- **Qué lleva:** retos del mes, publicaciones con las tarjetas de Compartir (LF-404), insignias, rachas y el perfil de cada quien.
- **Entre amigos:** retos recomendados para entrenar juntos, comparar niveles por músculo, y compartir o armar rutinas a medias.
- **Entrenar a la vez:** cada quien lleva su entrenamiento libre y ve el del otro. Puede ser gratis: solo sincroniza una sesión. Lo demás se
  decidirá con la suscripción (LF-606).
- **Reglas:** nada se comparte hasta que la persona lo activa, y elige qué. El peso, las fotos, las molestias y el Diario van apagados de fábrica.
  Solo se compara con quien aceptó. Hace falta poder bloquear y denunciar desde el primer día.
- **Ya preparado:** las tarjetas y los retos se calculan de datos, no de una pantalla, para poder publicarlos después sin rehacerlos.

### A futuro: reloj y salud

- **De dónde saldría la composición corporal.** Dos caminos: Health Connect, que sirve para cualquier marca, y los SDK de salud de Samsung, que
  dan más detalle pero solo en sus equipos. Lo primero es Health Connect (LF-504). Hay que comprobar qué escribe ahí Samsung Health y qué
  permisos o acuerdos pide Samsung para lo suyo.
- **Ya preparado:** cada medida guarda de dónde salió (`body_measurements.source`; vacío es que la escribió la persona).
- **Regla pensada:** lo que escribe la persona manda sobre lo que llega solo, y siempre se dice de dónde viene un dato.

### A futuro: entrenador con IA

En Ajustes, apagado de fábrica. La app funciona igual sin él.

- **Con qué IA:** una clave de API, OpenRouter, un modelo en la red de casa o en un servidor propio. Usar directamente el plan de Claude, ChatGPT
  o Gemini suele ir aparte de la API: hay que comprobar qué permite cada uno antes de ofrecerlo.
- **Qué saldría del teléfono**, elegido por la persona y visible antes de enviarlo: planes (rutinas, ejercicios, series, repeticiones,
  calentamientos, programas, horario semanal, ajustes de progresión y qué se puede cargar en su gimnasio); entrenamientos del periodo elegido o
  todos (peso, repeticiones, tiempo, valoraciones, RIR); peso, medidas, composición y rangos; y unidades, idioma y escala de esfuerzo.
- **Cuestionario inicial:** objetivo, experiencia, limitaciones, lesiones, molestias, preferencias, y qué máquinas hay y cuáles gustan.
- **Es el mismo paquete de datos que «Compartir con tu IA»** (LF-420), así que ese se hace primero.
- **Reglas:** la clave se guarda cifrada en el teléfono y no sale en las copias; la IA propone y la persona acepta: nada cambia solo.

### A futuro: módulos

Cada función se puede apagar. Apagar un módulo lo quita de la vista, **no borra sus datos**: al encenderlo, todo sigue ahí. Desde ya, lo nuevo se
escribe separado del resto para que esto sea quitar una pieza y no rehacer pantallas.

| Módulo | Qué lleva |
|---|---|
| Esfuerzo | Valorar cada serie (RPE, RIR) |
| Discos y calentamiento | La calculadora de discos y las series de calentamiento |
| Fuerza | 1RM estimado, niveles y herramientas |
| Rangos | La clasificación por músculo y compararse con otros |
| Motivación | Rachas, retos, insignias y resúmenes |
| Recomendaciones | Qué conviene esta semana, las rutinas recomendadas y los consejos de descanso |
| Comunidad | Publicaciones, retos entre amigos y comparar perfiles |
| Diario | Cómo te sentiste, molestias, notas, y la entrada y salida del gimnasio |
| Cuerpo y salud | Peso, medidas, composición, fotos y Health Connect |
| Reloj | La app del reloj y sus datos |
| Entrenador con IA | El asistente y lo que se le comparte |
| Gimnasio | Lo que ofrezca el gimnasio de la persona |

### A futuro: gimnasios

El gimnasio paga por usuario y por su servidor. A cambio, sus usuarios tienen las pegatinas NFC en las máquinas, rutinas recomendadas, la IA y lo
que el gimnasio patrocine; el gimnasio ve la asistencia y lo que sus usuarios compartan.

- **Regla:** cada persona elige qué ve su gimnasio. Peso, fotos, molestias y diario no se comparten salvo que ella lo active.
- **Regla:** quien deja el gimnasio se lleva todos sus datos, porque están en su teléfono.
- Antes hace falta tener listo el servidor propio (LF-507), la entrada y salida (LF-424) y las pegatinas (LF-308).

### A futuro: servidor propio y MCP

Para quien tenga dónde alojarlo: Cloudflare, Vercel, su página o su base de datos. La app le mandaría sus datos a la dirección que ponga, y un
servidor MCP los ofrecería a Claude, Gemini u otras. El alojamiento, las claves y lo que cuesten son de cada persona. Es opcional y solo añade.
