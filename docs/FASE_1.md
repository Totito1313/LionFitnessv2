# Fase 1: la nube, la manada y los gimnasios

Cómo se construye lo que se pidió el 24 de diciembre de 2026, en qué orden y cuánto cuesta. Los estados se llevan en
[`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md).

**La regla que manda:** el teléfono no espera nunca a la red. Se guarda en Room, la pantalla lee de Room y la nube se entera después. Quien no
tenga cuenta no nota nada.

## Orden

| # | Qué | Códigos | Termina cuando |
|---|---|---|---|
| 1 | La base en el teléfono | LF-602 | ✅ Dos teléfonos de prueba acaban iguales contra una nube de mentira |
| 2 | Onboarding nuevo e Inicio del primer día | LF-942, LF-934 | Una instalación nueva llega a su primer entreno sin ayuda |
| 3 | Servidor, cuenta y copia en la nube | LF-601, LF-602, LF-603 | Desinstalar, reinstalar y entrar devuelve todo |
| 4 | Suscripción | LF-606 | Se compra, se cancela y se recupera con cuentas de prueba de Google |
| 5 | Entrena en manada | LF-609 | Dos teléfonos hacen un entreno juntos, y si se corta la red ninguno pierde nada |
| 6 | Gimnasios | LF-607 | Un gimnasio de prueba manda un aviso y ve lo que sus socios quisieron enseñarle |
| 7 | Reloj Samsung | LF-701 | Después de todo lo anterior |

Lo que hace falta antes de publicar va en paralelo: licencias (LF-803), firma propia (LF-801) y borrar la cuenta (LF-603).

## 1. La base en el teléfono

- **La base de datos apunta sola cada cambio** en `sync_changes`, con disparadores (`ChangeTracking`). Una pantalla nueva no tiene que
  acordarse de nada.
- **Cada cosa viaja entera** (`SyncDocs`): un entrenamiento con sus series, una rutina con sus ejercicios. Nunca llega medio.
- **Gana lo último que hizo la persona** (`SyncRules`). Lo borrado se borra en todos sus teléfonos.
- **Lo de otra cuenta no se mezcla.** Lo hecho sin cuenta pasa a la primera con la que se entra.
- **Una app vieja no estropea lo de una nueva**: si no entiende lo que llega, no lo guarda y pide actualizar.
- **No sale del teléfono:** las fotos de progreso, el correo y dónde están los archivos.

Falta conectarla: `CloudStore` contra Supabase, WorkManager para hacerlo en segundo plano, y la pantalla.

## 2. Servidor

Supabase para las cuentas y los datos; Cloudflare para la página, los enlaces y la sala de la manada.

- **Una sola tabla para todo lo de la persona**, `items`, con su contenido en JSON. El servidor no necesita cambiar cada vez que cambia el teléfono,
  y bajar todo es una llamada.
- **Dos llamadas:** `push_items` y `pull_items`. Se baja solo lo que ha cambiado desde la última vez.
- **Leer y borrar lo propio se puede siempre**, también con la suscripción caducada. Subir pide la nube activa.
- La propuesta está en [`supabase/propuesta`](../supabase/propuesta), **sin aplicar y sin probar en un servidor**.

**Antes de abrirla:** el repaso de permisos de las tablas que ya había (lo tiene el autor, fuera del repo hasta aplicarlo), la comprobación de contraseñas
filtradas, un tope por persona y un correo propio para recuperar la contraseña.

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

**Decisión:** los dos primeros, detrás de la misma pieza (`PackChannel`). Primero la sala, que se puede probar con un teléfono y un emulador; luego
Nearby para los sótanos sin cobertura. El tercero lo cubre Nearby cuando la red deja.

**Pocas llamadas:** no se pregunta cada tanto; se avisa al completar una serie, empezar un descanso o cambiar de ejercicio. Unos 75 avisos por persona y
entreno, y el descanso viaja como hora de fin, no como cuenta atrás.

**Pantallas que cambian** al entrenar en compañía, por dibujar: una franja con quién está en serie y quién descansa, el turno en la misma máquina («mientras
tú descansas, le toca a Leo»), terminar juntos y el resumen de la manada. Los pesos de uno se enseñan solo si quiere.

## 5. Gimnasios

- La persona dice a qué gimnasio va. El gimnasio tiene una **ficha** (nombre, logo, color, avisos, consejos, ejercicios recomendados) en su propio
  servidor, en un archivo que la app lee de vez en cuando. Así un gimnasio pequeño lo pone en marcha sin programar.
- **Solo entran los gimnasios dados de alta** en nuestra lista, con su dominio comprobado. Si no, cualquiera podría hacerse pasar por uno.
- **Los datos los manda la persona**, si quiere y eligiendo cuáles: días que va, volumen, récords. Nunca el diario, las fotos ni las molestias. Se quita con un toque.
- **«Mi gimnasio» es una página de Comunidad**: su ficha, sus eventos, sus noticias y tu membresía, con cuándo vence y sus recordatorios.
- **El gimnasio entra con su propia cuenta de socio** (partnership) y desde ahí cambia su ficha, publica eventos, noticias y anuncios, y lleva a sus clientes: altas, planes, vencimientos
  y avisos de renovación. Con varias personas y papeles: quien es dueño, quien atiende y quien entrena.
- **Qué ve de cada persona:** la membresía, siempre, porque es suya. Los entrenos, las medidas y lo demás, solo lo que esa persona acepte al unirse, y lo puede quitar.
- **Los anuncios del gimnasio** llegan a sus socios y a nadie más, con un tope por semana y un botón para silenciarlos. La app no enseña publicidad de terceros.
- La **administración de gimnasio** sale en Administración solo a quien el servidor dice que es de ese gimnasio. Esconderla no la protege: lo que protege es
  que el servidor lo compruebe en cada llamada.

## 6. Reloj Samsung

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

Medido: un entreno de 24 series ocupa unos 4 KB. Cuatro por semana, con lo demás, es alrededor de **1 MB por persona y año**.

| | Gratis | De pago |
|---|---|---|
| Supabase | 500 MB: unas 500 personas durante un año. Se pausa tras una semana sin uso | 25 $ al mes, 8 GB: unas 8.000. No se pausa |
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
