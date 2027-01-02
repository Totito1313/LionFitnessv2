# Fase 1: la nube, la manada y los gimnasios

Cómo se construye lo que se pidió el 24 de diciembre de 2026, en qué orden y cuánto cuesta. Los estados se llevan en
[`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md).

**La regla que manda:** el teléfono no espera nunca a la red. Se guarda en Room, la pantalla lee de Room y la nube se entera después. Quien no
tenga cuenta no nota nada.

## Orden

| # | Qué | Códigos | Termina cuando |
|---|---|---|---|
| 1 | La base en el teléfono | LF-602 | ✅ Dos teléfonos de prueba acaban iguales contra una nube de mentira |
| 2 | Onboarding nuevo e Inicio del primer día | LF-942, LF-934 | ✅ Una instalación nueva llega a su primer entreno sin ayuda |
| 3 | Servidor, cuenta y copia en la nube | LF-601, LF-602, LF-603 | 🟡 Desinstalar, reinstalar y entrar devuelve todo |
| 4 | Suscripción | LF-606 | Se compra, se cancela y se recupera con cuentas de prueba de Google |
| 5 | Entrena en manada | LF-609 | 🟡 Dos teléfonos hacen un entreno juntos, y si se corta la red ninguno pierde nada |
| 6 | Gimnasios | LF-607 | ✅ Un gimnasio de prueba manda un aviso y ve lo que sus socios quisieron enseñarle |
| 7 | Comunidad: feed y amigos | LF-605 | Lo que cuenta alguien lo ve su gente, y nadie más |
| 8 | Reloj Samsung | LF-701 | Después de todo lo anterior |

Lo que hace falta antes de publicar va en paralelo: licencias (LF-803), firma propia (LF-801) y borrar la cuenta (LF-603).

## 1. La base en el teléfono

- **La base de datos apunta sola cada cambio** en `sync_changes`, con disparadores (`ChangeTracking`). Una pantalla nueva no tiene que
  acordarse de nada.
- **Cada cosa viaja entera** (`SyncDocs`): un entrenamiento con sus series, una rutina con sus ejercicios. Nunca llega medio.
- **Gana lo último que hizo la persona** (`SyncRules`). Lo borrado se borra en todos sus teléfonos.
- **Lo de otra cuenta no se mezcla.** Lo hecho sin cuenta pasa a la primera con la que se entra.
- **Una app vieja no estropea lo de una nueva**: si no entiende lo que llega, no lo guarda y pide actualizar.
- **No sale del teléfono:** las fotos de progreso, el correo y dónde están los archivos.

Conectada a Supabase, en segundo plano y con su pantalla en Ajustes.

## 2. Servidor

Supabase para las cuentas, los datos y las salas de la manada; Cloudflare para la página y los enlaces.

- **Una sola tabla para todo lo de la persona**, `items`, con su contenido en JSON. El servidor no necesita cambiar cada vez que cambia el teléfono,
  y bajar todo es una llamada.
- **Dos llamadas:** `push_items` y `pull_items`. Se baja solo lo que ha cambiado desde la última vez.
- **Leer y borrar lo propio se puede siempre**, también con la suscripción caducada. Subir pide la nube activa.
- **Está aplicado**: cada cambio, con su número, en [`supabase/migrations`](../supabase/migrations).

**Antes de abrirla:** encender en Supabase la comprobación de contraseñas filtradas y poner un correo propio para recuperar la contraseña.

## 3. Suscripción

En Google Play: una suscripción con tres planes (mensual, trimestral y anual), cada uno con su prueba gratis, y un producto único para «para siempre».

1. La app compra y manda el comprobante a una función del servidor.
2. La función se lo pregunta a Google, lo confirma y escribe `entitlements`. **La app nunca decide si alguien pagó.**
3. Google avisa a esa función de las renovaciones, las cancelaciones y las devoluciones.

Una compra sin confirmar en tres días se devuelve sola. Un comprobante vale para una sola cuenta. Sin red, el teléfono se fía de lo último que supo hasta su
fecha de caducidad. `SubscriptionManager` y su `tier` desaparecen.

**Qué se cobra:** la copia en la nube y tener lo mismo en varios teléfonos. La copia en un archivo sigue siendo gratis.

## 4. Entrena en manada

Quien empieza abre una sala y enseña un QR; los demás lo leen y entran. Cada uno guarda **su** entrenamiento en **su** teléfono: la sala solo cuenta por
dónde va cada quien. Si se corta, cada uno sigue solo y al volver se pone al día.

| Camino | A favor | En contra |
|---|---|---|
| **Sala en Cloudflare** (Durable Object, WebSocket) | Va con cualquier red y entre ciudades; dormida no cuesta | Necesita cobertura |
| **Nearby Connections** (Bluetooth y Wi-Fi directo) | Sin internet y sin servidor | Pide permisos de dispositivos cercanos; solo Android con servicios de Google |
| Wi-Fi del gimnasio, a mano | Nada que pagar | Muchas redes de gimnasio no dejan que dos teléfonos se vean, y Android 17 pide un permiso nuevo |

**Decisión:** la sala va por **Supabase Realtime**, que ya estaba puesto y no pide otro servidor, detrás de una pieza que se puede cambiar (`PackChannel`).
Nearby, para los sótanos sin cobertura, queda para después.

**Pocas llamadas:** no se pregunta cada tanto; se avisa al completar una serie, empezar un descanso o cambiar de ejercicio. Unos 75 avisos por persona y
entreno, y el descanso viaja como hora de fin, no como cuenta atrás.

**Al entrenar en compañía** sale una franja con quién está en serie y quién descansa, el turno en la misma máquina («Le toca a Leo») y, al terminar, por
dónde va cada quien. Los pesos de uno se enseñan solo si quiere. No hace falta cuenta.

## 5. Gimnasios

- **Cada gimnasio lleva el suyo** desde Ajustes › Comunidad: ficha, color, socios, membresías, eventos, noticias y avisos, con varias personas y papeles
  (quien es dueño, quien atiende y quien entrena).
- **Se entra con un código o un enlace** que da el gimnasio. No hay lista pública: nadie puede hacerse pasar por uno buscando su nombre. Los comprobados
  (`gyms.verified`) los marca el autor desde el panel.
- **Los datos los manda la persona**, si quiere y eligiendo cuáles. Nunca el diario, las fotos ni las molestias. Se quita con un toque.
- **Qué ve de cada persona:** la membresía, siempre, porque es suya. Lo demás, solo lo que esa persona acepte, y lo puede quitar.
- **Los avisos** llegan a sus socios y a nadie más, con un tope por semana y un botón para silenciarlos.
- Esconder la administración no la protege: lo que protege es que el servidor lo comprueba en cada llamada.

## 6. Comunidad

- **Es un feed**, no una lista de accesos: lo que cuentan los amigos y la gente del gimnasio, y lo que publica el gimnasio. Arriba, en widgets, el gimnasio, la
  manada, los amigos y pasar una rutina.
- **No se cuenta nada solo.** Cada entreno, récord o rutina lo publica la persona y dice para quién: sus amigos o su gimnasio. No hay publicaciones para todo el mundo.
- **Los amigos se hacen con un QR o un código**, sin buscador de personas. El código se puede cambiar.
- **Lo que se ve de alguien** es un nombre y un color. Un entreno publicado lleva su nombre, minutos, series, kilos, récords y músculos: ni las series una a
  una, ni notas, ni molestias. Una rutina viaja sin pesos.
- **La semana entre amigos** compara entrenos y minutos, solo con lo que cada quien publicó.
- **Los retos** los lanza cualquiera a sus amigos, y a un gimnasio, quien lo lleva. Quien se apunta enseña un solo número: sus días, su peso o su tiempo en ese reto. Lo cuenta su teléfono, así que no
  hay premio que ganar haciendo trampas.
- **A un evento del gimnasio uno se apunta.** Se ve cuántos van, no quiénes; quien lleva el gimnasio, tampoco.
- **Avisos:** cuando alguien contesta, ruge o acepta la amistad. La app pregunta cada tres horas y al abrirse; se apagan en Ajustes › Comunidad.
- **Se puede denunciar y bloquear.** Lo denunciado deja de verse al momento; con tres denuncias se esconde a todos hasta que se revise. Google Play lo exige.
- Los permisos los decide el servidor: qué ve cada quien sale de `community_feed`, no de la app.

### 6.1 Lo que cambia en la 1.1

Elegido por el autor el 2 de enero de 2027, y dibujado en [el lienzo](https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9) (páginas 10 a 91). Falta su visto bueno para programarlo.

- **Círculo cerrado.** Dos puertas: los amigos, por QR, enlace o código, y la gente del gimnasio que enciende que la vean. No hay buscador ni lista de usuarios.
- **Con el QR delante se añaden al momento; por enlace o código, hay que aceptar.** Es una propuesta: hoy el código añade sin preguntar.
- **Los entrenos se cuentan solos a los 15 minutos de terminarlos**, si la persona lo elige. La primera vez se pregunta. Cambia la regla de arriba de que no se cuenta nada solo.
- **«Quizá los conoces»** sale del gimnasio, de la manada y de amigos en común. Los contactos, con el selector de Android, que no pide permiso: Google Play restringe `READ_CONTACTS` desde octubre de 2026.
- **Mensajes entre amigos.** Propuesta: 30 días en el servidor, y en el teléfono se quedan.
- **Menos consultas:** una sola al abrir, con lo nuevo, en vez de cuatro; avisos push en vez de preguntar cada tres horas; y la gente del gimnasio de 30 en 30, solo al entrar en su lista.

## 7. Reloj Samsung

> El plan al día está en [`RELOJ.md`](RELOJ.md).

| Dato | De dónde | Reloj |
|---|---|---|
| Pulso y variabilidad, mientras se entrena | Health Sensor SDK, continuo | Watch4 en adelante |
| Oxígeno en sangre | Health Sensor SDK, a petición, unos 30 s quieto | Watch4 en adelante |
| Composición corporal | Health Sensor SDK, a petición; o la que ya tiene Samsung Health | Watch4 en adelante |
| Estrés | No viene hecho: se estima con la variabilidad del pulso y, en los nuevos, la actividad de la piel | Watch8 para la piel |
| Sueño, energía, peso de la báscula | Health Data SDK, en el teléfono | Con Samsung Health |

Se programa en modo desarrollador. **Para publicarlo hay que pedir permiso a Samsung** con el nombre del paquete y la firma: conviene pedirlo meses antes. Es
bienestar, no medicina: no se puede presentar como diagnóstico. Para relojes de otras marcas, Health Services de Android da el pulso.

## Cuánto cuesta

Medido el 31 de diciembre de 2026 en la propia base, con índices y cuatro entrenos de 24 series por semana: **de 1 a 1,5 MB por persona y año** con la nube encendida.

| Por persona y año | MB |
|---|---|
| Entrenos, con ejercicios de la app | 0,36 desde el teléfono; 0,45 con el pulso del reloj |
| Entrenos, con la mitad de los ejercicios del servidor | 0,69 y 0,89: cada entreno se lleva la ficha entera de esos ejercicios |
| Medidas, diario, semanas y rutinas | 0,18 |
| La cuenta y sus sesiones (estimado) | 0,2 |

Sin la nube, una cuenta son unos 0,2 MB al año, más lo que publique en Comunidad. Sin cuenta no ocupa nada: solo baja el catálogo una vez, unos 250 KB.

| | Gratis | De pago |
|---|---|---|
| Supabase | 500 MB, 60 ya ocupados entre este proyecto y el de la web: de 300 a 400 personas con nube durante un año. Se pausa tras una semana sin uso | 25 $ al mes, 8 GB: de 5.000 a 8.000. No se pausa |
| Cloudflare | 100.000 peticiones al día. Una sala de cuatro gasta unas 20: miles de entrenos en grupo al día | Desde 5 $ al mes |
| Google Play | | Su comisión por cada venta: calcular con un 15 % y mirar la vigente del país |

- **Mientras se prueba: 0 $.** Con la primera persona que pague hacen falta los 25 $ de Supabase, porque el plan gratis se pausa.
- **Lo que cuesta es fijo, no por persona.** Con 2,99 $ al mes (un ejemplo, no una propuesta), diez suscripciones pagan el servidor.
- **«Para siempre» se sostiene** porque una persona ocupa muy poco. Dejaría de sostenerse si algún día incluye fotos o vídeos.

## Riesgos

| Riesgo | Qué se hace |
|---|---|
| Perder o pisar un entrenamiento al sincronizar | Primero sale en beta, con copia local automática antes de la primera vez |
| Un teléfono con la hora mal ganaría siempre | El servidor no acepta horas del futuro |
| Dos personas en el mismo teléfono | No se mezcla: se pregunta |
| Datos de salud en la nube | Solo lo de la lista, cada quien lee solo lo suyo, borrar la cuenta lo borra todo, y se declara en Google Play |
| Alguien llena el servidor de basura | Tope por cosa, por llamada y, antes de abrirlo, por persona |
| El plan gratis se pausa con gente dentro | La app sigue entera sin nube; se pasa al de pago antes de cobrar |

## Fuentes

Consultadas el 24 de diciembre de 2026: [precios de Supabase](https://supabase.com/pricing),
[Durable Objects](https://developers.cloudflare.com/durable-objects/platform/pricing/),
[permiso de red local](https://developer.android.com/privacy-and-security/local-network-permission),
[Nearby Connections](https://developers.google.com/nearby/connections/android/get-started),
[seguridad de las compras](https://developer.android.com/google/play/billing/security),
[borrar la cuenta](https://support.google.com/googleplay/android-developer/answer/13327111),
[Health Sensor SDK](https://developer.samsung.com/health/sensor/overview.html),
[Health Data SDK](https://developer.samsung.com/health/data/overview.html). Los precios cambian: volver a mirarlos antes de decidir.
