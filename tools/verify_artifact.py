#!/usr/bin/env python3
"""Offline structural checks; does not launch Minecraft or execute embedded code."""
from pathlib import Path
import hashlib
import io
import json
import struct
import sys
import zipfile

project = Path(__file__).resolve().parents[1]
artifact = Path(sys.argv[1]) if len(sys.argv) > 1 else project/'build/libs/JiJihack-1.0.4-rebuild.jar'
checks = 0

def check(ok, name):
    global checks
    if not ok:
        raise AssertionError(name)
    checks += 1
    print('[PASS]', name)

with zipfile.ZipFile(artifact) as z:
    names = z.namelist()
    name_set = set(names)
    check(len(names) == len(name_set), 'No duplicate JAR entries')
    check(z.testzip() is None, 'JAR CRC and decompression integrity')
    meta = json.loads(z.read('fabric.mod.json'))
    check(meta['id'] == 'lalahack' and meta['version'] == '1.0.4', 'Original mod identity preserved')
    check(meta['depends']['minecraft'] == '1.21.11', 'Minecraft target version preserved')
    classes = [n for n in names if n.endswith('.class')]
    check(len(classes) == 792, 'Expected 792 compiled main classes')
    for n in classes:
        data = z.read(n)
        check_header = data[:4] == b'\xca\xfe\xba\xbe' and struct.unpack('>HH', data[4:8]) == (0, 65)
        if not check_header:
            raise AssertionError('Unexpected Java class version: '+n)
    check(True, 'All main classes are non-preview Java 21 bytecode')
    for n in ['AutoSpearModule', 'AutoSpearPlusModule', 'ElytraFlyModule', 'ElytraFlyPlusModule']:
        base = 'combat' if n.startswith('AutoSpear') else 'movement'
        check(f'me/alpha432/oyvey/features/modules/{base}/{n}.class' in name_set, 'Module retained: '+n)
    registrations = z.read('me/alpha432/oyvey/manager/ModuleManager.class')
    check(all(n.encode() in registrations for n in ['AutoSpearPlusModule', 'ElytraFlyPlusModule']), 'Plus module registration references retained')
    for scope in ['main', 'client']:
        for entrypoint in meta['entrypoints'][scope]:
            check(entrypoint.replace('.', '/')+'.class' in name_set, scope+' entrypoint exists')
    mixins = json.loads(z.read('lalahack.mixins.json'))
    mixin_classes = mixins.get('mixins', [])+mixins.get('client', [])
    check(all(mixins['package'].replace('.', '/')+'/'+m.replace('.', '/')+'.class' in name_set for m in mixin_classes), f'All {len(mixin_classes)} declared mixins packaged')
    check(z.read(meta['accessWidener']).splitlines()[0] == b'accessWidener\tv2\tintermediary', 'Distribution access widener uses intermediary namespace')
    check('Fabric-Mapping-Namespace: intermediary' in z.read('META-INF/MANIFEST.MF').decode(), 'Distribution mapping namespace correct')
    jars = meta.get('jars', [])
    check(len(jars) == 9, 'All nine original nested dependencies declared')
    for item in jars:
        n = item['file']
        data = z.read(n)
        check(data == (project/'src/main/resources'/n).read_bytes(), 'Nested dependency unchanged: '+Path(n).name)
        with zipfile.ZipFile(io.BytesIO(data)) as nested:
            check(nested.testzip() is None, 'Nested dependency integrity: '+Path(n).name)
    resources = [p for p in (project/'src/main/resources').rglob('*') if p.is_file()]
    check(len(resources) == 169, 'All 169 original resource paths retained')
    for p in resources:
        n = p.relative_to(project/'src/main/resources').as_posix()
        check(n in name_set, 'Resource packaged: '+n)
        if n not in {meta['accessWidener'], 'fabric.mod.json', 'META-INF/MANIFEST.MF'}:
            if z.read(n) != p.read_bytes():
                raise AssertionError('Resource changed by packaging: '+n)
    check(True, 'All resource content unchanged except expected Loom metadata/access-widener remap')
    check(not any(n.startswith('rebuild/') for n in names), 'Test and verifier classes excluded from runtime JAR')
    check('LICENSE_LaLaHack' in name_set, 'Original license retained')

content = artifact.read_bytes()
print('CHECKS', checks, 'PASS')
print('MD5', hashlib.md5(content).hexdigest())
print('SHA256', hashlib.sha256(content).hexdigest())
print('SIZE', len(content))
print('LIMITATION: structure verification is not a Minecraft launch or behavior equivalence test.')