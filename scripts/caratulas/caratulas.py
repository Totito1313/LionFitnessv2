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
VERSION = 5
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


def curved(angle, wide, size, what, color='#FFFFFFFF', pattern='%s', extra=''):
    """Un texto que sigue el borde, con el centro en ese ángulo. [what]: lo que pone, o varias cosas separadas por una barra. Por abajo se le da la vuelta para que no quede boca abajo."""
    below = 100 < angle < 260
    far = (207 + size * .36) if below else (207 - size * .36)
    start, end, turn = (angle + wide / 2, angle - wide / 2, 'COUNTER_CLOCKWISE') if below else (angle - wide / 2, angle + wide / 2, 'CLOCKWISE')
    template = f'<Template>{pattern}' + ''.join(f'<Parameter expression="{one}" />' for one in what.split('|')) + '</Template>'
    return f'<PartText x="0" y="0" width="450" height="450">{extra}<TextCircular centerX="225" centerY="225" width="{far * 2}" height="{far * 2}" startAngle="{start}" endAngle="{end}" direction="{turn}" align="CENTER" ellipsis="TRUE"><Font family="quicksand" size="{size}" weight="BOLD" color="{color}">{template}</Font></TextCircular></PartText>'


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
    first, last = min(sign - 6, a0 - 4, text - 12), max(sign + 6, a1 + 4, text + 12)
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


