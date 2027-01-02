"""La hoja de revisión para el profesional que mira los textos: todas las fichas, con sus fuentes y sitio para contestar. python scripts/suplementos/documento.py salida.html [captura.jpg …]"""
import base64, collections, html, json, pathlib, sys
from arma import arma
S, C = arma('suplementos.txt', False), arma('controladas.txt', True)
GR = dict(proteina=('Proteína', '#2468F2'), rendimiento=('Rendimiento', '#9B45DB'), energia=('Energía y sales', '#B65A09'), salud=('Salud', '#CC3A64'), plantas=('Plantas', '#0C816B'), grasa=('Para perder grasa', '#8F6A00'),
          peptidos=('Péptidos', '#4B5160'), adelgazar=('Medicinas para adelgazar', '#4B5160'), hormonas=('Hormonas', '#4B5160'), sarms=('SARMs y parecidos', '#4B5160'), esteroides=('Esteroides', '#4B5160'), otros=('Otras medicinas', '#4B5160'))
EV = {4: 'Pruebas sólidas', 3: 'Ayuda en algunos casos', 2: 'Pruebas flojas', 1: 'No hace lo que promete'}; AP = dict(aprobada='Es o fue una medicina', estudio='Solo en estudios', animales='Sin datos útiles en personas'); DO = {0: 'Permitido', 1: 'Permitido, con riesgo de contaminación', 2: 'Prohibido', 3: 'Hay que consultarlo'}
e = html.escape; cu = collections.Counter(x['v'] for x in S['items'])
def medidor(v): return f'<span class="ev e{v}"><i></i><i></i><i></i><i></i><b>{EV[v]}</b></span>'
def ficha(x, F):
    w = x['es']; k = F.get('classes', {}).get(x.get('k'), {}).get('es'); P = []
    P.append(('Qué dice la ciencia', w['s']))
    if 'd' in w: P += [('Cuánto se ha estudiado', w['d']), ('Cuándo', w['t'])]
    P.append(('Efectos que puede dar', w['e'] + (' ' + k['e'] if k else ''))); P.append(('Quién debe tener cuidado', w.get('c') or k['c'])); P.append(('Si compite', DO[x['w']]))
    if 'l' in w: P.append(('Situación legal', w['l']))
    if 'x' in x: P.append(('Tope diario que usa la app', f"{x['x']} {x['xm']}"))
    fu = ''.join(f'<li><a href="{e(F["sources"][r]["u"])}">{e(F["sources"][r]["t"])}</a>{" <small>" + e(F["sources"][r]["w"]) + "</small>" if F["sources"][r]["w"] else ""}</li>' for r in x['r'])
    return f'''<article id="f-{x["i"]}" data-g="{x["g"]}" data-b="{e((w["n"] + " " + x.get("a", "")).lower())}"><header style="background:{GR[x["g"]][1]}"><h3>{e(w["n"])}</h3><p>{e(w["q"])}</p></header><div class="cu">{medidor(x["v"]) if "v" in x else f'<span class="ap">{AP[x["st"]]}</span>'}<dl>{"".join(f"<div><dt>{a}</dt><dd>{e(b)}</dd></div>" for a, b in P)}</dl><details><summary>De dónde sale: {len(x["r"])}</summary><ol>{fu}</ol></details>
<fieldset class="no"><legend>Tu revisión</legend><div class="op">{"".join(f'<label><input type="radio" name="r-{x["i"]}" id="r-{x["i"]}-{v}" value="{v}"><span>{t}</span></label>' for v, t in (("bien", "Está bien"), ("cambiar", "Cambiar"), ("quitar", "Quitar")))}</div><textarea id="n-{x["i"]}" rows="2" aria-label="Notas sobre {e(w["n"])}" placeholder="Qué cambiarías y por qué"></textarea></fieldset></div></article>'''
def seccion(F):
    s = ''
    for g in GR:
        it = sorted((x for x in F['items'] if x['g'] == g), key=lambda x: -x.get('v', 0))
        if it: s += f'<section id="g-{g}"><h2>{GR[g][0]} <small>{len(it)}</small></h2><div class="re">{"".join(ficha(x, F) for x in it)}</div></section>'
    return s
