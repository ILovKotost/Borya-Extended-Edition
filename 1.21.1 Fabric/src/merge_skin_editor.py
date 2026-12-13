import json, sys, zipfile
from pathlib import Path

def merge(main, addon, output):
    with zipfile.ZipFile(main) as m, zipfile.ZipFile(addon) as a:
        meta=json.loads(m.read('fabric.mod.json')); editor=json.loads(a.read('fabric.mod.json'))
        assert meta['id']=='mcfriend' and editor['id']=='borya_skin_editor'
        meta['provides']=list(dict.fromkeys(meta.get('provides',[])+[editor['id']]))
        meta['entrypoints']['client']=list(dict.fromkeys(meta['entrypoints']['client']+editor['entrypoints']['client']))
        meta['mixins'] += [{'config':c,'environment':'client'} for c in editor['mixins'] if c not in [v if isinstance(v,str) else v['config'] for v in meta['mixins']]]
        meta['jars']=meta.get('jars',[])+[v for v in editor['jars'] if v not in meta.get('jars',[])]
        meta['authors']=list(dict.fromkeys(meta['authors']+editor['authors']))
        meta['description'] += ' Встроенный редактор скинов, косметики, звуков и фраз.'
        entries={n:m.read(n) for n in m.namelist() if not n.endswith('/')}
        for n in a.namelist():
            if n.endswith('/') or n in ('fabric.mod.json','META-INF/MANIFEST.MF'): continue
            if n in entries and entries[n]!=a.read(n): raise ValueError('Collision: '+n)
            entries[n]=a.read(n)
        # Preserve Hotfix 1 in case an older base build is passed.
        cfg=json.loads(entries['mcfriend.client.mixins.json'])
        if 'LitematicaBlueprint' in cfg['client'] and 'net/donila/friend/client/mixin/LitematicaBlueprint.class' not in entries:
            cfg['client'].remove('LitematicaBlueprint')
            entries['mcfriend.client.mixins.json']=json.dumps(cfg,indent=2).encode()
        entries['fabric.mod.json']=json.dumps(meta,ensure_ascii=False,indent=2).encode()
        for values in meta['entrypoints'].values():
            for v in values: assert v.replace('.','/')+'.class' in entries,v
        for cfg in meta['mixins']:
            cfg=json.loads(entries[cfg if isinstance(cfg,str) else cfg['config']]); package=cfg['package'].replace('.','/')+'/'
            for group in ('mixins','client','server'):
                for name in cfg.get(group,[]): assert package+name.replace('.','/')+'.class' in entries,name
        for j in meta['jars']: assert j['file'] in entries
        with zipfile.ZipFile(output,'w',zipfile.ZIP_DEFLATED) as z:
            for n,data in entries.items(): z.writestr(n,data)
    with zipfile.ZipFile(output) as z: assert z.testzip() is None
    print('OK:',output,len(entries),'entries')
if __name__=='__main__': merge(*sys.argv[1:])
