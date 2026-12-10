"""Use an isolated native theme controller; never commit or install its test overlays."""
from pathlib import Path
import argparse,shlex,subprocess,tempfile,zipfile

parser=argparse.ArgumentParser()
parser.add_argument('tools',type=Path);parser.add_argument('serial');parser.add_argument('apk',type=Path)
args=parser.parse_args();repo=Path(__file__).resolve().parents[1];tools=args.tools.resolve()
java=next((tools/'jre').rglob('java.exe'));adb=[str(tools/'platform-tools/adb.exe'),'-s',args.serial]
apk='/data/local/tmp/pixel-appearance-probe.apk';dex='/data/local/tmp/pixel-appearance-probe.dex'
with tempfile.TemporaryDirectory() as folder:
    root=Path(folder);classes=root/'classes';dexdir=root/'dex';dexdir.mkdir()
    stubs=list((repo/'pixel-suite/compile-only/de/robv/android/xposed').rglob('*.java'))
    stubs=[p for p in stubs if p.name!='XposedBridge.java']
    stubs += [repo/'test/recording/de/robv/android/xposed/XposedBridge.java']
    sources=list((repo/'pixel-suite/src/dev/pixelsuite/appearance').glob('*.java'))
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',tools/'platform-35/android.jar','-d',classes,
                    *sorted((repo/'test').glob('*CornersDeviceTest.java')),repo/'test/AppearanceAssetsDeviceTest.java',
                    *sources,*stubs],check=True)
    jar=root/'probe.jar'
    with zipfile.ZipFile(jar,'w') as z:
        for file in classes.rglob('*.class'):
            # Load the production classes from the APK under test.
            if file.relative_to(classes).parts[0] == 'de' or 'DeviceTest' in file.stem:
                z.write(file,file.relative_to(classes))
    subprocess.run([java,'-cp',tools/'r8.jar','com.android.tools.r8.D8','--release','--min-api','29','--lib',tools/'platform-35/android.jar',
                    '--output',dexdir,jar],check=True)
    try:
        subprocess.run(adb+['push',str(args.apk.resolve()),apk],check=True,timeout=30)
        subprocess.run(adb+['push',str(dexdir/'classes.dex'),dex],check=True,timeout=30)
        command='CLASSPATH='+shlex.quote(dex+':'+apk)+' app_process /system/bin dev.pixelsuite.appearance.AppearanceAssetsDeviceTest'
        result=subprocess.run(adb+['shell','su','-c',shlex.quote(command)],capture_output=True,timeout=45)
        text=(result.stdout+result.stderr).decode('utf-8',errors='replace');print(text)
        if result.returncode or 'PASS Android 17 appearance' not in text:raise RuntimeError('Native appearance probe failed')
    finally:
        try:subprocess.run(adb+['shell','rm','-f',apk,dex],check=False,timeout=10)
        except subprocess.SubprocessError:print('Device unavailable for temporary-file cleanup.')
