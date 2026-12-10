"""Verify Q instruction provenance and the relocated resources before any installation."""
from pathlib import Path
import hashlib,json,re
import xml.etree.ElementTree as ET

repo=Path(__file__).resolve().parents[1]
legacy=repo/'pixel-suite/legacy-clock'
data=json.loads((legacy/'provenance.json').read_text(encoding='utf-8'))
definitions=set();references=set()
for record in data['classes']:
    text=(legacy/'smali'/record['file']).read_text(encoding='utf-8')
    definitions.add(re.search(r'^\.class .*?(L[^;]+;)',text,re.M)[1])
    references.update(re.findall(r'Ldev/pixelsuite/clock/ported/[\w/$-]+;',text))
    for old,new in sorted(data['aliases'].items(),key=lambda item:-len(item[1])):text=text.replace(new,old)
    assert hashlib.sha256(text.encode()).hexdigest()==record['original_sha256'],record['file']
assert references<=definitions,references-definitions
assert len(definitions)==9
resources=repo/'pixel-suite/res'
layout=resources/'layout/qclock_keyguard_clock_switch.xml'
values=resources/'values/legacy_clock.xml'
assert hashlib.sha256(layout.read_bytes()).hexdigest()==data['layout']['output_sha256']
assert hashlib.sha256(values.read_bytes()).hexdigest()==data['resource_sha256']
clock=ET.parse(layout).getroot()
clocks=list(clock.iter('TextClock'))
assert len(clocks)==2
android='{http://schemas.android.com/apk/res/android}'
assert [c.get(android+'letterSpacing') for c in clocks]==['0.02','0.03']
assert all(c.get(android+'singleLine')=='true' for c in clocks)
values_by_name={node.get('name'):node for node in ET.parse(values).getroot()}
assert values_by_name['qclock_widget_big_font_size'].text=='54.0dp'
assert values_by_name['qclock_widget_title_font_size'].text=='24.0dp'
assert values_by_name['qclock_keyguard_widget_12_hours_format'].text=='h:mm'
assert values_by_name['qclock_keyguard_widget_24_hours_format'].text=='kk:mm'
print('PASS Q clock: 9 original instruction hashes, dependencies, layout/styles and time formats')
