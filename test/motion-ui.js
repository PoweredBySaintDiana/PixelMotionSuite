const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const script = fs.readFileSync(path.join(__dirname, '../pixel-suite/assets/suite/app.js'), 'utf8');
const settingsPage = fs.readFileSync(path.join(__dirname, '../pixel-suite/assets/suite/index.html'), 'utf8');
for (const retired of ['recents_card_layout', 'recents_task_shelf']) {
  assert.ok(!settingsPage.includes('data-feature="' + retired + '"'));
  assert.ok(!script.includes(retired));
}
for (const retained of ['recents_overview_dock', 'recents_float_launch']) {
  assert.ok(settingsPage.includes('data-feature="' + retained + '"'));
}
assert.ok(settingsPage.includes('data-feature="motion_open_content_scale"'));
assert.ok(settingsPage.includes('data-feature="motion_wallpaper_zoom"'));
assert.ok(settingsPage.includes('data-feature="system_classic_back_arrow"'));
assert.ok(settingsPage.includes('data-feature="system_classic_status_icons"'));
assert.ok(settingsPage.includes('data-feature="system_classic_tile_icons"'));
assert.ok(settingsPage.includes('data-feature="system_classic_navigation"'));
assert.ok(settingsPage.includes('data-feature="system_classic_lockscreen_clock"'));
assert.ok(settingsPage.includes('data-feature="system_classic_assist_corners"'));
assert.ok(settingsPage.includes('data-feature="system_classic_rounding"'));
assert.ok(settingsPage.includes('data-feature="system_google_blue_theme"'));
assert.match(settingsPage, /id="corner-radius" type="number" min="0" max="8388607" step="1" value="8"/);
assert.match(settingsPage, /id="launcher-icon-radius" type="number" min="0" max="8388607" step="1" value="8"/);
assert.match(settingsPage, /id="workspace-minimum" type="range" min="0" max="60" step="1" value="22"/);

function launch(saved, result, restartResult = 'started', locationStatus = {}) {
  const nodes = new Map();
  function node(key) {
    if (!nodes.has(key)) nodes.set(key, {
      checked: true, handlers: {}, textContent: '', attributes: {},
      classList: {add() {}, remove() {}, toggle() {}}, closest() {return this;},
      getAttribute() {return key;}, setAttribute(k, v) {this.attributes[k] = v;},
      addEventListener(event, action) {this.handlers[event] = action;}
    });
    return nodes.get(key);
  }
  const keys = ['motion_workspace_dip', 'motion_wallpaper_zoom', 'motion_page_recoil', 'motion_splash_layers', 'motion_open_content_scale', 'system_classic_back_arrow', 'system_classic_status_icons', 'system_classic_tile_icons', 'system_classic_navigation', 'system_classic_lockscreen_clock', 'system_classic_assist_corners', 'system_classic_rounding', 'system_google_blue_theme', 'network_google_cell_location', 'recents_overview_dock', 'aod_restore_earth', 'aod_visibility', 'aod_wallpaper_gain'];
  const document = {
    getElementById: node,
    querySelector(query) {return node(query.match(/"(.*?)"/)[1]);},
    querySelectorAll(query) {
      if (query === 'input[data-feature]') return keys.map(node);
      if (query === 'button[data-restart]') return ['launcher','systemui','motion','google'].map(node);
      return Array.from(query.matchAll(/"(.*?)"/g), match => node(match[1]));
    }
  };
  let writes = 0;
  const minimumWrites = [];
  const cornerWrites = [];
  const iconRadiusWrites = [];
  const volumeWrites = [];
  const restarts = [];
  const window = {setTimeout() {}, clearTimeout() {}, PixelSuite: {
    readSettings: () => JSON.stringify(saved), setFeature() {writes++; return result;},
    readLocationStatus: () => JSON.stringify(locationStatus),
    setWorkspaceMinimum(dp) {minimumWrites.push(dp); return result;},
    setCornerRadius(dp) {cornerWrites.push(dp); return result;},
    setLauncherIconRadius(dp) {iconRadiusWrites.push(dp); return result;},
    setPortraitVolumeOffset(dp) {volumeWrites.push(['offset', dp]); return result;},
    setPortraitVolumeLength(dp) {volumeWrites.push(['length', dp]); return result;},
    setPortraitVolume(offset, length) {volumeWrites.push(['both', offset, length]); return result;},
    restartScope(target) {restarts.push(target); return restartResult;}, isScopeRestarting() {return false;}
  }};
  Object.assign(node('portrait-volume-length'), {min: '1'});
  Object.assign(node('corner-radius'), {max: '8388607'});
  vm.runInNewContext(script, {window, document});
  return {node, writes: () => writes, minimumWrites, cornerWrites, iconRadiusWrites, volumeWrites, restarts, window};
}

