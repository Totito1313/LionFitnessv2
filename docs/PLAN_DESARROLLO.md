# Plan de desarrollo de LionFitness

Fecha: 22 de diciembre de 2026. Basado en la lectura del código de V1 (`LionFitness`) y V2 (`LionFitnessv2`).

> **Actualización del mismo día.** Las secciones 1 a 3 describen el punto de partida. Después se rediseñaron
> todas las pantallas y se resolvió buena parte de las fases 1 y 2. Lo hecho está marcado en la sección 6 y
> resumido en la 9. **Lo siguiente es la Fase 0 y que el entrenamiento en curso sobreviva al cierre de la app.**

## 1. Decisión: seguimos en V2 y rescatamos piezas de V1

| | V1 (nov 2025) | V2 (feb 2026) |
|---|---|---|
| Kotlin | ~13.400 líneas, 97 archivos | ~42.500 líneas, 237 archivos |
| Datos | CSV locales + Firebase | Room (18 entidades, 11 migraciones) + Supabase |
| Rutinas | Rutina simple | Rutina → semana → programa con fases |
| Diseño | Material básico | Sistema propio: tokens, claro/oscuro, componentes |
| Extras | Exportar backup, compartir entrenamiento | QR y enlaces, papelera, ES/EN, ajustes |
| **Entrenar y registrar series** | **Funciona** | **Roto** en varios puntos (ver sección 3) |
| **Reloj (Wear OS)** | **App completa de ~2.400 líneas** | Solo el lado del teléfono |

V2 tiene la mejor base. V1 queda como referencia para dos cosas que allí funcionan: el bucle de
entrenamiento y la app de reloj. No se fusionan los repos: se portan piezas concretas.

## 2. Qué es la app

**Propósito:** que una persona que entrena fuerza sepa qué le toca hoy, lo registre sin fricción entre
series y vea si progresa.

**Usuario principal:** hispanohablante, entrena de 3 a 6 días por semana, usa Android (en especial
Galaxy) y a menudo un reloj Wear OS.

**Lo que nos diferencia:**
1. Periodización real (programas con fases), no solo listas de ejercicios.
2. Reloj como control del entrenamiento, no como espejo.
3. Español como idioma de origen, con estética cuidada.

**Promesa que manda sobre todo lo demás:** *nunca se pierde un entrenamiento y nunca se muestra un dato
inventado.* Hoy la app incumple las dos partes.

**Métrica guía:** entrenamientos completados por usuario y semana. De apoyo: segundos para registrar una
serie, porcentaje de sesiones iniciadas que se terminan y retención a 4 semanas.

## 3. Estado real de V2

### Bloqueantes

| # | Problema | Dónde |
|---|---|---|
| B1 | El backend Supabase está pausado. Sin él no hay login, y no hay modo sin cuenta: una instalación nueva no pasa de la pantalla de acceso | `MainViewModel`, `LoginScreen` |
| B2 | **Resuelto.** El peso, las reps y el RPE que se escribían al entrenar se descartaban: se guardaba el objetivo de la rutina, o 0 | `ActiveTrainingScreen` no conectaba `onSetChanged` |
| B3 | El entrenamiento activo vive solo en memoria. El servicio en primer plano existe, pero nadie lo arranca: si Android cierra la app, se pierde la sesión | `ActiveWorkoutManager`, `ActiveWorkoutService` |
| B4 | El entreno libre se queda en "Cargando entrenamiento..." | `Screen.ActiveTraining` nunca inicia sesión |
| B5 | Si falta una migración, Room borra toda la base de datos del usuario, y no hay copia en la nube | `fallbackToDestructiveMigration` en `AppModule` |

### Datos inventados que el usuario ve como suyos

- **Inicio:** el mapa de calor es aleatorio, "Recomendado por IA" son 3 rutinas propias al azar, siempre
  pone "SEMANA 1" y ningún día aparece completado.
- **Estadísticas:** tiempo, entrenos, calorías, pulsaciones, distancia, series y constancia son textos
  fijos. El radar lee `exercise_stats`, una tabla que nadie rellena.
- **Cuerpo:** todas las medidas son fijas (76.8 kg, 18.5 %...). No hay tabla donde guardarlas.
- **Historial por ejercicio** y su gráfica de progreso: simulados.

