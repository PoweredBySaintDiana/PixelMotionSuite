# Android 10 状态栏图标移植

从用户提供的 `系统界面_10.apk` 提取状态栏资源，以及 `SignalDrawable`、
`ThemedBatteryDrawable`、`CastDrawable`、AndroidX `PathParser` 共 10 个类。
缺失的系统资源按原符号链接到 Android API 29 / AOSP android10-release 资源。
该 Q APK 的信号 X-path 接口回移自较新版本，配置默认值参考 AOSP android11-release。
来源 APK、SDK、每类原始 smali、76 份资源及别名的 SHA256 记录在 `provenance.json`。
原类仅重定位命名空间和外部 ABI；不重画图标，不修改原路径与绘制指令。

构建通过 `tools/BuildLegacyBack.java` 和 Apktool 3 生成 `classes3.dex`。
`classes2.dex` 继续保留旧返回箭头；无需替换完整 SystemUI APK。

`src/dev/pixelsuite/status/` 是 Android 17 兼容层：

- `StatusIconAssets` / `LegacyGraphics` 连接模块资源、旧资源 ID、已移除的路径解析和
  TypedArray 接口。嵌套图形使用独立可变状态，避免并存的深浅图标共享着色。
- `ClassicStatusIcons` 只替换明确匹配的系统状态资源和状态栏网络图标。
  开启时隐藏 5G/LTE 等网络制式图形及其容器，网络状态回报也不重新显示。
  通知自己的图标保持系统处理；控制中心磁贴及其布局不接管。
- Android 17 的 `SignalDrawable.equals/hashCode` 依据信号内容，且随级别变化。
  `WeakIdentityRegistry` 按对象身份关联旧图标，不能改回普通 `WeakHashMap`，否则
  桌面、下拉和锁屏不同着色的同级信号可能合并。键和值均为弱引用。
  只转发旧源对象的信号级别；不可转发其 setTintList。该源对象已经脱离可见绑定，
  在 onLevelChange 时可能重发构造阶段的默认白色。可见颜色由 ImageView 和系统颜色流决定。
- `StatusIconTint` 不清空不存在的滤镜。对 LevelListDrawable 调用
  `setColorFilter(null)` 也会设置容器的滤镜标志，使切换级别时跳过 tint，
  造成外层颜色正确、内层新 Vector 仍为白色。设备像素回归涵盖此状态切换。
- `StatusIconSizing` 在系统读取状态栏尺寸时，以通知图标绘制尺寸为共同来源，
  直接使用 1.0 倍基准。当前密度下网络图标视口约 49px。
  只拦截四个网络尺寸与框架系统图标尺寸，通知尺寸本身保持原值。
  初始创建、横竖屏切换和主题配置重载均读取此来源，不在信号刷新后修改布局。
- `ClassicBatteryCompose` 保留 UnifiedBattery 的原重组、状态、语义和父布局，
  用 AndroidView 承载原 Q 电池。分别限制到桌面、ShadeHeader 和具有真实
  KeyguardStatusBarView 祖先的锁屏入口；不替换电池事件胶囊或设置磁贴。
  电量、充电、省电与百分比策略沿用系统数据，颜色由原深浅区域或面板显式颜色决定。
- `StatusPercentText` 使用系统注册的 Google Sans，按实际字形高度适配图标。
  原生布局计算和字形排版保留，以字形居中替代过高字体行框的默认定位，
  避免原电池高度约束裁切放大后的数字。TextView 无障碍和文本状态保留。
- `ClassicBattery` 观察现有 BatteryController 回调，并保留旧可绑定视图兼容路径。
  不创建电池轮询、独立电量接收器或周期刷新；离开窗口时移除兼容路径的观察器。

“桌面动画 → 安卓 10 状态栏图标”默认开启。切换后重启系统界面或手机；关闭后
不安装这些钩子。仅适配当前提供的 Android 17 SystemUI，不声明支持所有 ROM。

验证：`test/status_icons.py` 校验原类与资源哈希、映射和弱身份关联；
`test/classic_status.py` 验证真实绑定及旧源重发白色时的颜色隔离；
`test/status_icon_sizing.py` 检查重载后首次尺寸读取与资源包隔离；
`test/classic_battery.py`、`test/classic_battery_compose.py` 检查电池生命周期、
状态、颜色、百分比、作用域、失败回退和重组。设备可额外执行
`python test/status_assets_device.py <工具目录> <ADB序列号>`，同时绘制深浅两套真实
原版信号图标并检查独立状态及颜色随信号级别传播；需要已安装模块与 Root ADB，不安装额外应用。

原始 SystemUI / SettingsLib / AndroidX 代码保留 Apache License 2.0，见 `NOTICE`。
