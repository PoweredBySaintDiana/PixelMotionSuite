"""Render original signal instances together on Android; requires root ADB and installed module."""
from pathlib import Path
import argparse
import shlex
import subprocess
import tempfile
import zipfile

parser = argparse.ArgumentParser()
parser.add_argument('tools', type=Path)
parser.add_argument('serial')
args = parser.parse_args()
tools = args.tools.resolve()
repo = Path(__file__).resolve().parents[1]
project = repo / 'pixel-suite'
java = next((tools / 'jre').rglob('java.exe'))
adb = [str(tools / 'platform-tools/adb.exe'), '-s', args.serial]
device_dex = '/data/local/tmp/pixel-status-isolation.dex'
base = subprocess.check_output(adb + ['shell', 'pm', 'path', 'dev.pixelmotion.a10.recents'], text=True)
base = base.strip().removeprefix('package:')
if not base.startswith('/data/app/') or '\n' in base or not base.endswith('/base.apk'):
    raise RuntimeError('Expected one installed module base APK')

with tempfile.TemporaryDirectory(prefix='status-assets-device-') as temp:
    root = Path(temp)
    classes = root / 'classes'
    production = project / 'src/dev/pixelsuite'
    subprocess.run([java, '-jar', tools / 'ecj.jar', '-8', '-proc:none', '-nowarn',
                    '-cp', tools / 'platform-35/android.jar', '-d', classes,
                    repo / 'test/StatusAssetsDeviceTest.java',
                    production / 'status/StatusIconAssets.java', production / 'status/LegacyGraphics.java',
                    production / 'status/StatusIconTint.java',
                    production / 'FeatureConfig.java',
                    project / 'compile-only/de/robv/android/xposed/XSharedPreferences.java'], check=True)
    jar = root / 'probe.jar'
    with zipfile.ZipFile(jar, 'w') as archive:
        for path in classes.rglob('*.class'):
            archive.write(path, path.relative_to(classes))
    dex = root / 'dex'
    dex.mkdir()
    subprocess.run([java, '-cp', tools / 'r8.jar', 'com.android.tools.r8.D8', '--release',
                    '--min-api', '29', '--lib', tools / 'platform-35/android.jar', '--output', dex, jar], check=True)
    subprocess.run(adb + ['push', str(dex / 'classes.dex'), device_dex], check=True)
    try:
        command = ('CLASSPATH=' + shlex.quote(device_dex + ':' + base)
                   + ' app_process /system/bin dev.pixelsuite.status.StatusAssetsDeviceTest --isolation')
        result = subprocess.run(adb + ['shell', 'su', '-c', command], capture_output=True, text=True)
        print(result.stdout, end='')
        if result.returncode or 'PASS 12 simultaneous' not in result.stdout:
            raise RuntimeError(result.stderr or 'Device isolation probe failed')
    finally:
        subprocess.run(adb + ['shell', 'rm', '-f', device_dex], check=True)