### Pantallas vacías

Perfil, Comunidad, Noticias, Crear rutina con IA y Composición visual muestran solo un título.

### Otros fallos confirmados

- Tocar una rutina favorita en Inicio abre el detalle con el *nombre* en lugar del id.
- Editar, eliminar y favorito no hacen nada en el detalle de rutina, semana y programa.
- La píldora de "entrenamiento activo" está apagada en código, con tiempo y pulso fijos.
- Los enlaces `lionfitness://share/...` solo funcionan si la app ya estaba abierta.
- Los ejercicios por tiempo o distancia no se pueden registrar: `ActiveWorkoutSet` no tiene esos campos.
- El volumen total de la sesión nunca se guarda, así que el resumen marca 0 kg.
- El progreso de los programas se queda siempre en la semana 1.
- Un ejercicio no puede repetirse dentro de una rutina (clave primaria `routineId + exerciseId`).
- Al completar una serie salen dos temporizadores de descanso, y ambos ignoran el descanso de cada serie.
- En modo claro, la cuenta atrás del descanso y su botón "+30s" son negros sobre fondo oscuro: no se leen.

### Deuda técnica

- Sin CI, y sin más pruebas que las de registro de series (`LogSetTest`), las primeras del proyecto.
- `SupabaseSchema.sql` solo define `exercises`. La app usa además `exercises_es`, `exercises_en`,
  `profiles`, `shared_content` y el bucket `gifts`: el esquema real no está en el repo.
- El release se firma con la clave de debug y sin minificar.
- 164 colores escritos a mano fuera del tema y cientos de textos fuera de `strings.xml`.
- En la raíz hay archivos ajenos al código: informe de inspección de 15 MB, logcat, 1.700 iconos y
  copias viejas de componentes.

## 4. Decisiones de arquitectura

**Local primero.** Room es la única fuente de verdad de la interfaz. La red sincroniza después. La app se
usa completa sin cuenta y sin conexión; la cuenta añade respaldo, reloj independiente y compartir.

**Módulos:** `:app` (teléfono), `:wear` (reloj) y `:shared` (modelos, cálculos y contrato teléfono-reloj).
No dividimos más hasta que haga falta.

**El entrenamiento en curso se escribe en Room en cada cambio.** La memoria es solo caché. Al abrir la app,
si hay una sesión sin `endTime`, se ofrece retomarla. Los temporizadores guardan la hora de inicio y calculan
la diferencia, en lugar de sumar segundos.

**Las estadísticas se calculan, no se guardan.** Volumen, récords, constancia y radar salen de consultas
sobre `workout_sets`. Se retiran `exercise_stats` y las tablas `*_ghost_data`, que duplican datos.

**Cambios de modelo (una sola migración, con prueba):**
- `workout_sets.id` pasa a UUID, para sincronizar sin choques.
- `routine_exercises` obtiene id propio: permite repetir ejercicio y ordenar superseries.
- Nueva tabla `body_measurements` (tipo, valor, unidad, fecha, origen).
- `updatedAt`, `deletedAt` y `syncState` en todo lo que se sincroniza.

**Backend (Supabase):**
- Esquema completo en `supabase/migrations`, versionado en el repo.
- RLS en todas las tablas: cada fila pertenece a `auth.uid()`.
- El plan de suscripción sale de `profiles` a una tabla que solo escribe el servidor.
- Sincronización con cola de cambios locales y WorkManager. Gana el último cambio por fila; las sesiones
  terminadas casi no se editan, así que los conflictos serán raros.
- La IA va en una Edge Function: la clave nunca viaja en la app y la respuesta se valida contra el catálogo.

**Catálogo de ejercicios:** un catálogo base viene incluido en la app, y las animaciones se piden al verlas,
con caché. Hoy se intentan descargar todas de golpe.

## 5. Diseño UI/UX

**Contexto de uso:** de pie, con una mano, con sudor y 60 a 90 segundos entre series. Eso decide el diseño.

