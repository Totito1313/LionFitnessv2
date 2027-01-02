"""Junta el catálogo de suplementos en lo que lee la app, y comprueba que nada quede sin inglés, sin fuente o con dosis donde no debe haberla.
python scripts/suplementos/arma.py    Los títulos de PubMed están en estudios.json."""
import json, pathlib, re, sys
AQUI = pathlib.Path(__file__).resolve().parent; APP = AQUI.parents[1] / 'app/src'
def bloques(f):
    for b in re.split(r'(?m)^@', (AQUI / f).read_text(encoding='utf-8'))[1:]:
        cab, *ls = b.rstrip().split('\n'); d = {}
        for l in ls:
            if l.startswith('#') or not l.strip(): continue
            k, v = l.split(':', 1); d[k] = [x.strip() for x in v.split('||')]
        yield cab.split(), d
# Lo que suma al día y no debe pasarse, de quien lo dice: EFSA, salvo el magnesio y el zinc, del NIH
TOPES = dict(cafeina=(400, 'mg'), vitd=(100, 'mcg'), vite=(300, 'mg'), teverde=(800, 'mg'), magnesio=(350, 'mg'), zinc=(40, 'mg'))
URL = json.loads((AQUI / 'fuentes.json').read_text(encoding='utf-8')); EST = json.loads((AQUI / 'estudios.json').read_text(encoding='utf-8'))
def arma(f, controladas):
    fu, ix, it = [], {}, []
    def fuente(r):
        if r not in ix:
            ix[r] = len(fu)
            if r.isdigit(): e = EST[r]; fu.append(dict(t=e['t'].rstrip('.'), w=f"{e['j']}, {e['y']}", u=f'https://pubmed.ncbi.nlm.nih.gov/{r}/'))
            else: fu.append(dict(t=URL[r][0], w='', u=URL[r][1]))
        return ix[r]
    for cab, d in bloques(f):
        if controladas: i, g, est, dop, cla, *refs = cab; x = dict(i=i, g=g, st=est, w=int(dop), k=cla)
        else: i, g, ev, un, dop, *refs = cab; x = dict(i=i, g=g, v=int(ev), m=un, w=int(dop))
        pide = 'nqsel' if controladas else 'nqsdtec'
        assert refs, f'{i}: sin fuentes'; assert set(pide) <= set(d), f'{i}: falta {set(pide) - set(d)}'; assert all(len(d[k]) == 2 and all(d[k]) for k in pide), f'{i}: sin inglés'
        if controladas: assert not re.search(r'\d\s*(mg|mcg|ml|g|UI|IU)\b', ' '.join(' '.join(d[k]) for k in pide)), f'{i}: lleva una cantidad'
        if 'a' in d: x['a'] = d['a'][0]
        if i in TOPES: x['x'] = TOPES[i][0]; x['xm'] = TOPES[i][1]
        x['es'] = {k: d[k][0] for k in pide}; x['en'] = {k: d[k][1] for k in pide}; x['r'] = [fuente(r) for r in refs]; it.append(x)
    assert len({x['i'] for x in it}) == len(it), 'hay repetidos'
    s = dict(sources=fu, items=it)
    if controladas:
        s['classes'] = {c[0]: dict(es={k: v[0] for k, v in d.items()}, en={k: v[1] for k, v in d.items()}) for c, d in bloques('clases.txt')}; assert {x['k'] for x in it} <= set(s['classes'])
    return s
if __name__ == '__main__':
    for f, c, sal in (('suplementos.txt', False, 'review/assets/supplements.json'), ('controladas.txt', True, 'review/assets/substances.json')):
        s = arma(f, c); p = APP / sal; p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(s, ensure_ascii=False, separators=(',', ':')), encoding='utf-8', newline='\n'); print(sal, len(s['items']), 'fichas,', len(s['sources']), 'fuentes,', p.stat().st_size // 1024, 'KB')
