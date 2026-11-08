"""Guard the experimental Hydra-only production delta versus 0.7.3."""
from pathlib import Path
from io import BytesIO
from zipfile import ZipFile
import json

ROOT = Path(__file__).resolve().parents[3]

def entries(archive):
    result = {}
    for name in archive.namelist():
        if name.startswith('META-INF/jars/guogaology-outer-legacy-'):
            with ZipFile(BytesIO(archive.read(name))) as nested:
                result.update({'outer-legacy!/' + n: data for n, data in entries(nested).items()})
        else:
            result[name] = archive.read(name)
    return result

report = {}
for target in ('1.21.1', '1.21.11', '26.2', '26.3'):
    with ZipFile(ROOT / f'build/releases/0.7.3/guogaology-dimension-{target}-0.7.3.jar') as previous, ZipFile(ROOT / f'build/releases/0.7.4/guogaology-dimension-{target}-0.7.4.jar') as current:
        a, b = entries(previous), entries(current)
    old, new = set(a), set(b)
    changed = sorted(n for n in old & new if a[n] != b[n])
    added = sorted(new - old)
    assert not old - new, (target, old - new)
    assert not any(n.startswith(('data/', 'outer-legacy!/data/')) for n in changed + added), target
    assert not any('/qa/' in n or 'HydraRuntimeCheck' in n for n in new), target
    for name in changed:
        assert name.endswith(('lang/zh_cn.json', 'lang/en_us.json', 'CreativeCatalog.class', 'GuogaologyMod.class', 'GuogaologyClient.class', 'MANIFEST.MF', 'fabric.mod.json', 'guogaology.mixins.json')), (target, name)
        if name.endswith(('lang/zh_cn.json', 'lang/en_us.json')):
            before, after = json.loads(a[name]), json.loads(b[name])
            assert all(after.get(k) == v for k, v in before.items()), (target, name)
        if name.endswith('guogaology.mixins.json'):
            assert json.loads(a[name]) == json.loads(b[name]), (target, name)
    for name in added:
        assert '/outer/hydra/' in name or name.endswith('/hydra_spawn_egg.json'), (target, name)
    report[target] = dict(changed=changed, added=added, removed=[])
(ROOT / 'build/hydra-package-delta.json').write_text(json.dumps(report, indent=2), encoding='utf8')
print('PASS Hydra-only package delta, four targets')