1. **Entrenar es la pantalla más importante.**
   - Peso y reps ya rellenos con la sesión anterior; confirmar una serie igual cuesta un toque.
   - Controles de 48 dp como mínimo. Hoy la casilla mide 24 dp y los campos 32 dp.
   - Botones − / + con el salto habitual (2,5 kg) además del teclado.
   - Un solo temporizador de descanso, anclado abajo, que no tapa la lista. Vibra al terminar y sigue en la
     notificación.
   - Terminar pide confirmación si quedan series pendientes. Hoy un toque accidental cierra la sesión.
2. **Inicio responde "¿qué me toca hoy?"** Orden: entreno de hoy con botón Empezar → semana → constancia →
   favoritas → último entreno.
3. **Navegación:** Inicio, Entrenar, Progreso y Perfil. Estadísticas y Cuerpo se unen en Progreso. Comunidad
   y Noticias desaparecen hasta que existan.
4. **Estados vacíos honestos.** Sin datos se explica qué aparecerá y se ofrece una acción.
5. **Primer uso:** elegir objetivo y días → rutina sugerida → entrenar. La cuenta se pide después del primer
   entreno guardado, cuando ya hay algo que proteger.
6. **Sistema de diseño:** todo color, texto y espacio sale de `LionTheme` y `strings.xml`. Contraste AA,
   lectura con TalkBack y texto ampliable.

## 6. Fases

Cada fase se cierra solo cuando cumple su criterio. Tamaño relativo: S, M, L.

### Fase 0. Rescate y cimientos (S)
- [ ] Recuperar el proyecto Supabase o su copia (base de datos **y** bucket `gifts`).
- [ ] Volcar el esquema real a `supabase/migrations` y revisar RLS.
- [ ] CI en GitHub Actions: compilar, pruebas y lint en cada push.
- [ ] Exportar esquemas de Room y quitar el borrado destructivo.
- [ ] Limpiar la raíz del repo.

**Cierre:** un clon limpio compila en CI y el esquema del backend se puede recrear desde el repo.

### Fase 1. Entrenar sin perder nada (L), la prioridad
- [x] B2: registrar peso, reps y RPE reales.
- [x] B4: entreno libre.
- [ ] B3: sesión persistida, servicio en primer plano y retomar tras cierre. El servicio de tipo `health`
      exige además un permiso en tiempo de ejecución (p. ej. `ACTIVITY_RECOGNITION`) desde Android 14.
- [x] Modo sin cuenta (B1). Lo que se cuenta de uno mismo pasa a la cuenta si luego se crea.
- [ ] Catálogo incluido en la app. Sin él, una instalación nueva solo tiene los ejercicios que cree la persona
      mientras el servidor no responda.
- [ ] Series por tiempo y distancia, peso corporal y superseries.
- [x] Temporizador único con descanso por serie y vibración.
- [ ] Aviso del descanso en la notificación (llega con el servicio en primer plano).
- [x] Guardar el volumen total de la sesión.
- [ ] Guardar la sesión en una sola transacción.
- [x] Píldora de entrenamiento activo conectada.
- [x] Rediseño de la pantalla según la sección 5.
- [x] Abrir otra rutina con un entreno en marcha pregunta antes de descartarlo.

**Cierre:** se completa un entreno real en modo avión, se mata la app a mitad y no se pierde ninguna serie.

### Fase 2. Solo datos reales (M)
- [x] Consultas de estadísticas y récords (peso máximo, 1RM estimado, volumen).
- [x] Semana actual y días completados reales en Inicio; calendario de actividad en Entrenos.
- [x] Medidas corporales con registro, historial y gráfica.
- [x] Historial y progreso por ejercicio.
- [x] Editar, eliminar y favorito en los tres detalles, y navegación por id.
- [x] Perfil y Composición con datos reales. Comunidad y Noticias dicen que aún no hay nada; falta decidir si se
      quitan del menú hasta que existan.
- [ ] Las calorías del detalle de rutina son una estimación por tiempo: decidir si se quedan.

**Cierre:** ninguna pantalla muestra un valor que no venga de la base de datos.

### Fase 3. Cuenta y sincronización (L)
- [ ] Migración de modelo de la sección 4.
- [ ] Sincronización en segundo plano y paso de datos locales a la cuenta nueva.
- [x] Perfil editable, con y sin cuenta.
- [ ] Cola para subir los cambios de perfil hechos sin conexión.
- [ ] Recuperar contraseña (se retiró el enlace, que no hacía nada), exportar datos (portar de V1) y borrar cuenta.
- [ ] Enlaces de compartir con la app cerrada.

