"""Las carátulas del reloj: escribe su formato (Watch Face Format), las arma, las firma y las valida.

Van dentro de la app del reloj, en wear/src/main/assets/faces, y es ella quien las pone. Google pide que cada una pase su validador, que da una clave que va al lado.
    python3 scripts/caratulas/caratulas.py <aapt2> <zipalign> <apksigner.jar> <android.jar> <validador.jar>
La firma sale de LION_KEYSTORE y LION_KEYSTORE_PASSWORD, como la de prueba: tiene que ser siempre la misma, o el reloj no deja poner la nueva encima de la vieja.
"""
import math, os, pathlib, re, shutil, subprocess, sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
WORK = ROOT / 'build' / 'caratulas'
OUT = pathlib.Path(os.environ.get('LION_FACES_OUT') or ROOT / 'wear' / 'src' / 'main' / 'assets' / 'faces')
APP = 'com.schwarckstudio.lionfitness'
# De qué app salen sus datos. Con la de depuración se pueden mirar en un emulador: LION_FACES_SOURCE=com.schwarckstudio.lionfitness.debug
SOURCE = os.environ.get('LION_FACES_SOURCE') or APP
VERSION = 2
# Las mismas que los acentos de la app: el fondo, el claro de los segundos y las rayas, y el hondo de las burbujas
TONES = [('blue', 'Azul', 'Blue', '#2468F2'), ('green', 'Verde', 'Green', '#24833F'), ('red', 'Rojo', 'Red', '#C72F5E'), ('orange', 'Naranja', 'Orange', '#C2560A'), ('teal', 'Turquesa', 'Teal', '#0B7C67'), ('purple', 'Morado', 'Purple', '#8A3BC9'), ('white', 'Hueso', 'Bone', '#8C8F98')]


def mix(color, other, much):
    a, b = (tuple(int(c[k:k + 2], 16) for k in (1, 3, 5)) for c in (color, other))
    return '#FF' + ''.join('%02X' % round(x * much + y * (1 - much)) for x, y in zip(a, b))


def colours():
    options = ''.join(f'<ColorOption id="{name}" displayName="tone_{name}" colors="{mix(c, "#000000", 1)} {mix(c, "#FFFFFF", .34)} {mix(c, "#02040A", .3)} {mix(c, "#000000", .46)}" />' for name, _, _, c in TONES)
    return f'<UserConfigurations><ColorConfiguration id="tone" displayName="tone" defaultValue="blue">{options}</ColorConfiguration></UserConfigurations>'


MAIN, PALE, DEEP, DUSK = (f'[CONFIGURATION.tone.{k}]' for k in range(4))
HIDE = '<Variant mode="AMBIENT" target="alpha" value="0" />'


def clock(kind, x, y, w, h, size, color, align='CENTER', quiet=None):
    """Una parte de la hora. En reposo, más apagada: es lo que más gasta."""
    calm = f'<Variant mode="AMBIENT" target="alpha" value="{quiet}" />' if quiet is not None else ''
    return f'<DigitalClock x="{x}" y="{y}" width="{w}" height="{h}">{calm}<TimeText format="{kind}" hourFormat="SYNC_TO_DEVICE" align="{align}" x="0" y="0" width="{w}" height="{h}"><Font family="anton" size="{size}" color="{color}" /></TimeText></DigitalClock>'


def ticks():
    parts = ''
    for k in range(60):
        big = k % 5 == 0
        w, h = (6, 15) if big else (4, 9)
        parts += f'<PartDraw x="0" y="0" width="450" height="450" pivotX="0.5" pivotY="0.5" angle="{k * 6}"><RoundRectangle x="{225 - w / 2}" y="6" width="{w}" height="{h}" cornerRadiusX="{w / 2}" cornerRadiusY="{w / 2}"><Fill color="{"#E6FFFFFF" if big else "#47FFFFFF"}" /></RoundRectangle></PartDraw>'
    return f'<Group name="ticks" x="0" y="0" width="450" height="450"><Variant mode="AMBIENT" target="alpha" value="90" />{parts}</Group>'


