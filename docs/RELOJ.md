# LionFitness en el reloj

Plan vigente del reloj (31-dic-2026). El diseño está en el [lienzo](https://claude.ai/artifact/MBwm3xujJBuNTgKcuf4tyf): un prototipo que se toca, cada pantalla, los widgets y las carátulas.
Los estados van en [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md), LF-701 y de LF-703 a LF-713.

## Para qué

Entrenar sin sacar el teléfono: ver qué toca, registrar la serie y descansar. Todo lo demás se suma a eso.

**Reglas**
- Un entreno hecho solo con el reloj aparece completo en el teléfono, aunque tarde días en verse.
- Se puede entrenar sin haber abierto el teléfono.
- Solo sale lo que ese reloj sabe medir. No se enseña un dato que no se ha medido.
- Se parece a One UI Watch en dónde está cada cosa, y a LionFitness en cómo se ve: el color de la rutina o el acento, el mismo cuerpo y las mismas figuras.
- Las listas ruedan: anchas en el centro y más estrechas en los bordes. Lo que no cabe sigue hacia abajo, con el bisel o con el dedo.

## Qué trae el Galaxy Watch9 y qué cambia

Frente al Watch8 no hay sensor nuevo, y la composición corporal ya la medía el Watch6 Classic. Lo nuevo para una app es el sistema: **One UI 9 Watch (Wear OS 7)**, que
además ya llega a los Watch6, 7 y 8. Trae widgets de dos tamaños y la notificación en vivo en el reloj.

| | Watch4 | Watch5, 7 | Watch6 | Watch8 | Watch9 | Otras marcas |
|---|---|---|---|---|---|---|
| Entrenar, descanso, pulso y burbujas | Sí | Sí | Sí | Sí | Sí | Sí |
| Contar repeticiones | Sí | Sí | Sí | Sí | Sí | Sí |
| Composición y oxígeno, de Samsung Health | Sí | Sí | Sí | Sí | Sí | No |
| Widgets 2×1 y 2×2, Now Bar | Uno, a pantalla completa | One UI 9 | One UI 9 | One UI 9 | Sí | Según marca |
| Carátula puesta desde la app | Wear OS 6 | Sí | Sí | Sí | Sí | Wear OS 6 |

## Cómo está hecho

| Módulo | Qué lleva |
|---|---|
| `:shared` | Lo que se dicen teléfono y reloj, y las reglas del entreno en el reloj. Kotlin puro, con prueba |
| `:wear` | La app del reloj: pantallas, widgets, burbujas, sensores |
| `:app` | Manda el plan, recibe los entrenos y los guarda en Room |

- **Mismo paquete y misma firma** en los dos: sin eso no se hablan. En Google Play es otro AAB de la misma ficha, y su número de versión empieza en 10.000.000 para no chocar.
- **El reloj no lleva base de datos.** Guarda tres cosas en archivos: el plan que le mandó el teléfono, el entreno en marcha y los terminados que faltan por entregar. Room sigue siendo la única verdad.
- **Del teléfono al reloj:** las rutinas, la que toca hoy, el último peso de cada ejercicio, la semana y el aspecto. Va como dato que se queda: llega cuando el reloj aparece.
- **Del reloj al teléfono:** el entreno entero. El reloj lo borra solo cuando el teléfono dice que lo guardó; si llega dos veces, se guarda una.
- **Un solo entreno para los dos** (LF-705). Se empieza y se termina en cualquiera. Cada aparato deja escrito lo suyo (`/watch/live/phone` y `/watch/live/watch`) y lee lo del otro: así ninguno pisa al otro.
  Cada dato lleva su hora y **gana lo último**: cada serie por su lado, el descanso, la pausa y el ejercicio abierto. Una serie hecha solo se quita si alguien la deshizo después. Si uno guarda y el otro descarta,
  se guarda. Lo que se tocó hace más de tres horas no se revive. Las reglas están en `LiveWorkout`, con prueba, y también con los dos tocando a la vez al azar.
- **El entreno en marcha se guarda con cada serie**: si el reloj se apaga, al encender sigue donde estaba.
- **El pulso** sale de Health Services en todas las marcas. El SDK de Samsung solo para lo que Health Services no da.

## Sensores

| Dato | De dónde | Cuándo |
|---|---|---|
| Pulso y zonas al entrenar | Health Services, en cualquier marca | Todo el entreno, también con la pantalla apagada |
| Repeticiones | El acelerómetro y `RepCounter`, en `:shared` | Durante la serie, en los ejercicios en los que la muñeca se mueve |
| Peso, grasa y oxígeno | Lo mide Samsung Health y llega por Health Connect (LF-504) | Cuando la persona se mide; «Medir ahora» abre Samsung Health en el reloj |
| Pulso en reposo y sueño | Health Connect | Al abrir Composición |

- **No se mide dos veces.** Samsung Health ya mide la composición: tener una pantalla propia pedía su permiso para publicar y daba lo mismo. Decidido el 31-dic-2026.
- Health Connect trae el peso y la grasa. El **músculo** que enseña Samsung no está confirmado que pase: se enseña el peso sin grasa, que sale de los otros dos.
- **Contar repeticiones.** Busca la dirección en la que más se mueve la muñeca y cuenta las olas que se parecen entre sí; así no entran sacar la barra ni secarse la frente. El número sube
  mientras se hace la serie y al parar se propone: **se guarda cuando la persona lo confirma**. No sirve donde la mano se queda quieta (prensa, extensiones, femoral, plancha), y ahí no sale.
  Está probado con movimientos simulados; **falta ajustarlo con series grabadas en un reloj**.
- **En el teléfono** se dice qué ejercicios sabe contar (`WatchReps`) y, en el historial, qué repeticiones contó el reloj (LF-714). Tampoco cuenta las dominadas, las flexiones ni los fondos:
  la mano está quieta en el agarre o en el suelo, y lo que se mueve es el cuerpo.
- El SDK de sensores de Samsung queda para más adelante, si se quiere la variabilidad o la actividad de la piel: pide permiso para publicar y no funciona en emulador.
- Es bienestar, no medicina: ni diagnóstico ni avisos de enfermedad.

## Fuera de la app

- **Widgets.** Seis (Hoy, Semana, Cuerpo, Kilos, Racha, Récord), cada uno en burbuja (1×1), pequeño (2×1) y grande (2×2): la misma regla que en el teléfono. Una sola pieza de Glance sirve
  de widget en One UI 9 y de tarjeta a pantalla completa en los anteriores; lo convierte el sistema.
- **Burbujas.** Son las complicaciones de Wear OS, así que valen en cualquier carátula: empezar lo de hoy, empezar una rutina concreta, la semana y los kilos.
- **Now Bar.** La misma notificación en vivo del teléfono, publicada desde el reloj; en Wear OS 6 y anteriores, *Ongoing Activity*. Hecha (`WorkoutService`) y vista en Wear OS 7. Que Samsung enseñe ahí apps de otros está
  **por comprobar en un reloj**: no lo documenta. Si no, el entreno sigue accesible desde el icono de la carátula.
- **Carátula.** Cuerpo, Tablero, Hierro y Cronógrafo, en Watch Face Format. La de Cuerpo enciende los músculos de lo que toca hoy (el dibujo lo da la app como complicación, y cambia solo) y
  lleva el botón que arranca la sesión. Las burbujas y los arcos del borde son **huecos**: aceptan los datos de LionFitness o los de cualquier app, Samsung incluida (batería, tiempo, pasos, energía). La app trae una puesta y la activa con permiso **una sola vez**: después la elige la persona. Solo cabe una por app, así
  que las cuatro son estilos de la misma. La de un disco de pesas se descartó: decía poco.

## Fases

| Fase | Trae | Se cierra cuando |
|---|---|---|
| 1. Base | `:shared`, `:wear`, el plan que viaja y el entreno que vuelve | Las pruebas cubren ida, vuelta, repetido y reloj apagado a mitad |
| 2. Entrenar | Hoy, rutinas, serie, contar repeticiones, esfuerzo, descanso, discos, resumen, siempre encendida, sin teléfono; manejar el del teléfono; pulso | Un entreno entero en el reloj, sin teléfono, aparece igual en el historial |
| 3. Fuera de la app | Now Bar, seis widgets en tres tamaños, burbujas | Se ven en un Watch9 y en un Watch6 |
| 4. Carátula | Tablero, Cronógrafo, Cuerpo, Hierro y sus versiones en reposo | La app la pone y pasa el validador de Google |
| 5. Tu cuerpo | Composición, oxígeno, pulso en reposo y sueño que ya mide Samsung Health | Una medición en el reloj aparece en la app sin escribir nada |
| 6. Afinar | Descanso que espera al pulso, cuánto costó el entreno | Se decide probándolo |

## Riesgos

| Riesgo | Qué se hace |
|---|---|
| El contador se equivoca | Nunca guarda solo, y se puede apagar en los controles |
| Las piezas de los widgets de Wear OS son versiones alfa | Van en su propio paquete dentro de `:wear`; la app no depende de ellas |
| La batería, con el pulso y la pantalla encendida una hora | El pulso lo agrupa el sistema con la muñeca abajo, y la pantalla en reposo no lleva color ni segundos |
| El reloj y el teléfono cambian lo mismo a la vez | Gana lo último, dato por dato, y una serie hecha no se pierde por llegar tarde |

## Fuentes

Consultadas el 31 de diciembre de 2026: [ficha del Watch9](https://www.samsungmobilepress.com/media-assets/galaxy-watch9?tab=specs),
[One UI 9 Watch, cómo está diseñada](https://design.samsung.com/global/contents/view/one-ui-9-watch), [One UI 9 en los Watch6](https://sammobile.com/news/galaxy-watch-6-series-stable-one-ui-9-watch-update-out),
[Health Sensor SDK](https://developer.samsung.com/health/sensor/overview.html), [qué mide cada reloj](https://developer.samsung.com/health/sensor/guide/data-specifications.html),
[permiso para publicar](https://developer.samsung.com/health/sensor/process.html), [widgets de Wear OS](https://developer.android.com/training/wearables/widgets/get_started),
[de tarjetas a widgets](https://developer.android.com/training/wearables/widgets/migration), [notificación en vivo en el reloj](https://developer.android.com/training/wearables/notifications/live-updates),
[carátula desde la app](https://developer.android.com/training/wearables/watch-face-push/wear-os-app), [entrenos con Health Services](https://developer.android.com/health-and-fitness/health-services/active-data).
