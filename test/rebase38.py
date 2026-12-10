"""Ensure unrelated runtime sources are exactly the verified test38 snapshot."""
from pathlib import Path
import hashlib,zipfile
repo=Path(__file__).resolve().parents[1]
baseline=repo.parent/'outputs/PixelMotionSuite-v2.4.1-test38-source.zip'
assert hashlib.sha256(baseline.read_bytes()).hexdigest()=='0202ca77044d8bcbbcfe7625e9e8cdb90d413b2364bf02f68bd2fb5e5ea6dae6'
allowed={
 'pixel-suite/AndroidManifest.xml',
 'pixel-suite/src/dev/pixelsuite/FeatureConfig.java',
 'pixel-suite/src/dev/pixelsuite/PixelSuiteModule.java',
 'pixel-suite/src/dev/pixelsuite/SettingsActivity.java',
 'pixel-suite/src/dev/pixelsuite/clock/ClassicClock.java',
 'pixel-suite/src/dev/pixelsuite/clock/ClockPlacement.java',
 'pixel-suite/src/dev/pixelsuite/clock/ForecastPlacement.java',
 'pixel-suite/src/dev/pixelsuite/assist/CornerOverlay.java',
 'pixel-suite/src/dev/pixelsuite/appearance/README.md',
 'pixel-suite/src/dev/pixelsuite/status/StatusIconAssets.java',
 'pixel-suite/src/dev/pixelsuite/network/SystemUiHook.java',
 'pixel-suite/src/dev/pixelsuite/network/TileController.java',
 'pixel-suite/src/dev/pixelsuite/navigation/ClassicNavigation.java',
 'pixel-suite/src/dev/pixelmotion/a11/motion/Motion.java',
 'pixel-suite/src/dev/pixelmotion/a11/motion/HomeInterruption.java',
 'pixel-suite/src/dev/pixelmotion/a11/motion/WorkspaceMotion.java',
 'pixel-suite/src/dev/pixelmotion/a10/recents/RecentsDockHost.java',
 'pixel-suite/src/dev/pixelmotion/a10/recents/DockIconEntrance.java',
 'pixel-suite/legacy-assist/README.md',
 'pixel-suite/compile-only/de/robv/android/xposed/XposedBridge.java',
 'pixel-suite/assets/suite/index.html','pixel-suite/assets/suite/app.js','pixel-suite/assets/suite/app.css',
}
original=set();unchanged=0
with zipfile.ZipFile(baseline) as archive:
 for item in archive.infolist():
  name=item.filename.removeprefix('PixelMotionSuite/')
  if item.is_dir() or not name.startswith('pixel-suite/'):continue
  original.add(name)
  if name in allowed:continue
  assert (repo/name).read_bytes()==archive.read(item),name
  unchanged+=1
new=[]
new_corner_sources = {
 'pixel-suite/src/dev/pixelsuite/appearance/LauncherIconCorners.java',
 'pixel-suite/src/dev/pixelsuite/appearance/SliderCorners.java',
 'pixel-suite/src/dev/pixelsuite/appearance/SurfaceCorners.java',
}
for path in (repo/'pixel-suite').rglob('*'):
 if not path.is_file():continue
 name=path.relative_to(repo).as_posix()
 if name in original:continue
 if name=='pixel-suite/res/values/network_tile_strings.xml' or name in new_corner_sources:
  new.append(name)
  continue
 assert name in {'pixel-suite/src/dev/pixelsuite/shade/RTileIcons.java','pixel-suite/src/dev/pixelsuite/clock/InlineSmartspace.java','pixel-suite/src/dev/pixelsuite/assist/HomeAssistCorners.java','pixel-suite/src/dev/pixelmotion/a11/motion/WorkspacePageInterruption.java','pixel-suite/src/dev/pixelsuite/volume/PortraitVolumePosition.java','pixel-suite/src/dev/pixelsuite/appearance/CapsulePath.java','pixel-suite/src/dev/pixelsuite/appearance/NotificationCorners.java','pixel-suite/src/dev/pixelsuite/appearance/RecentsCorners.java','pixel-suite/src/dev/pixelsuite/appearance/ShadeCorners.java','pixel-suite/src/dev/pixelsuite/appearance/TileCorners.java','pixel-suite/assets/LICENSE-Capsule.txt'} or name.startswith('pixel-suite/legacy-tile-icons/') or name.startswith('pixel-suite/res/drawable/rtile_'),name
 new.append(name)
assert not (repo/'pixel-suite/src/dev/pixelsuite/clock/ForecastPlacement.java').exists()
assert len(list((repo/'pixel-suite/src/dev/pixelsuite/shade').glob('*.java')))==1
print('PASS test38 baseline:',unchanged,'unrelated runtime files byte-identical;',len(new),'new runtime files')
