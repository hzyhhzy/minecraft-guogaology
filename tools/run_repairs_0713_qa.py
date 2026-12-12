"""Run 0.7.13 regression probes against a binary on an isolated, loopback-only dedicated server."""
import argparse
import json
import os
import socket
import subprocess
import uuid
from pathlib import Path
from zipfile import ZipFile
import run_dedicated_qa as harness


def run(target, suite, baseline):
    if baseline:
        harness.VERSION = '0.7.12'
    root = harness.ROOT
    game = root / 'build/dedicated-qa' / f'fix-{harness.VERSION}-{target}-{suite}-{uuid.uuid4().hex[:8]}'
    with socket.socket() as probe:
        probe.bind(('127.0.0.1', 0))
        port = probe.getsockname()[1]
    command = harness.prepare_server(game, port, False, target=target)
    print(game, flush=True)
    args = (game / 'server.args').read_text().splitlines()
    cp = args[args.index('"-cp"')+1].strip('"').split(os.pathsep)
    cp.extend(str(p) for p in (game/'mods').glob('*.jar'))
    api = next((game/'mods').glob('fabric-api-*.jar'))
    with ZipFile(api) as archive:
        for name in archive.namelist():
            if name.startswith(('META-INF/jars/fabric-lifecycle-events','META-INF/jars/fabric-api-base')) and name.endswith('.jar'):
                jar = game / 'temp' / Path(name).name
                jar.write_bytes(archive.read(name))
                cp.append(str(jar))
    classes = game / 'classes'
    classes.mkdir()
    tests = root / 'tools/tests/repairs0713'
    source = tests/f'{suite}.java'
    if target == '26.2':
        text = source.read_text('utf8').replace(
            'new ItemStack(item(name)).has(net.minecraft.core.component.DataComponents.COMPOSTABLE)',
            'net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.containsKey(item(name))')
        if suite == 'Gameplay':
            text = text.replace('var component=stack.get(DataComponents.COOKING_FUEL);',
                                'return level.fuelValues().burnDuration(stack);').replace(
                                'return component==null?0:component.burnTime().get(null,0);','')
        source = game / 'temp' / source.name
        source.write_text(text, 'utf8')
    compiled = subprocess.run([harness.JAVA/'bin/javac.exe', '-proc:none', '-encoding','UTF-8',
                    '-classpath', os.pathsep.join(cp), '-d', classes, tests/'Regression.java', tests/'Fixture.java', source])
    if compiled.returncode:
        raise SystemExit(compiled.returncode)
    with ZipFile(game/'mods/repairs-probes.jar', 'x') as probe:
        probe.writestr('fabric.mod.json', json.dumps(dict(schemaVersion=1, id='repairs_probes', version='1',
                        environment='server', entrypoints={'server':['dev.guogaology.world.Regression']})))
        for cls in classes.rglob('*.class'):
            probe.write(cls, cls.relative_to(classes))
    report = game/'result.txt'
    (game/'fixture.txt').write_text(suite)
    command[1:1] = ['-XX:ActiveProcessorCount=3','-XX:+UseSerialGC','-Dio.netty.eventLoopThreads=2',
                    '-Dguogaology.testOuter='+str(suite=='Rewards').lower(),
                    '-Dguogaology.probeBaseline='+str(baseline).lower()]
    with (game/'server.properties').open('a') as f:
        f.write('max-tick-time=-1\n')
    with (game/'server.log').open('x', encoding='utf8') as log:
        process = subprocess.Popen(command, cwd=game, stdin=subprocess.PIPE, stdout=log,
                                   stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NO_WINDOW)
        try:
            harness.wait_until(process, lambda: report.exists() and report.stat().st_size > 0, 900, suite)
            harness.loopback_listeners(process,port)
            process.stdin.write(b'stop\n')
            process.stdin.flush()
            assert process.wait(timeout=120) == 0
            print(report.read_text('utf8'), flush=True)
            assert report.read_text('utf8').startswith('PASS ')
            main = next((game/'mods').glob('guogaology-dimension-*.jar'))
            (game/'verified.json').write_text(json.dumps({'minecraft':target,'result':report.read_text('utf8'),
                'sha256':harness.sha(main.read_bytes()),'loopback':True,'shutdown':True}, indent=2))
        finally:
            if process.poll() is None:
                process.kill()
                process.wait()


if __name__=='__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('minecraft',choices=['26.2','26.3'])
    parser.add_argument('suite',choices=['Rewards','Shoreline','WorldSpacing','Gameplay','Orchard','Equipment','Portals','Loot','Compatibility'])
    parser.add_argument('--baseline',action='store_true')
    a = parser.parse_args()
    run(a.minecraft,a.suite,a.baseline)
