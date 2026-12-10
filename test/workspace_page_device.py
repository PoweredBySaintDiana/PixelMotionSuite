"""Exercise native page entry and module offsets with Android animator clocks."""
from pathlib import Path
import argparse,subprocess,tempfile,zipfile,shlex
p=argparse.ArgumentParser();p.add_argument('tools',type=Path);p.add_argument('serial');p.add_argument('output',type=Path);args=p.parse_args()
repo=Path(__file__).resolve().parents[1];tools=args.tools.resolve();java=next((tools/'jre').rglob('java.exe'));adb=[str(tools/'platform-tools/adb.exe'),'-s',args.serial];remote='/data/local/tmp/pixel-page-handoff-test4.dex'
with tempfile.TemporaryDirectory() as folder:
 root=Path(folder);classes=root/'classes';dex=root/'dex';dex.mkdir()
 sources=list((repo/'pixel-suite/src/dev/pixelmotion/a11/motion').glob('*.java'))+[repo/'pixel-suite/src/dev/pixelsuite/FeatureConfig.java',repo/'test/WorkspacePageDeviceTest.java']
 sources += list((repo/'pixel-suite/src/dev/pixelsuite/splash').glob('*.java'))
 sources += [p for p in (repo/'pixel-suite/compile-only').rglob('*.java') if p.name!='XposedBridge.java']+[repo/'test/recording/de/robv/android/xposed/XposedBridge.java']
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',tools/'platform-35/android.jar','-d',classes,*sources],check=True)
 jar=root/'probe.jar'
 with zipfile.ZipFile(jar,'w') as z:
  for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes))
 subprocess.run([java,'-cp',tools/'r8.jar','com.android.tools.r8.D8','--release','--min-api','29','--lib',tools/'platform-35/android.jar','--output',dex,jar],check=True)
 subprocess.run(adb+['push',dex/'classes.dex',remote],check=True,timeout=40)
 cmd='CLASSPATH='+shlex.quote(remote)+' app_process /system/bin dev.pixelmotion.a11.motion.WorkspacePageDeviceTest'
 result=subprocess.run(adb+['shell','su','-c',shlex.quote(cmd)],capture_output=True,timeout=40);text=(result.stdout+result.stderr).decode(errors='replace');print(text)
 args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(text,encoding='utf-8')
 if result.returncode or 'PASS workspace page device probe:' not in text:raise RuntimeError('Native workspace test failed')
