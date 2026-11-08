"""The 0.7.5 delta is Hydra motion/rendering only, with all existing data preserved."""
from pathlib import Path
from io import BytesIO
from zipfile import ZipFile
import json, argparse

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

parser=argparse.ArgumentParser();parser.add_argument("--base",default="0.7.4");parser.add_argument("--version",default="0.7.5");args=parser.parse_args()
report = {}
for target in ('1.21.1', '1.21.11', '26.2', '26.3'):
    with ZipFile(ROOT / f'build/releases/{args.base}/guogaology-dimension-{target}-{args.base}.jar') as previous, ZipFile(ROOT / f'build/releases/{args.version}/guogaology-dimension-{target}-{args.version}.jar') as current:
        a, b = entries(previous), entries(current)
    changed = sorted(n for n in a.keys() & b.keys() if a[n] != b[n])
    added = sorted(b.keys() - a.keys())
    assert not a.keys() - b.keys(), (target, a.keys() - b.keys())
    assert not any('/qa/' in n or 'HydraRuntimeCheck' in n for n in b), target
    for name in changed:
        assert '/outer/hydra/' in name or name.endswith(('MANIFEST.MF', 'fabric.mod.json')), (target, name)
        if name.endswith('fabric.mod.json'):
            before, after = json.loads(a[name]), json.loads(b[name])
            before['version'] = after['version']
            # The outer-legacy embedded artifact has the same source-version label.
            if 'jars' in before:
                for row in before['jars']:
                    row['file'] = row['file'].replace(args.base,args.version)
            assert before == after, (target, name)
    for name in added:
        assert '/outer/hydra/' in name or name.endswith('/textures/entity/hydra.png'), (target, name)
    report[target] = dict(changed=changed, added=added, removed=[])
(ROOT / f'build/hydra{args.version.replace(".","")}-package-delta.json').write_text(json.dumps(report, indent=2), encoding='utf8')
print('PASS Hydra motion-only package delta, four targets')
