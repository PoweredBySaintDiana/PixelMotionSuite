"""Import the supplied Q APK's icons and graphic classes without redrawing them.

Reference directories are prepared with Apktool; framework-res10 comes from the
Android API 29 SDK android.jar. Run only when updating the vendored originals.
"""
from pathlib import Path
import hashlib, json, re, xml.etree.ElementTree as ET, zipfile, sys

reference = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
target = repo / 'pixel-suite/legacy-status'
target.mkdir(exist_ok=True)
res = repo / 'pixel-suite/res'
apk = Path(sys.argv[2]).resolve()
roots = {'apk': reference/'res10-correct/res', 'framework': reference/'framework-res10/res'}
values = {}
for source, root in roots.items():
    table = {}
    for file in sorted((root/'values').glob('*.xml')):
        if file.name == 'public.xml': continue
        for node in ET.parse(file).getroot():
            name=node.get('name')
            kind=node.get('type') if node.tag=='item' else node.tag
            if kind in ('integer-array','string-array'):kind='array'
            if name:table[kind,name]=node
    values[source]=table
done = set()
records=[]
value_nodes=[]

def renamed(source,name): return ('qstatus_' if source=='apk' else 'qframework_')+name

def rewrite(text,source):
    def replace(match):
        package,kind,name=match.groups()
        if package=='android:' and kind not in ('drawable',):return match[0]
        origin='framework' if package=='android:' else source
        collect(origin,kind,name)
        return '@'+kind+'/'+renamed(origin,name)
    return re.sub(r'@\*?(android:)?([a-z]+)/([\w.]+)',replace,text)

def collect(source,kind,name):
    key=source,kind,name
    if key in done:return
    done.add(key)
    candidates=sorted(roots[source].glob(kind+'*/'+name+'.xml'))
    if kind=='drawable' or candidates:
        if not candidates:raise FileNotFoundError(key)
        for path in candidates:
            raw=path.read_text(encoding='utf-8')
            # Q vendor-private framework IDs differ from the public SDK. Relink
            # only these external references to their original AOSP symbol names.
            if source=='apk' and name in ('stat_sys_airplane_mode','stat_sys_dnd'):
                symbol='ic_qs_airplane' if name=='stat_sys_airplane_mode' else 'ic_qs_dnd'
                raw=re.sub(r'@android:drawable/[\w]+','@android:drawable/'+symbol,raw)
            output=res/path.parent.name/(renamed(source,name)+'.xml')
            output.parent.mkdir(exist_ok=True)
            text=rewrite(raw,source)
            output.write_text(text,encoding='utf-8',newline='\n')
            records.append({'source':source,'path':str(path.relative_to(roots[source])).replace('\\','/'),
                'output':str(output.relative_to(repo/'pixel-suite')).replace('\\','/'),
                'decoded_sha256':hashlib.sha256(raw.encode()).hexdigest(),
                'output_sha256':hashlib.sha256(text.encode()).hexdigest()})
    else:
        node=values[source].get((kind,name))
        if node is None:raise KeyError(key)
        text=ET.tostring(node,encoding='unicode')
        text=text.replace('name="'+name+'"','name="'+renamed(source,name)+'"',1)
        value_nodes.append(rewrite(text,source))

for path in sorted((roots['apk']/'drawable').glob('stat_sys_*.xml')):collect('apk','drawable',path.stem)
for level in range(5):
    collect('framework','drawable','ic_wifi_signal_'+str(level))
    collect('apk','drawable','ic_qs_wifi_'+str(level))
for name in ('ic_signal_cellular','ic_qs_airplane','ic_qs_dnd'):
    collect('framework','drawable',name)
for name in ('ic_qs_wifi_disconnected','ic_1x_mobiledata','ic_3g_mobiledata','ic_4g_mobiledata',
             'ic_4g_plus_mobiledata','ic_lte_mobiledata','ic_lte_plus_mobiledata',
             'ic_5g_mobiledata','ic_5g_e_mobiledata','ic_5g_plus_mobiledata','ic_g_mobiledata',
             'ic_e_mobiledata','ic_h_mobiledata','ic_h_plus_mobiledata'):
    collect('apk','drawable',name)
for name in ('ic_cast','ic_cast_connected_fill'):
    collect('apk','drawable',name)
collect('apk','dimen','status_bar_horizontal_padding')
for kind,name in [('array','batterymeter_color_levels'),('array','batterymeter_color_values'),
                 ('color','batterymeter_plus_color'),('color','dark_mode_icon_color_single_tone'),
                 ('color','light_mode_icon_color_single_tone'),('dimen','signal_icon_size')]:
    collect('apk',kind,name)
for name in ('config_batterymeterBoltPath','config_batterymeterErrorPerimeterPath',
             'config_batterymeterFillMask','config_batterymeterPerimeterPath','config_batterymeterPowersavePath'):
    collect('framework','string',name)
