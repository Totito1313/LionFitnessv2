# Suplementos (LF-434)

En revisión. Nadie la ve todavía: falta que un entrenador certificado, y para lo que no son suplementos un médico, aprueben los textos.

## Qué hay

- **Catálogo:** 73 suplementos en seis apartados, cada uno con qué es, qué dice la ciencia, cuánto se ha estudiado, cuándo, efectos, quién debe tener cuidado, si se permite compitiendo y sus fuentes. El respaldo va en cuatro niveles.
- **Aparte, 51 medicinas y sustancias sin aprobar:** péptidos, GLP-1, hormonas, SARMs, esteroides y otras.
- **Hoy:** lo que toca, por hora, con su casilla; cómo va la semana, y un aviso si se pasa del tope diario (cafeína, vitamina D, vitamina E, té verde, magnesio y zinc).
- **Apuntar:** cantidad, unidad (g, mg, mcg, ml, UI, cápsulas o cazos), hasta seis horas, qué días y aviso, que se marca desde la notificación. También algo propio que no esté en el catálogo.
- **El aviso no es al minuto:** Android reserva las alarmas exactas para despertadores y calendarios. Se ponen dos a la misma hora, una que llega en diez minutos y otra que despierta un teléfono en reposo, aunque puede tardar una hora.
- Se guarda en Room (`supplement_plans` y `supplement_intakes`) y no sale del teléfono: no sube a la nube ni lo ve Comunidad.

## Reglas

- **La cantidad la escribe la persona.** Lo estudiado se enseña al lado; la app no la rellena.
- **Lo que no es un suplemento no lleva cantidades, ni cuándo se toma, ni para qué objetivo sirve.** Lo comprueban `arma.py` y `SupplementsTest`.
- **Solo se apunta lo que alguien puede recetar.** Lo que nunca fue medicina (SARMs, BPC-157, trembolona, DNP…) se lee, pero no se programa.
- Cada ficha enlaza de dónde sale. Nada se escribe de memoria.

## Dónde se ve

Administración se abre con cinco toques en la versión, así que no esconde nada de quien prueba la beta. Por eso las fichas **no van en lo que sube a Google Play**: están en `app/src/review` y solo las llevan la app de depuración y la
release armada con `-Previsar`, que se instala aparte como «LionFitness Revisión». Sin fichas, la entrada de Administración no sale.

Google Play no admite apps que promuevan sustancias sin aprobar, sea cual sea su situación legal ([su norma](https://support.google.com/googleplay/android-developer/answer/16679511)). Informar no es promover, pero quien
revise puede no verlo así: las 51 sustancias son el riesgo. Lo prudente es publicar solo los suplementos.

## Cómo se verá

El diseño programado es provisional. Hay tres completos en [el lienzo](https://claude.ai/artifact/EMRJM3xtG39weqdTBtjQuB): A, el estante; B, tu día; C, el pastillero. Al código pasa el que elija el autor.

## Cómo se cambia un texto

1. Se corrige en `scripts/suplementos/suplementos.txt`, `controladas.txt` o `clases.txt`, en español y en inglés. Las fuentes: un número de PubMed (en `estudios.json`) o una clave de `fuentes.json`.
2. `python scripts/suplementos/arma.py` rehace lo que lee la app.
3. `python scripts/suplementos/documento.py salida.html [capturas…]` rehace la hoja de revisión.

## Para publicarla, cuando la aprueben

- [ ] Las correcciones del profesional, y su visto bueno por escrito.
- [ ] Mover `supplements.json` a `app/src/main/assets`, quitar el aviso «En revisión» y darle su módulo en Ajustes › Funciones y su sitio en el menú.
- [ ] Decidir qué pasa con `substances.json`.
- [ ] Play Console: en *Aplicaciones de salud*, marcar también la gestión de medicación y tratamientos, y repasar la ficha.
- [ ] Comprobar la situación legal en España y en Latinoamérica: solo se miró en EE. UU., Reino Unido y Australia.