const settings = {ambient_status: 'saved', motion_page_recoil: false, shared_preferences_readable: false};
assert.equal(launch(settings, 'saved').node('portrait-volume-offset').value, '0');
for (const result of ['saved', 'failed']) {
  const view = launch({...settings, system_portrait_volume_offset_dp: -24}, result);
  const input = view.node('portrait-volume-offset');
  const form = view.node('portrait-volume-form');
  assert.equal(input.value, '-24');
  const length = view.node('portrait-volume-length');
  length.valueAsNumber = 254;
  for (const value of [NaN, 0.5, -1000, 1000, 32, 0]) {
    input.valueAsNumber = value;
    form.handlers.submit({preventDefault() {}});
  }
  assert.deepEqual(view.volumeWrites, [['both', -1000, 254], ['both', 1000, 254], ['both', 32, 254], ['both', 0, 254]]);
  if (result === 'saved') assert.equal(input.value, '0');
}
assert.equal(launch(settings, 'saved').node('corner-radius').value, '8');
for (const value of [0, 2, 6, 8, 12, 20, 32, 100]) {
  for (const result of ['saved', 'failed', 'sharing_unavailable']) {
    const view = launch({...settings, system_corner_radius_dp: 8}, result);
    const select = view.node('corner-radius');
    select.value = String(value);
    select.valueAsNumber = value;
    select.handlers.change.call(select);
    assert.equal(select.value, String(result === 'saved' ? value : 8));
    assert.deepEqual(view.cornerWrites, value === 8 ? [] : [value]);
    assert.equal(view.node('system_google_blue_theme').checked, true);
  }
}
for (const invalid of [-1, 6.5, 8388608, '12', null]) {
  assert.equal(launch({...settings, system_corner_radius_dp: invalid}, 'saved').node('corner-radius').value, '8');
}
{
  const view = launch({...settings, system_corner_radius_dp: 7}, 'saved');
  const radius = view.node('corner-radius');
  for (const invalid of [NaN, -1, 6.5, 8388608]) {
    radius.valueAsNumber = invalid;
    radius.handlers.change.call(radius);
    assert.equal(radius.value, '7');
  }
  assert.deepEqual(view.cornerWrites, []);
}
{
  const view = launch({...settings, system_classic_rounding: false, system_corner_radius_dp: 20}, 'saved');
  assert.equal(view.node('corner-radius').disabled, true);
  assert.equal(view.node('launcher-icon-radius').disabled, true);
  view.node('corner-radius').value = '12';
  view.node('corner-radius').valueAsNumber = 12;
  view.node('corner-radius').handlers.change.call(view.node('corner-radius'));
  assert.deepEqual(view.cornerWrites, []);
  assert.equal(view.node('corner-radius').value, '20');
  const icon = view.node('launcher-icon-radius');
  icon.valueAsNumber = 12;
  icon.handlers.change.call(icon);
  assert.deepEqual(view.iconRadiusWrites, []);
  assert.equal(icon.value, '20');
}
{
  const view = launch({...settings, system_corner_radius_dp: 20}, 'saved');
  const system = view.node('corner-radius');
  const icon = view.node('launcher-icon-radius');
  assert.equal(icon.value, '20');
  system.valueAsNumber = 8;
  system.handlers.change.call(system);
  assert.deepEqual(view.cornerWrites, [8]);
  assert.equal(icon.value, '20');
  icon.valueAsNumber = 0;
  icon.handlers.change.call(icon);
  assert.deepEqual(view.iconRadiusWrites, [0]);
  assert.equal(system.value, '8');
  assert.equal(icon.value, '0');
  assert.match(view.node('snackbar').textContent, /重启桌面后生效/);
}
for (const result of ['failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_corner_radius_dp: 8, launcher_icon_radius_dp: 15}, result);
  const icon = view.node('launcher-icon-radius');
  icon.valueAsNumber = 5;
  icon.handlers.change.call(icon);
  assert.equal(icon.value, '15');
  assert.deepEqual(view.iconRadiusWrites, [5]);
  assert.deepEqual(view.cornerWrites, []);
}
for (const key of ['system_classic_rounding', 'system_google_blue_theme']) {
  for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
    const view = launch({...settings, [key]: initial}, result);
    const toggle = view.node(key);
    toggle.checked = !initial;toggle.handlers.change.call(toggle);
    assert.equal(toggle.checked, result === 'saved' ? !initial : initial);
  }
}
assert.equal(launch(settings, 'saved').node('motion_wallpaper_zoom').checked, true);
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, motion_wallpaper_zoom: initial}, result);
  const toggle = view.node('motion_wallpaper_zoom');
  toggle.checked = !initial;
  toggle.handlers.change.call(toggle);
  assert.equal(toggle.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('motion_workspace_dip').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启桌面后生效/);
}
assert.equal(launch(settings, 'saved').node('system_classic_back_arrow').checked, true);
assert.equal(launch(settings, 'saved').node('system_classic_status_icons').checked, true);
assert.equal(launch(settings, 'saved').node('system_classic_navigation').checked, true);
assert.equal(launch(settings, 'saved').node('system_classic_lockscreen_clock').checked, true);
assert.equal(launch(settings, 'saved').node('system_classic_assist_corners').checked, true);
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_classic_assist_corners: initial, system_classic_lockscreen_clock: false}, result);
  const corners = view.node('system_classic_assist_corners');
  assert.equal(corners.checked, initial);
  corners.checked = !initial;
  corners.handlers.change.call(corners);
  assert.equal(corners.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('system_classic_lockscreen_clock').checked, false);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启桌面和系统界面后生效/);
}
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_classic_lockscreen_clock: initial}, result);
  const clock = view.node('system_classic_lockscreen_clock');
  assert.equal(clock.checked, initial);
  clock.checked = !initial;
  clock.handlers.change.call(clock);
  assert.equal(clock.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('system_classic_navigation').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启系统界面后生效/);
}
assert.equal(launch(settings, 'saved').node('network_google_cell_location').checked, false);
assert.equal(launch(settings, 'saved').node('location-status').textContent, '未启用定位修复。切换后重启 Google 定位服务生效。');
assert.match(launch({...settings, network_google_cell_location: true}, 'saved', 'started',
  {supported: true, state: 'READY', reason: 'cellular_only_waiting_for_cell'}).node('location-status').textContent, /等待有效.*尚未取得位置/);
