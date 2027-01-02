# Bitácora

Qué se hizo en cada sesión, qué quedó sin comprobar y por dónde seguir. La más reciente, arriba.
Los estados de cada función se llevan en [`REGISTRO_FUNCIONES.md`](REGISTRO_FUNCIONES.md); aquí va lo que no cabe allí.

## 2 de enero de 2027, tercera tanda · Comunidad y gimnasio entre dos teléfonos

**Hecho**
- **Comunidad, la manada y el gimnasio, de punta a punta** en dos emuladores a la vez (Android 17 en español y 16 en inglés), con cuentas de prueba: amistad y sala leyendo el QR con la cámara, publicar, rugir, comentar, retos, denunciar, bloquear, entrenar
  juntos, dar de alta un gimnasio, socios, avisos, eventos, lo que enseña un socio, papeles y salir. En el servidor, lo que ve y lo que puede hacer quien no es nadie: nada.
- **Arreglado, lo grave:** con cuenta, señal y sin internet, la app **no abría**: esperaba a renovar la sesión, que caduca cada hora (un teléfono estuvo cinco minutos y medio en la apertura). Después creía que no había cuenta: perfil de invitado, y sin
  carné del gimnasio. Ahora entra al segundo y la cuenta se lee de la sesión guardada (`Account.kt`).
- **Arreglado, lo demás:** la administración del gimnasio no se ponía al día hasta reiniciar la app; quien enseñaba un QR no se enteraba de que lo leyeron; el lector de QR, en un teléfono nuevo, decía que no había cámara cuando aún se estaba bajando; los
  ejercicios de otra persona salían en su idioma; una rutina compartida cambiaba de color; un empate en un reto lo ganaba quien se apuntó antes; a quien añadía a alguien le llegaba un aviso de lo que acababa de hacer.
