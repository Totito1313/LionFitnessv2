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
- Lo que Samsung Health escribe en Health Connect, visto en sus permisos el 31-dic-2026: ejercicio, distancia, pasos, velocidad, potencia, calorías, VO₂ máximo; pulso, glucemia, tensión y oxígeno; altura, peso, grasa y
  metabolismo basal; nutrición y sueño. **El músculo no pasa**: se enseña el peso sin grasa, que sale de los otros dos. Tampoco el pulso en reposo: se saca el medio de las horas dormidas.
- **Contar repeticiones.** Busca cada cuánto se repite el movimiento, comparándolo consigo mismo un rato antes, y marca una cresta por repetición en la dirección en la que más se mueve la muñeca. Coger las
  mancuernas, colocarse o hablar no se parecen a las repeticiones, y ahí se para. El número sube mientras se hace la serie, vibra con cada una y se corrige con el bisel. Hasta estar seguro enseña lo que cree
  llevar, más apagado. Un respiro a mitad de serie no la parte. No sirve donde la mano se queda quieta (prensa, extensiones, femoral, plancha), y ahí no sale.
- **En el teléfono** se dice qué ejercicios sabe contar (`WatchReps`) y, en el historial, qué repeticiones contó el reloj (LF-714). Tampoco cuenta las dominadas, las flexiones ni los fondos:
  la mano está quieta en el agarre o en el suelo, y lo que se mueve es el cuerpo.
- El SDK de sensores de Samsung queda para más adelante, si se quiere la variabilidad o la actividad de la piel: pide permiso para publicar y no funciona en emulador.
- Es bienestar, no medicina: ni diagnóstico ni avisos de enfermedad.

### Cuánto acierta la cuenta

Medido el 31-dic-2026 con [MM-Fit](https://mmfit.github.io/) (21 personas, relojes en las dos muñecas, 1.232 series con sus repeticiones anotadas) y con series del autor. Los datos no están en el repositorio.
Media base sirvió para afinar y la otra media para comprobar: con las personas que no había visto, **67 % exactas y 90 % con una de diferencia**. Con la base entera, tras el último cambio, 69 % y 93 %.

| Ejercicio | Exactas | Con ±1 |
|---|---|---|
| Elevaciones laterales | 96 % | 99 % |
| Remo con mancuernas | 93 % | 100 % |
| Sentadilla | 82 % | 98 % |
| Flexiones | 68 % | 90 % |
| Press de hombro | 49 % | 93 % |
| Abdominales | 48 % | 88 % |
| Extensión de tríceps | 34 % | 86 % |

- El curl de esa base es alterno (cada muñeca hace la mitad), y así lo cuenta: cinco de cada diez.
- En los descansos cuenta algo que no era en 18 de 1.160 ratos. Si pasa, la serie de verdad ocupa su sitio.
- La primera repetición se puede perder si sale pegada al gesto de colocar el brazo y este viene de casi media vuelta. Pedirle menos a esa primera hacía contar de más en flexiones y abdominales.
- Fiarse antes, con cinco parecidas y un ritmo flojo, se probó y se dejó: en los descansos picaba el triple.
- Las series del autor (press inclinado y laterales, de 10): 10, 10, 11 y 10.
- La última repetición, llegando al fallo, puede tardar casi el doble: se admite hasta un 40 % más que las de en medio.

## Fuera de la app

- **Widgets.** Seis (Lo que toca, Semana, Cuerpo, Kilos, Racha, Récord), en pequeño y grande. Una sola pieza de Glance sirve de widget en Wear OS 7 y de mosaico en los de antes; lo convierte el sistema. Van como
  una imagen que pinta `Painter`, la única manera de llevar allí las letras de la app; lo que dicen se escribe aparte, para TalkBack. `PainterTest` los pinta, y de ahí salen las vistas previas.
- **Burbujas.** Son las complicaciones de Wear OS, el 1 × 1 del reloj, y valen en cualquier carátula: lo que toca, una rutina concreta (que se elige al ponerla), la semana, los kilos, la racha, el último récord y los músculos.
  **Son una imagen y nunca un texto corto** (`Bubble`): si se ofrece también el texto, casi todas las carátulas lo prefieren y lo pintan a su manera, y la misma burbuja cambiaba de una a otra. Para los huecos del borde y los
  anillos hay otras cuatro que se llenan (`Gauge`): la semana, las series, los kilos y la racha. En las de Samsung, los huecos redondos piden «icono, texto corto, imagen», en ese orden, y los del borde, «lo que se llena, texto
  corto, texto largo» (mirado en un Watch9).
- **Now Bar.** La misma notificación en vivo del teléfono, publicada desde el reloj; en Wear OS 6 y anteriores, *Ongoing Activity*. Hecha (`WorkoutService`) y vista en Wear OS 7. Que Samsung enseñe ahí apps de otros está
  **por comprobar en un reloj**: no lo documenta. Si no, el entreno sigue accesible desde el icono de la carátula.
- **Fondo negro** (`WatchLooks.saver`): ahorra batería en la pantalla OLED. El color de la rutina se queda en el cuerpo y en los bordes, y el descanso es un anillo. Se pone en los Ajustes del reloj o desde el teléfono.
- **Carátulas.** Nueve, elegidas por el autor entre las del [lienzo](https://claude.ai/artifact/L1vrdy9fKT8KkErWkyWgcG): Cuerpo, Tablero, Hierro, Profundidad, Silueta, Anillos, Semana, Mes y Órbita, en Watch Face Format y con siete
  colores. **Ninguna lleva el logo de la app**, ni el reloj lo enseña al entrenar (es una barra). Una de agujas se hizo y se quitó. Estallido, Lista y Pulso se descartaron, y de las tres Órbitas quedó la de la hora en grande.
  - Cuerpo, Tablero y Silueta tienen huecos en el borde como los de Samsung, un arco o unas rayitas que se llenan, y cada corona de Anillos es otro: valen los de cualquier app.
  - Lo que el formato no sabe dibujar (el cuerpo, los días, las gráficas) lo pinta la app y lo da como una complicación con foto (`Scene`). Lo que se salga de los límites de un hueco, el reloj lo recorta.
  - En Hierro el cuerpo va debajo y, encima, una capa negra con los números recortados: mezclar el hueco entero solo vale desde Wear OS 7.
  - Abajo, en el centro, Wear OS pone el icono de lo que esté en marcha: ahí no va nada que haga falta leer. En Órbita, la bola de los minutos pasa por dentro del 28 al 32 por eso.
  - Se arman con `scripts/caratulas`; al subir `VERSION`, la app cambia sola la que el reloj tenga guardada (`Faces.refresh`).

## Fases

| Fase | Trae | Se cierra cuando |
|---|---|---|
| 1. Base | `:shared`, `:wear`, el plan que viaja y el entreno que vuelve | Las pruebas cubren ida, vuelta, repetido y reloj apagado a mitad |
| 2. Entrenar | Hoy, rutinas, serie, contar repeticiones, esfuerzo, descanso, discos, resumen, siempre encendida, sin teléfono; manejar el del teléfono; pulso | Un entreno entero en el reloj, sin teléfono, aparece igual en el historial |
| 3. Fuera de la app | Now Bar, seis widgets en tres tamaños, burbujas | Se ven en un Watch9 y en un Watch6 |
| 4. Carátula | Nueve, con sus versiones en reposo | La app la pone y pasa el validador de Google |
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
