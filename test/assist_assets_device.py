"""Render the actual Q corner dex off screen, with no changes to the live SystemUI."""
from pathlib import Path
import argparse,shlex,subprocess,tempfile,zipfile

parser=argparse.ArgumentParser()
parser.add_argument('tools',type=Path);parser.add_argument('serial');parser.add_argument('apk',type=Path);parser.add_argument('output',type=Path)
args=parser.parse_args()
repo=Path(__file__).resolve().parents[1];tools=args.tools.resolve();java=next((tools/'jre').rglob('java.exe'))
adb=[str(tools/'platform-tools/adb.exe'),'-s',args.serial]
apk='/data/local/tmp/pixel-assist-offscreen.apk';dex='/data/local/tmp/pixel-assist-offscreen.dex';png='/data/local/tmp/pixel-assist-offscreen.png'
with tempfile.TemporaryDirectory() as folder:
    root=Path(folder);classes=root/'classes';dexdir=root/'dex';dexdir.mkdir()
    stubs=list((repo/'pixel-suite/compile-only/de/robv/android/xposed').rglob('*.java'))
    sources=list((repo/'pixel-suite/src/dev/pixelsuite/assist').glob('*.java'))
    sources += [repo/'pixel-suite/src/dev/pixelsuite/back/LegacySupport.java']
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',tools/'platform-35/android.jar','-d',classes,
                    repo/'test/AssistAssetsDeviceTest.java',*sources,*stubs],check=True)
    jar=root/'probe.jar'
    with zipfile.ZipFile(jar,'w') as z:
        for file in classes.rglob('*.class'):z.write(file,file.relative_to(classes))
    subprocess.run([java,'-cp',tools/'r8.jar','com.android.tools.r8.D8','--release','--min-api','29','--lib',tools/'platform-35/android.jar',
                    '--output',dexdir,jar],check=True)
    try:
        subprocess.run(adb+['push',str(args.apk.resolve()),apk],check=True,timeout=30)
        subprocess.run(adb+['push',str(dexdir/'classes.dex'),dex],check=True,timeout=30)
        command='CLASSPATH='+shlex.quote(dex+':'+apk)+' app_process /system/bin dev.pixelsuite.assist.AssistAssetsDeviceTest '+shlex.quote(png)
        result=subprocess.run(adb+['shell','su','-c',shlex.quote(command)],capture_output=True,timeout=50)
        text=(result.stdout+result.stderr).decode('utf-8',errors='replace');print(text)
        if result.returncode or 'PASS original Q assistant corners' not in text:raise RuntimeError('Off-screen assistant probe failed')
        args.output.parent.mkdir(parents=True,exist_ok=True)
        subprocess.run(adb+['pull',png,str(args.output.resolve())],check=True,timeout=30)
    finally:
        try:
            subprocess.run(adb+['shell','rm','-f',apk,dex,png],check=False,timeout=15)
        except subprocess.SubprocessError:
            print('Device disconnected during temporary-file cleanup; probe result above is retained.')