def seconds():
    """El segundo en curso, una rayita clara que corre por el borde."""
    return f'<Group name="second" x="0" y="0" width="450" height="450" pivotX="0.5" pivotY="0.5">{HIDE}<Transform target="angle" value="[SECOND] * 6" /><PartDraw x="0" y="0" width="450" height="450"><RoundRectangle x="221" y="4" width="8" height="24" cornerRadiusX="4" cornerRadiusY="4"><Fill color="{PALE}" /></RoundRectangle></PartDraw></Group>'


def source(name, kind, system, system_kind):
    return f'<DefaultProviderPolicy primaryProvider="{SOURCE}/{APP}.wear.surfaces.{name}" primaryProviderType="{kind}" defaultSystemProvider="{system}" defaultSystemProviderType="{system_kind}" />'


RANGED = 'clamp(([COMPLICATION.RANGED_VALUE_VALUE] - [COMPLICATION.RANGED_VALUE_MIN]) / ([COMPLICATION.RANGED_VALUE_MAX] - [COMPLICATION.RANGED_VALUE_MIN]), 0, 1)'
GOAL = 'clamp([COMPLICATION.GOAL_PROGRESS_VALUE] / [COMPLICATION.GOAL_PROGRESS_TARGET_VALUE], 0, 1)'
FILLS = (('RANGED_VALUE', RANGED), ('GOAL_PROGRESS', GOAL))


def words(x, y, w, h, size, color='#FFFFFFFF', family='quicksand', what='[COMPLICATION.TEXT]'):
    return f'<PartText x="{x}" y="{y}" width="{w}" height="{h}"><Text align="CENTER" ellipsis="TRUE" maxLines="1"><Font family="{family}" size="{size}" weight="BOLD" color="{color}"><Template>%s<Parameter expression="{what}" /></Template></Font></Text></PartText>'


def icon(x, y, side, tint='#FFFFFFFF'):
    return f'<PartImage x="{x}" y="{y}" width="{side}" height="{side}" tintColor="{tint}"><Image resource="[COMPLICATION.MONOCHROMATIC_IMAGE]" /></PartImage>'


