# Registro de funciones

Qué hace LionFitness, qué falta y en qué orden. **Es el plan vigente.** Se actualiza al cerrar cada sesión.

**Estados:** ✅ hecho · 🟡 hecho a medias o sin comprobar del todo · ⬜ por hacer · 🧊 aplazado a propósito

**Origen:** `App`, estaba en V2 · `V1`, en la primera versión · `Docs`, en los documentos de ideas y planes de LionFitness ·
`Pedido`, dicho en una sesión · `Repaso`, salió al revisar el código o las pantallas

> Nada de lo marcado como ✅ se ha visto aún en un teléfono real: se comprobó con pruebas y capturas. Ver [`BITACORA.md`](BITACORA.md).

## Lo que sigue, en orden

| # | Bloque | Códigos | Por qué ahora |
|---|---|---|---|
| 1 | El cuerpo nuevo | LF-917 | Hay cinco propuestas en hombre y mujer; en cuanto se elija una, se lleva a la app |
| 2 | Corregir las pantallas | LF-904 | Las piezas ya son las de CeroFiao (LF-905) e Inicio es nuevo (LF-210); falta el flujo de las demás |
| 3 | Kilos o libras | LF-109 | Toca todas las cifras: cuanto más tarde, más caro |
| 4 | Progresión sugerida | LF-110, LF-111 | Es lo que convierte un registro en un entrenador |
| 5 | Equilibrio muscular e imagen para compartir | LF-403, LF-404 | Aprovechan los datos y el mapa que ya hay |
| 6 | Carpetas y repetir con superseries | LF-206, LF-207 | Orden cuando hay más de diez rutinas |
| 7 | Servidor: esquema, cuenta y sincronización | LF-601 a LF-604 | El proyecto de Supabase vuelve a estar activo |
| 8 | Reloj | LF-701 | La mayor pieza que tenía V1 y no está aquí |
| 9 | Preparar la publicación | LF-801 a LF-805 | Antes de la beta cerrada |

## 1xx · Entrenar

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-100 | Registrar peso, reps y RPE; tipos de serie; marcas anteriores a la vista | ✅ | App, Docs | |
| LF-101 | El entrenamiento sobrevive al cierre de la app | ✅ | Docs | Borrador en cada cambio y retomar al abrir |
| LF-102 | Notificación en vivo con serie, descanso y botones | 🟡 | Docs | Falta verla en un teléfono |
| LF-103 | Aviso al acabar el descanso, con sonido opcional | 🟡 | Docs | Falta oírlo con música puesta |
| LF-104 | "La última vez" de la misma rutina o de cualquiera; RPE o RIR; discos que recuerda | ✅ | Docs | |
| LF-105 | Cambiar un ejercicio o dejarlo para el final | ✅ | Docs, V1 | Primero salen los del mismo músculo |
| LF-106 | Superseries al entrenar | ✅ | Docs | El descanso llega al cerrar la ronda |
| LF-107 | Superseries en las rutinas | ✅ | Docs | |
| LF-108 | Series por tiempo, por distancia y con el peso del cuerpo | ✅ | Docs, Repaso | Con cronómetro. `Measure` dice en qué se mide cada ejercicio |
| LF-109 | Kilos o libras, y pulgadas en las medidas | ⬜ | Docs | Se guarda siempre en kg y cm |
| LF-110 | Sugerir subir peso cuando la última vez sobró | ⬜ | Docs | |
| LF-111 | Porcentaje de un máximo de entrenamiento (5/3/1) | ⬜ | Docs | |
| LF-112 | EMOM, AMRAP y Tabata | ⬜ | Docs | |
| LF-113 | Descanso flotante fuera de la app (PiP) | 🧊 | Docs | La notificación ya cubre el uso; decidir tras probarla |
| LF-114 | Calculadora de discos | ✅ | App | |
| LF-115 | Récords detectados al momento | ✅ | Docs | Peso, repeticiones, tiempo o distancia, según el ejercicio (`Records`) |

