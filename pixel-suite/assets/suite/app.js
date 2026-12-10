(function () {
  'use strict';

  var snackbar = document.getElementById('snackbar');
  var timer = 0;
  var ambientStatus = 'unavailable';
  var workspaceMinimum = document.getElementById('workspace-minimum');
  var workspaceReset = document.getElementById('workspace-minimum-reset');
  var savedWorkspaceMinimum = 22;
  var cornerRadius = document.getElementById('corner-radius');
  var savedCornerRadius = 8;
  var launcherIconRadius = document.getElementById('launcher-icon-radius');
  var savedLauncherIconRadius = 8;
  var portraitVolume = document.getElementById('portrait-volume-offset');
  var portraitVolumeLength = document.getElementById('portrait-volume-length');
  var savedPortraitVolume = 0;
  var savedPortraitVolumeLength = 254;
  var restartBusy = false;
  var restartButtons = document.querySelectorAll('button[data-restart]');
  var restartStatus = document.getElementById('restart-status');

  function setRestartBusy(busy) {
    restartBusy = busy;
    for (var i = 0; i < restartButtons.length; i++) restartButtons[i].disabled = busy;
  }

  window.onPixelScopeRestartState = function (busy) { setRestartBusy(busy === true); };
  window.onPixelScopeRestarted = function (target, result) {
    setRestartBusy(false);
    var names = {launcher: '桌面', systemui: '系统界面', motion: '桌面和系统界面', google: 'Google 定位服务'};
    var name = names[target] || '所选服务';
    var text = result === 'restarted' ? name + '已重启，新设置已重新加载'
      : result === 'waiting' ? '旧进程已结束，等待系统恢复' + name
      : result === 'not_running' ? name + '当前未运行，下次启动时会读取新设置'
      : result === 'root_required' ? '未获得 Root 权限，请在 KernelSU 或 Magisk 中授权 Pixel Motion Suite 后重试'
      : result === 'timeout' ? '等待授权或重启超时，请检查 Root 授权后重试'
      : '未能完成重启，请稍后重试';
    if (target === 'google' && (result === 'restarted' || result === 'waiting')) text += '，请重新刷新天气或请求定位';
    restartStatus.hidden = false;
    restartStatus.textContent = text;
    message(text);
    if (result === 'restarted' || result === 'waiting' || result === 'not_running') readSettings();
  };

  for (var r = 0; r < restartButtons.length; r++) {
    restartButtons[r].addEventListener('click', function () {
      if (restartBusy) return;
      var target = this.getAttribute('data-restart');
      setRestartBusy(true);
      restartStatus.hidden = false;
      restartStatus.textContent = '正在申请 Root 并重启，请稍候…';
      var result = 'failed';
      try { if (window.PixelSuite && typeof window.PixelSuite.restartScope === 'function') result = window.PixelSuite.restartScope(target); }
      catch (ignored) {}
      if (result === 'busy') restartStatus.textContent = '已有重启操作正在进行，请稍候…';
      else if (result !== 'started') window.onPixelScopeRestarted(target, result);
    });
  }
  try { if (window.PixelSuite && typeof window.PixelSuite.isScopeRestarting === 'function')
    setRestartBusy(window.PixelSuite.isScopeRestarting() === true); } catch (ignored) {}

  function showWorkspaceMinimum(value) {
    workspaceMinimum.value = String(value);
    document.getElementById('workspace-minimum-value').textContent = value + ' dp';
    workspaceMinimum.setAttribute('aria-valuetext', value + ' dp');
  }

  function saveWorkspaceMinimum(value) {
    if (workspaceMinimum.disabled || value === savedWorkspaceMinimum) {
      showWorkspaceMinimum(savedWorkspaceMinimum);
      return;
    }
    var result = 'failed';
    try { if (window.PixelSuite) result = window.PixelSuite.setWorkspaceMinimum(value); }
    catch (ignored) { result = 'failed'; }
    if (result === 'saved') {
      savedWorkspaceMinimum = value;
      message('设置已保存，重启桌面后生效');
    } else {
      message(result === 'sharing_unavailable' ? '未能保存：模块共享设置服务不可用' : '保存失败，请重试');
    }
    showWorkspaceMinimum(savedWorkspaceMinimum);
  }

  function message(text) {
    snackbar.textContent = text;
    snackbar.classList.add('is-visible');
    window.clearTimeout(timer);
    timer = window.setTimeout(function () { snackbar.classList.remove('is-visible'); }, 2400);
  }

  function readSettings() {
    if (!window.PixelSuite || typeof window.PixelSuite.readSettings !== 'function') {
      message('设置服务暂不可用');
      return;
    }
    try {
      var settings = JSON.parse(window.PixelSuite.readSettings());
      ambientStatus = settings.ambient_status;
      var minimum = settings.motion_workspace_min_dp;
      savedWorkspaceMinimum = typeof minimum === 'number' && Number.isFinite(minimum)
        ? Math.max(0, Math.min(60, Math.round(minimum))) : 22;
      showWorkspaceMinimum(savedWorkspaceMinimum);
      var radius = settings.system_corner_radius_dp;
      savedCornerRadius = validCornerRadius(radius) ? radius : 8;
      cornerRadius.value = String(savedCornerRadius);
      var iconRadius = settings.launcher_icon_radius_dp;
      savedLauncherIconRadius = validCornerRadius(iconRadius) ? iconRadius : savedCornerRadius;
      launcherIconRadius.value = String(savedLauncherIconRadius);
      var volume = settings.system_portrait_volume_offset_dp;
      savedPortraitVolume = validPortraitVolume(volume) ? volume : 0;
      portraitVolume.value = String(savedPortraitVolume);
      var length = settings.system_portrait_volume_length_dp;
      savedPortraitVolumeLength = validPortraitVolumeLength(length) ? length : 254;
      portraitVolumeLength.value = String(savedPortraitVolumeLength);
      var switches = document.querySelectorAll('input[data-feature]');
      for (var i = 0; i < switches.length; i++) {
        var input = switches[i];
        var key = input.getAttribute('data-feature');
        input.checked = key === 'network_google_cell_location' ? settings[key] === true : settings[key] !== false;
      }
      document.getElementById('custom-apps').checked = settings.recents_custom_apps === true;
      updateDependencies();
      showLocationStatus();
      document.getElementById('aod-status').textContent = ambientStatus === 'saved' ? '' : ambientStatus === 'write_failed'
        ? '系统界面未能读取息屏设置。' : '未连接系统界面。请确认系统界面作用域已启用，升级后重启手机，再重新打开此页。';
    } catch (error) {
      message('读取设置失败');
    }
  }

  function showLocationStatus() {
    var input = document.querySelector('[data-feature="network_google_cell_location"]');
    var status = document.getElementById('location-status');
    if (!input.checked) { status.textContent = '未启用定位修复。切换后重启 Google 定位服务生效。'; return; }
    var value = {};
    try { if (window.PixelSuite && typeof window.PixelSuite.readLocationStatus === 'function')
      value = JSON.parse(window.PixelSuite.readLocationStatus()); } catch (ignored) {}
    status.textContent = value.supported === false ? '当前 Google Play 服务版本尚未适配，定位修复不会修改其结果。'
      : value.state === 'READY' && value.reason === 'cellular_only_waiting_for_cell' ? '修复已加载，正在等待有效的基站定位结果，目前尚未取得位置。可检查网络连接，或到开阔处让 GPS 辅助定位。'
      : value.state === 'READY' ? '已接管 Google 网络定位，使用真实基站结果。'
      : value.state === 'WAITING_FOR_NLP' ? '已加载，等待下一次 Google 定位请求。'
      : value.state === 'ERROR' ? '定位修复未能加载，请检查模块日志。'
      : '等待加载。请勾选 Google Play 服务作用域，并在切换后重启 Google 定位服务。';
  }

  function updateDependencies() {
    cornerRadius.disabled = !document.querySelector('[data-feature="system_classic_rounding"]').checked;
    document.getElementById('corner-radius-row').classList.toggle('is-disabled', cornerRadius.disabled);
    launcherIconRadius.disabled = cornerRadius.disabled;
    document.getElementById('launcher-icon-radius-row').classList.toggle('is-disabled', launcherIconRadius.disabled);
    var workspaceEnabled = document.querySelector('[data-feature="motion_workspace_dip"]').checked;
    workspaceMinimum.disabled = !workspaceEnabled;
    workspaceReset.disabled = !workspaceEnabled;
    document.getElementById('workspace-strength-row').classList.toggle('is-disabled', !workspaceEnabled);
    var dockEnabled = document.querySelector('[data-feature="recents_overview_dock"]').checked;
    var dockChildren = document.querySelectorAll(
      '[data-feature="recents_float_launch"], #custom-apps'
    );
    for (var i = 0; i < dockChildren.length; i++) {
      dockChildren[i].disabled = !dockEnabled;
      dockChildren[i].closest('.setting-row').classList.toggle('is-disabled', !dockEnabled);
    }
    var earthEnabled = document.querySelector('[data-feature="aod_restore_earth"]').checked;
    document.querySelector('[data-feature="aod_restore_earth"]').disabled = ambientStatus !== 'saved';
    var earthChildren = document.querySelectorAll('[data-feature="aod_visibility"], [data-feature="aod_wallpaper_gain"]');
    for (var k = 0; k < earthChildren.length; k++) {
      earthChildren[k].disabled = ambientStatus !== 'saved' || !earthEnabled;
      earthChildren[k].closest('.setting-row').classList.toggle('is-disabled', earthChildren[k].disabled);
    }
  }

  function switchPage(name) {
    var pages = document.querySelectorAll('.page');
    var navItems = document.querySelectorAll('.nav-item');
    for (var i = 0; i < pages.length; i++) {
      var active = pages[i].getAttribute('data-page') === name;
      pages[i].hidden = !active;
      pages[i].classList.toggle('is-active', active);
    }
    for (var j = 0; j < navItems.length; j++) {
      var selected = navItems[j].getAttribute('data-target') === name;
      navItems[j].classList.toggle('is-selected', selected);
      if (selected) navItems[j].setAttribute('aria-current', 'page');
      else navItems[j].removeAttribute('aria-current');
    }
    window.scrollTo(0, 0);
    if (name === 'network') showLocationStatus();
  }

  var navItems = document.querySelectorAll('.nav-item');
  for (var i = 0; i < navItems.length; i++) {
    navItems[i].addEventListener('click', function () {
      switchPage(this.getAttribute('data-target'));
    });
  }

  var featureInputs = document.querySelectorAll('input[data-feature]');
  for (var j = 0; j < featureInputs.length; j++) {
    featureInputs[j].addEventListener('change', function () {
      var key = this.getAttribute('data-feature');
      var result = 'failed';
      try { if (window.PixelSuite) result = window.PixelSuite.setFeature(key, this.checked); }
      catch (ignored) { result = 'failed'; }
      if (key.indexOf('aod_') === 0 && result !== 'saved') {
        readSettings();
        message(result === 'unavailable' ? '系统界面未响应，请核对作用域并重启手机' : result === 'unsupported'
          ? '当前系统界面不支持全屏息屏壁纸或十秒计时，未开启' : '系统未能保存息屏设置，请检查模块日志');
      } else if (result !== 'saved') {
        this.checked = !this.checked;
        message(result === 'sharing_unavailable' ? '未能保存：模块共享设置服务不可用' : '保存失败，请重试');
      } else {
        updateDependencies();
        if (key === 'network_google_cell_location') showLocationStatus();
        message(key === 'system_classic_navigation' || key === 'system_classic_rounding' ? '设置已保存，重启桌面和系统界面后生效'
          : key === 'network_google_cell_location' ? '设置已保存，勾选 Google Play 服务作用域后重启 Google 定位服务生效'
          : key === 'system_classic_assist_corners' ? '设置已保存，重启桌面和系统界面后生效'
          : key === 'system_classic_tile_icons' || key === 'system_classic_back_arrow' || key === 'system_classic_status_icons' || key === 'system_classic_lockscreen_clock' || key === 'system_google_blue_theme' ? '设置已保存，重启系统界面后生效'
          : key === 'motion_open_content_scale' || key === 'motion_wallpaper_zoom' ? '设置已保存，重启桌面后生效' : '设置已保存');
      }
    });
  }

  var customApps = document.getElementById('custom-apps');
  function validCornerRadius(value) {
    return Number.isInteger(value) && value >= 0 && value <= Number(cornerRadius.max);
  }

  function saveCornerRadius(input, saved, setter, successMessage) {
    var value = input.valueAsNumber;
    if (!input.disabled && !validCornerRadius(value)) message('圆角半径请输入有效的非负整数');
    if (input.disabled || !validCornerRadius(value) || value === saved) {
      input.value = String(saved);
      return saved;
    }
    var result = 'failed';
    try { if (window.PixelSuite) result = window.PixelSuite[setter](value); }
    catch (ignored) {}
    if (result === 'saved') {
      saved = value;
      message(successMessage);
    } else message(result === 'sharing_unavailable' ? '未能保存：模块共享设置服务不可用' : '保存失败，请重试');
    input.value = String(saved);
    return saved;
  }

  cornerRadius.addEventListener('change', function () {
    savedCornerRadius = saveCornerRadius(this, savedCornerRadius, 'setCornerRadius', '圆角已保存，重启桌面和系统界面后生效');
  });
  launcherIconRadius.addEventListener('change', function () {
    savedLauncherIconRadius = saveCornerRadius(this, savedLauncherIconRadius, 'setLauncherIconRadius', '图标圆角已保存，重启桌面后生效');
  });
  workspaceMinimum.addEventListener('input', function () {
    showWorkspaceMinimum(Number(this.value));
  });
  workspaceMinimum.addEventListener('change', function () {
    saveWorkspaceMinimum(Number(this.value));
  });
  workspaceReset.addEventListener('click', function () { saveWorkspaceMinimum(22); });

  function validPortraitVolume(value) {
    return Number.isInteger(value);
  }

  function validPortraitVolumeLength(value) {
    return Number.isInteger(value) && value > 0;
  }

  document.getElementById('portrait-volume-form').addEventListener('submit', function (event) {
    event.preventDefault();
    var value = portraitVolume.valueAsNumber;
    if (!Number.isFinite(value)) {
      value = Number(String(portraitVolume.value).replace(/[−﹣－]/g, '-').trim());
    }
    if (!validPortraitVolume(value)) {
      message('位置请输入整数 dp');
      return;
    }
    var length = portraitVolumeLength.valueAsNumber;
    if (!validPortraitVolumeLength(length)) {
      message('长度请输入大于 0 的整数 dp');
      return;
    }
    if (value === savedPortraitVolume && length === savedPortraitVolumeLength) return;
    var result = 'failed';
    try {
      if (window.PixelSuite && typeof window.PixelSuite.setPortraitVolume === 'function') {
        result = window.PixelSuite.setPortraitVolume(value, length);
      } else if (window.PixelSuite) {
        result = window.PixelSuite.setPortraitVolumeOffset(value);
        if (result === 'saved') result = window.PixelSuite.setPortraitVolumeLength(length);
      }
    } catch (ignored) {}
    if (result === 'saved') {
      savedPortraitVolume = value;
      savedPortraitVolumeLength = length;
      portraitVolume.value = String(value);
      portraitVolumeLength.value = String(length);
      message('设置已保存，重启系统界面后生效');
    } else {
      portraitVolume.value = String(savedPortraitVolume);
      portraitVolumeLength.value = String(savedPortraitVolumeLength);
      message(result === 'sharing_unavailable' ? '模块共享设置服务不可用' : '保存失败，请重试');
    }
  });

  customApps.addEventListener('change', function () {
    var saved = false;
    try { saved = !!window.PixelSuite && window.PixelSuite.setCustomAppsEnabled(this.checked); }
    catch (ignored) { saved = false; }
    if (!saved) {
      this.checked = !this.checked;
      message('保存失败，请重试');
    } else {
      message(this.checked ? '已启用自选应用顺序' : '已恢复系统应用建议');
    }
  });

  document.getElementById('open-picker').addEventListener('click', function () {
    if (window.PixelSuite && typeof window.PixelSuite.openAppPicker === 'function') {
      window.PixelSuite.openAppPicker();
    } else {
      message('应用选择页面暂不可用');
    }
  });

  document.getElementById('add-network-tile').addEventListener('click', function () {
    if (window.PixelSuite && typeof window.PixelSuite.addNetworkTile === 'function') window.PixelSuite.addNetworkTile();
    else message('请在控制中心编辑界面添加网络模式磁贴');
  });
  document.getElementById('open-network-settings').addEventListener('click', function () {
    if (window.PixelSuite && typeof window.PixelSuite.openNetworkSettings === 'function') window.PixelSuite.openNetworkSettings();
  });

  readSettings();
})();
