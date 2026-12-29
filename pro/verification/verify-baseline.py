from pathlib import Path
import subprocess, json
BASE='6def2ffa29a4e27a754beac03588f9cfcabf93cb'
def git(*args):
    return subprocess.check_output(['git',*args])
def tree(ref):
    rows=git('ls-tree','-rz',ref).split(b'\0')
    result={}
    for row in rows:
        if not row: continue
        meta,path=row.split(b'\t',1)
        result[path.decode()]=meta.decode()
    return result
old=tree(BASE)
now=tree('HEAD')
# Pro extensions outside pro/ are approved by exact Git blob and mode, not a wildcard.
manifest=json.loads(Path('pro/verification/approved-extensions.json').read_text())
assert manifest['base']==BASE
prior=tree(manifest['prior'])
approved=tree(manifest['approved'])
records=manifest['entries']
paths={e['path'] for e in records}
assert len(paths)==len(records)
assert not (set(old)-set(now)),set(old)-set(now)
changed={p for p in old if old[p]!=now[p]}
added=set(now)-set(old)
external_added={p for p in added if not p.startswith('pro/')}
assert changed|external_added==paths,(changed|external_added)^paths
def blob(rows,p):
    return rows[p].split()[2] if p in rows else None
for e in records:
    p=e['path']
    assert not p.startswith('pro/') and e['reason']
    assert blob(old,p)==e['base'],('base blob mismatch',p)
    assert blob(prior,p)==e['prior'],('prior blob mismatch',p)
    assert blob(approved,p)==e['approved'],('approved blob mismatch',p)
    assert now[p]==approved[p],('unauthorized content or mode change',p)
for p in ('sync-fmv-motion-gallery.yml','sync-work-gallery.yml'):
    assert "if: github.ref == 'refs/heads/main'" in Path('.github/workflows',p).read_text()
registry=json.loads(Path('pro/materials/registry.json').read_text())
assert len(registry['materials'])==6
assert all(Path(m['reference']).is_file() for m in registry['materials'])
tokens=json.loads(Path('pro/materials/tokens.json').read_text())
assert Path(tokens['inherits']).is_file()
assert tokens['check']['drawMs']==280 and tokens['softInput']['radius']==17
print(f'Baseline preserved: {len(old)} tracked blobs, {len(changed)} exact approved modified baseline blobs, {len(external_added)} exact approved external additions')
