# El servidor

Las migraciones de [`migrations`](migrations) son las que tiene aplicadas el proyecto, con su mismo número. Qué guarda cada cosa y por qué, en
[`docs/FASE_1.md`](../docs/FASE_1.md); la parte del teléfono, en `data/sync`.

Antes de la primera migración se crearon a mano `profiles`, `exercises_es`, `exercises_en`, el disparador `on_auth_user_created` (llama a
`handle_new_user`, que abre el perfil de quien se registra) y el cubo público `gifts` con las animaciones.

En [`functions/mcp`](functions/mcp/index.ts), lo que lee otra IA con el enlace de una persona. Se sube sin comprobar la sesión (`verify_jwt` apagado) porque el permiso es la clave del enlace; no tiene
ninguna llave del servidor.

Reglas:

- Toda tabla lleva permisos por fila. Lo que decide el servidor (el plan, las compras) no lo puede escribir nadie desde la app.
- Lo que escribe saltándose esos permisos vive en el esquema `private`, comprueba la cuenta y se llama desde una función pública que no hace nada más.
- Un cambio se prueba haciendo trampas: como otra persona, sin cuenta y con la suscripción caducada.
