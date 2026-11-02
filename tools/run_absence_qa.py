"""Run the two-player Absence regression on a fresh loopback-only 26.x server."""
import argparse
import json
import os
from pathlib import Path
import socket
import subprocess
import tempfile
import uuid
from zipfile import ZipFile

import run_dedicated_qa as harness


def run(target):
    root = harness.ROOT
    parent = root / 'build/dedicated-qa'
    parent.mkdir(exist_ok=True, parents=True)
    # prepare_server owns directory creation and rejects a preexisting world.
    game = parent / f'absence-{target}-{uuid.uuid4().hex[:8]}'
    with socket.socket() as probe:
        probe.bind(('127.0.0.1', 0))
        port = probe.getsockname()[1]
    command = harness.prepare_server(game, port, False, target=target)
    (game / 'absence-fixture').touch(exist_ok=False)
    args = (game / 'server.args').read_text().splitlines()
    cp = args[args.index('"-cp"') + 1].strip('"').split(os.pathsep)
    cp.extend(str(p) for p in (game / 'mods').glob('*.jar'))
    api = next((game / 'mods').glob('fabric-api-*.jar'))
    with tempfile.TemporaryDirectory(dir=game) as temp:
        scratch = Path(temp)
        with ZipFile(api) as archive:
            for name in archive.namelist():
                if name.startswith(('META-INF/jars/fabric-lifecycle-events', 'META-INF/jars/fabric-api-base')) and name.endswith('.jar'):
                    jar = scratch / Path(name).name
                    jar.write_bytes(archive.read(name))
                    cp.append(str(jar))
        classes = scratch / 'classes'
        classes.mkdir()
        subprocess.run([harness.JAVA / 'bin/javac.exe', '-proc:none', '-classpath',
                        os.pathsep.join(cp), '-d', classes, root / 'tools/tests/absence/AbsenceChecks.java'], check=True)
        with ZipFile(game / 'mods/absence-qa.jar', 'x') as probe:
            probe.writestr('fabric.mod.json', json.dumps(dict(schemaVersion=1, id='absence_qa', version='1',
                            environment='server', entrypoints={'server': ['qa.absence.AbsenceChecks']})))
            for cls in classes.rglob('*.class'):
                probe.write(cls, cls.relative_to(classes))
    report = game / 'absence-result.txt'
    print(game, flush=True)
    with (game / 'server.log').open('x', encoding='utf8') as log:
        process = subprocess.Popen(command, cwd=game, stdin=subprocess.PIPE, stdout=log,
                                   stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NO_WINDOW)
        try:
            harness.wait_until(process, lambda: report.exists() and report.stat().st_size > 0, 180, 'Absence fixture')
            harness.loopback_listeners(process, port)
            process.stdin.write(b'stop\n')
            process.stdin.flush()
            assert process.wait(timeout=90) == 0
            print(report.read_text(), flush=True)
            assert report.read_text().startswith('PASS ')
            main = next((game / 'mods').glob('guogaology-dimension-*.jar'))
            (game / 'verified.json').write_text(json.dumps({'minecraft':target, 'result':report.read_text(),
                'sha256':harness.sha(main.read_bytes()), 'loopback':True, 'shutdown':True}, indent=2))
        finally:
            if process.poll() is None:
                process.kill()
                process.wait()


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('minecraft', choices=['26.2', '26.3'])
    run(parser.parse_args().minecraft)