## 2xx · Rutinas, planes y navegación

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-200 | Rutinas, semanas y programas con fases: crear, editar, borrar y papelera | ✅ | App | |
| LF-201 | Encabezados que se transforman y pantallas que recuerdan su sitio | ✅ | Pedido | Vienen de CeroFiao |
| LF-202 | Inicio dice qué toca hoy | ✅ | App | |
| LF-203 | Compartir un plan con código QR | 🟡 | App | El enlace en línea necesita el servidor |
| LF-204 | Notas fijadas y rangos de repeticiones | ✅ | Docs | |
| LF-205 | Repetir un entrenamiento anterior | ✅ | App | |
| LF-206 | Al repetir, conservar las superseries | ⬜ | Repaso | Las sesiones guardadas no apuntan el grupo |
| LF-207 | Carpetas de rutinas | ⬜ | Docs | |
| LF-208 | Rutinas de ejemplo para empezar | ⬜ | Repaso | Ahora es posible: el catálogo viene incluido |
| LF-209 | Crear una rutina con IA | 🧊 | App, Docs | Necesita servidor; el botón se quitó |
| LF-210 | Inicio nuevo: la semana arriba, primeros pasos, acciones rápidas y bloques de volumen, peso, racha, récords y músculos | 🟡 | Pedido | Falta usarlo unos días en el teléfono |
| LF-211 | Reordenar los bloques de Inicio, Progreso y Cuerpo manteniéndolos pulsados | 🟡 | Pedido | También media fila, quitar y volver a poner. Falta probar el arrastre con el dedo |
| LF-212 | Pasar de Entrenos a Rutinas deslizando, y salir de Rutinas con dos deslizamientos | 🟡 | Pedido | Cuerpo y Composición, con uno. Falta probarlo con el dedo |

## 3xx · Ejercicios

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-301 | 192 ejercicios incluidos, con indicaciones en español e inglés | ✅ | Docs | Se generan con `scripts/build_exercise_catalog.py` |
| LF-302 | Buscar por nombre, músculo y equipo; recientes | ✅ | Pedido | |
| LF-303 | Ejercicios propios con foto y notas | ✅ | App | |
| LF-304 | Animación de cada ejercicio | 🟡 | App | Son unos 300 MB: cada una se carga al verla y solo se bajan todas desde Ajustes. Falta aclarar su licencia |
| LF-305 | Llegar a 300 ejercicios | ⬜ | Docs | |
| LF-307 | Unir el catálogo del servidor (1324) con el incluido | 🟡 | Repaso | Los incluidos van primero. Falta quitar repetidos y rehacer los nombres del servidor, traducidos por máquina |
| LF-306 | Vídeo de una serie propia | 🧊 | Docs | Pesa mucho sin una copia fuera del teléfono |

## 4xx · Progreso y cuerpo

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-400 | Volumen, tiempo, constancia, 1RM estimado y mejores series | ✅ | App, Docs | Todo se calcula de lo guardado |
| LF-401 | Mapa muscular de frente y de espaldas | ✅ | Docs | Los músculos que acompañan cuentan media serie |
| LF-402 | Medidas del cuerpo con historial y composición | ✅ | App | |
| LF-403 | Equilibrio empuje/tirón y cuádriceps/isquios | ⬜ | Docs | |
| LF-404 | Imagen del entrenamiento para compartir | ⬜ | Docs, V1 | |
| LF-405 | Fotos de progreso, solo en el teléfono | ⬜ | Docs | |
| LF-406 | Mapa muscular femenino | ⬜ | Docs, Pedido | Va con LF-917: ya está dibujado en las propuestas |
| LF-407 | Calendario de volumen y rachas | ✅ | App, Docs | |

## 5xx · Tus datos

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-500 | Actualizar la app no borra nada | ✅ | Repaso | Se quitó el borrado de emergencia; hay prueba y esquemas |
| LF-501 | Guardar y recuperar una copia completa | 🟡 | Docs, V1 | Un ZIP con todo; recuperar se puede deshacer. Falta probarlo con Drive en un teléfono |
| LF-502 | Exportar el historial en CSV | ✅ | Docs | Una fila por serie, con el separador de cada región |
| LF-505 | Recuperar una copia al estrenar la app, sin pasar por Ajustes | ⬜ | Repaso | Es cuando más falta hace |
| LF-503 | Traer el historial de Strong o Hevy | ⬜ | Docs | Necesita emparejar nombres de ejercicios |
| LF-504 | Health Connect | ⬜ | Docs | |

