# Bitácora

Qué se hizo en cada sesión, qué quedó sin comprobar y por dónde seguir. La más reciente, arriba.
Los estados de cada función se llevan en [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md); aquí va lo que no cabe allí.

## 22 de diciembre de 2026, en el computador

**Hecho**

- La suite pasa también en Windows: allí Robolectric usaba un SQLite sin `VACUUM INTO` y Java no renombra sobre un archivo que existe.
- Frost (LF-905): tinte 0,6, desenfoque de 20 dp y sin grano. Los menús tienen su color (`Menu`) y la isla de navegación el suyo
  (`Island`), para que no cambie al tocar las hojas. Son 112 pruebas: la del grano se fue con él.

**Sin comprobar**

- Nada en un teléfono. En claro, el rojo de «Eliminar» en un menú sobre un degradado azul se lee, pero con poco contraste.
- No hay APK de prueba: falta la llave de firma en este computador.

**Pendiente de decidir**

- El tamaño del botón de completar serie: los de CeroFiao miden 36, 40 o 44 dp; el de aquí, 54.

**Por dónde seguir:** la barra de arriba. Desenfoque progresivo de 5 dp, tinte 0,3 y grano 0,05; 56 dp de alto; título de 26 sp; botones
de 46 dp con relleno al 0,6 y sombra al 0,3. `glass()` y `EdgeFade` los comparte la barra de navegación, que no se toca: la de arriba
necesita los suyos. Al bajar `BarHeight` de 64 a 56 dp hay que mirar que el encabezado encogido (`FigureHeader`) quepa.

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
- Traídos de CeroFiao los controles, el Frost, los degradados, el resplandor de fondo y el color de acento. Todo se ajusta en
  Ajustes › Apariencia y entra en la copia de seguridad.
- Capturadas las 77 pantallas y estados, en claro y en oscuro, para corregir flujo y distribución antes de darlas por cerradas.
- La herramienta de las capturas quedó en `scripts/capturas`: un solo comando, sin teléfono ni emulador.
- Los ejercicios incluidos ya no desaparecen al bajar el catálogo del servidor, y este ya no arrastra 300 MB de animaciones.

**Decisiones que conviene recordar**

- Las series no guardan en qué se miden: lo dice el ejercicio (`Measure`). Los del servidor no lo traen y se deduce de su equipo.
- Recuperar una copia sustituye, no mezcla: mezclar rutinas editadas en dos sitios inventaría datos. Antes se guarda lo que había.
- Ante una base de datos dañada, Android la borra y crea una vacía. Por eso la copia se comprueba antes de que la abra Room.
- El velo de la barra de arriba pinta el mismo fondo que la pantalla. Con un color liso se veía una franja, y con uno más
  transparente el texto de debajo se leía a medias.
- Las fotos de free-exercise-db no tienen licencia clara: del original solo se usan los textos.

**Sin comprobar**

- Nada se ha visto en un teléfono: falta la notificación, el sonido con música, el desenfoque, instalar el APK de prueba y
  elegir archivos en Drive al guardar o recuperar una copia.
- Contra el servidor solo se consultó cuánto hay (1324 ejercicios por idioma). Falta probar la cuenta, compartir con enlace y
  las animaciones del catálogo.
- La fluidez del Frost y la batería que gasta el fondo en movimiento: las capturas no lo dicen.
- La versión reducida (con R8) no se ha probado; hoy `release` no reduce el código.

**Pendiente de decidir**

- Quién publica el APK. Las sesiones en la nube no pueden crear *releases* en GitHub. La llave de firma la tiene el autor: puede
  firmar en su computador o guardarla en los secretos del repo para que lo publique GitHub Actions.

**Por dónde seguir:** el desarrollo pasa al computador, donde están los dos proyectos a mano. Primero, que los componentes sean iguales
a los de CeroFiao (LF-905), con los valores que CeroFiao tiene puestos en el teléfono y no los de fábrica. Después, las correcciones de
las pantallas (LF-904) y LF-109, kilos o libras.
