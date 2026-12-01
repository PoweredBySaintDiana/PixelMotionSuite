from pathlib import Path
import subprocess
import sys
import tempfile
import uuid
import zipfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
project = here.parent / 'pixel-suite'
source = project / 'src/dev/pixelsuite/splash'
java = next((tools/'jre').rglob('java.exe'))
android = tools/'platform-35/android.jar'
adb = [tools/'platform-tools/adb.exe', '-s', sys.argv[2]]
remote = '/data/local/tmp/pms-native-icons-' + uuid.uuid4().hex + '.jar'
with tempfile.TemporaryDirectory() as directory:
    root = Path(directory)
    classes = root/'classes'
    classes.mkdir()
    sources = [source/name for name in ('SplashPolicy.java', 'LayerImage.java', 'NativeIconBridge.java', 'LaunchOrigin.java', 'ShellSplash.java')]
    sources += list((here/'nativeicons').rglob('*.java'))
    subprocess.run([java, '-jar', tools/'ecj.jar', '-8', '-proc:none', '-nowarn', '-cp', android, '-d', classes, *sources], check=True)
    jar = root/'program.jar'
    with zipfile.ZipFile(jar, 'w') as built:
        for file in classes.rglob('*.class'):
            built.write(file, file.relative_to(classes))
    dex = root/'test.jar'
    subprocess.run([java, '-cp', tools/'r8.jar', 'com.android.tools.r8.D8', '--min-api', '28', '--lib', android, '--output', dex, jar], check=True)
    subprocess.run([*adb, 'push', dex, remote], check=True)
    try:
        subprocess.run([*adb, 'shell', 'chmod', '0444', remote], check=True)
        package = subprocess.check_output([*adb, 'shell', 'pm', 'path', 'dev.nativecomplements.module'], text=True).strip()
        args = [package.removeprefix('package:').splitlines()[0]] if package.startswith('package:') else []
        subprocess.run([*adb, 'shell', 'env', 'CLASSPATH='+remote, 'app_process', '/system/bin', 'dev.pixelsuite.splash.NativeIconDeviceTest', *args], check=True, timeout=30)
        subprocess.run([*adb, 'shell', 'env', 'CLASSPATH='+remote, 'app_process', '/system/bin', 'dev.pixelsuite.splash.ShellHookDeviceTest'], check=True, timeout=30)
    finally:
        subprocess.run([*adb, 'shell', 'rm', '-f', remote], check=True, timeout=10)