## 6xx · Cuenta y servidor

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-600 | Usar la app sin cuenta | ✅ | Repaso | Al crear una, se lleva lo que ya se contó |
| LF-601 | Esquema del servidor en el repo, con permisos por fila | ⬜ | Repaso | |
| LF-602 | Sincronizar en segundo plano | ⬜ | Docs | Gana el último cambio de cada fila |
| LF-603 | Recuperar la contraseña y borrar la cuenta | ⬜ | Repaso | Google Play exige lo segundo |
| LF-604 | Enlaces de compartir con la app cerrada | 🟡 | App | Falta probarlo con el servidor en marcha |
| LF-605 | Amigos, feed, retos y clasificaciones | 🧊 | Docs | Después de la beta: vacío no sirve a nadie |
| LF-606 | Suscripción | 🧊 | Docs | Solo si la beta demuestra uso |

## 7xx · Reloj y pantalla de inicio

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-701 | App de reloj: ver y registrar la serie, descanso y pulso | ⬜ | V1, Docs | El lado del teléfono está; el módulo `:wear` no |
| LF-702 | Widget de la semana | ⬜ | Docs | |

## 8xx · Publicar y mantener

| Código | Función | Estado | Origen | Falta o detalle |
|---|---|---|---|---|
| LF-800 | Pruebas y APK en cada push | ✅ | Pedido | |
| LF-806 | APK de prueba con firma release y sin pasar por el acceso | 🟡 | Pedido | Falta decidir dónde se guarda la llave para firmar siempre igual |
| LF-801 | Firma propia, versión ligera e informes de fallos | ⬜ | Repaso | Hoy el release va con la llave de pruebas |
| LF-802 | `targetSdk` 36 | ✅ | Repaso | Google Play lo exige a las apps nuevas |
| LF-803 | Licencias de las animaciones, la letra One UI Sans y los iconos | ⬜ | Repaso | Sin aclararlas no se debe publicar |
| LF-804 | Repaso con TalkBack en un teléfono | ⬜ | Repaso | |
| LF-807 | Compose, Kotlin, Gradle, Haze y el resto, en su última versión | ✅ | Pedido | Salieron las librerías que nadie usaba |
| LF-805 | Limpiar la raíz del repo | ⬜ | Repaso | Archivos ajenos al código, uno de 15 MB |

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
| LF-907 | Administración de todos los componentes, desde Acerca de | ✅ | Pedido | Colores, letra, piezas, barras y movimiento, en vivo; se copia y se pega |
| LF-908 | Isla de navegación configurable: qué lleva, en qué orden y con o sin nombres | ✅ | Pedido | |
| LF-909 | Todo con tokens propios: color, letra, formas, separaciones, tamaños, tiempos y resortes | ✅ | Pedido | Lo vigilan `ProjectRulesTest` y `AdminTest`. Los dibujos llevan sus medidas |
| LF-910 | Tres maneras de alternar entre las caras de una sección: encima, píldora dentro de píldora y mitosis | ✅ | Pedido | Elegida: píldora dentro de píldora, ancha y sin nombres. Las otras dos siguen en Administración |
| LF-911 | Acento propio arrastrando un punto, y hasta dónde llega: selección o forzado | ✅ | Pedido | |
| LF-912 | Cinco fondos a pantalla completa que siguen al dedo y se tiñen del acento | 🟡 | Pedido | Falta verlos en un teléfono: fluidez y batería |
| LF-913 | Barra de arriba: relevo por piezas entre pantallas, sin apagones | 🟡 | Pedido | Falta verlo en un teléfono |
| LF-914 | Apertura y cierre de hojas y menús | 🟡 | Pedido | Falta verlo en un teléfono |
| LF-915 | Descartar manteniendo pulsado, con vibración, y confeti nuevo | 🟡 | Pedido | Falta sentir la vibración |
| LF-916 | Catálogo completo de componentes en Administración | ✅ | Pedido | 57 piezas en ocho grupos, con buscador |
| LF-917 | El cuerpo y sus músculos con más detalle, en hombre y en mujer según el perfil | ⬜ | Pedido | Hay cinco propuestas dibujadas; falta elegir una. Separar cada músculo en partes pide clasificar los 192 ejercicios |
| LF-918 | Un fondo que cambie con el entrenamiento: series, descanso y récords | ⬜ | Pedido | Los datos ya están en vivo en `ActiveWorkoutManager`. Falta decidir si se hace: hoy el fondo se queda quieto al entrenar |
| LF-919 | Avisos propios (`LionToast`) en vez de los del sistema en toda la app | ⬜ | Repaso | Hoy solo en Administración |
| LF-920 | Un solo Frost: menús, avisos y botones de la barra con el material de las tarjetas | ✅ | Pedido | Un solo mando, el tinte. La isla y las hojas conservan el suyo |