fotos = ''.join(f'<img src="data:image/jpeg;base64,{base64.b64encode(pathlib.Path(f).read_bytes()).decode()}" alt="Pantalla de la app">' for f in sys.argv[2:])
solidos = ', '.join(x['es']['n'][0].lower() + x['es']['n'][1:] for x in S['items'] if x['v'] == 4)
CSS = '''
:root{color-scheme:light dark;--bg:light-dark(#F1F2F3,#000);--ca:light-dark(#fff,#151518);--ink:light-dark(#0b0b0d,#fff);--t2:light-dark(#5b5b61,#b4b4b8);--li:light-dark(#dcdde1,#2c2c31);--ce:light-dark(#F1F2F3,#232328);--ac:light-dark(#007687,#4DD0E1)}
:root[data-theme=light]{color-scheme:light}:root[data-theme=dark]{color-scheme:dark}
*{box-sizing:border-box;min-width:0}html{scroll-padding-top:84px}
body{margin:0;background:var(--bg);color:var(--ink);font:500 16px/1.5 Quicksand,"Helvetica Neue",Arial,sans-serif;overflow-x:clip}
h1,h2,h3{font-family:Anton,Impact,sans-serif;font-weight:400;line-height:1.12;margin:0}a{color:var(--ac)}small{color:var(--t2)}
.ba{padding-block:clamp(26px,4vw,52px);padding-inline:max(16px,calc(50vw - 620px))}
#top{background:#CC3A64;color:#fff}#top h1{font-size:clamp(38px,7vw,68px)}#top p{max-width:62ch;font-size:18px;margin:10px 0 0}
.su{display:flex;height:64px;margin:26px 0 10px;gap:4px}.su div{border-radius:18px;padding:8px 14px;color:#fff;background:rgba(0,0,0,.28);overflow:hidden;white-space:nowrap}.su b{font:400 30px/1.1 Anton,Impact,sans-serif;display:block}
.su div:first-child{background:#fff;color:#CC3A64}.le{display:flex;flex-wrap:wrap;gap:6px 22px;font-weight:700}
.pa{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}.pa>div,.av{background:var(--ca);border-radius:30px;padding:18px 20px}.pa h2,.av h2{font-size:25px;margin-bottom:6px}.pa p,.av p{margin:0}.av{margin-top:12px}.av ul{margin:6px 0 0;padding-left:20px}
nav{position:sticky;top:0;z-index:3;background:var(--bg);display:flex;gap:8px;overflow-x:auto;padding:12px max(16px,calc(50vw - 620px));border-bottom:1px solid var(--li)}nav a,nav input{flex:none;height:44px;border-radius:22px;padding:0 16px;background:var(--ca);color:var(--ink);text-decoration:none;font:700 15px/44px Quicksand,Arial,sans-serif;border:0}nav input{width:210px;font-size:16px}
section{padding:0 max(16px,calc(50vw - 620px))}section h2{font-size:34px;margin:40px 4px 14px}section h2 small{font-size:22px}
.re{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,370px),1fr));gap:12px;align-items:start}
article{background:var(--ca);border-radius:30px;overflow:hidden;break-inside:avoid}article header{color:#fff;padding:16px 20px 15px}article h3{font-size:28px}article header p{margin:4px 0 0;font-weight:600}.cu{padding:14px 20px 18px}
dl{margin:10px 0 0}dl div{padding:8px 0;border-top:1px solid var(--li)}dt{font-weight:700;color:var(--t2);font-size:14px}dd{margin:0}
.ev{display:inline-flex;align-items:flex-end;gap:3px;font-size:15px}.ev b{margin-left:7px;line-height:18px}.ev i{width:7px;border-radius:4px;background:var(--li)}.ev i:nth-child(1){height:7px}.ev i:nth-child(2){height:11px}.ev i:nth-child(3){height:15px}.ev i:nth-child(4){height:19px}
.e4{color:light-dark(#1A7437,#4CD964)}.e3{color:light-dark(#0B63B5,#64B5FF)}.e2{color:light-dark(#8A5200,#FFB340)}.e1{color:light-dark(#C4000F,#FF6961)}.e4 i,.e3 i:nth-child(-n+3),.e2 i:nth-child(-n+2),.e1 i:nth-child(1){background:currentColor}.ap{font-weight:700;color:light-dark(#8A5200,#FFB340)}
details{border-top:1px solid var(--li);padding-top:6px}summary{min-height:44px;line-height:44px;font-weight:700;cursor:pointer}ol{margin:0 0 8px;padding-left:22px;font-size:14px;line-height:1.4}ol li{margin-bottom:7px;overflow-wrap:anywhere}
fieldset{border:0;margin:8px 0 0;padding:12px;background:var(--ce);border-radius:22px}legend{float:left;font-weight:700;padding:0;margin-bottom:8px;width:100%}.op{display:flex;gap:6px;clear:both}.op label{flex:1 1 0;position:relative}.op input{position:absolute;opacity:0;inset:0;width:100%;height:100%;margin:0;cursor:pointer}.op span{display:grid;place-items:center;height:44px;border-radius:22px;background:var(--ca);font-weight:700;font-size:15px}.op input:checked+span{background:var(--ink);color:var(--bg)}.op input:focus-visible+span{outline:3px solid var(--ac)}
textarea{width:100%;margin-top:8px;border:0;border-radius:16px;padding:10px 14px;background:var(--ca);color:var(--ink);font:500 16px/1.4 Quicksand,Arial,sans-serif;resize:vertical}
.fo{display:flex;gap:12px;overflow-x:auto;scroll-snap-type:x mandatory;padding-top:14px}.fo img{width:258px;height:560px;object-fit:cover;object-position:left;border-radius:30px;scroll-snap-align:start;flex:none}
#fin{background:#2468F2;color:#fff;margin-top:44px}#fin h2{font-size:34px}#fin button{min-height:54px;border:0;border-radius:27px;padding:0 26px;background:#fff;color:#000;font:700 17px Quicksand,Arial,sans-serif;cursor:pointer}#fin p{max-width:62ch}#cop{width:100%;min-height:160px;background:rgba(0,0,0,.28);color:#fff}
.ro{background:#4B5160;color:#fff;margin-top:44px}.ro h2{font-size:clamp(30px,5vw,46px)}.ro p{max-width:66ch}[hidden]{display:none!important}
@media(max-width:700px){.pa{grid-template-columns:1fr}.su{height:auto;flex-direction:column}.su div{width:100%!important}}
@media print{nav,#fin{display:none}.fo{padding-top:6px;overflow:hidden}.fo img{width:118px;height:256px;border-radius:12px}details::details-content{content-visibility:visible;height:auto}body{background:#fff;color:#000;font-size:10.5px;line-height:1.35}:root{color-scheme:light}section,.ba{padding:10px 0}.re{display:block;columns:2;column-gap:12px}article{border:1px solid #ccc;border-radius:12px;margin-bottom:10px}article h3{font-size:17px}article header,.cu{padding:8px 12px}dl div{padding:4px 0}dt{font-size:9.5px}summary{min-height:0;line-height:1.6}ol{font-size:8.5px}ol li{margin-bottom:2px}fieldset{padding:6px 8px;border-radius:8px}.op span{height:20px;font-size:10px;border:1px solid #999}textarea{border:1px solid #bbb;border-radius:6px;min-height:34px;font-size:10px;margin-top:5px;padding:4px 8px}section h2{font-size:22px;margin:14px 0 8px}#top h1{font-size:38px}#top p{font-size:13px}#top,.ro,#fin{padding:16px;border-radius:12px;-webkit-print-color-adjust:exact}article header,.su div,.ev i{-webkit-print-color-adjust:exact;print-color-adjust:exact}.pa h2,.av h2{font-size:16px}.pa>div,.av{padding:10px;border:1px solid #ccc;border-radius:12px}}
'''
JS = '''{
const K='lion-revision-suplementos',q=(s,d=document)=>[...d.querySelectorAll(s)],st=()=>Object.fromEntries(q('article').map(a=>{const i=a.id.slice(2),r=a.querySelector('input:checked');return[i,{r:r?r.value:'',n:a.querySelector('textarea').value}]}).filter(([,v])=>v.r||v.n));
const pon=o=>Object.entries(o||{}).forEach(([i,v])=>{const r=document.getElementById('r-'+i+'-'+v.r),n=document.getElementById('n-'+i);if(r)r.checked=true;if(n)n.value=v.n||''});
let g={};try{g=JSON.parse(localStorage.getItem(K)||'{}')}catch(e){}pon(g);
const T={bien:'Está bien',cambiar:'Cambiar',quitar:'Quitar','':'Nota'};
const res=()=>{const o=st(),t=q('article').length,h=Object.values(o).filter(v=>v.r).length;document.getElementById('cuenta').textContent=h+' de '+t+' fichas revisadas';return'Revisión de suplementos de LionFitness\\n'+h+' de '+t+' fichas\\n\\n'+q('article').filter(a=>o[a.id.slice(2)]).map(a=>{const v=o[a.id.slice(2)];return'- '+a.querySelector('h3').textContent+': '+T[v.r]+(v.n?'. '+v.n.replace(/\\s+/g,' '):'')}).join('\\n')};
const cop=document.getElementById('cop'),guarda=()=>{try{localStorage.setItem(K,JSON.stringify(st()))}catch(e){}cop.value=res();window.claude?.hot?.snapshot(()=>st())};
addEventListener('input',e=>{if(e.target.id==='busca'){const b=e.target.value.toLowerCase().trim();q('article').forEach(a=>a.hidden=!a.dataset.b.includes(b));q('section').forEach(s=>s.hidden=!q('article:not([hidden])',s).length)}else if(e.target!==cop)guarda()});
document.getElementById('copia').addEventListener('click',async e=>{cop.value=res();try{await navigator.clipboard.writeText(cop.value);e.target.textContent='Copiado'}catch(x){cop.select();e.target.textContent='Selecciónalo y cópialo'}});
window.claude?.hot?.ready?.(d=>{pon(d);cop.value=res()});cop.value=res();
}'''
an = lambda n: f'{n / len(S["items"]) * 100:.1f}%'
P = f'''<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Revisión de suplementos</title>
<meta name="claude:search" content="Hoja de revisión para un entrenador o nutricionista con {len(S["items"])} suplementos y {len(C["items"])} medicinas o sustancias sin aprobar: qué dice la ciencia, cantidades estudiadas, efectos, cuidados y fuentes. Cada ficha se marca como correcta, a cambiar o a quitar, con notas que se copian al final.">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Anton&family=Quicksand:wght@500;600;700&display=swap"><style>{CSS}</style></head><body>
<div id="top" class="ba"><h1>Solo {cu[4]} de {len(S["items"])} suplementos<br>tienen pruebas sólidas</h1><p>Son {e(solidos)}. Estos son los textos que quiere enseñar LionFitness. Antes de que los vea nadie, tiene que revisarlos un profesional.</p>
<div class="su">{"".join(f'<div style="width:{an(cu[v])}"><b>{cu[v]}</b>{EV[v]}</div>' for v in (4, 3, 2, 1))}</div><p>Además, {len(C["items"])} medicinas y sustancias sin aprobar, aparte y sin cantidades.</p></div>
<div class="ba"><div class="pa"><div><h2>Qué te pedimos</h2><p>Lee cada ficha y marca «Está bien», «Cambiar» o «Quitar». Si cambiarías algo, escribe qué y por qué.</p></div><div><h2>En qué fijarte</h2><p>Cantidades, quién debe tener cuidado, y si algo suena a consejo médico. También si falta algún suplemento que uses con tus clientes.</p></div><div><h2>Al terminar</h2><p>Al final de la página hay un botón que copia tu revisión entera para mandarla. Lo que marcas se guarda en este navegador.</p></div></div>
<div class="av"><h2>Cómo se hizo</h2><p>Se consultaron {len({s["u"] for F in (S, C) for s in F["sources"] if "pubmed" in s["u"]})} estudios en PubMed y las páginas del Instituto Australiano del Deporte, EFSA, FDA, USADA, DEA y NHS, el 2 de enero de 2027. Cada ficha enlaza los suyos.</p><ul><li>De cada estudio se leyó la conclusión del resumen, no el artículo entero. Cuatro no tienen resumen.</li><li>Las cantidades son las que se usaron en los estudios. No son una recomendación.</li><li>La situación legal está mirada en EE. UU., Reino Unido y Australia. Falta comprobarla en España y en Latinoamérica.</li><li>Las interacciones con medicinas están resumidas: conviene que las mire un farmacéutico o un médico.</li></ul></div>{f'<div class="av"><h2>Así se ve en la app</h2><div class="fo">{fotos}</div></div>' if fotos else ''}</div>
<nav aria-label="Apartados"><input id="busca" type="search" placeholder="Buscar" aria-label="Buscar una ficha">{"".join(f'<a href="#g-{g}">{GR[g][0]}</a>' for g in GR)}<a href="#fin">Terminar</a></nav>
{seccion(S)}
<div class="ba ro"><h2>Esto no son suplementos</h2><p>Péptidos, hormonas, SARMs, esteroides y otras medicinas. La app los explica para quien pregunta, con sus riesgos y su situación legal. No dice cuánto se toma ni cuál sirve para qué objetivo. Solo se pueden apuntar los que un médico puede recetar. Esta parte debería mirarla también un médico.</p></div>
{seccion(C)}
<div id="fin" class="ba"><h2>Tu revisión</h2><p id="cuenta"></p><button id="copia" type="button">Copiar mi revisión</button><textarea id="cop" readonly aria-label="Tu revisión, para copiarla" rows="7"></textarea></div>
<script>{JS}</script></body></html>'''
pathlib.Path(sys.argv[1]).write_text(P, encoding='utf-8', newline='\n'); print(sys.argv[1], len(P) // 1024, 'KB;', dict(cu), solidos)
