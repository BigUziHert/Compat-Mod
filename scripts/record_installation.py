import argparse
import hashlib
import json
from datetime import datetime, timezone
from pathlib import Path
from build_version import MOD_VERSION as version, ROOT as root, release_jar

parser = argparse.ArgumentParser(description='Record the installed build after testing in both FirstPerson modes.')
parser.add_argument('--instance', type=Path, default=Path.home() / 'curseforge/minecraft/Instances/Modded Minecraft')
parser.add_argument('--configuration-snapshot', type=Path,
                    help='Pre-install JSON with firstPersonActive and config SHA-256 values to verify')
args = parser.parse_args()
instance = args.instance
mods = instance / 'mods'
out = root / 'verification'
name = release_jar().name

def digest(path):
    value = hashlib.sha256()
    with path.open('rb') as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b''):
            value.update(chunk)
    return value.hexdigest().upper()

main_hash = digest(root / 'build/libs' / name)
assert digest(mods / name) == main_hash, 'Installed artifact differs from built artifact'
assert digest(root / '.local/client/mods' / name) == main_hash, 'Tested artifact differs from installed artifact'
assert digest(root / '.local/without-firstperson/.local/client/mods' / name) == main_hash, 'Absent-FirstPerson tested artifact differs'
assert not list(mods.glob('fpm_x_compat-*')), 'Rejected companion remains in the mods directory'
assert [p.name for p in mods.glob('emf-attachments-compat-*.jar*')] == [name], 'Duplicate or test harness found'
assert not list((root / '.local/without-firstperson/.local/client/mods').glob('firstperson-*.jar')), 'Physical-absence runtime still contains active FirstPerson'
assert list((root / '.local/client/mods').glob('firstperson-*.jar')), 'FirstPerson-present runtime lacks FirstPerson'
firstperson_active = bool(list(mods.glob('firstperson-*.jar')))
config_evidence = {}
if args.configuration_snapshot:
    before = json.loads(args.configuration_snapshot.read_text(encoding='utf-8-sig'))
    assert firstperson_active == before['firstPersonActive'], 'FirstPerson activation changed'
    for config_name, expected_hash in before['configs'].items():
        assert digest(instance / 'config' / config_name) == expected_hash.upper(), f'Config changed: {config_name}'
    config_evidence = dict(configurationSnapshot=str(args.configuration_snapshot),
                           preservedConfigSha256=before['configs'], firstPersonActivationPreserved=True)
    if 'firstperson.json' in before['configs']:
        config_evidence.update(firstPersonConfigUnchanged=True,
                               firstPersonConfigSha256=before['configs']['firstperson.json'].upper())

out.mkdir(exist_ok=True)
current_record = out / 'environment.json'
if current_record.exists():
    previous = json.loads(current_record.read_text())
    if previous['mainJar'] != name or previous['mainSha256'] != main_hash:
        previous_version = previous['mainJar'].removeprefix('emf-attachments-compat-1.21.1-').removesuffix('.jar')
        archive = out / f'environment-{previous_version}-{previous["mainSha256"][:12]}.json'
        if not archive.exists():
            archive.write_text(json.dumps(previous, indent=2), encoding='utf-8')
data = {
    'recordedAtUtc': datetime.now(timezone.utc).isoformat(),
    'minecraft': '1.21.1', 'neoforge': json.loads((instance / 'minecraftinstance.json').read_text(
        encoding='utf-8-sig'))['baseModLoader']['forgeVersion'], 'mainJar': name, 'mainSha256': main_hash,
    'installedEqualsTested': True,
    'replacedCompanionAbsent': True,
    'firstPersonEnabled': firstperson_active,
    **config_evidence,
    'harnessInstalledInUserInstance': False,
    'testHarnessSha256': digest(root / 'build/libs' / f'emf-attachments-compat-1.21.1-{version}-test-harness.jar'),
    'mods': [{'name': p.name, 'sha256': digest(p)} for p in sorted(mods.glob('*.jar'))],
    'resourcePacks': [{'name': p.name, 'sha256': digest(p)} for p in sorted((instance / 'resourcepacks').glob('*.zip'))],
}
(out / 'environment.json').write_text(json.dumps(data, indent=2), encoding='utf-8')
print(json.dumps({k:v for k,v in data.items() if k not in ('mods', 'resourcePacks')}, indent=2))
