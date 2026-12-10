"""Off-screen clock test. Pushes an uninstalled APK and never changes the real lockscreen."""
from pathlib import Path
import argparse,shlex,subprocess,tempfile,zipfile

parser=argparse.ArgumentParser()
parser.add_argument('tools',type=Path);parser.add_argument('serial');parser.add_argument('apk',type=Path);parser.add_argument('output',type=Path)
args=parser.parse_args()
repo=Path(__file__).resolve().parents[1];tools=args.tools.resolve();java=next((tools/'jre').rglob('java.exe'))
adb=[str(tools/'platform-tools/adb.exe'),'-s',args.serial]
apk='/data/local/tmp/pixel-clock-offscreen.apk';dex='/data/local/tmp/pixel-clock-offscreen.dex';png='/data/local/tmp/pixel-clock-offscreen.png'
with tempfile.TemporaryDirectory() as folder:
    root=Path(folder);classes=root/'classes';dexdir=root/'dex';dexdir.mkdir()
    stubs=list((repo/'pixel-suite/compile-only/de/robv/android/xposed').rglob('*.java'))
    sources=list((repo/'pixel-suite/src/dev/pixelsuite/clock').glob('*.java'))
    sources += list((repo/'pixel-suite/src/dev/pixelsuite/shade').glob('*.java'))
    stubs=[p for p in stubs if p.name!='XposedBridge.java']
    stubs += [repo/'test/recording/de/robv/android/xposed/XposedBridge.java']
    sources += [repo/'pixel-suite/src/dev/pixelsuite/FeatureConfig.java',repo/'pixel-suite/src/dev/pixelsuite/back/LegacySupport.java']
    sources += [repo/'pixel-suite/src/dev/pixelsuite/status'/f'{name}.java' for name in ('StatusIconAssets','LegacyGraphics')]
    sources += [repo/'test/InlineSmartspaceDeviceTest.java',repo/'test/RTileIconsDeviceTest.java',repo/'test/TilePanelDeviceTest.java']
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',tools/'platform-35/android.jar','-d',classes,
                    repo/'test/ClockAssetsDeviceTest.java',*sources,*stubs],check=True)
    jar=root/'probe.jar'
    with zipfile.ZipFile(jar,'w') as z:
        for file in classes.rglob('*.class'):z.write(file,file.relative_to(classes))
    subprocess.run([java,'-cp',tools/'r8.jar','com.android.tools.r8.D8','--release','--min-api','29','--lib',tools/'platform-35/android.jar',
                    '--output',dexdir,jar],check=True)
    try:
        subprocess.run(adb+['push',str(args.apk.resolve()),apk],check=True,timeout=40)
        subprocess.run(adb+['push',str(dexdir/'classes.dex'),dex],check=True,timeout=40)
        command='CLASSPATH='+shlex.quote(dex+':'+apk)+' app_process /system/bin dev.pixelsuite.clock.ClockAssetsDeviceTest '+shlex.quote(apk)+' '+shlex.quote(png)
        result=subprocess.run(adb+['shell','su','-c',shlex.quote(command)],capture_output=True,timeout=50)
        text=(result.stdout+result.stderr).decode('utf-8',errors='replace');print(text)
        if result.returncode or 'PASS actual Q clock' not in text:raise RuntimeError('Off-screen clock probe failed')
        args.output.parent.mkdir(parents=True,exist_ok=True)
        subprocess.run(adb+['pull',png,str(args.output.resolve())],check=True)
    finally:
        subprocess.run(adb+['shell','rm','-f',apk,dex,png],check=False)
