# La 1.0 en Google Play

Qué falta para publicar, quién lo hace y en qué orden. Lo que exige Google se miró el 28 de diciembre de 2026: volver a mirarlo antes de enviar.

## Ya está

- Versión de tienda con R8, perfil base y `targetSdk` 36, que es lo que Google Play pide a una app nueva desde agosto de 2026.
- Número de versión que sube solo, informe de fallos que envía la persona, licencias y borrar la cuenta desde la app.
- La versión de tienda sale **sin las animaciones** de los ejercicios (`EXERCISE_GIFS`): enseña la figura de cada uno.
- Dentro de la app (LF-808): privacidad y condiciones enlazadas en *Acerca de*, en el acceso, en Comunidad, al dar de alta un gimnasio y en Health Connect; el aviso de que no
  es un producto sanitario; y «Denunciar» en cada respuesta de la IA y en los avisos de un gimnasio, sin salir de la app.
- Escrito y listo para copiar: la ficha en español e inglés y todas las respuestas, en [`PLAY_CONSOLE.md`](PLAY_CONSOLE.md).
- En la web, en español e inglés: [privacidad](https://schwarckdev.com/lionfitness/privacidad/), [condiciones](https://schwarckdev.com/lionfitness/condiciones/) y
  [borrar la cuenta](https://schwarckdev.com/lionfitness/borrar-cuenta/). Están en el repositorio de la web: si la app cambia lo que envía, se cambian antes de sacar la versión.
- La cuenta de Play Console es **personal y posterior al 13 de noviembre de 2023**: antes de publicar hace falta la prueba cerrada, con **12 personas durante 14 días seguidos**.

## Lo que solo puede hacer el autor

| # | Qué | Por qué manda |
|---|---|---|
| 1 | Juntar a 15 o 20 personas con Android y su correo de Google | Hacen falta 12 apuntadas 14 días seguidos: con 12 justas, una que se salga vuelve a empezar la cuenta |
| 2 | Crear la llave de subida y guardarla en dos sitios | Sin ella `bundleRelease` sale sin firmar: `LION_UPLOAD_KEYSTORE`, `LION_UPLOAD_PASSWORD`, `LION_UPLOAD_ALIAS` |
| 3 | Decidir las animaciones | Son las de [`hasaneyldrm/exercises-dataset`](https://github.com/hasaneyldrm/exercises-dataset). Su licencia MIT cubre el código y los datos, y **deja fuera las imágenes**: son de Gym visual, y su `NOTICE.md` dice que copiar el repositorio no da derecho a usarlas. Pedir la licencia a [Gym visual](https://gymvisual.com/), o publicar sin ellas |
| 4 | Decidir si la 1.0 lleva suscripción | Sin ella se puede publicar antes: la nube queda apagada para todos y la app sirve entera |
| 5 | En Supabase: contraseñas filtradas y un correo propio (SMTP) | El correo de fábrica tiene un tope muy bajo para gente de verdad |

## Lo que queda por preparar

| # | Qué | Detalle |
|---|---|---|
| 1 | Compilar la 1.0 con la llave de subida | `bundleRelease` sale sin firmar hasta que exista |
| 2 | El vídeo del servicio en primer plano | Empezar una rutina, completar una serie, salir y enseñar la notificación contando |
| 3 | Las capturas | Las monta el autor en su web. Las pantallas limpias están en su escritorio |
| 4 | Quién mira lo denunciado | Decidir quién y cada cuánto. Las condiciones dicen que se revisa |
| 5 | La cuenta en la `release` | Registrarse, entrar, Google y recuperar la contraseña. Lo demás ya se probó: primer arranque, recuperar una copia y entrenar sin cuenta |

## Orden

1. La llave de subida.
2. Crear la app en Play Console y rellenarla con [`PLAY_CONSOLE.md`](PLAY_CONSOLE.md).
3. Prueba interna: el autor y quien quiera, al momento.
4. Prueba cerrada, 14 días con 12 personas o más. Mientras, lo que falle se arregla.
5. Producción, por partes: primero al 20 % de la gente.

El reloj (LF-701) puede ir a la par: se publica con la misma ficha en cuanto esté, y su `targetSdk` mínimo es 35.

## Fuentes

[Prueba cerrada para cuentas personales](https://support.google.com/googleplay/android-developer/answer/14151465),
[nivel de API](https://support.google.com/googleplay/android-developer/answer/11926878),
[apps de salud](https://support.google.com/googleplay/android-developer/answer/16555673) y
[declarar Health Connect](https://developer.android.com/health-and-fitness/guides/health-connect/publish/declare-access),
[borrar la cuenta](https://support.google.com/googleplay/android-developer/answer/13327111).