collect('framework','bool','config_batterymeterDualTone')
collect('framework','integer','config_criticalBatteryWarningLevel')

# The supplied Q vendor APK backports the X-path configuration. Preserve that
# external resource ABI with the matching AOSP defaults, not a hand-drawn path.
compat=ET.parse(reference/'framework10/compat11_config.xml').getroot()
for node in compat:
    if node.get('name') in ('config_signalXPath','config_signalCutoutWidthFraction','config_signalCutoutHeightFraction'):
        node.set('name','qframework_'+node.get('name'))
        value_nodes.append(ET.tostring(node,encoding='unicode'))
value_file=res/'values/legacy_status.xml'
value_file.write_text('<resources>\n'+ '\n'.join(value_nodes)+'\n</resources>\n',encoding='utf-8',newline='\n')

aliases={
 'com/android/settingslib/graph/ThemedBatteryDrawable':'dev/pixelsuite/status/ported/ThemedBatteryDrawable',
 'com/android/settingslib/graph/SignalDrawable':'dev/pixelsuite/status/ported/SignalDrawable',
 'com/android/systemui/statusbar/CastDrawable':'dev/pixelsuite/status/ported/CastDrawable',
 'com/android/settingslib/Utils':'dev/pixelsuite/status/LegacyGraphics$Utils',
 'com/android/settingslib/R$color':'dev/pixelsuite/status/LegacyGraphics$ColorIds',
 'com/android/settingslib/R$array':'dev/pixelsuite/status/LegacyGraphics$ArrayIds',
 'com/android/settingslib/R$dimen':'dev/pixelsuite/status/LegacyGraphics$DimenIds',
 'com/android/systemui/R$dimen':'dev/pixelsuite/status/LegacyGraphics$SystemDimenIds',
 'com/android/systemui/R$drawable':'dev/pixelsuite/status/LegacyGraphics$DrawableIds',
 'kotlin/jvm/internal/DefaultConstructorMarker':'dev/pixelsuite/status/LegacyGraphics$Marker',
 'kotlin/jvm/internal/Intrinsics':'dev/pixelsuite/status/LegacyGraphics$Checks',
 'kotlin/jvm/internal/Lambda':'dev/pixelsuite/status/LegacyGraphics$Lambda',
 'kotlin/jvm/functions/Function0':'dev/pixelsuite/status/LegacyGraphics$Function0',
 'kotlin/Unit':'dev/pixelsuite/status/LegacyGraphics$Unit',
 'android/util/PathParser':'dev/pixelsuite/status/LegacyGraphics$Paths',
 'androidx/core/graphics/PathParser':'dev/pixelsuite/status/ported/androidx/core/graphics/PathParser',
}
smali=target/'smali';smali.mkdir(exist_ok=True)
api_aliases={
    'invoke-virtual {p1, v2, v1}, Landroid/content/res/TypedArray;->getThemeAttributeId(II)I':
    'invoke-static {p1, v2, v1}, Ldev/pixelsuite/status/LegacyGraphics$Utils;->getThemeAttributeId(Landroid/content/res/TypedArray;II)I',
}
classes=[]
for path in sorted((reference/'classes10').glob('*.smali')):
    if not path.name.startswith(('com_android_settingslib_graph_ThemedBatteryDrawable','com_android_settingslib_graph_SignalDrawable','androidx_core_graphics_PathParser','com_android_systemui_statusbar_CastDrawable')):continue
    raw=path.read_text(encoding='utf-8');text=raw
    for old,new in aliases.items():text=text.replace(old,new)
    for old,new in api_aliases.items():text=text.replace(old,new)
    name=re.search(r'^\.class .*?L([^;]+);',text,re.M)[1].replace('/','_')+'.smali'
    (smali/name).write_text(text,encoding='utf-8',newline='\n')
    classes.append({'file':name,'original_sha256':hashlib.sha256(raw.encode()).hexdigest()})
manifest={'source_apk_sha256':hashlib.sha256(apk.read_bytes()).hexdigest(),
 'framework_sdk':'Android API 29 platform-29_r05 android.jar',
 'framework_sdk_sha256':hashlib.sha256((reference/'android29.jar').read_bytes()).hexdigest(),
 'external_links':{'stat_sys_airplane_mode':'android:drawable/ic_qs_airplane','stat_sys_dnd':'android:drawable/ic_qs_dnd'},
 'signal_configuration':'The vendor Q APK uses an external X-path ABI backport; its default resources match AOSP android11-release core/res/res/values/config.xml.',
 'changes':'Only resource/class namespace and external ABI references are relocated. Drawable geometry, battery and signal draw instructions are retained.',
 'resources':records,'values_sha256':hashlib.sha256(value_file.read_bytes()).hexdigest(),
 'aliases':aliases,'api_aliases':api_aliases,'classes':classes}
(target/'provenance.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print('Imported',len(records),'drawable variants,',len(classes),'original graphic classes')