**Cierre:** desinstalar, reinstalar e iniciar sesión devuelve todo el historial.

### Fase 4. Pulido y beta (M)
- [x] Primer uso nuevo, barra de navegación pulida e interfaz en inglés.
- [ ] Repaso de accesibilidad con TalkBack en un teléfono real.
- [ ] Unidades en libras y pulgadas, y avisos: se quitaron de Ajustes porque no hacían nada.
- [ ] Resolver licencias (sección 7) y sustituir lo que haga falta.
- [ ] `targetSdk` 36, firma propia, minificación e informes de fallos.
- [ ] Política de privacidad y ficha de Play Store. Prueba cerrada.

**Cierre:** beta cerrada publicada con personas que no participan en el desarrollo.

### Fase 5. Reloj y salud (L)
- [ ] Portar `app-wear` de V1 a `:wear`, sin Firebase ni mensajes de texto separados por `|`.
- [ ] Contrato teléfono-reloj en `:shared`, con pruebas.
- [ ] Pulso real y registro de series desde el reloj, también sin el teléfono cerca.
- [ ] Health Connect: peso, sesiones y calorías.

**Cierre:** un entreno hecho solo con el reloj aparece completo en el teléfono.

### Fase 6. IA y crecimiento (L)
- [ ] Generador de rutinas y sugerencia de progresión.
- [ ] Suscripción, si la beta demuestra uso.
- [ ] Comunidad: decidir con datos, no antes.

## 7. Riesgos

| Riesgo | Impacto | Qué hacemos |
|---|---|---|
| La ventana para restaurar Supabase es de 90 días desde la pausa | Perder el botón de restaurar; quedaría descargar la copia y migrarla | Primera tarea de la Fase 0 |
| Animaciones de ejercicios: el formato coincide con ExerciseDB, cuyos términos prohíben almacenar sus medios | Retirada de la tienda o reclamación | Confirmar el origen antes de la beta; alternativa con licencia abierta |
| Fuente One UI Sans e iconos de Samsung: no encontramos licencia que permita usarlos en apps de terceros | Igual | Sustituir por fuente e iconos con licencia abierta si no hay permiso |
| Google Play exige `targetSdk` 36 a las apps nuevas desde el 31 de agosto de 2026; estamos en 35 | No se puede publicar | Fase 4 |
| Querer hacerlo todo a la vez, como pasó en V2 | Muchas pantallas, ninguna terminada | No se abre una fase sin cerrar la anterior |

## 8. Forma de trabajo

- Una rama y un PR por tarea, con CI en verde.
- Toda lógica de entrenamiento y toda migración llevan prueba.
- Terminado significa: funciona sin conexión, tiene estado vacío y de error, está en ES/EN y no usa datos
  simulados.

## 9. Lo hecho en el rediseño

**Pantallas.** Todas comparten ahora las mismas piezas (`ui/components/kit`): tarjetas, filas, botones, campos,
hojas inferiores, gráficas y estados vacíos. La barra de navegación se conserva y se pulió: vidrio, indicador que
se desliza, se encoge al bajar y un solo menú de esquina.

**Datos.** Inicio, Progreso, Entrenos, Cuerpo, Perfil y el historial de cada ejercicio salen de lo guardado en el
teléfono. Las medidas del cuerpo tienen tabla propia (base de datos versión 23, con migración probada).

**Se quitó por no hacer nada o por inventar datos:** calorías, pulsaciones y distancia de Progreso, el radar
muscular (ahora barras), las tarjetas reordenables, "Crear con IA", el enlace de contraseña olvidada y los ajustes
de unidades, avisos, sonidos, ayuda y privacidad.

**Pruebas.** 35, sobre registro de series, reglas del entrenamiento, edición de planes, cuentas de progreso,
modo sin cuenta y migración de la base de datos.

**Sin comprobar todavía:** la app en un teléfono real y todo lo que pasa por Supabase (acceso, catálogo,
animaciones y compartir), porque el proyecto está en pausa.