- **Servidor:** dos migraciones, los empates y quien deja un gimnasio, que ya no cuenta en sus eventos ni en sus retos.
- **Dibujos:** tres diseños completos de Suplementos y tres del gimnasio, para el socio y para quien lo lleva ([el lienzo](https://claude.ai/artifact/EMRJM3xtG39weqdTBtjQuB)).

**Cuidado con esto:** la versión 288, la de la prueba cerrada, no abre en ese caso. Hay que subir otra.

**Sin comprobar**
- El QR del gimnasio con la cámara (se escribió el código) y todo lo anterior en un teléfono de verdad: lo hará el autor.
- Las cuentas de prueba siguen en el servidor, con el dominio `prueba.lionfitness.test`, hasta que termine.

**Por dónde seguir**
1. Lo que elija el autor de los dos lienzos.
2. Una versión nueva para la prueba cerrada.

## 2 de enero de 2027, segunda tanda · Comunidad elegida y Suplementos en revisión

**Hecho**
- **Comunidad, todo junto:** con lo que eligió el autor, 42 pantallas y hojas seguidas, en claro y en oscuro, enlazadas para recorrerlas ([el lienzo](https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9), páginas 10 a 91). [Lo decidido](FASE_1.md#61-lo-que-cambia-en-la-11).
- **Suplementos** (LF-434): catálogo, tomas y avisos, con 180 estudios de PubMed y las páginas de AIS, EFSA, FDA, USADA, DEA y NHS ([cómo es](SUPLEMENTOS.md)). La hoja para el profesional: https://claude.ai/artifact/LryEgMfbPzTSBd1Uu6FNcD.
- **La base de datos pasa a la 36**, con su migración y su prueba.
- **Play Console, con el autor:** Play Integrity y cómo se instala la prueba cerrada en el reloj ([`PLAY_CONSOLE.md`](PLAY_CONSOLE.md)).

**Comprobado en un emulador con Android 14:** apuntar, el aviso a su hora, marcarlo desde la notificación y la ficha, en claro y en oscuro. Salieron dos fallos, ya corregidos: buscar con un apartado puesto decía que no existía, y el primer día contaba
como olvidada una hora que ya había pasado. Después, con la release armada con `-Previsar` y en inglés, salió otro: una toma se quedaba sin aviso si Android retrasaba la alarma más de media hora, si era justo antes de
medianoche, o si otra cosa despertaba a la app antes (el recordatorio de entrenar a la misma hora). Ahora la app guarda para qué hora estaba puesta, y quien llegue primero avisa, una sola vez.

**Sin comprobar**
- De cada estudio se leyó la conclusión del resumen, no el artículo. La situación legal, solo en EE. UU., Reino Unido y Australia.
- Los avisos con un teléfono de verdad en reposo: lo normal son menos de diez minutos de retraso, y hasta una hora si lleva rato quieto y sin cargar.
- La prueba cerrada en el reloj del autor.

**Por dónde seguir**
1. El visto bueno del autor al recorrido de Comunidad. Después, primero el servidor (solicitudes, visibilidad, una sola consulta) y luego las pantallas.
2. Lo que diga el profesional de Suplementos.
3. Su repaso de cómo se entienden el reloj y el teléfono, y lo encontrado en el repaso de abajo.

## 2 de enero de 2027 · Empieza la 1.1: repaso del código y Comunidad en dibujos

**Hecho**
- **Google Play, con el autor:** los datos de inicio de sesión para el revisor, la seguridad de los datos por CSV, las funciones de salud, las etiquetas y el servicio en primer plano ([`PLAY_CONSOLE.md`](PLAY_CONSOLE.md)).
- **Los idiomas en Google Play.** La tienda instala solo el del teléfono, y la app deja elegir otro: pasar a inglés con el teléfono en español no habría hecho nada. Con el APK no se ve, porque lleva los dos. Arreglado en
  `app/build.gradle.kts` (`bundle { language }`); falta en la 1.0 que ya está firmada.
- **Android 13**, en un emulador y con la versión que se sube: preguntas, entreno, guardarlo, resumen, Inicio y Comunidad, sin un cierre. Con `-gpu swiftshader_indirect` el que se cae al llegar a Inicio es el emulador: hay que usar `-gpu host`.
- **Comunidad en dibujos:** siete pantallas, ocho hojas y la publicación, con tres versiones de cada una, en claro y en oscuro: https://claude.ai/artifact/5MdTAUoDpEp2kZRW9x42E9. Cada persona es su ejercicio sobre su color, en vez de
  una inicial. Al código solo pasa lo que elija el autor.

**Encontrado en el repaso, sin tocar**
- Al acabar las preguntas dice «Cada músculo, una vez por semana» en un plan de tres días de cuerpo entero: `timesEach` cuenta el músculo grande que menos sale.
- Las imágenes de los widgets del reloj miden 459 × 333, y el analizador las pide cuadradas y de 384 o más. Hay que mirar cómo salen al elegirlos.
- El ícono de la app no cambia con los colores del teléfono: el dibujo está (`ic_launcher_monochrome`), pero no está puesto.
- Comunidad hace cuatro preguntas seguidas al servidor cada vez que se abre, y los avisos llegan cada tres horas.
- El reloj tiene 4 archivos de pruebas para 6.000 líneas; el teléfono, 149.
- Once sitios miden la pantalla con `Configuration.screenHeightDp`, que se equivoca en pantalla partida.

**Por dónde seguir**
1. Lo que elija del lienzo de Comunidad, y su repaso de cómo se entienden el reloj y el teléfono.
2. Lo de arriba.

## 31 de diciembre de 2026, cuarta tanda · Todo para Google Play

**Hecho**
- **Qué subir y dónde**, con los textos al día: la ficha con el reloj, las notas de la versión, los motivos de cada permiso y el reloj en su segmento ([`PLAY_CONSOLE.md`](PLAY_CONSOLE.md)). El autor tiene una guía con botones de copiar.
- **Capturas del reloj** para la tienda, en su escritorio: ocho, y otras de repuesto. Son del emulador, con datos de muestra; la cuenta de repeticiones, moviendo su acelerómetro.
- **La IA, en espera** (LF-506): la versión de tienda no la enseña. Lo decidió el autor.
- **El vídeo del servicio en primer plano**, grabado con la versión final instalada de cero en un emulador.
- **Las carátulas en reposo**, medidas: del 1 al 6 % de la pantalla.
- **La política de privacidad nueva**, en la web, con el visto bueno del autor.
- **Ahorro de batería** (LF-944): todo el fondo en negro. El color de cada rutina pasa del cartel al cuerpo y al borde. En el reloj
  también, con su propio interruptor, y el descanso es un anillo en vez de llenar la pantalla.

**Decidido por el autor**
- El 31 y el 1 prueba la app de cero, con el reloj. La semana siguiente usa la de Google Play, en la prueba interna. Después, lo que haya notado.
- Entre dos teléfonos y TalkBack: no hacen falta ahora. Comunidad y manada hay que pulirlas; dirá qué.

**Visto de paso, sin tocar**
- Al acabar las preguntas, «Cuerpo entero, tres veces» dice debajo «Cada músculo, una vez por semana», y antes, que tres días dan para dos o tres veces. O la cuenta o la frase están mal.

**Sin comprobar**
- La revisión de Google del reloj: pide fondo negro y botones más grandes (LF-720).
- La app instalada desde Google Play: lleva otra firma y obliga a desinstalar la de ahora.

**Por dónde seguir**
1. Su repaso de estos dos días.
2. Medir el ahorro de batería en su teléfono y en su reloj. En el reloj el fondo negro viene apagado, por decisión suya (LF-720).

## 31 de diciembre de 2026, tercera tanda · Los dos aparatos de verdad

Probado en un S24 Ultra y un Galaxy Watch9 a la vez.

**Hecho**
- **La tarjeta del entreno no abría** (había que tocarla varias veces). Si el reloj descartaba un entreno, quedaba guardado que «se cerró fuera», y la pantalla de todos los siguientes se cerraba nada más abrirse. Ahora es un aviso que
  se pierde si nadie está mirando (`closedElsewhere`), con prueba.
- **La curva del pulso** (LF-706), en el detalle del entreno, en la hoja del reloj al entrenar y en el reloj. Se guarda resumida: nunca más de 120 tramos (`PulseLine`, tabla 35). A los entrenos en que no la midió LionFitness se la trae
  Health Connect, si la persona dio el permiso del pulso.
- **Widgets del teléfono** (LF-702) con el dibujo de los del reloj: píldora en una fila, tarjeta en dos o más. Nuevo, el último récord. Y la semana en píldora también en Inicio («Como en el reloj»).
- **Widgets del reloj** (LF-708) a la medida real de la pantalla: el sistema da la medida sin el margen, y salían cortados.
- **La cuenta** (LF-712): una cresta falsa al colocar el brazo tapaba a la primera repetición. En la base sube de 68 a 69 % exactas y pica menos en los descansos.
- **Sueño, oxígeno, pulso al dormir, VO₂ y gasto en reposo** (LF-711), en Composición.
- **Las burbujas, iguales en toda carátula** (LF-709): ofrecían también texto corto, y casi todas lo preferían a la imagen. Cuatro más: kilos, racha, récord y músculos.
- **Nueve carátulas** (LF-710): el autor las eligió en un lienzo de doce, y la Órbita, entre tres. Sin logo, con huecos en el borde como los de Samsung. La de agujas se hizo, no le convenció y se quitó.

**Sin comprobar**
- Los widgets del teléfono puestos en su pantalla de inicio, y las burbujas en otra carátula.
- Lo de Health Connect con datos de verdad: hace falta que la persona dé los permisos.
- La cuenta con peso, la batería y TalkBack en el reloj.

**Por dónde seguir**
1. La política de privacidad de la web: no nombra el reloj ni el sueño, el oxígeno, el VO₂ y el gasto en reposo. Después, firmar los dos AAB y subirlos, cada uno a su canal ([cómo](PLAY_CONSOLE.md#el-reloj)).
2. El repaso del autor de las nueve carátulas en la muñeca.

## 31 de diciembre de 2026, segunda tanda · El reloj, entero: pulso, widgets, carátulas y guías

**Hecho**
- **La pantalla de carga que no acababa** al terminar: si el reloj descartaba el entreno, la de entrenar del teléfono se quedaba esperando. Ahora se va, y el resumen de lo que se termina en el reloj sale también en el teléfono.
- **Los mismos kilos en los dos.** El reloj contaba una mancuerna y el teléfono las dos. El plan lleva ahora cómo se cuenta cada peso (`times`, `extra`), y las comparaciones («3 neveras») son las mismas.
- **La cuenta de repeticiones, rehecha** (LF-712) y medida con 1.232 series de 21 personas: [cuánto acierta](RELOJ.md#cuánto-acierta-la-cuenta). Ahora también los abdominales en los que sube el tronco.
- **Siempre encendida mientras se cuenta:** el número en grande, el aro de la meta y, antes de estar seguro, lo que cree llevar. La pantalla no se apaga desde que toca la serie.
- **Pulso y zonas** (LF-706), en el reloj, en el teléfono y en el detalle del entreno (tabla 33).
- **El reloj en el teléfono** (LF-717): su página en Ajustes, los mismos ajustes en los dos, el módulo para apagarlo y la píldora al entrenar.
- **Seis widgets, tres burbujas y dos carátulas** (LF-708 a LF-710). La app pone la carátula sola, con permiso; en el emulador se ve encendido lo que toca hoy y, entrenando, el músculo de la serie.
- **Entreno libre en el reloj**, y otra serie u otro ejercicio a mitad de cualquiera. También lo ve el teléfono.
- **Libras en el reloj**, si el teléfono está en libras.
- **La invitación al reloj** al empezar (LF-718) y **las guías** de las dos apps (LF-719).
- **Metas por ejercicio** (LF-716), en la ficha y en el reloj.
- **Peso y grasa del reloj:** cómo se encienden, contado en Composición y en Ajustes › Reloj.

**Decisiones que conviene recordar**
- **Al entrenar manda LionFitness.** En el reloj solo cabe un entreno: al empezar, Health Services cierra el que hubiera en otra app.
- Medir la composición corporal desde LionFitness pide entrar en el programa de socios de Samsung. Por Health Connect no hace falta.
- Los widgets y el dibujo de la carátula son **imágenes que pinta la app**: es la única manera de llevar allí el cuerpo y las letras.
- Las carátulas no salen en la versión de depuración: el reloj solo admite las que llevan el nombre de la app de verdad.

**Lo que cazó el emulador:** la guía del reloj cerraba la app si la cuenta empezaba con ella puesta; en reposo lo contado volvía a cero al parar; la carátula Cuerpo salía sin cuerpo porque el tipo de su dibujo se llama
`LARGE_IMAGE` en el manifiesto, no `PHOTO_IMAGE`; e Inicio decía «Ya completaste la semana» con días sin hacer.

**Sin comprobar**
- Todo lo que necesita los dos aparatos juntos: los ajustes que van y vienen, el pulso en el teléfono y la píldora con el reloj conectado.
- La cuenta con peso de verdad, la batería y TalkBack en el reloj.

**Por dónde seguir**
1. Probarlo en el S24 Ultra y el Watch9.
2. Tablero y Cronógrafo, si el autor los aprueba.
3. Oxígeno, pulso en reposo y sueño (LF-711).

## 31 de diciembre de 2026 · Empieza el reloj

**Hecho**
- **Qué trae el Galaxy Watch9** y qué cambia con One UI 9 Watch, con el plan por fases en [`RELOJ.md`](RELOJ.md) y el diseño en su [lienzo](https://claude.ai/artifact/MBwm3xujJBuNTgKcuf4tyf).
- **Módulo común `:shared`:** el contrato entre los dos, las reglas del entreno en el reloj (superseries, descansos, pausas, deshacer), los discos y el contador de repeticiones, con prueba.
- **La app del reloj, `:wear`:** lo que toca, rutinas, serie, contar, esfuerzo, descanso, discos, todo el entreno, controles y resumen. Guarda el entreno con cada serie y entrena sin teléfono.
- **El viaje:** el teléfono manda el plan con los pesos ya resueltos (`WatchSync`) y guarda lo que vuelve, con sus récords y su sitio en el plan (`SaveWatchWorkoutUseCase`). Repetido no se duplica.
- **El mismo cuerpo en los dos:** `BodyStrokes` pasa a `:shared`. Las figuras, los íconos y las letras del reloj se copian del teléfono al compilar.
- **LF-714:** qué ejercicios sabe contar el reloj, en la ficha y en la lista, y qué repeticiones contó, en el historial (tabla 32).

**Decisiones que conviene recordar**
- **La composición corporal no se mide aparte:** ya la mide Samsung Health y llega por Health Connect. Así no hace falta el permiso de Samsung para publicar.
- **Lo que cuenta el reloj no se guarda solo:** se propone, y vale cuando la persona completa la serie.
- La carátula con forma de disco se descartó. Van Cuerpo (con lo que toca hoy), Tablero, Hierro y Cronógrafo, con huecos para datos de cualquier app.
- El reloj del autor contestaba al *ping* y callaba en todos los puertos, así que no se pudo vincular por la red; Android Studio tampoco lo veía. Sin causa clara todavía.

**Por la tarde, ya con el emulador de Wear OS 7 (480 × 480)**
- **Un entreno entero de punta a punta:** lo que toca, serie, contar, esfuerzo, descanso, superserie, última serie, resumen. Cerrada a la fuerza a mitad, vuelve donde estaba.
- **Con la pantalla apagada sigue** (`WorkoutService`): cuenta repeticiones, vibra al acabar el descanso, se ve siempre encendida y deja el león en la carátula para volver. En pausa deja dormir al reloj.
- **Contar:** se le movió el acelerómetro como en una serie: 8 de 8, 6 de 6 y, apagada, 7 de 7. Tocar la pantalla ya no tira la cuenta, y a quien va lento se le espera más antes de darla por acabada.
- **Cronómetro** para lo que va por tiempo, y ahí no se pregunta cuántas más se podían.
- **Arreglos:** la letra de las cifras empujaba los botones fuera de la esfera; seis figuras no se encontraban por su nombre (remo en T, elevaciones en Y); el agarre su**pino** se tomaba por hacer el pino y no contaba.

- **LF-714 visto** en el teléfono emulado, en claro y en oscuro: el reloj pequeño en la lista y «Tu reloj cuenta las repeticiones» en la ficha. Falta ver el icono junto a una serie contada.

**En el Galaxy Watch9 de verdad (44 mm, Wear OS 7)**
- **El plan llega:** al abrir el teléfono, las rutinas aparecen en el reloj en segundos. No llegaba porque R8 se llevaba `android_wear_capabilities`, que nadie nombra desde el código: ahora está en `keep.xml`, con prueba. En el emulador no se veía.
- **Guardar lo que vuelve:** el servicio del teléfono lo hacía en un trabajo que Android podía cortar al cerrarlo. Ahora espera a terminar y, al abrir la app, se recoge lo que quedara (`WatchInbox`).
- **El bisel va por muescas** (`rotaryencoder.lowres`): una muesca es un paso (`Turning`). En lo que no lleva peso movía un peso que no se ve, y cada paso esperaba al disco.
- **La rueda de los números** (`Wheel`) sigue al dedo, corre al lanzarla y frena en un número. Cada paso da el toque de giro del sistema (18; el tope, 20) y un tic; se quitan en Controles.
- **Tacto y sonido en todo** (`Feel`, `Sounds`): botones, serie hecha, cada repetición contada y los tres últimos segundos del descanso. Los sonidos los hace `scripts/build_watch_sounds.py`.
- **El cuerpo de cada ejercicio**, con sus músculos y por su lado, y no el de la rutina. El plan viaja comprimido, que con muchas rutinas rozaba los 100 KB.
- **Las listas ruedan como las de Samsung.** La curva está medida en sus Ajustes (`sizeAt`): la fila se encoge entera y solo al final, apoyada en el lado del centro; ni se estrecha por los lados ni se apaga.
- Un VPN en el PC impedía ver el reloj por la red: al apagarlo apareció.

**El mismo entreno en los dos (LF-705), en el S24 Ultra y el Watch9 del autor**
- **Empezado en uno, aparece en el otro**, también con su app cerrada, con su tiempo y sus series. Completar, decir cuántas más se podían, saltar el descanso, deshacer, terminar y descartar pasan al otro en un
  segundo o dos. Terminado en el reloj, el teléfono celebra a la vez y se guarda una sola vez.
- Cada aparato escribe solo su mitad y junta la del otro (`LiveLedger`). La alternativa, que mandara quien empezó, se descartó: con el teléfono lejos dejaba al reloj sin poder tocar nada.
- **Deshacer va hacia atrás** serie a serie, en el orden en que se hicieron. Antes solo quitaba la última.

**El manejo del reloj, rehecho tras usarlo el autor**
- **Gestos** (`Swiping`): deslizar vuelve en toda la app viendo lo que hay detrás, y en el entreno lleva a los controles; hacia el otro lado está la lista. Dejar pulsado abre los ajustes. El tema tenía apagado
  el gesto del sistema, que solo sabe cerrar la app entera, y no había nada en su lugar.
- **La serie se baja con el dedo:** meta, la última vez, las series una a una y el entreno entero. Arriba el bisel cambia el número; más abajo, mueve la lista. Los números se cambian con el dedo en `Step.Edit`.
- **«Terminar» se mantiene pulsado** y se va llenando (`HoldPill`).
- **El carrusel es el de Samsung**, medido fotograma a fotograma: un arco de radio 520, medallas de 203 y 168 puntos y 0,4 s por muesca. Las tres maneras de ver las rutinas comparten barra, sitio y tamaño.
- **La serie** se ve con el cuerpo al lado o con un número; **las rutinas**, en tarjetas, en carrusel o una por pantalla (`Looks`). Hay favoritas, prearmadas, la semana y los últimos cinco entrenos.

**Contar repeticiones, con grabaciones de verdad**
- No contaba un press inclinado: miraba dos minutos seguidos, y coger las mancuernas tapa las olas de un press. Ahora mira hacia atrás en tramos cada vez más largos. En la simulación pasa de fallar 60 de 60 a 1.
- De 16 grabaciones solo dos tenían movimiento. Aflojar el parecido entre repeticiones no las mejora y dobla los falsos positivos al hablar, así que se quedó estricto: hacen falta cuatro parecidas.

**Todo en release.** Desaparece la variante `prueba`: se prueba lo que se publica, con su nombre. `scripts/armar_release.sh` arma y firma los dos.

**Un fallo que no puede repetirse:** el reloj se soltó de ADB a mitad y su APK acabó instalado encima de la app del teléfono, que comparte paquete y firma. Los datos no se perdieron, pero como el número de versión del
reloj es mayor hubo que subir el del teléfono para volver. Desde ahora se mira el modelo y el APK antes de instalar.

**Una trampa:** en Compose, `lineHeight` no baja del alto natural de Anton (vez y media su tamaño). `Big` mide el texto y se queda con el alto que toca.

**Sin comprobar**
- Contar series con peso. Con `-PkeepsMotion`, el reloj guarda el movimiento de cada una en `Android/data/…/files/motion`, sin sacarlo de él, para afinarlo.
- La Now Bar de Samsung, TalkBack en el reloj y cuánta batería gasta un entreno.

**Por dónde seguir**
1. Contar series con peso y ajustar `RepCounter`.
2. Pulso y zonas (LF-706), widgets (LF-708), burbujas (LF-709) y carátulas (LF-710). Metas por ejercicio (LF-716).
3. Entreno libre y libras en el reloj.
4. Pendiente del autor: qué carátulas se quedan.

Los guiones para probar en el emulador y el plan de muestra están en `Documents/traspaso/artefacto/reloj/pruebas`.

## 28 de diciembre de 2026, segunda tanda · Lo que pide Google para la 1.0, y la rutina que se abría con la anterior

**Hecho**
- **Abrir una rutina enseñaba la anterior (LF-928).** Los detalles comparten ViewModel, y con un solo estado Pierna empezaba siendo Empuje: a mitad del camino cambiaba de color y le daba
  la vuelta al cuerpo. Ahora hay un estado por cosa (`ShownById`), en rutinas, planes, programas y ejercicios. De paso: tras borrar una rutina, el detalle de las demás se quedaba con la borrada.
- **La primera vez, la lista desaparecía y volvía a entrar:** el detalle esperaba a leer la rutina aunque ya la tenía. Todo lo que enseña de entrada va en `RoutineLook`.
- **Parpadeos al entrar y salir deprisa:** cada pieza tenía su propio fundido. Ahora todo sale de un solo movimiento por pantalla (`PosterTravel.away`), y lo que está en las dos se dibuja una vez.
- **El corte del cartel que se veía por debajo de la hoja:** la hoja entraba medio transparente. Ahora sube entera, y sus textos esperan en su sitio a que lleguen los nombres.
- **Normas de Google Play (LF-808):** privacidad y condiciones enlazadas, aviso de salud, y denunciar respuestas de la IA y avisos de un gimnasio (`private.flags`, migración `denuncias_y_borrado`).
  Borrar la cuenta se lleva también los planes compartidos con un código.
- **Ficha y formularios de Play Console** en [`PLAY_CONSOLE.md`](PLAY_CONSOLE.md), con ícono y gráfico en `docs/tienda`. Las tres páginas legales ya están en `schwarckdev.com/lionfitness`.
- **El león en los avisos:** el ícono pequeño de las notificaciones era una mancuerna (`ic_stat_lion`).
- **El widget pequeño de los kilos:** con la letra a tamaño normal, el dibujo pisaba «locomotora». Ahora ocupa solo lo que deja libre el texto.

**Comprobado:** 743 pruebas; en su Galaxy, con vídeo y sobre la versión de tienda, abrir y volver de Empuje y Pierna, dar la vuelta a medio camino y pasar a la ficha de un ejercicio; y la
`release` tal cual en un emulador limpio: primer arranque, recuperar una copia, entrar sin cuenta, una serie con su descanso y su notificación, y las pantallas del acceso.

**Sin comprobar:** crear una cuenta, entrar con Google y recuperar la contraseña en la `release` (le toca al autor), y «Denunciar» en una respuesta de la IA, que pide una clave de verdad: el
servidor sí se probó.

**Decisiones que conviene recordar**
- **Las animaciones de los ejercicios son de Gym visual.** Vienen de `hasaneyldrm/exercises-dataset`, cuya licencia MIT cubre el código y los datos y deja fuera las imágenes. La 1.0 sale sin ellas.
- La cuenta de Play Console es personal y nueva: prueba cerrada con 12 personas y 14 días antes de publicar.
- El registro del teléfono está lleno de «Shader compilation failed» del chip gráfico. Salen también con otras apps y no coinciden con los parpadeos: no era eso.

## 28 de diciembre de 2026 · El acento en todo, y la tarjeta que se abre sin tirón

El autor la probó varios días: «la mayoría de las cosas funcionan muy bien». Esto es lo que pidió después.

**Hecho**
- **Abrir la rutina de hoy (LF-928):** el cartel llegaba y la esquina seguía redonda medio segundo más, y a mitad de camino el cuerpo se veía doble. Ahora la tarjeta y el detalle
  comparten una sola pose que va de una a otra. Medido en su Galaxy con vídeo: de 0,49 s a 0,12.
- **Más piezas que viajan:** la figura y el nombre de cada ejercicio, de la tarjeta a su fila y de la fila a la ficha del ejercicio, y el botón de empezar.
- **El acento en todo (LF-911):** rutinas, widgets, insignias, entreno, personas y fondo pasan a tonos del acento, y las superficies se tiñen un poco.
- **Borde al desplazar:** sombra de color de fábrica, también en pantallas y tarjetas, que antes se desvanecían.
- **Las cifras caen como una pesa (LF-943):** en Aspecto se elige Hierro, Ladeada o sin animación, con una de muestra. Salieron de un artefacto con once versiones.
- **Menos trabajo para la gráfica al cambiar de pantalla (LF-938):** el fondo se queda quieto mientras tanto, el cuerpo va ya dibujado, el cartel no se funde (los dos lados dibujan
  lo mismo) y el panel del detalle, que mide cinco mil píxeles de alto, ya no se funde como una sola imagen. Con una traza: pedir memoria de vídeo pasó de 127 ms a 70 por apertura.
- «1 series» en el Diario, y «Hace 7 días que no toca», que se entendía al revés.

**Comprobado:** 733 pruebas y, en su Galaxy, las secciones en claro y oscuro con amarillo, púrpura y azul, un entreno de prueba (descartado), abrir y volver, y las cifras en Aspecto y en Composición.

**Decisiones que conviene recordar**
- El color de una rutina se guarda como siempre. Lo que cambia es cómo se enseña, así que quitar el acento de todo devuelve cada uno al suyo.
- Con letra blanca encima, un acento claro (amarillo, cian) solo puede salir en tonos oscuros. El vivo queda para los botones.
- **La línea de base de una pieza que se mueve se mide donde va**, no donde acaba: las comas se quedaban arriba. Se da medida aparte (`FallingFigure`).
- A 120 Hz, abrir y volver tienen aún un 10 % de fotogramas por encima de 30 ms, igual que antes: es montar la pantalla nueva y fundir las dos enteras.
- El autor movió la carpeta `traspaso` a sus Documentos: ahí está la llave de los APK de prueba.

## 25 de diciembre de 2026, tercera tanda · Probada en el teléfono del autor

**Hecho en su Galaxy, con la versión de tienda y seis meses de datos en una copia aparte:** actualizar sin perder nada, un entreno con ruedas, descanso, reloj grande en el banco,
notificación en vivo con sus botones, cerrar la app a la fuerza y volver, el récord, el resumen, abrir el lector de QR, la pegatina NFC y pedir el permiso de Health Connect.

**Salió y se arregló**
- **En silencio, el final del descanso no vibraba (LF-103):** iba como un aviso, y Android los calla. Ahora va como una alarma, con su propio interruptor en Avisos.
- **La serie siguiente empezaba en blanco (LF-100)** en un entreno libre o en un ejercicio nuevo: parte de lo que se acaba de hacer (`carriedFrom`). El plan y la última vez mandan.
- **El resumen cortaba «Como 3 motos deportivas» (LF-116):** los dibujos se quedan con el alto que dejan las cifras.
- La notificación del descanso no cabía en una línea: el nombre va sin el aparato, salvo que haya otro ejercicio igual.
- Con pocos entrenos: el cuerpo cortado en la tarjeta de Músculos y media tarjeta de Fuerza vacía.
- Los títulos de dos líneas se reparten, para no dejar una palabra sola.

**Fluidez en ese teléfono, a 60 Hz:** entre el 0 y el 5 % de fotogramas tarde al deslizar Inicio, Progreso, Entrenos, Cuerpo y Ejercicios recién abierta la app. Lo más pesado es entrar en el descanso: del 12 al 15 %.

**Comprobado:** 725 pruebas. En el teléfono, ya con el arreglo: en silencio y desde el escritorio, Android registra la vibración del descanso como alarma y la da entera.

**Sin comprobar:** el sonido con música, escanear un QR y grabar una pegatina de verdad, Health Connect con permiso, la pantalla bloqueada y todo lo que pide otra persona.

**Para probar en el emulador con su pantalla:** `wm size 1440x3120`, `wm density 560` y letra a 0,9. Ahí salieron los cortes que en el Pixel no se ven.

## 25 de diciembre de 2026, segunda tanda · Preparar la publicación, retos en grupo y un enlace para otra IA

**Hecho**
- **Informes de fallos (LF-801):** si la app se cierra sola o se queda parada, al volver a Inicio ofrece enviar el informe por correo, y enseña antes lo que lleva: versión, teléfono y
  punto del código. Sin los mensajes de los errores, que podrían llevar dentro una nota.
- **Publicar (LF-801):** la versión de tienda se firma con su propia llave y, sin ella, sale sin firmar. El número de versión es el de cambios guardados.
- **Licencias (LF-803):** página con los datos, las letras y las librerías. Free Exercise DB y OpenPowerlifting son de dominio público, comprobado en su origen. Fuera la letra One UI Sans,
  que es de Samsung: en su lugar, la del teléfono.
- **Retos en grupo (LF-605):** con los amigos o los de un gimnasio, en días, peso o tiempo; gana quien más o se junta entre todos.
- **Un enlace para otra IA (LF-507):** servidor MCP en Supabase, de solo lectura.
- **Accesibilidad (LF-804):** 25 pantallas revisadas con el árbol que lee TalkBack.
- Fuera del repositorio el registro de un teléfono, y los `.logcat` ya no se pueden subir.

**Decisiones que conviene recordar**
- **Las animaciones de los ejercicios no se publican** hasta tener permiso: las condiciones de ExerciseDB prohíben guardarlas. `EXERCISE_GIFS` las quita de la versión de tienda y deja las de
  la prueba. Sin ellas, la ficha enseña la figura en cartel.
- En un reto cada teléfono cuenta su número: el servidor no ve los entrenos y no puede comprobarlo. Es entre amigos.
- La clave del enlace para la IA va en la dirección, porque así se pega sin más en cualquier programa. En el servidor queda solo su huella. Cuando haya una web se puede pasar a OAuth.
- Las pruebas corren también con el ordenador en inglés: GitHub lo está, y una fallaba solo allí.

**Comprobado:** 718 pruebas. En el servidor, los retos y el enlace haciendo trampas (otra persona, sin cuenta, bloqueada, clave falsa). En el emulador, lo que se ve.

**Sin comprobar:** los retos entre personas de verdad, el enlace desde Claude o ChatGPT (hace falta la nube activa), y nada de esto en un teléfono.

**Lo que necesita al autor:** la llave de subida y el permiso de las animaciones, o prescindir de ellas.

**Limpieza (LF-805):** fuera de las dos ramas lo que no es de la app. El historial no se ha reescrito: ahí siguen.

## 25 de diciembre de 2026 · Una figura para cada ejercicio, y Comunidad más completa

**Hecho**
- **Una figura para cada ejercicio (LF-922):** 672, y los 1.300 nombres del servidor más los propios tienen la suya en los dos idiomas. Se dibujan con un esqueleto articulado
  (`scripts/figuras`), siempre con la cabeza entera, y salen en la lista de ejercicios, en su ficha y donde ya salían.
- **Iconos sin puntas:** los 95 de `UiIcons` con las esquinas redondeadas, y Play, el rayo, la estrella, el corazón y el lápiz, redibujados.
- Fuera del repositorio los iconos de Samsung y lo que ya nadie usaba (LF-803).
- **Comunidad (LF-605):** la semana entre amigos, «Me apunto» en los eventos del gimnasio, insignias publicadas, ver solo un lado del feed, tirar para actualizar y avisos de lo que
  contestan. En la **manada (LF-609)** se ruge para animar.
- El borde de abajo se difumina también donde no hay isla.

**Se encontró en el emulador, con logcat, y se arregló**
- Abrir un entreno del final de la lista la desplazaba sin que el encabezado se enterara, y quedaba montado sobre el calendario (`rememberListHold`).
- «Hace 12 minutos» salía en el idioma del teléfono y no en el de la app, y los porcentajes en inglés llevaban espacio.
- Al cambiar de idioma, Ejercicios se abría a media lista.
- Tres filas que se deslizan de lado se cortaban antes del borde de la pantalla.

- Con un entreno en marcha se llamaba al reloj cada segundo aunque no hubiera ninguno con la app. Ahora solo si lo hay (`CAPABILITY_WATCH`): **la app del reloj tiene que decir ese nombre
  en su `wear.xml`** (LF-701).

**Comprobado:** 707 pruebas. En el emulador (Android 17), las pantallas principales en claro, oscuro, inglés, letra grande y en horizontal; los avisos de Comunidad y el rugido, con un
compañero simulado por el servidor de verdad.

**Medido en el emulador (60 Hz, R8 y perfil base):** abrir en frío, de 1,2 a 1,9 s con Inicio ya con datos (Ajustes de Android, 0,9 s). Al deslizar una lista por primera vez recién
abierta la app, uno de cada cuatro fotogramas llega tarde, igual en Ejercicios que en Diario; ya en caliente, de un 5 a un 15 %. Entrenando y quieto dibuja 2 fotogramas por segundo. Al
girar y cambiar de sección no queda nada en memoria. Sin caídas ni errores de la app en el registro. **Falta medirlo en el teléfono**: el emulador no dice cuánto se nota.

**Decisiones que conviene recordar**
- El nombre de un ejercicio se busca en un índice ya hecho (`figures.bin`, solo huellas de los nombres) y, si es nuevo, con las reglas de `ExerciseFigures.kt`.
- La semana entre amigos solo cuenta lo que cada quien publicó. Lo que no contó no se sabe.
- El feed se mira lleno con datos inventados en un APK aparte que no se guarda: en la app no hay datos de ejemplo.

**Sin comprobar**
- En un teléfono, nada de esta tanda: se hizo todo en el emulador.
- El rugido de la manada entre dos teléfonos de verdad y «Me apunto» con una cuenta de verdad (en el servidor sí se probó).
- Lo de la sesión anterior que tiene que hacer el autor: QR y pegatina reales, Health Connect y el entrenador con una clave.

**Por dónde seguir:** igual que abajo. Primero, la pausa.

## 24 de diciembre de 2026 · Todo lo que faltaba antes del reloj

**Hecho**
- **Comunidad es un feed (LF-605):** arriba, en widgets, el gimnasio, la manada, los amigos y pasar una rutina; debajo, lo que cuentan los amigos y el gimnasio. Se publica
  un texto, el último entreno, un récord o una rutina, también desde el resumen y el detalle de un entreno; se ruge, se comenta, se denuncia y se bloquea.
- **Llevar un gimnasio (LF-607)** salió de Comunidad: está en Ajustes › Comunidad, con cómo te ven, los amigos y los bloqueados.
- **Manada (LF-609):** sala con QR o código, sin cuenta, por Supabase Realtime (`PackChannel`) y no por Cloudflare.
- **Health Connect (LF-504), pegatinas NFC (LF-308), entrada y salida (LF-424), competidores (LF-419), funciones que se apagan (LF-924) y entrenador con IA (LF-506).**
- **Iconos propios** de Herramientas, Discos, Comunidad, Gimnasio y el rugido, en la rejilla de la casa.
- Los enlaces de rutina, sala, gimnasio, amigo, ejercicio y puerta se atienden también con la app cerrada.

**Decisiones que conviene recordar**
- **Nada se publica solo**, y no hay publicaciones para todo el mundo: o los amigos, o un gimnasio. Tampoco hay buscador de personas.
- Un entreno publicado lleva sus músculos **por nombre**: un teléfono con otra versión entiende los que conozca y se salta el resto.
- **R8 se llevaba los registradores de ML Kit** y el lector de QR no abría en la versión de tienda. La regla está en `proguard-rules.pro`: no se quita.
- Un aviso no se veía si había una hoja abierta: ahora van encima (`SheetToasts`).

**Comprobado**
- 698 pruebas. Contra el servidor de verdad, los permisos de Comunidad haciendo trampas (otra persona, sin cuenta, bloqueada) y `PackServerTest` (solo corre con `LION_PACK=1`).
- En un S24 Ultra con R8: Comunidad entera, Ajustes › Comunidad, la administración del gimnasio y la manada (con un compañero simulado), en claro y en inglés; la puerta, el Diario,
  las funciones, los competidores sin peso y la hoja del entrenador.

**Sin comprobar**
- Escanear un QR y grabar una pegatina de verdad, Health Connect con el permiso dado, y el entrenador con una clave de verdad: lo tiene que hacer el autor.
- La manada y el feed entre dos personas de verdad. El aviso del gimnasio sonando.
- El correo para recuperar la contraseña necesita un SMTP propio.

**Por dónde seguir**
1. **Pausa** para que se pruebe todo en el teléfono.
2. Preparar la publicación (LF-801 a LF-805), la suscripción (LF-606, con la Play Console) y el servidor MCP (LF-507).
3. Después, el reloj (LF-701).

## 24 de diciembre de 2026, la fluidez y la base de la nube (decimoctava tanda)

**Qué pasó:** se midió en un S24 Ultra lo que se había añadido (la apertura, los widgets y su hoja) y se arregló lo que iba a tirones. Se dibujó en el lienzo el onboarding nuevo,
con Inicio recién estrenado y los widgets vacíos. Se escribió la fase 1 ([`FASE_1.md`](FASE_1.md)) y se programó su primera pieza: la base de datos apunta sola lo que falta por subir.

**Lo medido, a 120 Hz y con el teléfono caliente (40 a 44 °C):**

| | Antes | Ahora |
|---|---|---|
| Apertura: fotogramas perdidos | 6 a 9 | 1 o 2 |
| Apertura: abrir en frío | 608 a 758 ms | 433 a 545 ms |
| Hoja de un widget, abrir y cerrar tres veces: perdidos | hasta 15 | 0 o 1 |
| Hoja abierta y quieta, 4 segundos: fotogramas dibujados | 264 | 0 |
| Inicio, al desplazar: fotogramas lentos | 9 a 10 % | 2 a 7 % |

La primera vez que se abre la hoja recién instalada la app aún se pierden unos 9: Android todavía no la ha preparado.

**Decisiones que conviene recordar**

- **Quien apunta los cambios es la base de datos**, con disparadores, y no cada pantalla. Dentro de un disparador no vale «OR REPLACE»: manda la regla de conflictos de quien lo
  despierta, y Room corrige con «UPDATE OR ABORT». Por eso borra y vuelve a poner. Hay prueba que falla si se cambia.
- **No se apunta si algo se borró**: se mira al subir. Así da igual en qué orden caigan las cosas al borrar en cascada.
- Un entrenamiento con un ejercicio que esta versión no trae **no se guarda a medias**: espera a que se actualice la app.
- Recuperar una copia deja pendiente de subir lo que trajo y lo que quitó, pero no se trae la lista de pendientes de la copia.

**Comprobado:** 586 pruebas. La actualización de la base de datos (27 a 28) con seis meses de datos, en el emulador y en el teléfono.

**Sin comprobar:** todo lo del servidor. El SQL de `supabase/propuesta` no se ha ejecutado en ningún sitio, y nada sube ni baja todavía. La fluidez en un teléfono modesto.

**Por dónde seguir:** lo que se decida del onboarding (LF-942). Para el servidor hace falta permiso y un sitio donde probarlo.

## 24 de diciembre de 2026, los widgets y sus variantes (decimoséptima tanda)

**Qué pasó:** gustaron todos los widgets del lienzo, así que en vez de elegir uno de cada se puede elegir en la app: al mantener pulsado, además del tamaño, la variante
(LF-941). Y la animación de apertura se puede quitar en Ajustes › Aspecto (LF-940).

**Decisiones que conviene recordar**

- **Al mantener pulsado sale una hoja, no una barra** (`BlockSheet`). Enseña cómo queda, el tamaño y las variantes en pequeño con los datos de la persona. Sigue abierta al elegir.
- La variante se guarda detrás del tamaño (`HomeRun:half:Flame`), una por tamaño como mucho. Lo guardado antes se lee igual y las de fábrica no se apuntan, para que un cambio
  de fábrica llegue a quien no eligió.
- Si dos variantes se verían iguales ahora mismo (un consejo que no es de un músculo), la hoja no las ofrece: `varies` en `BlockGrid`.
- Diez bloques nuevos en Inicio, puestos de fábrica, y cinco de ellos en Progreso, que esperan en «Personalizar». Los que no tienen nada que contar no salen.
- «Desde la última vez» dice cuántos días lleva cada músculo sin trabajar. **No dice «recuperado»**: eso no se puede saber con lo que se apunta.
- «Contra la semana pasada» compara con lo que se llevaba a estas alturas, no con la semana entera; la entera se ve más clara detrás.
- La fecha del próximo número redondo sale de lo que se ha subido en los últimos meses y se dice como aproximada; sin subida, no hay fecha.
- «Para ti» lleva a una rutina para ese músculo. No promete añadir series a la próxima: eso todavía no existe.

**Comprobado en el emulador (Pixel 10 Pro XL), con seis meses de datos:** todos en los tres tamaños y con sus variantes; en claro, oscuro, español, inglés y con la letra grande;
Inicio sin datos; la hoja, «Personalizar» y el interruptor de la animación. 564 pruebas.

**Sin comprobar:** la fluidez en un teléfono, de la apertura y de Inicio con todos los widgets.

**Por dónde seguir:** probarlo en el teléfono de la persona, preguntando antes.

## 24 de diciembre de 2026, la apertura con el logo (decimosexta tanda)

**Qué pasó:** se eligió quedarse con el logo de ahora y llevar a la app la apertura del artefacto (LF-940).

**Decisiones que conviene recordar**

- La pantalla de carga de Android pasa a ser el ícono crecido, igual en claro y en oscuro: de ahí arranca la animación. Medido fotograma a fotograma, el relevo no se nota.
- La animación espera a que Inicio esté montado. En el emulador, desde que se toca el ícono, la app está lista hacia los 850 a 1.100 ms y esa espera ya existía: antes se
  veía un ícono sobre negro. La apertura corta añade después medio segundo hasta que empieza a verse Inicio.
- Se decide en `openingFor`: solo desde el ícono, sin entreno a medias y con las animaciones puestas.
- Los íconos de las barras del sistema tienen un solo dueño (`SystemBars`). Al quitar la pantalla de carga, Android los ponía según el tema del teléfono aunque el de la
  app fuera otro.

**Comprobado en el emulador (Pixel 10 Pro XL):** las dos versiones, en claro y en oscuro; tocar para apurarla; entrar por un acceso; volver con un entreno a medias; y con las
animaciones quitadas. 551 pruebas.

**Sin comprobar:** su fluidez en un teléfono. Las pruebas en el de la persona quedan para el final, preguntando antes.

**Los widgets (LF-941):** los pequeños repetían «título, número y rayas» y se veían básicos. En el lienzo quedaron corregidos los que ya hay (W1), otras maneras de los más
flojos (W2) y diez nuevos en sus tres tamaños (W3), todos con datos que la app ya guarda; I10 e I11 enseñan Inicio lleno con ellos. Gustaron como estaban la actividad entera y
el equilibrio pequeño y grande.

**Por dónde seguir:** llevar al código los widgets que se elijan en el lienzo. Después, probarlo todo en el teléfono de la persona, preguntando antes.

## 24 de diciembre de 2026, la app entera como la usaría alguien (decimoquinta tanda)

**Qué pasó:** con seis meses de datos en el teléfono, se recorrió todo: entrenar dos veces de principio a fin, crear una rutina, una semanal y un programa y llevarlos
a cabo, medidas, fotos, diario, herramientas, compartir y ajustes. Lo que salió se arregló en el momento.

**Fallos que importaban**

- **La notificación marcaba la serie de otro ejercicio.** Si se abría uno fuera de orden (la máquina ocupada), «Serie hecha» seguía yendo al que tocaba en la lista, y
  al salir de la pantalla se olvidaba el elegido. Lo elegido solo lo sabía la pantalla; ahora vive en el entreno (`openId`), se guarda con el borrador y hay una sola
  cuenta de lo que toca (`ActiveWorkoutState.next`) para la pantalla, el descanso y la notificación. Pruebas en `WorkoutOrderTest` y `ActiveWorkoutRulesTest`.
- **«Dejar para el final»** en un ejercicio con series hechas volvía a proponerlo en la notificación.
- **«Gemini Intelligence» en la notificación** era culpa nuestra: el extra `android.ongoingActivityNoti.automation`, que abre el chip en un Samsung, hace que el
  sistema firme con ese nombre. Ahora es un interruptor, apagado de fábrica, que lo dice. Las otras puertas: estar en la lista de Samsung o el ajuste «Notificaciones en
  tiempo real» de Opciones para desarrolladores. Conceder `POST_PROMOTED_NOTIFICATIONS` no basta. LiveBridge lo logra haciéndose pasar por el paquete de otra app: no se copia.
- **Bordes negros al abrir**: las tarjetas entraban transparentes y una capa así se recorta a su tamaño (`airy`); además la pantalla de carga se quitaba antes de tiempo.
- **Las hojas quedaban detrás del teclado**: con el Compose de diciembre de 2026, la hoja de Material ya no sube sola.

**Hecho además**

- La notificación cambia de forma con cada momento (`LivePlan`): músculo con las series que faltan, y al descansar, el descanso que se llena.
- Al entrenar, un solo material en toda la pantalla y en sus hojas, y la pastilla de series del alto de su botón.
- La configuración entera se exporta en Administración y puede ser la de fábrica (`assets/factory.json`).
- La rutina en marcha se dice en todas partes: su botón es «Seguir entrenando» y la pastilla flotante lleva su color, en vez de azul siempre.
- Opacidades con nombre (`LionVeil`), y los tiempos del deslizador, la rueda de espera y el récord, a los tokens.
- Los minutos se redondean igual en todas las pantallas; crear un ejercicio abre su ficha; lo que nace arriba de una lista se ve.

**Comprobado:** las cifras se recalcularon aparte desde la base de datos (semanas, mes, racha, fuerza, récords, resúmenes, IMC, grasa y proporciones) y coinciden todas. En
el registro del teléfono, ningún cierre ni error de la app.

**Fluidez, con la versión de tienda en el S24 Ultra a 120 Hz:** 4 cuadros perdidos de 4.323 entre Inicio, Progreso, Entrenos, Cuerpo y cambiar de pestaña. La mitad de los
cuadros, en 8 a 13 ms; la tarjeta gráfica, en 5.

**Sin comprobar:** el chip con el ajuste de desarrollador de Samsung y la pantalla de bloqueo. Hay dos avisos de «A resource failed to call close» al cargar imágenes, de la librería.

**Por dónde seguir:** la configuración que la persona exporte desde Administración va en `app/src/main/assets/factory.json`. La animación de apertura y las nueve versiones del
logo están en un artefacto, a la espera de que elija (buzón de `MAESTRO.md`). Quedan unas 190 medidas sueltas en `dp`, casi todas trazos y dibujos.

## 24 de diciembre de 2026, con el teléfono delante (decimocuarta tanda)

**Qué pasó:** la primera tanda probada en un teléfono de verdad (Galaxy S24 Ultra, Android 17, 1440 puntos de ancho, 120 Hz), con una copia de la app aparte de la
de la persona. Varios fallos solo existían ahí: el lienzo de compartir era pequeño porque la pantalla tiene más puntos que la imagen, y los saltos se veían a 120 Hz.

**Fluidez**

- Lo que pesaba era la tarjeta gráfica: desenfoques unos dentro de otros, el fondo a tamaño entero y sin parar, y los cuerpos vueltos a trazar en cada
  fotograma. El fondo va a un tercio y a 30 fotogramas, cada pieza desenfoca una vez y lo que cuesta se guarda pintado (`drawnOnce`).
- El APK se compila como para Play Store: R8 en código y recursos, perfil base y sacado del AAB.
- **Cambios de pantalla**: la animación corría mientras se montaba la pantalla nueva. Ahora se monta primero (`rememberScreenTurn`).
- **Abrir una rutina**: la lista daba un salto. `SharedTransitionLayout` mide todo dos veces, una de ellas como va a quedar, y las animaciones de fábrica
  (`AnimatedVisibility`, `AnimatedContent`) dan altos distintos en cada una. Quien cambie de alto dentro de una lista tiene que leer un solo valor al medir.
  Y lo que se le pide a una lista en cada fotograma va **dentro** de `withFrameNanos`: después, lo gasta una medida intermedia. Lo vigila `ListHoldTest`.
- **Un gesto fuerte volvía a la misma página**: el deslizador hacía caso a su propio aviso. Lo vigila `PagingTest`.
- El mazo de Inicio cerraba la app al barajarlo deprisa (`HomeDeckTest`).

**Hecho además**

- Notificación en vivo en cinco formas, para elegir (LF-102). Menú de la barra que se arma (LF-937). Todo widget en tres tamaños y siete más (LF-936). Cinco
  widgets más en el teléfono (LF-702). «Tu año» cuando se quiera (LF-433). Detalle de ejercicio completo (LF-309). Discos a mano (LF-114). Ruedas con inercia,
  series en su píldora y encabezado de Ejercicios que se recoge. El calendario de programas se mira por semanas si son cortos.
- **El chip de la notificación en un Samsung**: Android la marcaba como promovida (`PROMOTED_ONGOING` en `dumpsys notification`) y aun así One UI no la sacaba arriba, porque
  lleva su propia lista de apps. La abre el extra `android.ongoingActivityNoti.automation` (pero la firma como «Gemini Intelligence»: ver la tanda siguiente). Lo cuentan
  [tigerduck-app-android 126](https://github.com/tigerduck-app/tigerduck-app-android/pull/126) y [tafra 364](https://github.com/UsefGamal/tafra/pull/364). `canPostPromotedNotifications()`
  no sirve para saber si se verá.
- **Semanales**: guardar un plan o un programa eran muchas escrituras sueltas; ahora es una transacción. El editor dejaba poner dos rutinas en un día aunque el
  resto de la app solo cuenta la primera: ahora la nueva ocupa su sitio, y llevar una sobre otra las cambia.
- Escribir 99.999.999 kg era posible: las cifras tienen tope (`fitsFigure`) y un margen al revés se ordena solo.

**Recorrido en el teléfono, como lo haría alguien:** crear una rutina, una semanal y un programa de dos semanas; arrastrar donde no se puede; entrenar, descansar y
seguir; compartir; buscar; y cada pestaña.

## 24 de diciembre de 2026, en el computador (decimotercera tanda)

**Qué pasó:** al probar el APK, Inicio parecía sin tocar y Progreso no se parecía al lienzo. El APK era el correcto: **todo se había diseñado y fotografiado
con un plan y 39 entrenos**, y con la app vacía o casi vacía salía el diseño viejo. Desde ahora cada pantalla se mira en tres estados: recién
instalada, con dos entrenos y sin plan, y con seis meses.

**Hecho**

- Inicio sin plan: la semana con lo hecho y cartas como las de un plan (lo que conviene, las propias por la que más espera, y las prearmadas si no hay ninguna).
  El orden y los tamaños de fábrica son los de I5. Los ejercicios de la carta del día no salían nunca: `RoomForMarks` pedía más alto del que hay.
- Progreso: listas en píldoras, la curva sin valles por una semana de descarga, «Más que un tanque» en vez de contar excavadoras, y con un solo entreno
  se dice de dónde se parte en lugar de una raya.
- Entrenos: vuelve el encabezado que se transforma, con lo de cada día; el buscador va fijo bajo la barra (dentro de la lista quedaba tapado).
- Los globos (`LionHint`) flotan: miden cero y se dibujan por encima.
- El ícono de compartir es una bandeja con una flecha. Nueve íconos salían cortados por su borde; lo vigila `UiIconsTest`.
- Inicio hacía sus cuentas en el hilo de la pantalla.

- Los carteles de Diario, Fotos, Comunidad, Comparar, Papelera y Compartir llenaban la pantalla y se llevaban el botón fuera. Ahora comparten `EmptyPage`
  y lo vigila `EmptyTest`.
- Composición vacía va en cartel, y sus tarjetas dicen qué falta y llevan a ponerlo, en vez de una raya.
- **Se perdía un entreno.** Si Android cerraba la app con la pantalla de entrenar abierta, al volver esa pantalla empezaba uno libre antes de que se
  leyera el que quedó a medias, y lo pisaba. Venía de antes de esta tanda. Ahora `startWorkout` y `startFromPreviousSession` lo leen primero, con dos pruebas en
  `ActiveWorkoutRulesTest`; una fallaba antes del arreglo.
- Con el entreno a la vista, «Anotar peso» del ícono y el widget de la semana no hacían nada (`Screen.lets`).
- El reloj grande del descanso espera siete segundos: antes tapaba la pregunta de cuántas quedaban.

**Comprobado en un Pixel 10 Pro XL emulado con Android 17:** los dos widgets en el lanzador del sistema y su botón «Entrenar», el aviso de récord, el reloj
grande, los globos, y los tres estados. En oscuro, con pocos datos; con la letra al 130 %, Inicio y Progreso; en inglés, la app vacía.

También el menú del ícono, y el entreno a medias tras cerrar el proceso tres veces seguidas.

**Sin comprobar:** las vibraciones y el recordatorio a su hora.

**Por dónde seguir:** el resto del catálogo de pantallas en los tres estados.

## 23 de diciembre de 2026, en el computador (duodécima tanda)

**Hecho: las diez ideas del buzón, aprobadas todas**

- Al entrenar: calentamiento calculado (LF-118), descanso que se ajusta a las repeticiones que quedaban (LF-119), la marca a la vista antes de la
  serie (LF-120), reloj a pantalla entera con el teléfono quieto (LF-121) y vibraciones propias, con un récord que ruge (LF-927).
- La tarjeta de una rutina se convierte en su cartel, y vuelve (LF-928).
- «Tu año» en páginas que se comparten (LF-433) y el resumen de la semana los domingos (LF-432).
- Widgets en la pantalla de inicio del teléfono (LF-702) y accesos al mantener pulsado el ícono (LF-929).
- La tanda once ya compila y pasa las pruebas. De ella se vieron además, en oscuro, Perfil, Ajustes, la recomendada, Entrenos y el editor de compartir.

**Comprobado:** la suite entera (480 pruebas); el recorrido completo de la app en claro (472 pantallas, ninguna rota); lo nuevo, además, en oscuro, en inglés y en
un teléfono pequeño con la letra grande. Los dos widgets se pusieron en el lanzador simulado de Robolectric y los tres accesos salen en su orden.

**Lo que salió al mirar y al probar**

- «Tu año» no pasaba sola de página: la animación cancelaba el efecto que la lanzaba. Lo cazó `YearStoryTest`.
- Un gesto (`pointerInput`) se queda con la primera composición: la página en la que se está se pregunta al momento, no se guarda fuera.
- En pantallas bajas las cifras gigantes se comían el dibujo y partían palabras: ahora su tamaño depende del alto y de la palabra más larga.
- `weekStreak` vivía dentro de una pantalla; pasó a `domain/logic`, que el widget también la usa.

**Decisiones que conviene recordar**

- Los widgets del teléfono son imágenes (`PhoneArt`) y no traen dependencias nuevas. El nombre de sus dos clases no se cambia: el teléfono lo guarda.
- Se renuevan con la app abierta, a medianoche sin despertar al teléfono y cuando este lo pide. `updatePeriodMillis` es solo una red.
- Tocar «Entrenar» en un widget con un entreno a medias lleva a ese: nunca se pierde uno.
- «Tu año» pide ocho entrenos. El resumen del domingo sale también el lunes, y al cerrarlo no vuelve (`seenHints`, clave `recap_<lunes>`).

**Sin comprobar**

- El recorrido completo no se repitió entero en oscuro.
- Nada de esto se ha usado en un teléfono de verdad: las vibraciones, el acelerómetro en un banco, los widgets y accesos en un lanzador real, y el
  recordatorio de los días de entreno.
- El resumen del domingo se vio en una prueba, no en la app: solo sale domingo y lunes.

**Por dónde seguir**

1. Usar el APK unos días y anotar lo que moleste.
2. Kilos o libras (LF-109).

## 23 de diciembre de 2026, en el computador (undécima tanda)

**Hecho y compilado**

- Compartir arreglado (LF-428), íconos en toda la app (LF-922), crear tocando el cuerpo (LF-217), Entrenos con calendario de calor (LF-429), widgets en tres tamaños (LF-426), Progreso deslizable con todo el historial (LF-427) y Retos (LF-431).
- La recomendada en cartel (LF-222): compila; sus pruebas dieron dos fallos que se corrigieron después, sin volver a pasarlas.

**Escrito sin compilar** (compilado y probado en la duodécima), porque la persona estaba jugando y pidió dejar la compilación completa para el final

- Perfil, Ajustes con buscador y páginas, Aspecto, Novedades, recordatorio de los días de entreno y menos animaciones (LF-925); avisos propios en toda la app (LF-919).
- La comparación tablero a tablero con «0. Esta ronda»: al entrenar, nombres cortos sobre el cuerpo, la tarjeta del ejercicio con su cuadro, «Lunes 14» en vez de «Anterior», las caras sin color hasta elegir y foto al terminar; en Inicio, los accesos en una píldora y «Personalizar» con el tamaño a un toque.
- Las gráficas de los widgets se dibujan solas la primera vez (`rememberReveal`), y las piezas nuevas están en el catálogo.

**Decisiones que conviene recordar**

- La foto del perfil vive en `AvatarStore`, manda sobre la de la cuenta y no se sube ni va a la copia de Google.
- El recordatorio no exige la hora exacta: así no hay que pedir otro permiso. Pide el de notificaciones al encenderlo, no antes.
- `shortName` quita con qué se hace el ejercicio; si dos quedan iguales, van enteros.
- Lo que ya se vio de una novedad se guarda con los globos (`seenHints`). Quien empieza de cero no ve ninguna.

**Sin comprobar**

- Todo lo escrito sin compilar: puede no compilar a la primera. Se revisaron a mano las importaciones y, con un guion, las reglas de `ProjectRulesTest`.
- Capturas de la recomendada, Perfil y Ajustes; y de toda la tanda en inglés y en teléfono pequeño con letra grande.
- El recordatorio en un teléfono de verdad: que suene, que sobreviva a reiniciar y que calle los días libres.

**Por dónde seguir**

1. Que se aprueben o descarten las ideas del buzón de `MAESTRO.md`.
2. Compilar, pasar la suite entera, capturas en claro, oscuro, inglés y teléfono pequeño, y APK de prueba.

## 23 de diciembre de 2026, en el computador (décima tanda)

**Hecho**

- **La tercera ronda del lienzo, en la app**: el color de cada rutina (LF-221), Rutinas (LF-218), su detalle (LF-219), Semanales y Programas (LF-220), Entrenar (LF-117) e Inicio a elegir (LF-430).
- **La base de datos pasa a la versión 27**: una columna, el color propio de una rutina. Con su migración, su prueba y la de restaurar una copia antigua.
- **Reglas nuevas, todas con prueba**: `ReadyRoutines` (doce prearmadas), `ProgramTimeline` (el calendario), `WeekAfter` (cómo queda la semana), `WorkoutOrder.move`, `HomeTop`, y `shortOf` y `kilosOf` para los planes.
- Son 414 pruebas. Todo se capturó en claro y oscuro; Inicio, Rutinas, Programas y Entrenar, también en un teléfono de 360 × 640 con la letra al 130 %, y buena parte en inglés.

**Decisiones que conviene recordar**

- El color de una rutina se lee siempre con `routine.color` o `routineColor(own, kind)`. `kind.color` es el de fábrica: usarlo suelto se salta lo que eligió la persona.
- «Te conviene» no sale sin entrenos hechos, ni cuando no falta nada: sin datos de la persona no se le puede decir que algo le conviene. Las prearmadas van sin peso en lo que nunca hizo.
- El calendario de Programas solo enseña los que se han empezado alguna vez: los demás no tienen fecha.
- En un teléfono bajo, Entrenar deja fuera la pastilla de los ejercicios y «Todo el entreno»: mandan el nombre, las series y el reloj. Se llega deslizando o tocando el nombre.
- El póster de Inicio lleva escrito el saludo, no la barra: así se va con él al desplazar.
- OneDrive bloquea a veces un archivo justo al escribirlo. Si un guion falla con «Invalid argument», se repite.

**Sin comprobar**

- Nada en un teléfono de verdad. Sobre todo: mover un ejercicio manteniéndolo, arrastrar el asa de la tarjeta, deslizar entre el cartel y todo el entreno sin que se crucen las ruedas del peso, y deslizar las cartas de Inicio.
- TalkBack en las piezas nuevas: llevan sus textos, pero nadie las ha oído.
- El detalle de una rutina tocando el cuerpo, en inglés.

**Por dónde seguir**

1. Corregir lo que salga al usarlo.
2. La recomendada entera en cartel (LF-222), ya dibujada como R15.
3. Elegir widgets, Crear, Entrenos y Progreso en el lienzo.

## 23 de diciembre de 2026, en el computador (novena tanda)

**Hecho**

- **Compartir como una historia** (LF-428): el lienzo a pantalla entera; las piezas se tocan o se arrastran desde la hoja, se mueven, se agrandan y se giran con dos dedos y se tiran a la papelera. Texto con tres letras, figuras, fotos, fondos, tres carteles, cinco formatos y deshacer.
- **Trece vehículos dibujados** para comparar lo levantado, también en el resumen del entreno.
- Corregido lo que salió al probar el APK: los desplegables de los botones partidos salen bajo su flecha, la sombra de las series al entrenar ya no se corta, y las tarjetas de Rutinas, Semanales y Programas responden enteras, no solo por el título.
- **Tercera ronda del lienzo**, página «0. Esta ronda»: 27 pantallas con lo que se pidió, casi todas ya elegidas (LF-117, LF-218 a LF-221, LF-430).
- Son 392 pruebas. Compartir se capturó en claro y oscuro, y el lienzo, la hoja de piezas y escribir, también en un teléfono de 360 × 640 con la letra al 130 %.

**Decisiones que conviene recordar**

- La hoja de piezas está en la misma ventana que el lienzo, no es una `LionSheet`: si no, el arrastre se cortaría al pasar de una ventana a otra.
- Lo que se escribe y las fotos valen para esa vez; lo demás (piezas, sitio, fondo y formato) se recuerda por tema. Un diseño guardado con el editor viejo vuelve al cartel de fábrica.
- Al cambiar de formato solo se recoloca lo que nadie movió.

**Sin comprobar**

- Los gestos con dedos de verdad: arrastrar desde la hoja, pellizcar y girar, y la papelera. Hay pruebas, pero de toques simulados.
- Elegir una foto y guardar en la galería, en un teléfono.
- Compartir en inglés, salvo la hoja de piezas; elegir una pieza y comparar, en un teléfono pequeño; y TalkBack.

**Por dónde seguir**

1. Corregir lo que salga al usar compartir y entrenar de verdad.
2. Programar la tercera ronda. Buen orden: el color de cada rutina (cambia la base de datos y lo usa todo), Rutinas y su detalle, Semanales y Programas, Entrenar e Inicio.

## 23 de diciembre de 2026, en el computador (octava tanda)

**Hecho**

- El rediseño elegido, «la mezcla»: **listas en píldoras y detalle y entrenar en cartel** (LF-216, LF-116).
- **Cada rutina tiene su color** según lo que más trabaja (`RoutineKind`): empuje, tirón, pierna, abdomen, cuerpo entero. Sale de sus series, no se elige.
- **Rutinas** empieza por lo que toca y cuándo. **Semanales** dice qué va cada día. **Programas** enseña sus semanas en una rejilla.
- **La semana se revisa** (`PlanReview`): qué músculos llegan a la meta, qué añadir y en qué día, y avisos con su fuente. Lo propuesto se añade con un toque y se deshace.
- **Entrenar**: ruedas para el peso y las repeticiones, el descanso a pantalla completa con el cuerpo llenándose y el final por páginas.
- Las 150 figuras que ya servían para elegir el ícono de una rutina ahora también dibujan los ejercicios: 187 de los 333 incluidos y 619 del servidor.
- Son 377 pruebas. La app entera se capturó en claro y en oscuro (746 imágenes), y lo nuevo también en inglés y en un teléfono de 360 × 640 con la letra al 130 %.

**Decisiones que conviene recordar**

- Una figura de ejercicio solo se usa si lo enseña bien; si no, va el músculo. Las reglas van por el nombre, en los dos idiomas, y manda la primera que cuadra.
- Un programa mezcla de todo: su color solo lo distingue de los demás y sale de su id.
- El aviso de «todo en un día» no promete más músculo: el estudio de 2016 lo decía, los posteriores no ven diferencia con las mismas series.
- La lista y los detalles leen lo mismo, `GetPlansUseCase`. Si algo no cuadra entre ellos, está ahí.
- En un teléfono pequeño el cartel se encoge: el reloj del descanso baja de tamaño y el nombre del ejercicio abre él mismo la lista (`isTight`).
- Se quitó «calorías» del detalle de una rutina: eran minutos por cinco, un dato inventado.

**Sin comprobar**

- Nada en un teléfono. Lo que más conviene mirar: arrastrar las ruedas, deslizar entre ejercicios sin querer y el descanso con el teléfono en el banco.
- El teléfono apaisado, y la letra por encima del 130 %.
- TalkBack: las piezas llevan su descripción, pero nadie lo ha recorrido con el lector puesto.

**Por dónde seguir**

1. Corregir lo que salga al entrenar de verdad.
2. Elegir la versión de Inicio (I1, I2 o I3) y hacerla con los widgets por celdas (LF-426).
3. Crear tocando el cuerpo (LF-217) y los íconos que faltan (LF-922).

## 23 de diciembre de 2026, en el computador (séptima tanda)

**Hecho**

- **La cadena de lo que se sigue** (LF-215). Antes, al empezar un programa se usaba el plan de su primera semana y ahí se quedaba: no cambiaba de
  semana, no terminaba, y si el plan era de un programa la app no dejaba soltarlo. Ahora el programa pone el plan de cada semana y termina solo, al
  pasar su última semana o al hacer su último entreno. Se elige empezar hoy o el lunes, se pone en pausa y se retoma por la semana en la que se quedó.
- **Hojas y filas con su sombra** (LF-921): diecisiete hojas no se desplazaban si no cabían, y tres filas horizontales se cortaban en seco.
- **Rediseño dibujado**, sin programar: Entrenos, Rutinas, Semanales, Programas, Entrenar, Inicio, widgets, Progreso, Compartir, Crear, Perfil, Ajustes e
  íconos. Está en el lienzo «LionFitness: fuera la plantilla de IA»; de cada pantalla importante hay tres versiones para elegir.
- Son 348 pruebas.

**Decisiones que conviene recordar**

- Las semanas de un programa van de lunes a domingo. Empezando de viernes en adelante, esos días van con la semana siguiente.
- Usar otro plan no se impide nunca: el programa se queda en pausa y espera. Lo mismo al dejar el plan que lleva o al mandarlo a la papelera.
- Lo que está en uso se pone al día al abrir la app (`syncPlans`), al guardar un programa y al recuperar un plan; no hay ningún proceso de fondo.
- El slider (`LionTabs`) es para pestañas y para ver lo mismo de otra manera. El resto del catálogo, donde su función lo pida.
- El texto que importa va siempre en una tarjeta: detrás hay fondos que se mueven y cambian de tono.

**Sin comprobar**

- Nada en un teléfono.
- El cambio de semana con la app abierta a medianoche: se pone al día la próxima vez que se abre.
- Los programas que ya estaban en marcha cuentan desde el día en que se empezaron: pueden aparecer en otra semana, o terminados.

**Por dónde seguir**

1. Con lo que se elija en el lienzo, programar pantalla por pantalla, empezando por Entrenar o por Rutinas.
2. Los íconos (LF-922) y los widgets por celdas (LF-426) son la base de casi todo lo demás: conviene hacerlos primero.

## 23 de diciembre de 2026, en el computador (sexta tanda)

**Hecho**

- Se compiló y se probó lo de la quinta tanda (Progreso, Cuerpo y Composición) y se dio por bueno.
- **Ejercicios**: base rehecha. De 192 a 333 incluidos, con sus partes y si son compuestos; los 1324 del servidor, sin repetidos y con otros
  nombres. Las miniaturas enseñan el músculo que trabajan.
- **Compartir** (LF-404) en imagen que se edita, **con tu IA** (LF-420) en un JSON que se explica solo, y traer las rutinas que responda.
- **Retos e insignias** (LF-416) y **qué peso probar** (LF-110), con su porqué.
- **Cómo te fue** (LF-422): caras, energía, molestias y notas en cada entreno y ejercicio; el **Diario** que lo junta; comparar dos ejercicios.
- **Descansar y volver** (LF-425): consejos por molestias, parones y poca energía, y una guía, todo con su fuente.
- **Medidas de cada lado** (LF-417) y **fotos de progreso** (LF-405), privadas, con cortina de antes y después; cada músculo, antes y ahora.
- **Inicio** (LF-423): series de la semana por músculo, kilos del mes con su objeto y retos. Radares en Cuerpo y en Progreso; proporciones en
  Composición.
- **Herramientas** (LF-421) y **recomendaciones** (LF-213, LF-214): rutina hecha con lo que falta, consejos de semana y mes, y su página en
  Administración, donde se apagan, se ajustan y se ve qué deciden.
- La base de datos pasa a la versión 26: tablas del Diario y de las fotos, favoritos y de dónde sale cada medida.
- Son 329 pruebas, y se capturó la app entera en claro y en oscuro: 684 imágenes.

**Decisiones que conviene recordar**

- El recomendador se miró con el catálogo real antes de hacer su pantalla: con solo las reglas proponía cargadas y muscle-ups. Por eso existe
  `Staples`, los ejercicios de toda la vida, y por eso repetir zona resta puntos mientras otra espera. Si algo raro sale, se mira primero ahí.
- Qué peso probar no baja si con el mismo peso salieron más repeticiones que la vez anterior: iba bien.
- Lo que se guarda del orden de los bloques lleva ahora también lo que se quitó (`2,…,-Bloque`). Así lo nuevo llega a quien ya los ordenó, y lo
  que quitó no vuelve.
- El FFMI se corrige con 6,3, que es lo que usó el estudio, no con el 6,1 que circula.
- «Repeticiones efectivas» es una manera de comparar, y se dice así: no es una medida probada.
- Las fotos se guardan otra vez, sin los datos de la cámara; no van a la copia de Google. Al recuperar una copia, las que ya no son de nadie se borran.

**Sin comprobar**

- Nada en un teléfono: cámara y galería, guardar y copiar la imagen de Compartir, arrastrar la cortina de las fotos, la fluidez de los radares.
- La licencia de los GIF de los ejercicios sigue sin aclararse: hay que resolverlo antes de publicar.
- Los umbrales de los consejos y del recomendador salen de los artículos y del sentido común, no de datos de la app: se ajustan en Administración.

**Por dónde seguir:** usar la app unos días, y con eso las correcciones de las pantallas (LF-904).

## 22 de diciembre de 2026, en el computador (quinta tanda): **código sin compilar**

Se pidió programar sin compilar, sin pruebas y sin capturas hasta nuevo aviso. Lo de esta tanda está escrito y repasado a mano; **no se ha
compilado ni una vez**. Lo primero de la próxima sesión es compilar y correr la suite.

**Hecho**

- De veinte ideas para Progreso, Cuerpo y Composición se programaron quince (LF-403 y LF-408 a LF-415). Las otras cinco están en
  [`MAESTRO.md`](MAESTRO.md), que es nuevo: propósito, valor, ideas y un buzón para lo que se vaya agregando.
- **Progreso** abre con la fuerza: máximo estimado de cada ejercicio y si sube, sigue igual o está parado. Después, lo que ha pasado en
  frases, la constancia y el volumen comparado con algo real.
- **Cuerpo** (la pantalla Músculos) tiene bloques que se mueven y tres lecturas del mismo dibujo: semana, rango y descanso. Tocar un
  músculo abre su ficha. Debajo, el ranking y el equilibrio.
- **Composición** junta las dos pantallas que había: meta de peso con su ritmo, qué parte del cambio fue grasa, cintura entre altura y
  grasa con cinta. `CompositionScreen` y `Screen.VisualComposition` desaparecen.
- Las reglas son funciones puras con prueba: `Strength`, `Ranks`, `MuscleRest`, `Balance`, `WeightGoal`, `BodyComposition`, `HeavyThings`,
  `Highlights` y `MuscleProfile`. No cambia ninguna tabla: la meta de peso va en los ajustes.
- Piezas nuevas: `LionSplitBar`, `RankMedal`, la meta en `LionLineChart`, un dibujo junto a la cifra del encabezado y los colores de rango.

**Decisiones que conviene recordar**

- El rango es una escala propia, máximo estimado entre peso corporal, y la app la enseña entera. Cuenta lo de los últimos seis meses y no
  sale sin peso corporal ni con menos de tres músculos para la media.
- «Descanso» son días sin entrenar, no un porcentaje de recuperación: eso no se puede medir con lo que la app sabe.
- La grasa con cinta es una estimación: no se guarda sola, la apunta quien se mide.
- La meta de peso avisa si queda por debajo de un IMC de 18,5, y no lo impide.
- «Tu fuerza» lleva solo ejercicios con peso; los de peso corporal son LF-418.

**Sin comprobar: todo**

- Compilación, pruebas, capturas en claro y en oscuro, textos largos en inglés, TalkBack y el teléfono.
- Quien ya había ordenado los bloques de Progreso o de Composición no verá los nuevos hasta agregarlos en «Personalizar».
- Los pasos nuevos de `scripts/capturas/pasos.kt.txt` se escribieron sin ejecutarlos: puede haber que ajustar cuánto se desplaza cada uno.

**Por dónde seguir:** `./gradlew :app:testDebugUnitTest :app:assembleDebug`, arreglar lo que salga, capturas de C, I, N, O, P, Q y R, y APK.

## 22 de diciembre de 2026, en el computador (cuarta tanda)

**Hecho**

- LF-917 y LF-406: de las cinco propuestas del cuerpo se eligió «Atlas», con la semana en calor y las metas con sugerencia debajo. Es una
  pantalla nueva, Músculos, que se abre desde Inicio y Progreso. El mismo dibujo sustituye al anterior en toda la app, en hombre
  (musculoso, a petición) y en mujer.
- Los 192 ejercicios dicen qué partes trabajan. La base de datos pasa a la versión 25, con su migración: solo añade una columna.
- LF-918: el fondo acompaña el entreno. En Administración › Fondo hay una muestra con botones para verlo sin entrenar.
- Son 219 pruebas.

**Decisiones que conviene recordar**

- Las metas de fábrica (series por semana de cada músculo) son una sugerencia general, no un dato de la persona: se dice y se cambian.
- La clasificación por partes se hizo a mano, con criterio de anatomía. Si un ejercicio parece mal puesto, se corrige en
  `scripts/build_exercise_catalog.py`, no en el JSON.
- El fondo pide fotogramas solo cuando pasa algo; descansando, unos diez por segundo. Se probó que se queda quieto.
- La figura de mujer sale de la de hombre original cambiando proporciones: retocar un músculo en `build_body.py` cambia las dos.

**Sin comprobar**

- Nada en un teléfono: tocar el cuerpo con el dedo, el acercamiento, la fluidez del fondo al entrenar y lo que gasta.

**Por dónde seguir:** las correcciones de las pantallas (LF-904), por número.

## 22 de diciembre de 2026, en el computador (tercera tanda)

**Hecho**

- La configuración que se eligió probando en el teléfono pasa a ser la de fábrica: píldora dentro de píldora ancha y sin nombres, fondo
  Marea, bordes con desenfoque y campos con radio de 28.
- LF-908: quitar de la isla la sección en la que se está ya no deja sin camino de vuelta.
- LF-911: acento propio arrastrando un punto, y hasta dónde llega. LF-912: cinco fondos a pantalla completa y uno solo para toda la app.
- LF-913: la barra de arriba cambia de pantalla por piezas. LF-914: hojas y menús, al abrir y al cerrar.
- LF-915: descartar se mantiene pulsado y el rojo crece desde el dedo; confeti nuevo.
- LF-916: catálogo de 57 entradas en Administración. 34 piezas son nuevas en el kit y, fuera de ahí, todavía no las usa ninguna pantalla.
- LF-917: cinco propuestas del cuerpo, en hombre y mujer, fuera del repositorio. **Falta elegir.**
- LF-920: un solo Frost. Había cuatro materiales distintos (tarjetas, desplegables, botones de la barra y el menú de los tres puntos, que
  era liso); ahora todos llevan el de las tarjetas y se gradúan con un mando. Los que sobraban se quitaron: una configuración copiada antes
  se sigue pudiendo pegar, y esos valores se ignoran.
- Al entrar en una pantalla sin isla, su botón y su sombra se van enteros, sin recortarse.
- Son 192 pruebas.

**Decisiones que conviene recordar**

- Del catálogo de CeroFiao no se trajo lo que no aporta aquí: migas de pan, teclas, código de un solo uso, cajón lateral, onda de
  distorsión y elegir filas en una tabla.
- Un aviso flotante queda debajo de una hoja abierta: la hoja es otra ventana.
- El fondo no reacciona al entrenamiento; al revés, se queda quieto mientras se entrena. Que cambie con él es LF-918, sin decidir.
- La insignia roja lleva letra negra: a ese tamaño, la blanca no llega al contraste mínimo.

**Sin comprobar**

- Nada con el dedo ni en un teléfono: gestos, vibraciones, fluidez de los fondos nuevos y del desenfoque, y batería.

**Por dónde seguir:** la versión del cuerpo que se elija (LF-917) y las correcciones de las pantallas (LF-904), por número.

## 22 de diciembre de 2026, en el computador (segunda tanda)

**Hecho**

- LF-807: Compose, Kotlin, Gradle, Haze y el resto al día; `targetSdk` 36. Se quitaron las librerías sin uso (Rive, Shimmer, Confetti,
  Telephoto, Navigation 3 y las letras de Google).
- LF-906: el fondo de la barra de arriba, los bordes al desplazar y los encabezados, rehechos como en CeroFiao: tapan más con contenido
  debajo y un encabezado se convierte en el siguiente.
- LF-907: Administración, con cinco toques o manteniendo pulsado el nombre de la app en Acerca de.
- LF-908 y LF-910: la isla se configura, y hay tres maneras de alternar entre las caras de una sección.
- LF-909: separaciones, tamaños, íconos, tiempos y resortes salieron de las pantallas. Una prueba impide que vuelvan.
- LF-210: Inicio nuevo. LF-211: los bloques se mueven manteniéndolos pulsados. LF-212: paso lateral entre Entrenos y Rutinas.
- Son 157 pruebas. El recorrido de capturas tiene 170 pasos, en claro y en oscuro, y sale entero sin fallas.

**Decisiones que conviene recordar**

- La isla sale de fábrica como estaba («Encima»). La recomendada para probar es la píldora dentro de píldora ancha: abre donde se
  tocó, no cambia de sitio el resto y deja libre la fila de encima.
- La cara de la izquierda de cada píldora lleva ahora el dibujo de su sección, igual en las tres barras.
- El aviso del primer deslizamiento no caduca con el gesto: `SwipeTwice` no sabe de relojes y quien cuenta el tiempo es la pantalla.
- En Inicio, menos volumen que la semana pasada va en gris y no en rojo: una semana floja no es un error.
- La semana va en el encabezado de Inicio. El bloque «Esta semana» sigue, sin colocar, en «Personalizar».

**Sin comprobar**

- Nada con el dedo: pulsación larga, arrastre, deslizamientos, cinco toques y vibraciones se probaron simulados.
- La fluidez de las barras nuevas, del desenfoque y del paso lateral en un teléfono, y la batería.
- Copiar, pegar y compartir la configuración desde Administración en un dispositivo.
- Teléfonos de 360 dp con cinco secciones y píldora dentro de píldora: los íconos quedan a unos 42 dp entre sí.

**Pendiente de decidir**

- Qué barra queda de fábrica.
- Si pasan a ser los de fábrica el acento #0BD1C9, el fondo Pincelada y las letras Bebas Neue e Inter.

**Por dónde seguir:** probar las tres barras y el Inicio en el teléfono; después, las correcciones de las pantallas (LF-904), por número.

## 22 de diciembre de 2026, en el computador

**Hecho**

- La suite pasa también en Windows: allí Robolectric usaba un SQLite sin `VACUUM INTO` y Java no renombra sobre un archivo que existe.
- LF-905, pieza por pieza contra el código de CeroFiao y con los valores que tiene puestos en el teléfono: Frost, barra de arriba,
  botones, interruptor, chips, desplegables, pestañas, deslizador, deslizar para confirmar, hojas, campos, tarjetas, bordes al
  desplazar, resplandor y movimiento. Las medidas quedaron en `DESIGN.md`.
- Nuevo: el botón enlace, el apilado de los dos botones de una hoja si el texto no cabe, la ayuda y la unidad de los campos, las
  cifras que giran (`RollingFigure`), la entrada en cascada y el resplandor detrás del mapa muscular.
- Al terminar un entrenamiento con series pendientes, la hoja espera a que se guarde, lo dice en verde y abre el resumen. Antes se
  cerraba al soltar, sin decir nada.
- Las pantallas vacías llevan los tres círculos en el color de acento.
- Son 115 pruebas. Las 79 pantallas y estados se miraron en claro y en oscuro.
- APK de prueba firmado con la llave de siempre: se instala encima del anterior sin perder sus datos.

**Decisiones que conviene recordar**

- «Completar serie» se queda en 54 dp, aunque los botones de CeroFiao llegan a 44: se toca cansado y sin mirar.
- La barra de navegación no se tocó, tampoco el fondo que tiene detrás.
- Se distingue de CeroFiao a propósito, para que se lea: dentro de una hoja los textos y las celdas se ajustan (`onFrostSheet`); en la
  barra, con subtítulo o con la cifra encogida, el desenfoque aguanta entero hasta más abajo; en claro las hojas llevan el velo
  oscuro detrás; y lo que se desplaza en una hoja se borra en el borde en vez de taparse con su color, que sobre el Frost se notaba.
- No se trajo lo que ninguna pantalla usa: la tarjeta que se inclina, los destellos de un logro, el campo con prefijo o las pestañas con línea.

**Sin comprobar**

- Nada en un teléfono: la fluidez del Frost, la vibración, cómo se ven en movimiento el giro de las cifras y la cascada, y la letra grande.

**Pendiente de decidir**

- Si pasan a ser los de fábrica el acento #0BD1C9, el fondo Pincelada y las letras Bebas Neue e Inter (que habría que incluir). Hoy son
  cian, Aura, Anton y Quicksand. Lo mismo con los títulos de sección: 24 sp en Anton aquí, 20 en la letra del cuerpo allí.
- Los avisos cortos siguen siendo los del sistema. Los de CeroFiao son una pieza nueva, no una variante de las que ya hay.

**Por dónde seguir:** las correcciones de las pantallas (LF-904), que se dan por número.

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
