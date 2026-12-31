"""Las carátulas del reloj: escribe su formato (Watch Face Format), las arma, las firma y las valida.

Van dentro de la app del reloj, en wear/src/main/assets/faces, y es ella quien las pone. Google pide que cada una pase su validador, que da una clave que va al lado.
    python3 scripts/caratulas/caratulas.py <aapt2> <zipalign> <apksigner.jar> <android.jar> <validador.jar>
La firma sale de LION_KEYSTORE y LION_KEYSTORE_PASSWORD, como la de prueba: tiene que ser siempre la misma, o el reloj no deja poner la nueva encima de la vieja.
"""
import os, pathlib, re, shutil, subprocess, sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
WORK = ROOT / 'build' / 'caratulas'
OUT = pathlib.Path(os.environ.get('LION_FACES_OUT') or ROOT / 'wear' / 'src' / 'main' / 'assets' / 'faces')
APP = 'com.schwarckstudio.lionfitness'
# De qué app salen sus datos. Con la de depuración se pueden mirar en un emulador: LION_FACES_SOURCE=com.schwarckstudio.lionfitness.debug
SOURCE = os.environ.get('LION_FACES_SOURCE') or APP
VERSION = 1
# Las mismas que los acentos de la app: el fondo, el claro de los segundos y las rayas, y el hondo de las burbujas
TONES = [('blue', 'Azul', 'Blue', '#2468F2'), ('green', 'Verde', 'Green', '#24833F'), ('red', 'Rojo', 'Red', '#C72F5E'), ('orange', 'Naranja', 'Orange', '#C2560A'), ('teal', 'Turquesa', 'Teal', '#0B7C67'), ('purple', 'Morado', 'Purple', '#8A3BC9'), ('white', 'Hueso', 'Bone', '#8C8F98')]


def mix(color, other, much):
    a, b = (tuple(int(c[k:k + 2], 16) for k in (1, 3, 5)) for c in (color, other))
    return '#FF' + ''.join('%02X' % round(x * much + y * (1 - much)) for x, y in zip(a, b))


def colours():
    options = ''.join(f'<ColorOption id="{name}" displayName="tone_{name}" colors="{mix(c, "#000000", 1)} {mix(c, "#FFFFFF", .34)} {mix(c, "#02040A", .3)}" />' for name, _, _, c in TONES)
    return f'<UserConfigurations><ColorConfiguration id="tone" displayName="tone" defaultValue="blue">{options}</ColorConfiguration></UserConfigurations>'


MAIN, PALE, DEEP = '[CONFIGURATION.tone.0]', '[CONFIGURATION.tone.1]', '[CONFIGURATION.tone.2]'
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


def bubble(slot, x, y, side, policy, name, tone=None):
    """Una burbuja redonda: el icono y su dato, o con anillo si lo que dan va de menos a más."""
    icon = side * .3
    ring = side * .06
    def words(size, top): return f'<PartText x="0" y="{top}" width="{side}" height="{side * .4}"><Text align="CENTER"><Font family="quicksand" size="{size}" weight="BOLD" color="#FFFFFFFF"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text></PartText>'
    def image(top): return f'<PartImage x="{(side - icon) / 2}" y="{top}" width="{icon}" height="{icon}" tintColor="#FFFFFFFF"><Image resource="[COMPLICATION.MONOCHROMATIC_IMAGE]" /></PartImage>'
    ground = f'<PartDraw x="0" y="0" width="{side}" height="{side}">{HIDE}<Ellipse x="0" y="0" width="{side}" height="{side}"><Fill color="{tone or DEEP}" /></Ellipse></PartDraw>'
    arc = f'<PartDraw x="0" y="0" width="{side}" height="{side}">{HIDE}<Arc centerX="{side / 2}" centerY="{side / 2}" width="{side - ring * 2.4}" height="{side - ring * 2.4}" startAngle="0" endAngle="360"><Stroke color="#33FFFFFF" thickness="{ring}" cap="ROUND" /></Arc><Arc centerX="{side / 2}" centerY="{side / 2}" width="{side - ring * 2.4}" height="{side - ring * 2.4}" startAngle="0" endAngle="1"><Transform target="endAngle" value="clamp(([COMPLICATION.RANGED_VALUE_VALUE] - [COMPLICATION.RANGED_VALUE_MIN]) / ([COMPLICATION.RANGED_VALUE_MAX] - [COMPLICATION.RANGED_VALUE_MIN]), 0, 1) * 360" /><Stroke color="{PALE}" thickness="{ring}" cap="ROUND" /></Arc></PartDraw>'
    both = image(side * .16) + words(side * .27, side * .46)
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="{x}" y="{y}" width="{side}" height="{side}" supportedTypes="RANGED_VALUE SHORT_TEXT SMALL_IMAGE MONOCHROMATIC_IMAGE EMPTY">{policy}<BoundingOval x="0" y="0" width="{side}" height="{side}" />
<Complication type="RANGED_VALUE">{ground}{arc}{both}</Complication>
<Complication type="SHORT_TEXT">{ground}{both}</Complication>
<Complication type="SMALL_IMAGE"><PartImage x="0" y="0" width="{side}" height="{side}">{HIDE}<Image resource="[COMPLICATION.SMALL_IMAGE]" /></PartImage></Complication>
<Complication type="MONOCHROMATIC_IMAGE">{ground}{image((side - icon) / 2)}</Complication></ComplicationSlot>'''


def bar(slot, x, y, w, h, policy, name):
    """La píldora de abajo: lo que toca, con su nombre entero."""
    icon = h * .5
    return f'''<ComplicationSlot slotId="{slot}" displayName="{name}" x="{x}" y="{y}" width="{w}" height="{h}" supportedTypes="LONG_TEXT SHORT_TEXT EMPTY">{policy}<BoundingRoundBox x="0" y="0" width="{w}" height="{h}" outlinePadding="4" cornerRadius="{h / 2}" />
