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

A 22 de diciembre de 2026, contando las funciones del registro:

| Área | ✅ | 🟡 | ⬜ | 🧊 | En una frase |
|---|---|---|---|---|---|
| Entrenar | 9 | 2 | 4 | 1 | Se entrena entero. Faltan libras y que la app sugiera cuánto subir |
| Rutinas y navegación | 5 | 4 | 3 | 1 | Rutinas, semanas y programas con fases. Faltan carpetas y rutinas de ejemplo |
| Ejercicios | 3 | 2 | 1 | 1 | 192 incluidos, clasificados por partes del músculo |
| Progreso y cuerpo | 5 | 9 | 6 | 0 | Tres pantallas nuevas programadas, sin probar |
| Tus datos | 2 | 1 | 3 | 0 | Copia completa y CSV. Falta traer el historial de otras apps |
| Cuenta y servidor | 1 | 1 | 3 | 2 | La app no la necesita. Es lo que abre todo lo social |
| Reloj y widget | 0 | 0 | 2 | 0 | Sin empezar en esta versión |
| Publicar | 3 | 1 | 4 | 0 | Faltan firma propia, licencias y repaso de accesibilidad |
| Interfaz y marca | 11 | 9 | 1 | 0 | Piezas de CeroFiao, todo configurable |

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

## Ideas

### Progreso, Cuerpo y Composición

Las veinte de diciembre de 2026, con el número con el que se hablaron.

| N.º | Idea | Pantalla | Estado | Código |
|---|---|---|---|---|
| 1 | La fuerza primero: máximo estimado de cada ejercicio y si sube, sigue igual o está parado | Progreso | 🟡 | LF-408 |
| 2 | Lo que ha pasado, contado en frases | Progreso | 🟡 | LF-409 |
| 3 | Constancia: racha, media por semana y calendario | Progreso | 🟡 | LF-409 |
| 4 | Resumen del mes con imagen para compartir | Progreso | ⬜ | LF-404 |
| 5 | Retos personales con insignias | Progreso | ⬜ | LF-416 |
| 6 | Qué peso probar la próxima vez | Progreso | ⬜ | LF-110 |
| 7 | El volumen comparado con algo real, como elefantes | Progreso | 🟡 | LF-409 |
| 8 | El mapa del cuerpo con tres lecturas: semana, rango y descanso | Cuerpo | 🟡 | LF-410 |
| 9 | Rango por músculo, de Hierro a León, pintando el cuerpo | Cuerpo | 🟡 | LF-411 |
| 10 | Ranking de músculos: cuáles van delante, cuáles detrás y quién subió este mes | Cuerpo | 🟡 | LF-411 |
| 11 | Equilibrio entre empuje y tirón, y entre cuádriceps e isquios | Cuerpo | 🟡 | LF-403 |
| 12 | Ficha de cada músculo: rango, mejores ejercicios y su medida | Cuerpo | 🟡 | LF-412 |
| 13 | Meta de peso y ritmo por semana | Composición | 🟡 | LF-413 |
| 14 | Qué parte del cambio de peso fue grasa | Composición | 🟡 | LF-414 |
| 15 | Grasa estimada con cinta métrica, dicha como estimación | Composición | 🟡 | LF-415 |
| 16 | Brazo, muslo y pantorrilla, izquierdo y derecho | Composición | ⬜ | LF-417 |
| 17 | Fotos de antes y después, solo en el teléfono | Composición | ⬜ | LF-405 |
| 18 | Cintura entre altura, junto al IMC | Composición | 🟡 | LF-414 |
| 19 | Peso y fuerza cruzados: «bajaste 1,9 kg y estás un 4 % más fuerte» | Progreso | 🟡 | LF-409 |
| 20 | Tocar un músculo en Cuerpo o su contorno en Composición abre la misma ficha | Las dos | 🟡 | LF-412 |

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
- **«Completar serie» mide 54 dp**: se toca cansado y sin mirar.

## Buzón: lo que se va agregando

Cada idea nueva, una fila, aunque esté a medias. Al decidirla pasa a la tabla de ideas y, si se va a hacer, recibe su código en el
registro. Aquí no se borra nada sin decir en qué quedó.

| Fecha | Idea | Qué resuelve | En qué quedó |
|---|---|---|---|
| | | | |