assert.match(launch({...settings, network_google_cell_location: true}, 'saved', 'started',
  {supported: true, state: 'READY', reason: 'cellular_only'}).node('location-status').textContent, /使用真实基站结果/);
for (const target of ['launcher','systemui','motion','google']) {
  assert.ok(settingsPage.includes('data-restart="' + target + '"'));
  const view = launch(settings, 'saved');
  view.node(target).handlers.click.call(view.node(target));
  assert.deepEqual(view.restarts, [target]);
  for (const other of ['launcher','systemui','motion','google']) assert.equal(view.node(other).disabled, true);
  view.node(target).handlers.click.call(view.node(target));
  assert.equal(view.restarts.length, 1);
  view.window.onPixelScopeRestarted(target, 'restarted');
  for (const other of ['launcher','systemui','motion','google']) assert.equal(view.node(other).disabled, false);
  assert.match(view.node('restart-status').textContent, /已重启/);
  assert.equal(view.writes(), 0);
}
for (const outcome of ['root_required','timeout','failed','waiting','not_running']) {
  const view = launch(settings, 'saved');
  view.node('launcher').handlers.click.call(view.node('launcher'));
  view.window.onPixelScopeRestarted('launcher', outcome);
  assert.equal(view.node('launcher').disabled, false);
  assert.equal(view.node('restart-status').hidden, false);
  if (outcome === 'root_required') assert.match(view.node('restart-status').textContent, /Root 权限/);
}
const busyRestart = launch(settings, 'saved', 'busy');
busyRestart.node('systemui').handlers.click.call(busyRestart.node('systemui'));
assert.equal(busyRestart.node('launcher').disabled, true);
busyRestart.window.onPixelScopeRestartState(false);
assert.equal(busyRestart.node('launcher').disabled, false);
const unavailableRestart = launch(settings, 'saved', 'failed');
unavailableRestart.node('launcher').handlers.click.call(unavailableRestart.node('launcher'));
assert.equal(unavailableRestart.node('launcher').disabled, false);
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, network_google_cell_location: initial}, result);
  const location = view.node('network_google_cell_location');
  assert.equal(location.checked, initial);
  location.checked = !initial;
  location.handlers.change.call(location);
  assert.equal(location.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('system_classic_navigation').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /Google Play 服务作用域后重启 Google 定位服务/);
}
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_classic_navigation: initial}, result);
  const navigation = view.node('system_classic_navigation');
  assert.equal(navigation.checked, initial);
  navigation.checked = !initial;
  navigation.handlers.change.call(navigation);
  assert.equal(navigation.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('system_classic_status_icons').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启桌面和系统界面后生效/);
}
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_classic_status_icons: initial, system_classic_back_arrow: false}, result);
  const status = view.node('system_classic_status_icons');
  assert.equal(status.checked, initial);
  status.checked = !initial;
  status.handlers.change.call(status);
  assert.equal(view.writes(), 1);
  assert.equal(status.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('system_classic_back_arrow').checked, false);
  assert.equal(view.node('motion_open_content_scale').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启系统界面后生效/);
}
for (const initial of [true, false]) for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, system_classic_back_arrow: initial}, result);
  const arrow = view.node('system_classic_back_arrow');
  assert.equal(arrow.checked, initial);
  arrow.checked = !initial;
  arrow.handlers.change.call(arrow);
  assert.equal(view.writes(), 1);
  assert.equal(arrow.checked, result === 'saved' ? !initial : initial);
  assert.equal(view.node('motion_page_recoil').checked, false);
  assert.equal(view.node('motion_open_content_scale').checked, true);
  if (result === 'saved') assert.match(view.node('snackbar').textContent, /重启系统界面后生效/);
}
const defaultStrength = launch(settings, 'saved');
assert.equal(defaultStrength.node('workspace-minimum').value, '22');
assert.equal(defaultStrength.node('workspace-minimum-value').textContent, '22 dp');
assert.equal(defaultStrength.minimumWrites.length, 0);
for (const saved of [0, 12, 15, 22, 60]) {
  const view = launch({...settings, motion_workspace_min_dp: saved}, 'saved');
  assert.equal(view.node('workspace-minimum').value, String(saved));
  assert.equal(view.node('workspace-minimum').attributes['aria-valuetext'], saved + ' dp');
  assert.equal(view.minimumWrites.length, 0);
}
for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch({...settings, motion_workspace_min_dp: 15}, result);
  const slider = view.node('workspace-minimum');
  for (const value of [18, 20, 22, 29, 35]) {
    slider.value = String(value);
    slider.handlers.input.call(slider);
    assert.equal(view.node('workspace-minimum-value').textContent, value + ' dp');
    assert.equal(view.minimumWrites.length, 0, 'drag preview must not write preferences');
  }
  slider.handlers.change.call(slider);
  assert.deepEqual(view.minimumWrites, [35]);
  assert.equal(slider.value, result === 'saved' ? '35' : '15');
  assert.equal(view.node('workspace-minimum-value').textContent, result === 'saved' ? '35 dp' : '15 dp');
  slider.handlers.change.call(slider);
  assert.equal(view.minimumWrites.length, 1, 'unchanged value does not write again');
  view.node('workspace-minimum-reset').handlers.click();
  assert.deepEqual(view.minimumWrites, [35, 22]);
  assert.equal(slider.value, result === 'saved' ? '22' : '15');
  assert.equal(view.node('motion_page_recoil').checked, false);
  assert.equal(view.writes(), 0, 'slider must not write boolean switches');
}
const zeroStrength = launch(settings, 'saved');
zeroStrength.node('workspace-minimum').value = '0';
zeroStrength.node('workspace-minimum').handlers.change.call(zeroStrength.node('workspace-minimum'));
assert.deepEqual(zeroStrength.minimumWrites, [0]);
const disabledStrength = launch({...settings, motion_workspace_dip: false}, 'saved');
assert.equal(disabledStrength.node('workspace-minimum').disabled, true);
assert.equal(disabledStrength.node('workspace-minimum-reset').disabled, true);
disabledStrength.node('workspace-minimum-reset').handlers.click();
assert.equal(disabledStrength.minimumWrites.length, 0);
assert.equal(launch(settings, 'saved').node('motion_open_content_scale').checked, true);
for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const content = launch({...settings, motion_open_content_scale: false, motion_splash_layers: false}, result);
  assert.equal(content.node('motion_open_content_scale').checked, false);
  content.node('motion_open_content_scale').checked = true;
  content.node('motion_open_content_scale').handlers.change.call(content.node('motion_open_content_scale'));
  assert.equal(content.writes(), 1);
  assert.equal(content.node('motion_open_content_scale').checked, result === 'saved');
  assert.equal(content.node('motion_splash_layers').checked, false);
  assert.equal(content.node('motion_page_recoil').checked, false);
  if (result === 'saved') assert.match(content.node('snackbar').textContent, /重启桌面后生效/);
}
assert.equal(launch({...settings, aod_restore_earth: false}, 'saved').node('aod_wallpaper_gain').disabled, true);
assert.equal(launch({...settings, aod_restore_earth: true, aod_wallpaper_gain: false}, 'saved').node('aod_wallpaper_gain').checked, false);
const splash = launch({...settings, motion_splash_layers: false}, 'saved');
assert.equal(splash.node('motion_splash_layers').checked, false);
splash.node('motion_splash_layers').checked = true;
splash.node('motion_splash_layers').handlers.change.call(splash.node('motion_splash_layers'));
assert.equal(splash.writes(), 1); assert.equal(splash.node('motion_page_recoil').checked, false);
for (const result of ['saved', 'failed', 'sharing_unavailable']) {
  const view = launch(settings, result);
  assert.equal(view.writes(), 0);
  assert.equal(view.node('snackbar').textContent, '');
  const motion = view.node('motion_page_recoil');
  assert.equal(motion.checked, false);
  motion.checked = true;
  motion.handlers.change.call(motion);
  assert.equal(view.writes(), 1);
  assert.equal(motion.checked, result === 'saved');
  assert.match(view.node('snackbar').textContent, result === 'saved' ? /设置已保存/ : /保存失败|未能保存/);
}
const cold = launch({...settings, ambient_status: 'unavailable'}, 'unavailable');
assert.equal(cold.node('snackbar').textContent, '');
assert.match(cold.node('aod-status').textContent, /未连接系统界面/);
console.log('PASS: slider default, preview, saved value, zero, reset, rollback, dependency and existing switches');

for (const initial of [false,true]) { const view=launch({...settings,system_classic_tile_icons:initial},'saved'); const control=view.node('system_classic_tile_icons'); assert.equal(control.checked,initial); control.checked=!initial; control.handlers.change.call(control); assert.equal(control.checked,!initial); }