''' + ''.join(f'''<Complication type="{kind}"><PartDraw x="0" y="0" width="{w}" height="{h}">{HIDE}<RoundRectangle x="0" y="0" width="{w}" height="{h}" cornerRadiusX="{h / 2}" cornerRadiusY="{h / 2}"><Fill color="#FFFFFFFF" /></RoundRectangle></PartDraw>
<PartImage x="{h * .34}" y="{(h - icon) / 2}" width="{icon}" height="{icon}" tintColor="{MAIN}">{HIDE}<Image resource="[COMPLICATION.MONOCHROMATIC_IMAGE]" /></PartImage>
<PartText x="{h * .8}" y="0" width="{w - h * 1.1}" height="{h}">{HIDE}<Text align="CENTER" ellipsis="TRUE" maxLines="1"><Font family="quicksand" size="{h * .43}" weight="BOLD" color="#FF101114"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text></PartText>
<PartText x="0" y="0" width="{w}" height="{h}" alpha="0"><Variant mode="AMBIENT" target="alpha" value="170" /><Text align="CENTER" ellipsis="TRUE" maxLines="1"><Font family="quicksand" size="{h * .4}" weight="BOLD" color="#FFFFFFFF"><Template>%s<Parameter expression="[COMPLICATION.TEXT]" /></Template></Font></Text></PartText></Complication>''' for kind in ('LONG_TEXT', 'SHORT_TEXT')) + '</ComplicationSlot>'


def day(x, y, w, h, size, align='CENTER'):
    return f'<PartText x="{x}" y="{y}" width="{w}" height="{h}"><Variant mode="AMBIENT" target="alpha" value="150" /><Text align="{align}"><Font family="quicksand" size="{size}" weight="BOLD" color="{PALE}"><Template>%s %s<Parameter expression="[DAY_OF_WEEK_S]" /><Parameter expression="[DAY]" /></Template></Font></Text></PartText>'


def body():
    """Enciende los músculos de lo que toca hoy y cambia sola cada día: el dibujo se lo da la app como una complicación con foto."""
    whole = f'''<ComplicationSlot slotId="0" displayName="slot_body" x="0" y="0" width="450" height="450" supportedTypes="PHOTO_IMAGE EMPTY">{source("BodyComplication", "PHOTO_IMAGE", "EMPTY", "EMPTY")}<BoundingBox x="190" y="0" width="260" height="450" />
<Complication type="PHOTO_IMAGE"><PartImage x="0" y="0" width="450" height="450">{HIDE}<Image resource="[COMPLICATION.PHOTO_IMAGE]" /></PartImage></Complication></ComplicationSlot>'''
    return (f'<PartDraw x="0" y="0" width="450" height="450">{HIDE}<Ellipse x="0" y="0" width="450" height="450"><Fill color="{DEEP}" /></Ellipse></PartDraw>' + whole + seconds()
            + clock('hh', 62, 60, 190, 128, 116, '#FFFFFFFF', 'START', 190) + clock('mm', 62, 178, 190, 128, 116, PALE, 'START', 150) + day(66, 304, 200, 34, 26, 'START')
            + bar(1, 110, 350, 230, 58, source('NextComplication', 'LONG_TEXT', 'NEXT_EVENT', 'LONG_TEXT'), 'slot_bar')
            + bubble(2, 338, 236, 78, source('WeekComplication', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE'), 'slot_right'))


def iron():
    """La hora en grande y dos burbujas."""
    return (ticks() + seconds() + clock('hh', 85, 34, 280, 190, 172, '#FFFFFFFF', quiet=200) + clock('mm', 85, 212, 280, 190, 172, PALE, quiet=150)
            + bubble(0, 34, 183, 84, source('NextComplication', 'SMALL_IMAGE', 'STEP_COUNT', 'SHORT_TEXT'), 'slot_left', MAIN) + bubble(1, 332, 183, 84, source('WeekComplication', 'RANGED_VALUE', 'WATCH_BATTERY', 'RANGED_VALUE'), 'slot_right'))


FACES = {'body': ('LionFitness Cuerpo', 'LionFitness Body', body), 'iron': ('LionFitness Hierro', 'LionFitness Iron', iron)}
WORDS = {'tone': ('Color', 'Colour'), 'slot_body': ('El cuerpo de hoy', 'Today’s body'), 'slot_bar': ('Abajo', 'Bottom'), 'slot_left': ('Izquierda', 'Left'), 'slot_right': ('Derecha', 'Right')} | {f'tone_{n}': (es, en) for n, es, en, _ in TONES}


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
