"""Verify original R vectors and their narrowly declared tint substitutions."""
from pathlib import Path
import hashlib,json,re
repo=Path(__file__).resolve().parents[1]
proof=json.loads((repo/'pixel-suite/legacy-tile-icons/provenance.json').read_text())
for record in proof['resources']:
    original=(repo/record['original']).read_bytes();actual=(repo/record['output']).read_bytes()
    assert hashlib.sha256(original).hexdigest()==record['sha256']
    assert hashlib.sha256(actual).hexdigest()==record['output_sha256']
    expected=re.sub(r' android:tint="[^"]+"','',original.decode())
    expected=expected.replace('@android:color/white','#ffffffff').replace('@color/white','#ffffffff')
    assert expected.encode()==actual,record['source']
    assert '<vector ' in expected and 'android:pathData=' in expected
print('PASS',len(proof['resources']),'original Android 11 vectors; paths, viewport, intrinsic dimensions and alpha retained; native tint only')
module=(repo/'pixel-suite/src/dev/pixelsuite/PixelSuiteModule.java').read_text()
assert 'FeatureConfig.enabled(FeatureConfig.CLASSIC_TILE_ICONS, false)' in module
assert 'dev.pixelsuite.shade.RTileIcons.install(pkg.classLoader)' in module
assert 'ClassicPanelAdapter' not in module and 'RShadeMotion' not in module
print('PASS restored test38: only independent original tile artwork added; no old panel or motion adapters')