def bubble(slot, x, y, side, policy, name, tone=None):
    """Una burbuja redonda. Las nuestras son una imagen que la llena; las de otras apps, su icono y su dato, o un anillo abierto si lo que dan se va llenando."""
    small = side * .27
    ring = side * .075
    wide = side - ring * 2.6
    ground = f'<PartDraw x="0" y="0" width="{side}" height="{side}">{HIDE}<Ellipse x="0" y="0" width="{side}" height="{side}"><Fill color="{tone or DEEP}" /></Ellipse></PartDraw>'
    def arc(share):
        one = lambda end, alpha, move: f'<PartDraw x="0" y="0" width="{side}" height="{side}" alpha="{alpha}">{HIDE}<Arc centerX="{side / 2}" centerY="{side / 2}" width="{wide}" height="{wide}" startAngle="215" endAngle="{end}">{move}<Stroke color="{PALE}" thickness="{ring}" cap="ROUND" /></Arc></PartDraw>'
        return one(505, 70, '') + one(216, 255, f'<Transform target="endAngle" value="215 + {share} * 290" />')
    both = icon((side - small) / 2, side * .17, small) + words(side * .08, side * .45, side * .84, side * .36, side * .27)
    filled = words(side * .18, side * .28, side * .64, side * .4, side * .29) + icon((side - small) / 2, side * .69, small, PALE)
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="{x}" y="{y}" width="{side}" height="{side}" supportedTypes="SMALL_IMAGE RANGED_VALUE GOAL_PROGRESS SHORT_TEXT MONOCHROMATIC_IMAGE EMPTY">{policy}<BoundingOval x="0" y="0" width="{side}" height="{side}" />
''' + ''.join(f'<Complication type="{kind}">{ground}{arc(share)}{filled}</Complication>' for kind, share in FILLS) + f'''<Complication type="SHORT_TEXT">{ground}{both}</Complication>
<Complication type="SMALL_IMAGE"><PartImage x="0" y="0" width="{side}" height="{side}">{HIDE}<Image resource="[COMPLICATION.SMALL_IMAGE]" /></PartImage></Complication>
<Complication type="MONOCHROMATIC_IMAGE">{ground}{icon(side * .3, side * .3, side * .4)}</Complication></ComplicationSlot>'''


def spot(angle, far):
    """Un punto a tantos grados de las doce y a esa distancia del centro."""
    return 225 + far * math.sin(math.radians(angle)), 225 - far * math.cos(math.radians(angle))


def curved(angle, wide, size, what, color='#FFFFFFFF'):
    """Un texto que sigue el borde, con el centro en ese ángulo. Por abajo se le da la vuelta para que no quede boca abajo."""
    below = 100 < angle < 260
    far = (207 + size * .36) if below else (207 - size * .36)
    start, end, turn = (angle + wide / 2, angle - wide / 2, 'COUNTER_CLOCKWISE') if below else (angle - wide / 2, angle + wide / 2, 'CLOCKWISE')
    return f'<PartText x="0" y="0" width="450" height="450"><TextCircular centerX="225" centerY="225" width="{far * 2}" height="{far * 2}" startAngle="{start}" endAngle="{end}" direction="{turn}" align="CENTER" ellipsis="TRUE"><Font family="quicksand" size="{size}" weight="BOLD" color="{color}"><Template>%s<Parameter expression="{what}" /></Template></Font></TextCircular></PartText>'


def arched(first, last):
    """Hasta dónde llega un hueco del borde. Lo que se salga, el reloj lo recorta: [width] es el borde de fuera y el grosor va hacia dentro."""
    return f'<BoundingArc centerX="225" centerY="225" width="450" height="450" startAngle="{first}" endAngle="{last}" thickness="52" direction="CLOCKWISE" />'


def edge(slot, name, sign, a0, a1, text, policy, ticks=0):
    """Un hueco del borde: su icono en [sign], lo que se llena de [a0] a [a1], con un arco o con rayitas, y su cifra en [text]."""
    x, y = spot(sign, 207)
    mark = icon(x - 12, y - 12, 24, PALE)
    def arc(share):
        one = lambda end, alpha, move: f'<PartDraw x="0" y="0" width="450" height="450" alpha="{alpha}"><Arc centerX="225" centerY="225" width="414" height="414" startAngle="{a0}" endAngle="{end}">{move}<Stroke color="{PALE}" thickness="18" cap="ROUND" /></Arc></PartDraw>'
        return one(a1, 66, '') + one(a0 + 1, 255, f'<Transform target="endAngle" value="{a0} + {share} * {a1 - a0}" />')
    def lines(share):
        return ''.join(f'<PartDraw x="0" y="0" width="450" height="450" pivotX="0.5" pivotY="0.5" angle="{a0 + (a1 - a0) * k / (ticks - 1):.1f}"><Transform target="alpha" value="({share} * {ticks - 1} &gt;= {k}) ? 255 : 72" /><RoundRectangle x="222" y="8" width="6" height="20" cornerRadiusX="3" cornerRadiusY="3"><Fill color="{PALE}" /></RoundRectangle></PartDraw>' for k in range(ticks))
    first, last = sign - 6, text + 12
    fill = lines if ticks else arc
    group = lambda what: f'<Group name="edge{slot}" x="0" y="0" width="450" height="450">{HIDE}{what}</Group>'
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="0" y="0" width="450" height="450" supportedTypes="RANGED_VALUE GOAL_PROGRESS SHORT_TEXT EMPTY">{policy}{arched(first, last)}
''' + ''.join(f'<Complication type="{kind}">{group(mark + fill(share) + curved(text, 26, 20, "[COMPLICATION.TEXT]"))}</Complication>' for kind, share in FILLS) + f'<Complication type="SHORT_TEXT">{group(mark + curved((a0 + a1) / 2, a1 - a0, 24, "[COMPLICATION.TEXT]"))}</Complication></ComplicationSlot>'


