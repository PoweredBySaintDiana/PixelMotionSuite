from pathlib import Path
import subprocess
import sys
import tempfile

project = Path(__file__).resolve().parents[1]
tools = Path(sys.argv[1]).resolve()
java = next((tools / 'jre').rglob('java.exe'))
android = tools / 'platform-35/android.jar'
source = project / 'pixel-suite/src/dev/pixelsuite'
with tempfile.TemporaryDirectory() as temp:
    root = Path(temp)
    fixtures = []
    for name, body in {
        'android.os.SystemClock': 'public class SystemClock { public static long elapsedRealtime(){return 200000;} }',
        'android.util.Log': 'public class Log { public static int i(String tag,String text){return 0;} }',
    }.items():
        file = root / (name.replace('.', '/') + '.java')
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text('package ' + name.rsplit('.', 1)[0] + ';' + body, encoding='utf-8')
        fixtures.append(file)
    sources = list((source / 'location').glob('*.java')) + [source / 'network' / f for f in ('CurrentNetwork.java', 'NetworkModes.java')]
    stubs = list((project / 'pixel-suite/compile-only/de/robv/android/xposed').rglob('*.java'))
    tests = [project / 'test' / f for f in ('LocationMergeTest.java', 'NetworkModesCheck.java', 'CurrentNetworkCheck.java')]
    subprocess.run([java, '-jar', tools / 'ecj.jar', '-8', '-proc:none', '-nowarn', '-cp', android,
                    '-d', root, *sources, *stubs, *tests, *fixtures], check=True)
    for name in ('location.LocationMergeTest', 'network.NetworkModesCheck', 'network.CurrentNetworkCheck'):
        subprocess.run([java, '-cp', str(root) + ';' + str(android), 'dev.pixelsuite.' + name], check=True)
