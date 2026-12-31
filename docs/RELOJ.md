# LionFitness en el reloj

Plan vigente del reloj (31-dic-2026). El diseño está en el [lienzo](https://claude.ai/artifact/MBwm3xujJBuNTgKcuf4tyf): un prototipo que se toca, cada pantalla, los widgets y las carátulas.
Los estados van en [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md), LF-701 y de LF-703 a LF-713.

## Para qué

Entrenar sin sacar el teléfono: ver qué toca, registrar la serie y descansar. Todo lo demás se suma a eso.

**Reglas**
- Un entreno hecho solo con el reloj aparece completo en el teléfono, aunque tarde días en verse.
- Se puede entrenar sin haber abierto el teléfono.
- Solo sale lo que ese reloj sabe medir. No se enseña un dato que no se ha medido.
- Se parece a One UI Watch en dónde está cada cosa, y a LionFitness en cómo se ve.

## Qué trae el Galaxy Watch9 y qué cambia

Frente al Watch8 no hay sensor nuevo, y la composición corporal ya la medía el Watch6 Classic. Lo nuevo para una app es el sistema: **One UI 9 Watch (Wear OS 7)**, que
además ya llega a los Watch6, 7 y 8. Trae widgets de dos tamaños y la notificación en vivo en el reloj.

| | Watch4 | Watch5, 7 | Watch6 | Watch8 | Watch9 | Otras marcas |
|---|---|---|---|---|---|---|
| Entrenar, descanso, pulso, burbujas | Sí | Sí | Sí | Sí | Sí | Sí |
| Composición y oxígeno | Sí | Sí | Sí | Sí | Sí | No |
| Temperatura de la piel | No | Sí | Sí | Sí | Sí | No |
| Actividad de la piel (estrés) y composición en varias frecuencias | No | No | No | Sí | Sí | No |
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
- **Manda quien empezó.** Si el entreno se empieza en el teléfono, el reloj lo enseña y lo maneja; si se empieza en el reloj, es suyo hasta terminar.
- **El entreno en marcha se guarda con cada serie**: si el reloj se apaga, al encender sigue donde estaba.
- **El pulso** sale de Health Services en todas las marcas. El SDK de Samsung solo para lo que Health Services no da.

## Sensores

| Dato | De dónde | Cuándo | Permiso de Samsung |
|---|---|---|---|
| Pulso y zonas al entrenar | Health Services | Todo el entreno, también con la pantalla apagada | No |
| Repeticiones | Health Services, en los ejercicios que diga el reloj | Fase 6 | No |
| Composición corporal | `BIA_ON_DEMAND`, o `MF_BIA_ON_DEMAND` desde el Watch8 | A petición, con dos dedos en los botones | Sí |
| Oxígeno | `SPO2_ON_DEMAND` | A petición, quieto | Sí |
| Variabilidad del pulso | `HEART_RATE_CONTINUOUS`, con el tiempo entre latidos | En reposo, un minuto | Sí |
| Estrés | `EDA_CONTINUOUS` y la variabilidad | Desde el Watch8 | Sí |

- El SDK de Samsung no funciona en emulador. Para probar hay que activar en el reloj *Ajustes › Aplicaciones › Health Sensor Service*, diez toques en el título, *Developer mode*.
- **Para salir en Google Play hay que pedirle permiso a Samsung** con el paquete y la firma. La firma que cuenta es la que pone Google Play, no la de subir: se copia de Play Console.
  Sin él, el SDK responde `SDK_POLICY_ERROR`. Se pide en cuanto la app esté en la prueba cerrada.
- **Mientras tanto** la composición que mida Samsung Health puede entrar por Health Connect (LF-504).
- Es bienestar, no medicina: ni diagnóstico ni avisos de enfermedad. La composición no es fiable por debajo de 20 años, y la pantalla lo dice.

## Fuera de la app

- **Widgets.** Cuatro (Hoy, Semana, Cuerpo, Kilos), cada uno en burbuja (1×1), pequeño (2×1) y grande (2×2): la misma regla que en el teléfono. Una sola pieza de Glance sirve
  de widget en One UI 9 y de tarjeta a pantalla completa en los anteriores; lo convierte el sistema.
- **Burbujas.** Son las complicaciones de Wear OS, así que valen en cualquier carátula: empezar lo de hoy, empezar una rutina concreta, la semana y los kilos.
- **Now Bar.** La misma notificación en vivo del teléfono, publicada desde el reloj; en Wear OS 6 y anteriores, *Ongoing Activity*. Que Samsung enseñe ahí apps de otros está
  **por comprobar en un reloj**: no lo documenta. Si no, el entreno sigue accesible desde el icono de la carátula.
- **Carátula.** Disco, Cuerpo y Hierro, en Watch Face Format. La app trae una puesta y la activa con permiso **una sola vez**: después la elige la persona. Solo cabe una por app, así
  que las tres son estilos de la misma.

## Fases

| Fase | Trae | Se cierra cuando |
|---|---|---|
| 1. Base | `:shared`, `:wear`, el plan que viaja y el entreno que vuelve | Las pruebas cubren ida, vuelta, repetido y reloj apagado a mitad |
| 2. Entrenar | Hoy, rutinas, serie, esfuerzo, descanso, discos, resumen, siempre encendida, sin teléfono; manejar el del teléfono; pulso | Un entreno entero en el reloj, sin teléfono, aparece igual en el historial |
| 3. Fuera de la app | Now Bar, cuatro widgets en tres tamaños, burbujas | Se ven en un Watch9 y en un Watch6 |
| 4. Carátula | Disco, Cuerpo, Hierro y sus versiones en reposo | La app la pone y pasa el validador de Google |
| 5. Medirse | Composición, oxígeno, pulso en reposo y variabilidad, en Composición | Medido en un reloj de verdad y con el permiso pedido |
| 6. Afinar | Descanso que espera al pulso, contar repeticiones, cuánto costó el entreno | Se decide probándolo |

## Riesgos

| Riesgo | Qué se hace |
|---|---|
| Samsung no da el permiso, o tarda | Todo menos la fase 5 funciona sin él; la composición entra por Health Connect |
| Las piezas de los widgets de Wear OS son versiones alfa | Van en su propio paquete dentro de `:wear`; la app no depende de ellas |
| La batería, con el pulso y la pantalla encendida una hora | El pulso lo agrupa el sistema con la muñeca abajo, y la pantalla en reposo no lleva color ni segundos |
| El reloj y el teléfono cambian lo mismo a la vez | Manda quien empezó; el otro pide, no escribe |

## Fuentes

Consultadas el 31 de diciembre de 2026: [ficha del Watch9](https://www.samsungmobilepress.com/media-assets/galaxy-watch9?tab=specs),
[One UI 9 Watch, cómo está diseñada](https://design.samsung.com/global/contents/view/one-ui-9-watch), [One UI 9 en los Watch6](https://sammobile.com/news/galaxy-watch-6-series-stable-one-ui-9-watch-update-out),
[Health Sensor SDK](https://developer.samsung.com/health/sensor/overview.html), [qué mide cada reloj](https://developer.samsung.com/health/sensor/guide/data-specifications.html),
[permiso para publicar](https://developer.samsung.com/health/sensor/process.html), [widgets de Wear OS](https://developer.android.com/training/wearables/widgets/get_started),
[de tarjetas a widgets](https://developer.android.com/training/wearables/widgets/migration), [notificación en vivo en el reloj](https://developer.android.com/training/wearables/notifications/live-updates),
[carátula desde la app](https://developer.android.com/training/wearables/watch-face-push/wear-os-app), [entrenos con Health Services](https://developer.android.com/health-and-fitness/health-services/active-data).
