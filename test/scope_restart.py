from pathlib import Path
import argparse
import subprocess
import tempfile

parser=argparse.ArgumentParser()
parser.add_argument('tools',type=Path)
parser.add_argument('--scripts',type=Path)
args=parser.parse_args()
repo=Path(__file__).resolve().parents[1]
java=next((args.tools/'jre').rglob('java.exe'))
with tempfile.TemporaryDirectory() as folder:
    out=Path(folder)
    subprocess.run([java,'-jar',args.tools/'ecj.jar','-8','-proc:none','-nowarn','-d',out,
                    repo/'pixel-suite/src/dev/pixelsuite/ScopeRestarter.java',repo/'test/ScopeRestartTest.java'],check=True)
    subprocess.run([java,'-cp',out,'dev.pixelsuite.ScopeRestartTest'],check=True)
    if args.scripts:
        args.scripts.mkdir(parents=True,exist_ok=True)
        for target in ('launcher','systemui','motion','google'):
            script=subprocess.check_output([java,'-cp',out,'dev.pixelsuite.ScopeRestartTest',target]).decode()
            (args.scripts/(target+'.sh')).write_text(script,encoding='utf-8',newline='\n')
