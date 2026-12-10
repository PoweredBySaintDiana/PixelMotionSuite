"""Import original Android 11 QS vectors without transplanting any panel code."""
from pathlib import Path
import argparse, hashlib, json, re

p=argparse.ArgumentParser();p.add_argument('systemui',type=Path);p.add_argument('framework',type=Path);args=p.parse_args()
repo=Path(__file__).resolve().parents[1];records=[]
groups={
 'systemui':('ic_qs_bluetooth_on ic_bluetooth_connected ic_qs_bluetooth_connecting ic_qs_dnd_on ic_hotspot ic_location ic_invert_colors ic_cast ic_cast_connected ic_data_saver ic_data_saver_off ic_qs_nfc_enabled ic_qs_nfc_disabled ic_qs_no_sim ic_swap_vert ic_screenrecord ic_qs_wifi_disconnected ic_qs_wifi_0 ic_qs_wifi_1 ic_qs_wifi_2 ic_qs_wifi_3 ic_qs_wifi_4').split(),
 'framework':('ic_qs_airplane ic_qs_auto_rotate ic_qs_battery_saver ic_qs_bluetooth ic_qs_dnd ic_qs_flashlight ic_qs_night_display_on ic_qs_ui_mode_night ic_wifi_signal_0 ic_wifi_signal_1 ic_wifi_signal_2 ic_wifi_signal_3 ic_wifi_signal_4').split()
}
for kind,names in groups.items():
 root=getattr(args,kind)
 for name in names:
  source=root/'drawable'/(name+'.xml');original=source.read_bytes();text=original.decode('utf-8')
  assert '<vector ' in text,source
  # Let native Compose supply the tint for active/inactive/unavailable states.
  text=re.sub(r' android:tint="[^"]+"','',text)
  text=text.replace('@android:color/white','#ffffffff').replace('@color/white','#ffffffff')
  assert not re.search(r'@[\w:]+/|="\?',text),source
  dest=repo/'pixel-suite/res/drawable'/('rtile_'+name+'.xml');dest.write_text(text,encoding='utf-8',newline='\n')
  saved=repo/'pixel-suite/legacy-tile-icons/originals'/kind/(name+'.xml');saved.parent.mkdir(parents=True,exist_ok=True);saved.write_bytes(original)
  records.append(dict(source=kind+'/drawable/'+name+'.xml',original=str(saved.relative_to(repo)).replace('\\','/'),sha256=hashlib.sha256(original).hexdigest(),output=str(dest.relative_to(repo)).replace('\\','/'),output_sha256=hashlib.sha256(dest.read_bytes()).hexdigest()))
proof={'version':'Android 11 API 30','systemui_apk_sha256':'ae428efa0a9f4c6ccee2b115d5fe857be5561fe5e250522e1c0f69764ca50a7a','framework_apk_sha256':'102ca24184dcae5836630fd43c727e36db1dae58ea84bd2fad36c4bc846ab8d5','adaptations':['white resource resolved to literal white','remove asset tint; native tile renderer owns tint'],'resources':records}
(repo/'pixel-suite/legacy-tile-icons/provenance.json').write_text(json.dumps(proof,indent=2),encoding='utf-8')
print('Imported',len(records),'original Android 11 tile vectors')
