"""Build coordinates shared by the development and verification scripts."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]


def read_setting(path, pattern):
    match = re.search(pattern, path.read_text(encoding='utf-8'), re.MULTILINE)
    if not match:
        raise ValueError(f'Missing build setting matching {pattern} in {path}')
    return match[1]


MOD_VERSION = read_setting(ROOT / 'build.gradle', r"^version = '([^']+)'")
NEOFORGE_VERSION = read_setting(ROOT / 'gradle.properties', r'^neoForgeVersion=(\S+)$')


def release_jar(version=MOD_VERSION):
    return ROOT / 'build/libs' / f'emf-attachments-compat-1.21.1-{version}.jar'