def picture(slot, name, x, y, w, h, who, bounds=None):
    """Un hueco que llena la app con un dibujo suyo. Lo que caiga fuera de [bounds] se recorta, y lo de dentro responde al toque; sin ellos, el hueco entero."""
    bounds = bounds or f'<BoundingBox x="0" y="0" width="{w}" height="{h}" />'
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
    """Enciende los músculos de lo que toca hoy y cambia sola cada día: el dibujo se lo da la app como una complicación con foto. Arriba, los días de la semana; abajo, a los lados del centro, que es de Wear OS, la fecha y el tiempo."""
    return (sunset() + picture(0, 'slot_body', 0, 0, 450, 450, 'BodyComplication', '<BoundingBox x="196" y="60" width="204" height="270" />') + picture(5, 'slot_days', 0, 0, 450, 450, 'DaysComplication', arched(308, 412)) + clock('hh', 74, 92, 180, 114, 102, '#FFFFFFFF', 'START', 190) + clock('mm', 74, 200, 180, 114, 102, PALE, 'START', 150)
            + edge(3, 'slot_edge_left', 224, 232, 288, 299, ours('KilosGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(4, 'slot_edge_right', 61, 69, 121, 133, BATTERY, 13)
            + bar(1, 113, 334, 224, 60, ours('NextComplication', 'LONG_TEXT', 'NEXT_EVENT', 'LONG_TEXT'), 'slot_bar')
            + curved(201, 30, 21, '[DAY_OF_WEEK_S]|[DAY]', PALE, '%s %s', '<Variant mode="AMBIENT" target="alpha" value="150" />')
            + curved(158, 26, 21, '[WEATHER.TEMPERATURE]', PALE, '%s°', f'{HIDE}<Transform target="alpha" value="[WEATHER.IS_AVAILABLE] ? 255 : 0" />'))


def board():
    """Todo a la vista: tres burbujas, la hora con segundos y los kilos de cada semana. En el borde, cuatro medidas."""
    ghost = f'<PartText x="264" y="158" width="126" height="104">{HIDE}<Text align="START"><Font family="anton" size="82" color="#00000000"><Outline width="2" color="{PALE}"><Template>:%s<Parameter expression="[SECOND_Z]" /></Template></Outline></Font></Text></PartText>'
    return (sunset(.35) + clock('hh:mm', 56, 158, 210, 104, 82, '#FFFFFFFF', 'END', 200) + ghost + day(150, 134, 150, 28, 22)
            + edge(0, 'slot_top_left', 262, 270, 332, 345, ours('WeekGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(1, 'slot_top_right', 13, 21, 68, 81, ours('KilosGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE'), 12)
            + edge(2, 'slot_bottom_right', 99, 107, 143, 157, ours('StreakGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(3, 'slot_bottom_left', 192, 200, 238, 249, BATTERY, 10)
            + bubble(4, 91, 56, 80, ours('MusclesComplication'), 'slot_left') + bubble(5, 183, 32, 84, ours('NextComplication'), 'slot_middle', MAIN) + bubble(6, 279, 56, 80, ours('RecordComplication'), 'slot_right')
            + picture(7, 'slot_board', 96, 270, 258, 88, 'BoardComplication', '<BoundingBox x="0" y="0" width="258" height="88" />'))


def iron():
    """La hora en grande y, por dentro de los números, el cuerpo de lo que toca: va debajo, y encima una capa negra con los números recortados. En reposo, o sin dibujo, se ven los números de siempre."""
    hour = lambda color, quiet=None: clock('hh', 85, 24, 280, 212, 196, color, quiet=quiet)
    minute = lambda color, quiet=None: clock('mm', 85, 214, 280, 212, 196, color, quiet=quiet)
    hole = lambda y, what: f'<PartText x="85" y="{y}" width="280" height="212" blendMode="DST_OUT"><Text align="CENTER"><Font family="anton" size="196" color="#FFFFFFFF"><Template>%s<Parameter expression="{what}" /></Template></Font></Text></PartText>'
    # Con algo de transparencia el grupo se pinta aparte y se posa entero: si no, los números borrarían también el cuerpo
    cut = (f'<Group name="cut" x="0" y="0" width="450" height="450" alpha="254">{HIDE}<PartDraw x="0" y="0" width="450" height="450"><Rectangle x="0" y="0" width="450" height="450"><Fill color="#FF000000" /></Rectangle></PartDraw>'
           + hole(24, '[IS_24_HOUR_MODE] ? [HOUR_0_23_Z] : [HOUR_1_12_Z]') + hole(214, '[MINUTE_Z]') + '</Group>')
    return (hour('#FFFFFFFF', 200) + minute(PALE, 150) + picture(2, 'slot_body', 0, 0, 450, 450, 'IronComplication', '<BoundingBox x="85" y="20" width="280" height="410" />') + cut
            + ticks() + seconds() + bubble(0, 30, 186, 78, ours('NextComplication'), 'slot_left', MAIN) + bubble(1, 342, 186, 78, ours('WeekComplication'), 'slot_right'))


def depth():
    """La hora detrás de ti: primero la luz, encima los números y, delante, el cuerpo."""
    return (picture(0, 'slot_light', 0, 0, 450, 450, 'DepthComplication') + clock('hh:mm', 35, 58, 380, 184, 150, '#FFFFFFFF', quiet=190) + picture(1, 'slot_body', 0, 0, 450, 450, 'DepthBodyComplication', '<BoundingBox x="40" y="90" width="370" height="330" />')
            + day(150, 26, 150, 28, 21, color='#FFFFFFFF') + bar(2, 126, 352, 198, 56, ours('NextComplication', 'LONG_TEXT', 'NEXT_EVENT', 'LONG_TEXT'), 'slot_bar'))


def figure():
    """Tu semana entera en un cuerpo, con la hora a los lados."""
    return (picture(0, 'slot_body', 133, 20, 184, 410, 'FigureComplication') + clock('hh', 22, 140, 124, 130, 108, '#FFFFFFFF', quiet=190) + clock('mm', 304, 140, 124, 130, 108, PALE, quiet=150) + day(26, 262, 116, 28, 21, color='#FFFFFFFF')
            + edge(1, 'slot_bottom_left', 205, 213, 240, 252, ours('KilosGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')) + edge(2, 'slot_bottom_right', 110, 118, 145, 157, ours('WeekGauge', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')))


def ring(slot, name, far, tone, policy):
    """Una corona entera: se cierra al llegar a lo suyo. El icono va en las doce y la cifra, donde acaba la vuelta, hasta que lo lleno llega a ella."""
    def one(end, alpha, move): return f'<PartDraw x="0" y="0" width="450" height="450" alpha="{alpha}"><Arc centerX="225" centerY="225" width="{far * 2}" height="{far * 2}" startAngle="0" endAngle="{end}">{move}<Stroke color="{tone}" thickness="23" cap="ROUND" /></Arc></PartDraw>'
    def full(share):
        size = 17
        text = far - size * .36
        said = f'<PartText x="0" y="0" width="450" height="450"><Transform target="alpha" value="{share} &lt; 0.84 ? 255 : 0" /><TextCircular centerX="225" centerY="225" width="{text * 2}" height="{text * 2}" startAngle="312" endAngle="352" direction="CLOCKWISE" align="END" ellipsis="TRUE"><Font family="quicksand" size="{size}" weight="BOLD" color="#FFFFFFFF"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></TextCircular></PartText>'
        return one(360, 56, '') + one(1, 255, f'<Transform target="endAngle" value="{share} * 360" />') + said + icon(225 - 9, 225 - far - 9, 18, '#FF0A0C12')
    group = lambda what: f'<Group name="ring{slot}" x="0" y="0" width="450" height="450">{HIDE}{what}</Group>'
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="0" y="0" width="450" height="450" supportedTypes="RANGED_VALUE GOAL_PROGRESS EMPTY">{policy}<BoundingArc centerX="225" centerY="225" width="{far * 2 + 25}" height="{far * 2 + 25}" startAngle="0" endAngle="359.99" thickness="26" direction="CLOCKWISE" />
''' + ''.join(f'<Complication type="{kind}">{group(full(share))}</Complication>' for kind, share in FILLS) + '</ComplicationSlot>'


def rings():
    """Lo que llevas de la semana, cerrándose: días, series y kilos. Cada corona es un hueco: valen también las de otras apps."""
    whole = lambda who: ours(who, 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE')
    return (ring(0, 'slot_outside', 207, '#FFFFFFFF', whole('WeekGauge')) + ring(1, 'slot_middle', 180, PALE, whole('SetsGauge')) + ring(2, 'slot_inside', 153, MAIN, whole('KilosGauge'))
            + day(150, 140, 150, 28, 22, color='#FFB9BCC5') + clock('hh:mm', 95, 164, 260, 122, 98, '#FFFFFFFF', quiet=200) + bubble(3, 196, 292, 58, ours('NextComplication'), 'slot_bottom', MAIN))


def week():
    """Siete píldoras, tan altas como los kilos de cada día."""
    return sunset() + clock('hh:mm', 85, 44, 280, 112, 92, '#FFFFFFFF', quiet=200) + picture(0, 'slot_days', 50, 164, 350, 222, 'PillsComplication') + day(150, 388, 150, 28, 21)


def month():
    """El calendario del mes, en calor."""
    return sunset() + clock('hh:mm', 85, 36, 280, 112, 92, '#FFFFFFFF', quiet=200) + picture(0, 'slot_month', 66, 150, 318, 232, 'MonthComplication')


def orbit():
    """La hora en grande y los minutos dando la vuelta por el borde, con el botón de lo que toca."""
    whole = 'x="0" y="0" width="450" height="450"'
    glow = f'<PartDraw {whole}>{HIDE}<Ellipse {whole}><Fill color="{DUSK}" /></Ellipse><Ellipse {whole}><Fill color="#FF000000"><RadialGradient centerX="225" centerY="196" radius="300" colors="#00000000 #FF000000" positions="0 0.94" /></Fill></Ellipse></PartDraw>'
    def circle(end, alpha, thick, quiet, move=''): return f'<PartDraw {whole} alpha="{alpha}">{quiet}<Arc centerX="225" centerY="225" width="380" height="380" startAngle="0" endAngle="{end}">{move}<Stroke color="{PALE}" thickness="{thick}" cap="ROUND" /></Arc></PartDraw>'
    way = circle(360, 44, 3, '') + circle(1, 255, 9, HIDE, '<Transform target="endAngle" value="[MINUTE] * 6" />')
    disc = lambda side, color: f'<Ellipse x="{35 - side / 2}" y="{35 - side / 2}" width="{side}" height="{side}"><Fill color="{color}" /></Ellipse>'
    # Abajo, en el centro, Wear OS pone su icono al entrenar: esos cinco minutos la bola va por dentro, para que no los tape
    ball = (f'<Group name="ball" x="190" y="0" width="70" height="70" pivotX="0.5" pivotY="0.5"><Transform target="angle" value="0 - [MINUTE] * 6" /><Transform target="y" value="([MINUTE] &gt;= 28 &amp;&amp; [MINUTE] &lt;= 32) ? 38 : 0" />'
            f'<PartDraw x="0" y="0" width="70" height="70">{disc(70, "#FF000000")}{disc(58, "#FFFFFFFF")}</PartDraw><PartText x="0" y="12" width="70" height="46"><Text align="CENTER"><Font family="anton" size="31" color="#FF101114"><Template>%s<Parameter expression="[MINUTE_Z]" /></Template></Font></Text></PartText></Group>')
    minute = f'<Group name="minute" {whole} pivotX="0.5" pivotY="0.5"><Variant mode="AMBIENT" target="alpha" value="170" /><Transform target="angle" value="[MINUTE] * 6" />{ball}</Group>'
    return (glow + way + clock('h', 85, 64, 280, 184, 160, '#FFFFFFFF', quiet=200) + day(150, 246, 150, 28, 22) + bar(0, 129, 288, 192, 54, ours('NextComplication', 'LONG_TEXT', 'NEXT_EVENT', 'LONG_TEXT'), 'slot_bar') + minute)


FACES = {'body': ('LionFitness Cuerpo', 'LionFitness Body', body), 'board': ('LionFitness Tablero', 'LionFitness Board', board), 'iron': ('LionFitness Hierro', 'LionFitness Iron', iron), 'depth': ('LionFitness Profundidad', 'LionFitness Depth', depth), 'figure': ('LionFitness Silueta', 'LionFitness Silhouette', figure), 'rings': ('LionFitness Anillos', 'LionFitness Rings', rings), 'week': ('LionFitness Semana', 'LionFitness Week', week), 'month': ('LionFitness Mes', 'LionFitness Month', month), 'orbit': ('LionFitness Órbita', 'LionFitness Orbit', orbit)}
WORDS = {'tone': ('Color', 'Colour'), 'slot_body': ('El cuerpo de hoy', 'Today’s body'), 'slot_bar': ('Abajo', 'Bottom'), 'slot_left': ('Izquierda', 'Left'), 'slot_right': ('Derecha', 'Right'), 'slot_middle': ('Centro', 'Middle'), 'slot_bottom': ('Abajo', 'Bottom'), 'slot_board': ('Los kilos', 'Weight'), 'slot_days': ('Los días', 'The days'), 'slot_light': ('La luz', 'The light'), 'slot_month': ('El mes', 'The month'), 'slot_outside': ('La de fuera', 'Outer'), 'slot_inside': ('La de dentro', 'Inner'), 'slot_edge_left': ('Borde izquierdo', 'Left edge'), 'slot_edge_right': ('Borde derecho', 'Right edge'), 'slot_top_left': ('Borde, arriba a la izquierda', 'Edge, top left'), 'slot_top_right': ('Borde, arriba a la derecha', 'Edge, top right'), 'slot_bottom_right': ('Borde, abajo a la derecha', 'Edge, bottom right'), 'slot_bottom_left': ('Borde, abajo a la izquierda', 'Edge, bottom left')} | {f'tone_{n}': (es, en) for n, es, en, _ in TONES}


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
    face = f'<WatchFace width="450" height="450" clipShape="CIRCLE"><Metadata key="CLOCK_TYPE" value="DIGITAL" /><Metadata key="PREVIEW_TIME" value="10:08:36" />{colours()}<Scene backgroundColor="#FF000000">{scene()}</Scene></WatchFace>'
    # Sin sangrías: los espacios que hubiera dentro de un texto se dibujarían. Y el formato solo admite enteros para el sitio y el tamaño
    face = re.sub(r'\b(x|y|width|height|cornerRadius|outlinePadding)="(-?[\d.]+)"', lambda m: f'{m[1]}="{round(float(m[2]))}"', face)
    (here / 'res/raw/watchface.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n' + face, encoding='utf-8')
    (here / 'res/xml/watch_face_info.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<WatchFaceInfo><Preview value="@drawable/preview" /><Category value="CATEGORY_EMPTY" /><AvailableInRetail value="true" /><MultipleInstancesAllowed value="false" /><Editable value="true" /></WatchFaceInfo>\n', encoding='utf-8')
    fonts = ROOT / 'app/src/main/res/font'
    shutil.copy(fonts / 'anton_regular.ttf', here / 'res/font/anton.ttf'); shutil.copy(fonts / 'quicksand_variable.ttf', here / 'res/font/quicksand.ttf')
    shutil.copy(pathlib.Path(__file__).parent / f'preview_{name}.png', here / 'res/drawable-nodpi/preview.png')
    for folder, which, title in (('values', 1, en), ('values-es', 0, es)):
        (here / f'res/{folder}/strings.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>' + ''.join(f'<string name="{k}">{v[which]}</string>' for k, v in WORDS.items()) + f'<string name="name">{title}</string></resources>\n', encoding='utf-8')
    package = f'{APP}.watchfacepush.{name}'
    (here / 'AndroidManifest.xml').write_text(f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{package}" android:versionCode="{VERSION}" android:versionName="{VERSION}">
    <uses-sdk android:minSdkVersion="33" android:targetSdkVersion="34" />
    <uses-feature android:name="android.hardware.type.watch" />
    <application android:label="@string/name" android:hasCode="false">
        <meta-data android:name="com.google.android.wearable.standalone" android:value="true" />
        <property android:name="com.google.wear.watchface.format.version" android:value="{4 if name == "iron" else 2}" />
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
    for one in os.environ.get('LION_FACES_ONLY', ' '.join(FACES)).split(): make(one, sys.argv[1:6])
    # La app compara esta con la que tiene puesta el reloj, y la cambia si es más nueva
    (OUT / 'version.txt').write_text(str(VERSION), encoding='utf-8')
