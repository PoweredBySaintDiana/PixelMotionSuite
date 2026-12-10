from pathlib import Path
import argparse,hashlib,json,re,subprocess,tempfile,xml.etree.ElementTree as ET

parser=argparse.ArgumentParser();parser.add_argument('tools',type=Path);args=parser.parse_args()
tools=args.tools.resolve();repo=Path(__file__).resolve().parents[1];project=repo/'pixel-suite'
manifest=json.loads((project/'legacy-status/provenance.json').read_text(encoding='utf-8'))
assert hashlib.sha256((project/'res/values/legacy_status.xml').read_bytes()).hexdigest()==manifest['values_sha256']
definitions=set();references=set()
for record in manifest['classes']:
    text=(project/'legacy-status/smali'/record['file']).read_text(encoding='utf-8')
    definitions.add(re.search(r'^\.class .*?(L[^;]+;)',text,re.M)[1])
    references.update(re.findall(r'Ldev/pixelsuite/status/ported/[\w/$]+;',text))
    for old,new in reversed(list(manifest.get('api_aliases',{}).items())):text=text.replace(new,old)
    for old,new in reversed(list(manifest['aliases'].items())):text=text.replace(new,old)
    assert hashlib.sha256(text.encode()).hexdigest()==record['original_sha256'],record['file']
assert references<=definitions,references-definitions
resource_defs=set()
for folder in (project/'res').iterdir():
    for path in folder.glob('*.xml'):
        root=ET.parse(path).getroot()
        if folder.name.startswith('values'):
            for node in root:
                if node.get('name'):
                    kind='array' if node.tag.endswith('-array') else node.get('type',node.tag)
                    resource_defs.add((kind,node.get('name')))
        else:resource_defs.add((folder.name.split('-')[0],path.stem))
for record in manifest['resources']:
    data=(project/record['output']).read_bytes()
    assert hashlib.sha256(data).hexdigest()==record['output_sha256'],record['output']
    for kind,name in re.findall(r'@([a-z]+)/(q(?:status|framework)_\w+)',data.decode()):
        assert (kind,name) in resource_defs,(record['output'],kind,name)
print('PASS',len(manifest['classes']),'original graphic hashes,',len(manifest['resources']),'resource hashes and dependency closure')
java=next((tools/'jre').rglob('java.exe'))
with tempfile.TemporaryDirectory() as temp:
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',temp,
        project/'src/dev/pixelsuite/status/StatusIconMapping.java',repo/'test/StatusIconMappingTest.java',
        project/'src/dev/pixelsuite/status/WeakIdentityRegistry.java',repo/'test/WeakIdentityRegistryTest.java'],check=True)
    subprocess.run([java,'-cp',temp,'dev.pixelsuite.status.StatusIconMappingTest'],check=True)
    subprocess.run([java,'-cp',temp,'dev.pixelsuite.status.WeakIdentityRegistryTest'],check=True)
