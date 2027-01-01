# Play Console: qué poner en cada sitio

Las respuestas salen del código a 28 de diciembre de 2026. Si la app cambia lo que envía o los permisos que pide, se cambia aquí y en la
[política de privacidad](https://schwarckdev.com/lionfitness/privacidad/) antes de subir la versión.

## Crear la app

| Campo | Qué poner |
|---|---|
| Nombre | LionFitness: fuerza y rutinas |
| Idioma de fábrica | Español (Latinoamérica), con inglés (Estados Unidos) como traducción |
| App o juego · precio | App · gratis |
| Paquete | `com.schwarckstudio.lionfitness`. No se puede cambiar después |
| Categoría | Salud y bienestar |
| Correo · web | `soporte@schwarckdev.com` · `https://schwarckdev.com/lionfitness/` |
| Política de privacidad | `https://schwarckdev.com/lionfitness/privacidad/` |
| Firma | La de Google Play. La llave de subida es la de `LION_UPLOAD_KEYSTORE` |

## Ficha en español

**Nombre (30):** LionFitness: fuerza y rutinas

**Descripción breve (80):** Qué toca hoy, cada serie apuntada y tu progreso. Sin anuncios y sin conexión.

**Descripción completa:**

```text
LionFitness te dice qué toca hoy, te deja apuntarlo sin perder tiempo y te enseña si progresas. Funciona entera sin cuenta, sin conexión y sin anuncios.

ENTRENA
• Ves lo que hiciste la última vez y qué peso probar hoy.
• Series con peso y repeticiones, por tiempo, por distancia o con el peso del cuerpo, con RPE o RIR.
• Superseries, calentamiento, EMOM, AMRAP y Tabata.
• El descanso te avisa con el teléfono bloqueado.
• Calculadora de discos en kilos o en libras.
• Si la app se cierra a mitad del entreno, sigue donde estaba.

ORGANIZA
• Rutinas, planes de semana y programas por fases.
• Rutinas recomendadas según lo que te falta esta semana, y te explica por qué va cada ejercicio.
• Más de 1.300 ejercicios, y los tuyos propios.

PROGRESA
• Récords al momento, máximo estimado y volumen por músculo.
• Un mapa de tu cuerpo: qué has trabajado, qué está descansado y el rango de cada músculo, de Hierro a León.
• Medidas, meta de peso y fotos de antes y después, que no salen de tu teléfono.
• Diario de cómo te sentiste, retos del mes e insignias.

HAZLA TUYA
• Color, fondo, tema claro u oscuro y widgets en tres tamaños.
• Trae tu historial desde un archivo CSV y llévatelo cuando quieras.
• Conexión opcional con Health Connect.

EN COMPAÑÍA, SI QUIERES
• Comparte un plan con un código, entrena a la vez que tus amigos y publica solo lo que tú elijas.
• Pregunta a tu IA con tu propia clave.

TUS DATOS
Todo se guarda en tu teléfono. La cuenta es opcional y se borra desde la app. No hay anuncios ni herramientas de seguimiento.

LionFitness no es un producto sanitario: no diagnostica, trata, cura ni previene ninguna enfermedad. Consulta a un profesional de la salud antes de empezar a entrenar o si algo te duele.
```

## Ficha en inglés

**Nombre (30):** LionFitness: Strength Tracker

**Descripción breve (80):** Know today’s workout, log every set and see your progress. No ads, works offline

**Descripción completa:**

```text
LionFitness tells you what to train today, lets you log it without wasting time and shows whether you are progressing. The whole app works without an account, offline and with no ads.

TRAIN
• See what you did last time and what weight to try today.
• Sets by weight and reps, time, distance or bodyweight, with RPE or RIR.
• Supersets, warm-ups, EMOM, AMRAP and Tabata.
• The rest timer alerts you with the phone locked.
• Plate calculator in kilos or pounds.
• If the app closes mid-workout, it picks up where it was.

ORGANISE
• Routines, weekly plans and phased programs.
• Suggested routines based on what you are missing this week, with the reason for each exercise.
• Over 1,300 exercises, plus your own.

PROGRESS
• Records on the spot, estimated max and volume per muscle.
• A map of your body: what you have worked, what is rested and each muscle’s rank, from Iron to Lion.
• Measurements, a weight goal and before-and-after photos that never leave your phone.
• A journal of how you felt, monthly challenges and badges.

MAKE IT YOURS
• Colour, background, light or dark theme and widgets in three sizes.
• Bring your history from a CSV file and take it with you whenever you want.
• Optional Health Connect link.

TOGETHER, IF YOU LIKE
• Share a plan with a code, train at the same time as your friends and post only what you choose.
• Ask your AI with your own key.

YOUR DATA
Everything is kept on your phone. The account is optional and can be deleted from the app. There are no ads and no tracking tools.

LionFitness is not a medical device and does not diagnose, treat, cure, or prevent any medical condition. Talk to a health professional before you start training or if something hurts.
```

## Imágenes

| Qué | Archivo |
|---|---|
| Ícono de 512 × 512 | [`tienda/icono-512.png`](tienda/icono-512.png) |
| Gráfico de 1024 × 500 | [`tienda/grafico-es.png`](tienda/grafico-es.png) y [`tienda/grafico-en.png`](tienda/grafico-en.png) |
| Capturas de teléfono, de 2 a 8 | Las monta el autor con el estudio de gráficos de su web, a partir de pantallas limpias de la versión de tienda con los datos de muestra. Sin las animaciones de los ejercicios |

El ícono y el gráfico se rehacen con `python scripts/tienda/imagenes.py`, con el logo y el cuerpo que dibuja la app.

## Contenido de la app

| Pregunta | Respuesta |
|---|---|
| Anuncios | No |
| Acceso a la app | Parte necesita cuenta. Al revisor: «Toca "Seguir sin cuenta" para usar toda la app. Comunidad y la nube piden cuenta: esta es la de prueba», con un correo y una contraseña **creados solo para eso** |
| Público objetivo | 16-17 y 18 o más. Ninguna franja de menores de 16: es lo que dicen las condiciones |
| Clasificación (IARC) | «Todas las demás apps». Sin violencia, sexo, drogas ni apuestas. **Sí** hay interacción entre personas y contenido suyo. No comparte la ubicación. No vende bienes digitales en la 1.0 |
| Noticias · gobierno · finanzas | No · no · ninguna |
| Contenido generado con IA | Sí: el Entrenador, con la clave de cada persona. Cada respuesta tiene «Denunciar» sin salir de la app |

## Seguridad de los datos

¿Recoge datos? **Sí.** ¿Los comparte? **No**: Supabase los guarda por encargo nuestro, y lo que va a un gimnasio, a un amigo o a una IA lo manda la persona.
¿Viajan cifrados? **Sí.** ¿Se puede pedir que se borren? **Sí:** `https://schwarckdev.com/lionfitness/borrar-cuenta/`.

| Tipo | Qué es | Obligatorio | Para qué |
|---|---|---|---|
| Nombre | El de la cuenta y el de Comunidad | No | Funciones, gestión de la cuenta |
| Correo electrónico | El de la cuenta | No | Funciones, gestión de la cuenta |
| Identificadores de usuario | El número interno de la cuenta | No | Funciones, gestión de la cuenta |
| Otra información personal | Sexo y edad del perfil | No | Funciones |
| Información de salud | Peso, altura, grasa, medidas, molestias y energía | No | Funciones |
| Información de actividad física | Rutinas, entrenos, récords y visitas al gimnasio | No | Funciones |
| Otro contenido de los usuarios | Publicaciones, comentarios, notas y retos | No | Funciones |
| Diagnóstico e identificadores del dispositivo | Lo que recoge el lector de códigos de Google al escanear un QR ([su lista](https://developers.google.com/ml-kit/android-data-disclosure)) | No | Análisis |

No se recogen: ubicación, contactos, fotos, audio, archivos, historial de navegación ni datos de pago. Las fotos no salen del teléfono.

## Declaración de apps de salud

Funciones: **actividad y forma física** y **control del peso**. No es un producto sanitario.

| Permiso de Health Connect | Por qué |
|---|---|
| `WRITE_EXERCISE` | La persona enciende «Entrenos» y cada entreno terminado se guarda en Health Connect con su nombre, inicio y final, para que lo vean sus otras apps |
| `READ_WEIGHT` · `READ_BODY_FAT` | La persona enciende «Peso y grasa» y las medidas de su báscula aparecen en las gráficas de Composición y en su meta de peso |
| `WRITE_WEIGHT` · `WRITE_BODY_FAT` | Las medidas que escribe en la app se guardan allí para no apuntarlas dos veces |
| `READ_HEART_RATE` | La persona enciende «Pulso» y el informe de cada entreno enseña su pulso medio y máximo. Solo se lee en las horas de ese entreno. Con «Sueño, oxígeno y forma física», también el medio mientras durmió |
| `READ_SLEEP` · `READ_OXYGEN_SATURATION` · `READ_VO2_MAX` · `READ_BASAL_METABOLIC_RATE` | La persona enciende «Sueño, oxígeno y forma física» y Composición enseña cómo durmió, su oxígeno, su VO₂ máximo y su gasto en reposo, y cómo han ido. No salen del teléfono: no van a la copia en la nube ni a Comunidad |

## Servicio en primer plano

Tipo `health` (`FOREGROUND_SERVICE_HEALTH`). Uso: **seguimiento de la actividad física**.

> La persona empieza un entreno y la app mantiene una notificación con el ejercicio, la serie y la cuenta atrás del descanso, con botones para completarla o saltar el descanso. Tiene que seguir con la pantalla apagada: si se para, el aviso de fin de descanso no llega. Empieza y termina con el entreno.

Pide un vídeo: empezar una rutina, completar una serie, salir de la app, enseñar la notificación contando y volver.

## El reloj

Mismo paquete y misma llave que el teléfono; otro AAB, en otro canal.

1. *Probar y publicar › Configuración avanzada › Formatos › Añadir formato › Wear OS*.
2. Subir una captura del reloj (cuadrada, de 384 × 384 o más, solo la pantalla) y su AAB a un canal de prueba **de Wear OS**.
3. Volver a esa página, apuntarse a Wear OS y aceptar su revisión.

| Permiso del reloj | Por qué |
|---|---|
| `health.READ_HEART_RATE` (`BODY_SENSORS` hasta Wear OS 5) | La persona empieza un entreno y ve su pulso y su zona. Solo se mide mientras entrena |
| `ACTIVITY_RECOGNITION` · `HIGH_SAMPLING_RATE_SENSORS` | Contar las repeticiones con el movimiento de la muñeca. El movimiento se mira al momento y no se guarda |
| `FOREGROUND_SERVICE_HEALTH` | El entreno sigue con la pantalla apagada: cuenta, mide el pulso y avisa del descanso |
| `PUSH_WATCH_FACES` · `SET_PUSHED_WATCH_FACE_AS_ACTIVE` | La persona elige una carátula de LionFitness en Ajustes y la app la pone. Lo pide en ese momento |

## Quién revisa lo denunciado

Comunidad esconde sola lo que denuncian tres personas. Aun así alguien tiene que mirarlo: en Supabase, `public.reports` (Comunidad) y `private.flags` (respuestas de la IA y
avisos de gimnasios). Con gente dentro, cada día.

## Prueba cerrada

1. En *Pruebas › Prueba interna*, subir el `.aab` y añadir el correo del autor: comprueba que entra por el acceso, Google incluido.
2. En *Pruebas › Prueba cerrada*, crear la lista con **12 correos o más** y mandarles el enlace. Tienen que aceptarlo y seguir apuntados **14 días seguidos**: si alguno se
   sale y quedan menos de 12, la cuenta vuelve a empezar. Mejor invitar a 15 o 20.
3. Pedirles que la abran varios días y que digan qué falla. Google pregunta después qué contaron y qué se cambió: apuntarlo.
4. Al cumplirse, *Panel › Solicitar acceso a producción*.
