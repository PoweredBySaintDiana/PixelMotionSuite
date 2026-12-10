"""Vendor Q's actual clock switch instructions and the original time-view layout."""
from pathlib import Path
import hashlib,json,re,sys,xml.etree.ElementTree as ET

smali,decoded,apk=map(lambda p:Path(p).resolve(),sys.argv[1:4])
repo=Path(__file__).resolve().parents[1]
target=repo/'pixel-suite/legacy-clock';(target/'smali').mkdir(parents=True,exist_ok=True)
res=repo/'pixel-suite/res';(res/'layout').mkdir(exist_ok=True)
support='dev/pixelsuite/clock/ClockServices'
aliases={
 'com/android/keyguard/-$$Lambda$KeyguardClockSwitch$':'dev/pixelsuite/clock/ported/-$$Lambda$KeyguardClockSwitch$',
 'com/android/keyguard/KeyguardClockSwitch':'dev/pixelsuite/clock/ported/KeyguardClockSwitch',
 'com/android/keyguard/clock/ClockManager$ClockChangedListener':support+'$ClockChangedListener',
 'com/android/keyguard/clock/ClockManager':support+'$Manager',
 'com/android/systemui/colorextraction/SysuiColorExtractor':support+'$SysuiColorExtractor',
 'com/android/internal/colorextraction/ColorExtractor$OnColorsChangedListener':support+'$OnColorsChangedListener',
 'com/android/internal/colorextraction/ColorExtractor$GradientColors':support+'$GradientColors',
 'com/android/internal/colorextraction/ColorExtractor':support+'$ColorExtractor',
 'com/android/systemui/plugins/statusbar/StatusBarStateController$StateListener':support+'$StateListener',
 'com/android/systemui/plugins/statusbar/StatusBarStateController':support+'$StatusController',
 'com/android/systemui/plugins/ClockPlugin':support+'$Plugin',
 'com/android/systemui/Interpolators':support+'$Interpolators',
 'com/android/systemui/R$id':support+'$Ids',
 'com/android/systemui/R$dimen':support+'$Dimens',
 'com/android/systemui/util/wakelock/KeepAwakeAnimationListener':support+'$AnimationListener',
 'android/util/MathUtils':'dev/pixelsuite/back/LegacySupport$Maths',
 'android/widget/TextClock':support+'$LegacyTextClock',
}
def rewrite(text):
    for old,new in sorted(aliases.items(),key=lambda item:-len(item[0])):text=text.replace(old,new)
    return text
classes=[]
for file in sorted(smali.glob('*KeyguardClockSwitch*.smali')):
    raw=file.read_text(encoding='utf-8');text=rewrite(raw)
    name=re.search(r'^\.class [^\r\n]*?(L[^;]+;)',raw,re.M).group(1)
    filename=rewrite(name)[1:-1].replace('/','_')+'.smali'
    (target/'smali'/filename).write_text(text,encoding='utf-8',newline='\n')
    classes.append({'file':filename,'original_class':name,'original_sha256':hashlib.sha256(raw.encode()).hexdigest()})

# Clock-switch subtree remains verbatim except names/resource references. The Q Slice
# (date/weather) include is hosted by Android 17's existing Smartspace instead.
layout=decoded/'res/layout/keyguard_clock_switch.xml'
raw=layout.read_text(encoding='utf-8')
text=raw.replace('com.android.keyguard.KeyguardClockSwitch','dev.pixelsuite.clock.ported.KeyguardClockSwitch')
text=re.sub(r'<include[^>]+/>','<View android:id="@id/qclock_keyguard_status_area" android:layout_width="0dp" android:layout_height="0dp" android:layout_below="@id/qclock_clock_view" />',text)
text=re.sub(r'@(id|dimen|string|style)/([^"\s]+)',lambda m:'@'+m[1]+'/'+(m[2] if m[2].startswith('qclock_') else 'qclock_'+m[2]),text)
text=text.replace('?wallpaperTextColor','?qclock_wallpaperTextColor')
layout_out=res/'layout/qclock_keyguard_clock_switch.xml'
layout_out.write_text(text,encoding='utf-8',newline='\n')

values={}
for file in (decoded/'res/values').glob('*.xml'):
    if file.name=='public.xml':continue
    for node in ET.parse(file).getroot():
        if node.get('name'):values[node.tag,node.get('name')]=node
selected=[('dimen',n) for n in ('widget_big_font_size','widget_title_font_size','widget_small_font_size',
           'title_clock_padding','widget_vertical_padding_clock','bottom_text_spacing_digital')]
selected += [('style',n) for n in ('widget_big','widget_title_bold')]
selected += [('string',n) for n in ('keyguard_widget_12_hours_format','keyguard_widget_24_hours_format')]
selected += [('color','keyguard_shadow_color')]
nodes=[]
for kind,name in selected:
    node=ET.fromstring(ET.tostring(values[kind,name]));node.set('name','qclock_'+name)
    value=ET.tostring(node,encoding='unicode').replace('ns0:','android:').replace('xmlns:ns0=','xmlns:android=')
    value=re.sub(r'@(dimen|color)/([^<\s]+)',lambda m:'@'+m[1]+'/qclock_'+m[2],value)
    value=value.replace('?shadowRadius','?qclock_shadowRadius')
    # Framework-private font resource IDs changed since Q. Link to the host's
    # installed headline family through a module string filled by the adapter.
    value=value.replace('@android:string/config_headlineFontFamily','@string/qclock_headline_family')
    value=value.replace('@android:string/config_headlineFontFeatureSettings','@string/qclock_headline_features')
    nodes.append(value)
nodes += ['<item name="qclock_clock_view" type="id" />','<item name="qclock_default_clock_view" type="id" />',
          '<item name="qclock_default_clock_view_bold" type="id" />','<item name="qclock_keyguard_status_area" type="id" />',
          '<item name="qclock_keyguard_clock_container" type="id" />',
          '<attr name="qclock_wallpaperTextColor" format="color" />',
          '<attr name="qclock_shadowRadius" format="float" />',
          '<string name="qclock_headline_family" translatable="false">sans-serif-light</string>',
          '<string name="qclock_headline_features" translatable="false">tnum</string>',
          '<style name="QClockTheme" parent="android:style/Theme.Material.NoActionBar"><item name="qclock_wallpaperTextColor">#ffffffff</item><item name="qclock_shadowRadius">0</item></style>']
values_out=res/'values/legacy_clock.xml'
values_out.write_text('<resources xmlns:android="http://schemas.android.com/apk/res/android">\n'+'\n'.join(nodes)+'\n</resources>\n',encoding='utf-8',newline='\n')
report={'source_apk_name':apk.name,'source_apk_sha256':hashlib.sha256(apk.read_bytes()).hexdigest(),
        'changes':'Class relocation and external resource/service aliases only; no drawing, transition instructions or animation constants changed.',
        'aliases':aliases,'classes':classes,
        'layout':{'source':str(layout.name),'decoded_sha256':hashlib.sha256(raw.encode()).hexdigest(),
                  'output_sha256':hashlib.sha256(text.encode()).hexdigest(),
                  'adaptation':'Names relocated; old date/weather include replaced by zero-size anchor because Android 17 owns Smartspace.'},
        'resource_sha256':hashlib.sha256(values_out.read_bytes()).hexdigest()}
(target/'provenance.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print('Imported',len(classes),'original Q clock classes and original layout/style values')
