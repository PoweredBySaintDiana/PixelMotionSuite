"""Check that the APK's drawing and animation instructions are kept verbatim."""
from pathlib import Path
import hashlib,json,re

legacy=Path(__file__).resolve().parents[1]/'pixel-suite/legacy-assist'
data=json.loads((legacy/'provenance.json').read_text(encoding='utf-8'))
restored={}
for record in data['classes']:
    text=(legacy/'smali'/record['file']).read_text(encoding='utf-8')
    assert hashlib.sha256(text.encode()).hexdigest()==record['output_sha256'],record['file']
    for old,new in sorted(data['aliases'].items(),key=lambda item:-len(item[1])):
        text=text.replace(new,old)
    restored[record['file']]=text
    if record['file']=='CornerHandleView.smali':
        assert hashlib.sha256(text.encode()).hexdigest()==record['original_sha256']
for name,expected in data['extracted_methods'].items():
    method=re.search(r'^\.method [^\n]*\b'+name+r'\([^\n]*\n.*?^\.end method',restored['HandleAnimations.smali'],re.M|re.S)
    assert method,name
    assert hashlib.sha256(method[0].encode()).hexdigest()==expected,name
print('PASS original Q CornerHandleView and both ScreenDecorations animation method hashes')
