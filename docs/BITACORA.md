# Bitácora

Qué se hizo en cada sesión, qué quedó sin comprobar y por dónde seguir. La más reciente, arriba.
Los estados de cada función se llevan en [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md); aquí va lo que no cabe allí.

## 22 de diciembre de 2026

**Hecho**

- Se eligió V2 como la versión que sigue. V1 queda solo de consulta.
- Pantallas de entrenar, rutinas, progreso, cuerpo, ajustes y ejercicios rehechas con las piezas de `ui/components/kit`.
- Entrenar: retomar tras cerrar la app, notificación en vivo, aviso del descanso, superseries, cambiar un ejercicio, y series por
  tiempo, distancia y peso corporal con su cronómetro y sus récords.
- 192 ejercicios incluidos y mapa muscular propio: la app sirve sin servidor.
- Copia de seguridad en un archivo, deshacer una recuperación y exportar el historial en CSV.
- `AGENTS.md`, `DESIGN.md`, el registro y las pruebas en cada push.
- Tipo de compilación `prueba`: firma release, entra sin cuenta y se instala aparte.

**Decisiones que conviene recordar**

- Las series no guardan en qué se miden: lo dice el ejercicio (`Measure`). Los del servidor no lo traen y se deduce de su equipo.
- Recuperar una copia sustituye, no mezcla: mezclar rutinas editadas en dos sitios inventaría datos. Antes se guarda lo que había.
- Ante una base de datos dañada, Android la borra y crea una vacía. Por eso la copia se comprueba antes de que la abra Room.
- Las fotos de free-exercise-db no tienen licencia clara: del original solo se usan los textos.

**Sin comprobar**

- Nada se ha visto en un teléfono: falta la notificación, el sonido con música, el desenfoque, instalar el APK de prueba y
  elegir archivos en Drive al guardar o recuperar una copia.
- Nada contra el servidor: el proyecto de Supabase está en pausa. Tampoco compartir con enlace ni las animaciones del catálogo.
- La versión reducida (con R8) no se ha probado; hoy `release` no reduce el código.

**Pendiente de decidir**

- Restaurar el proyecto de Supabase.
- Dónde guardar la llave de firma de prueba. Las sesiones en la nube no pueden crear *releases* en GitHub: el APK se manda por
  el chat, o lo publicaría GitHub Actions con la llave en los secretos del repo.

**Por dónde seguir:** LF-109, kilos o libras.