def bar(slot, x, y, w, h, policy, name):
    """La píldora de abajo: lo que toca, con su nombre entero."""
    side = h * .5
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="{x}" y="{y}" width="{w}" height="{h}" supportedTypes="LONG_TEXT SHORT_TEXT EMPTY">{policy}<BoundingRoundBox x="0" y="0" width="{w}" height="{h}" outlinePadding="4" cornerRadius="{h / 2}" />
''' + ''.join(f'''<Complication type="{kind}"><PartDraw x="0" y="0" width="{w}" height="{h}">{HIDE}<RoundRectangle x="0" y="0" width="{w}" height="{h}" cornerRadiusX="{h / 2}" cornerRadiusY="{h / 2}"><Fill color="#FFFFFFFF" /></RoundRectangle></PartDraw>
<PartImage x="{h * .34}" y="{(h - side) / 2}" width="{side}" height="{side}" tintColor="{MAIN}">{HIDE}<Image resource="[COMPLICATION.MONOCHROMATIC_IMAGE]" /></PartImage>
<PartText x="{h * .8}" y="0" width="{w - h * 1.1}" height="{h}">{HIDE}<Text align="CENTER" ellipsis="TRUE" maxLines="1"><Font family="quicksand" size="{h * .43}" weight="BOLD" color="#FF101114"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text></PartText>
<PartText x="0" y="0" width="{w}" height="{h}" alpha="0"><Variant mode="AMBIENT" target="alpha" value="170" /><Text align="CENTER" ellipsis="TRUE" maxLines="1"><Font family="quicksand" size="{h * .4}" weight="BOLD" color="#FFFFFFFF"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text></PartText></Complication>''' for kind in ('LONG_TEXT', 'SHORT_TEXT')) + '</ComplicationSlot>'


def picture(slot, name, x, y, w, h, who, bounds):
    """Un hueco que llena la app con un dibujo suyo. Lo que caiga fuera de [bounds] se recorta, y lo de dentro responde al toque."""
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="{x}" y="{y}" width="{w}" height="{h}" supportedTypes="PHOTO_IMAGE EMPTY">{source(who, "PHOTO_IMAGE", "EMPTY", "EMPTY")}{bounds}
<Complication type="PHOTO_IMAGE"><PartImage x="0" y="0" width="{w}" height="{h}">{HIDE}<Image resource="[COMPLICATION.PHOTO_IMAGE]" /></PartImage></Complication></ComplicationSlot>'''


def day(x, y, w, h, size, align='CENTER', color=None):
    return f'<PartText x="{x}" y="{y}" width="{w}" height="{h}"><Variant mode="AMBIENT" target="alpha" value="150" /><Text align="{align}"><Font family="quicksand" size="{size}" weight="BOLD" color="{color or PALE}"><Template>%s %s<Parameter expression="[DAY_OF_WEEK_S]" /><Parameter expression="[DAY]" /></Template></Font></Text></PartText>'


def sunset(top=.3):
    """El fondo: negro arriba y el color de la persona hacia abajo."""
    # El color elegido va debajo y el negro encima: dentro de un degradado no se puede nombrar
    return f'<PartDraw x="0" y="0" width="450" height="450">{HIDE}<Ellipse x="0" y="0" width="450" height="450"><Fill color="{DUSK}" /></Ellipse><Ellipse x="0" y="0" width="450" height="450"><Fill color="#FF000000"><LinearGradient startX="225" startY="0" endX="225" endY="450" colors="#FF000000 #FF000000 #00000000" positions="0 {top} 1" /></Fill></Ellipse></PartDraw>'


BATTERY = '<DefaultProviderPolicy defaultSystemProvider="WATCH_BATTERY" defaultSystemProviderType="RANGED_VALUE" />'
def ours(who, kind='SMALL_IMAGE', system='STEP_COUNT', system_kind='SHORT_TEXT'): return source(who, kind, system, system_kind)


