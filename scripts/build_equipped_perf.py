"""Build the standalone Gradle benchmark and record the artifact used for a run."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
BUILT_JAR = ROOT / 'build/perf-libs/emfattachments-perf-1.21.1.jar'


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--release', type=Path, help='Existing product jar to verify stays unchanged')
    parser.add_argument('--release-sha', help='Expected SHA-256 of --release')
    parser.add_argument('--output', type=Path, default=ROOT / 'verification/performance-equipped/perf-build.json')
    parser.add_argument('--jar-output', type=Path, default=BUILT_JAR)
    parser.add_argument('--instance-mods', type=Path, help='Compile against this pack')
    parser.add_argument('--first-person-api', type=Path, help='FirstPerson compile-only dependency')
    parser.add_argument('--first-person-api-sha', help='Expected SHA-256 of --first-person-api')
    args = parser.parse_args()
    jar = args.jar_output.resolve()
    report = args.output.resolve()
    release = args.release.resolve() if args.release else None
    if args.release_sha and not release:
        parser.error('--release-sha requires --release')
    if args.first_person_api_sha and not args.first_person_api:
        parser.error('--first-person-api-sha requires --first-person-api')
    if release in (jar, BUILT_JAR, report) or report in (jar, BUILT_JAR):
        parser.error('Use separate paths for the benchmark jar, report and release')
    release_hash = sha(release) if release else None
    if args.release_sha and release_hash != args.release_sha.lower():
        parser.error('Release SHA-256 mismatch')

    wrapper = ROOT / ('gradlew.bat' if os.name == 'nt' else 'gradlew')
    command = [str(wrapper), 'perfModJar', '--console=plain']
    api_record = None
    if args.instance_mods:
        command.append('-PinstanceMods=' + str(args.instance_mods.resolve()))
    if args.first_person_api:
        api = args.first_person_api.resolve()
        api_hash = sha(api)
        if args.first_person_api_sha and api_hash != args.first_person_api_sha.lower():
            parser.error('FirstPerson SHA-256 mismatch')
        with ZipFile(api) as archive:
            archive.getinfo('dev/tr7zw/firstperson/api/FirstPersonAPI.class')
        api_record = dict(path=str(api), sha256=api_hash, bytes=api.stat().st_size,
                          gameRuntimeInstallation=False, bundledInPerfJar=False)
        command.append('-PfirstPersonJar=' + str(api))
    subprocess.run(command, cwd=ROOT, check=True)
    with ZipFile(BUILT_JAR) as archive:
        archive.getinfo('META-INF/neoforge.mods.toml')
        archive.getinfo('dev/caleb/emfattachments/perf/EquippedPerformanceMod.class')
        for name in archive.namelist():
            if name.endswith('.jar') or (name.endswith('.class') and not name.startswith('dev/caleb/emfattachments/perf/')):
                raise ValueError(f'Unexpected benchmark artifact entry: {name}')
    if jar != BUILT_JAR:
        jar.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(BUILT_JAR, jar)
    if release and sha(release) != release_hash:
        raise ValueError(f'Release changed during build: {release}')

    record = dict(artifact=str(jar), sha256=sha(jar), bytes=jar.stat().st_size,
                  releaseUnchangedSha256=release_hash, productionClassesOnCompileClasspath=False,
                  firstPersonCompileOnlyApi=api_record,
                  sourceSha256={p.relative_to(ROOT).as_posix(): sha(p)
                                for p in sorted((ROOT / 'src/perfmod').rglob('*')) if p.is_file()},
                  builderSha256=sha(Path(__file__)), buildGradleSha256=sha(ROOT / 'build.gradle'))
    report.parent.mkdir(parents=True, exist_ok=True)
    if report.exists():
        previous = json.loads(report.read_text(encoding='utf-8'))
        archived = report.with_name('perf-build-' + previous['sha256'][:12] + '.json')
        if not archived.exists():
            shutil.copy2(report, archived)
    report.write_text(json.dumps(record, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({k: v for k, v in record.items() if k != 'sourceSha256'}))


if __name__ == '__main__':
    main()