def body():
    """Enciende los músculos de lo que toca hoy y cambia sola cada día: el dibujo se lo da la app como una complicación con foto. Arriba, los días de la semana."""
    return (sunset() + picture(0, 'slot_body', 0, 0, 450, 450, 'BodyComplication', '<BoundingBox x="196" y="60" width="204" height="270" />') + picture(5, 'slot_days', 0, 0, 450, 450, 'DaysComplication', arched(308, 412)) + clock('hh', 74, 92, 180, 114, 102, '#FFFFFFFF', 'START', 190) + clock('mm', 74, 200, 180, 114, 102, PALE, 'START', 150)
            + edge(3, 'slot_edge_left', 224, 232, 288, 299, ours('KilosGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(4, 'slot_edge_right', 61, 69, 121, 133, BATTERY, 13)
            + bar(1, 113, 334, 224, 60, ours('NextComplication', 'LONG_TEXT', 'NEXT_EVENT', 'LONG_TEXT'), 'slot_bar') + day(150, 400, 150, 28, 22))


def board():
    """Todo a la vista: tres burbujas, la hora con segundos y los kilos de cada semana. En el borde, cuatro medidas."""
    ghost = f'<PartText x="264" y="158" width="126" height="104">{HIDE}<Text align="START"><Font family="anton" size="82" color="#00000000"><Outline width="2" color="{PALE}"><Template>:%s<Parameter expression="[SECOND_Z]" /></Template></Outline></Font></Text></PartText>'
    return (sunset(.35) + clock('hh:mm', 56, 158, 210, 104, 82, '#FFFFFFFF', 'END', 200) + ghost + day(150, 134, 150, 28, 22)
            + edge(0, 'slot_top_left', 262, 270, 332, 345, ours('WeekGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(1, 'slot_top_right', 13, 21, 68, 81, ours('KilosGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE'), 12)
            + edge(2, 'slot_bottom_right', 99, 108, 156, 169, ours('StreakGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(3, 'slot_bottom_left', 192, 200, 238, 249, BATTERY, 10)
            + bubble(4, 91, 56, 80, ours('MusclesComplication'), 'slot_left') + bubble(5, 183, 32, 84, ours('NextComplication'), 'slot_middle', MAIN) + bubble(6, 279, 56, 80, ours('RecordComplication'), 'slot_right')
            + picture(7, 'slot_board', 96, 270, 258, 88, 'BoardComplication', '<BoundingBox x="0" y="0" width="258" height="88" />'))


def hand(turn, long, back, wide, color, edge_color, name, hide=''):
    """Una aguja: una barra redonda que gira con el centro de la esfera, con su borde oscuro para que se lea sobre lo de debajo."""
    line = lambda w, l, c: f'<RoundRectangle x="{225 - w / 2}" y="{225 - l}" width="{w}" height="{l + back}" cornerRadiusX="{w / 2}" cornerRadiusY="{w / 2}"><Fill color="{c}" /></RoundRectangle>'
    return f'<Group name="{name}" x="0" y="0" width="450" height="450" pivotX="0.5" pivotY="0.5">{hide}<Transform target="angle" value="{turn}" /><PartDraw x="0" y="0" width="450" height="450">{line(wide + 6, long + 3, edge_color) if edge_color else ""}{line(wide, long, color)}</PartDraw></Group>'


def chrono():
    """De agujas, con la semana, la racha y los kilos en tres relojes pequeños."""
    marks = ''.join(f'<PartDraw x="0" y="0" width="450" height="450" pivotX="0.5" pivotY="0.5" angle="{k * 6}"><RoundRectangle x="{225 - w / 2}" y="4" width="{w}" height="{h}" cornerRadiusX="{w / 2}" cornerRadiusY="{w / 2}"><Fill color="{c}" /></RoundRectangle></PartDraw>' for k in range(60) for w, h, c in [(6, 24, '#FFFFFFFF') if k % 5 == 0 else (3, 13, '#99FFFFFF')])
    disc = lambda side, c: f'<Ellipse x="{225 - side / 2}" y="{225 - side / 2}" width="{side}" height="{side}"><Fill color="{c}" /></Ellipse>'
    lion = '<PartImage x="203" y="58" width="44" height="44"><Variant mode="AMBIENT" target="alpha" value="150" /><Image resource="lion" /></PartImage>'
    dot = f'<PartDraw x="0" y="0" width="450" height="450">{HIDE}{disc(24, PALE)}{disc(9, "#FF08090C")}</PartDraw>'
    return (f'<PartDraw x="0" y="0" width="450" height="450">{HIDE}{disc(450, MAIN)}{disc(386, "#FF08090C")}</PartDraw><Group name="marks" x="0" y="0" width="450" height="450"><Variant mode="AMBIENT" target="alpha" value="110" />{marks}</Group>' + lion + day(150, 104, 150, 28, 22, color='#FFFFFFFF')
            + bubble(0, 72, 172, 106, ours('WeekComplication'), 'slot_left') + bubble(1, 272, 172, 106, ours('StreakComplication'), 'slot_right') + bubble(2, 172, 274, 106, ours('KilosComplication'), 'slot_bottom')
            + hand('[HOUR_0_11_MINUTE] * 30', 104, 0, 13, '#FFFFFFFF', '#FF08090C', 'hour') + hand('[MINUTE_SECOND] * 6', 158, 0, 10, '#FFFFFFFF', '#FF08090C', 'minute') + hand('[SECOND] * 6', 178, 38, 4, PALE, None, 'second', HIDE) + dot)


def iron():
    """La hora en grande y dos burbujas."""
    return (ticks() + seconds() + clock('hh', 85, 34, 280, 190, 172, '#FFFFFFFF', quiet=200) + clock('mm', 85, 212, 280, 190, 172, PALE, quiet=150)
            + bubble(0, 34, 183, 84, ours('NextComplication'), 'slot_left', MAIN) + bubble(1, 332, 183, 84, ours('WeekComplication'), 'slot_right'))


FACES = {'body': ('LionFitness Cuerpo', 'LionFitness Body', body), 'board': ('LionFitness Tablero', 'LionFitness Board', board), 'chrono': ('LionFitness Cronógrafo', 'LionFitness Chronograph', chrono), 'iron': ('LionFitness Hierro', 'LionFitness Iron', iron)}
WORDS = {'tone': ('Color', 'Colour'), 'slot_body': ('El cuerpo de hoy', 'Today’s body'), 'slot_bar': ('Abajo', 'Bottom'), 'slot_left': ('Izquierda', 'Left'), 'slot_right': ('Derecha', 'Right'), 'slot_middle': ('Centro', 'Middle'), 'slot_bottom': ('Abajo', 'Bottom'), 'slot_board': ('Los kilos', 'Weight'), 'slot_days': ('Los días', 'The days'), 'slot_edge_left': ('Borde izquierdo', 'Left edge'), 'slot_edge_right': ('Borde derecho', 'Right edge'), 'slot_top_left': ('Borde, arriba a la izquierda', 'Edge, top left'), 'slot_top_right': ('Borde, arriba a la derecha', 'Edge, top right'), 'slot_bottom_right': ('Borde, abajo a la derecha', 'Edge, bottom right'), 'slot_bottom_left': ('Borde, abajo a la izquierda', 'Edge, bottom left')} | {f'tone_{n}': (es, en) for n, es, en, _ in TONES}


def run(*args):
    done = subprocess.run([str(a) for a in args], capture_output=True, text=True, encoding='utf-8', errors='replace')
    if done.returncode: sys.exit(f'{pathlib.Path(str(args[0])).name}: {done.stdout[-1500:]}{done.stderr[-1500:]}')
    return done.stdout + done.stderr


def make(name, tools):
    aapt2, zipalign, signer, android, validator = tools
    es, en, scene = FACES[name]
    here = WORK / name
    shutil.rmtree(here, ignore_errors=True)
    for folder in ('raw', 'xml', 'font', 'drawable-nodpi', 'values', 'values-es'): (here / 'res' / folder).mkdir(parents=True)
    face = f'<WatchFace width="450" height="450" clipShape="CIRCLE"><Metadata key="CLOCK_TYPE" value="{"ANALOG" if name == "chrono" else "DIGITAL"}" /><Metadata key="PREVIEW_TIME" value="10:08:36" />{colours()}<Scene backgroundColor="#FF000000">{scene()}</Scene></WatchFace>'
    # Sin sangrías: los espacios que hubiera dentro de un texto se dibujarían. Y el formato solo admite enteros para el sitio y el tamaño
    face = re.sub(r'\b(x|y|width|height|cornerRadius|outlinePadding)="(-?[\d.]+)"', lambda m: f'{m[1]}="{round(float(m[2]))}"', face)
    (here / 'res/raw/watchface.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n' + face, encoding='utf-8')
    (here / 'res/xml/watch_face_info.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<WatchFaceInfo><Preview value="@drawable/preview" /><Category value="CATEGORY_EMPTY" /><AvailableInRetail value="true" /><MultipleInstancesAllowed value="false" /><Editable value="true" /></WatchFaceInfo>\n', encoding='utf-8')
    fonts = ROOT / 'app/src/main/res/font'
    shutil.copy(fonts / 'anton_regular.ttf', here / 'res/font/anton.ttf'); shutil.copy(fonts / 'quicksand_variable.ttf', here / 'res/font/quicksand.ttf')
    shutil.copy(pathlib.Path(__file__).parent / f'preview_{name}.png', here / 'res/drawable-nodpi/preview.png')
    shutil.copy(pathlib.Path(__file__).parent / 'lion.png', here / 'res/drawable-nodpi/lion.png')
    for folder, which, title in (('values', 1, en), ('values-es', 0, es)):
        (here / f'res/{folder}/strings.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>' + ''.join(f'<string name="{k}">{v[which]}</string>' for k, v in WORDS.items()) + f'<string name="name">{title}</string></resources>\n', encoding='utf-8')
    package = f'{APP}.watchfacepush.{name}'
    (here / 'AndroidManifest.xml').write_text(f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{package}" android:versionCode="{VERSION}" android:versionName="{VERSION}">
    <uses-sdk android:minSdkVersion="33" android:targetSdkVersion="34" />
    <uses-feature android:name="android.hardware.type.watch" />
    <application android:label="@string/name" android:hasCode="false">
        <meta-data android:name="com.google.android.wearable.standalone" android:value="true" />
        <property android:name="com.google.wear.watchface.format.version" android:value="2" />
    </application>
</manifest>
''', encoding='utf-8')
    run(aapt2, 'compile', '--dir', here / 'res', '-o', here / 'res.zip')
    run(aapt2, 'link', '-I', android, '--manifest', here / 'AndroidManifest.xml', '-o', here / 'raw.apk', '--auto-add-overlay', '--no-compress-regex', '\\.arsc$', here / 'res.zip')
    run(zipalign, '-f', '4', here / 'raw.apk', here / 'aligned.apk')
    OUT.mkdir(parents=True, exist_ok=True)
    apk = OUT / f'{name}.apk'
    alias = os.environ.get('LION_KEY_ALIAS')
    run('java', '-jar', signer, 'sign', '--ks', os.environ['LION_KEYSTORE'], '--ks-pass', 'env:LION_KEYSTORE_PASSWORD', *(['--ks-key-alias', alias] if alias else []), '--min-sdk-version', '33', '--out', apk, here / 'aligned.apk')
    (OUT / f'{name}.apk.idsig').unlink(missing_ok=True)
    said = run('java', '-jar', validator, f'--apk_path={apk}', f'--package_name={APP}')
    token = re.search(r'(?:token\W+)([A-Za-z0-9+/=:_-]{20,})', said, re.I)
    if not token: sys.exit(f'{name} no pasa: {said[-3000:]}')
    (OUT / f'{name}.txt').write_text(token[1], encoding='utf-8')
    print(f'{name}: {apk.stat().st_size // 1024} KB, validada')


if __name__ == '__main__':
    for one in FACES: make(one, sys.argv[1:6])
    # La app compara esta con la que tiene puesta el reloj, y la cambia si es más nueva
    (OUT / 'version.txt').write_text(str(VERSION), encoding='utf-8')
