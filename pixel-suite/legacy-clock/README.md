# Android 10 锁屏时钟移植

`smali/` 中的 9 个类直接取自用户提供的 `系统界面_10.apk`：
`KeyguardClockSwitch`、其大小/字重切换 Transition、监听器与 lambda。
仅重定位类名及外部资源/服务接口，不重写绘制、切换指令或动画常数。
原始 APK SHA-256 与逐类哈希、别名表记录在 `provenance.json`，
`test/classic_clock.py` 还原别名后逐类核对。构建到 `classes4.dex`。

数字部分直接移入原 `keyguard_clock_switch.xml` 的两个 TextClock，保留
54dp / 24dp、0.02 / 0.03 字距、原始间距、阴影样式和 12/24 小时格式。
资源保持原样；根据用户提供的 Android 11 截图，本机兼容层将常规字号设为
44dp，并按字形底部与原 4dp 间距测量外层，减少宿主字体预留的多余行高。
test26 在此基础上，额外增加 4dp 的时钟/日期行间距；数字固定白色，不再跟随
壁纸或主题取色，原生整体透明度和防烧屏变换继续由宿主管理。
旧版 Slice 的日期/天气 include 改为零尺寸锚点，由 Android 17 原 Smartspace
继续显示日期与天气，避免两份数据与监听。APK 未包含字体文件：沿用设备的
headline 字体配置，缺失时使用 sans-serif-light；不能据此保证与旧 Pixel ROM
的产品字体覆盖完全相同。

兼容代码位于 `src/dev/pixelsuite/clock/`：

- `ClockServices` 连接资源和原外部 ABI。时钟控件保留宿主 Context 身份、
  当前用户和 ContentResolver，仅切换资源与主题，避免以模块包名注册宿主广播。
  原 Q 插件管理、颜色订阅与状态订阅由 Android 17 ClockController 的对应事件
  接管；不创建第二套订阅或独立唤醒锁。
- `LegacyClockFace` 通过原构造和布局创建视图，调用原 `refresh`、
  `setDarkAmount`、`setKeyguardShowingHeader` 等入口。普通通知前后使用同一个
  常规时钟；旧版小粗体钟原本由 Slice 标题触发，不能直接对应 Android 17 的通知
  小钟状态。外层使用宿主 Context，旧子树才使用模块资源，避免原生锁屏预览用
  系统尺寸 ID 读取模块资源导致崩溃。旧隐藏 TextClock.refresh 经兼容类调用公开的
  setTimeZone 刷新入口，保留原时区语义，避免系统进程的隐藏接口限制。
- `ClassicClock` 在已核对的 Android 17 `ClockRegistry.createCurrentClock(Context)`
  返回后提供 ClockController / ClockFaceController 适配。仍使用宿主原
  DefaultClockFaceLayout、场景元素、时钟 ID、通知布局和
  burnInAware 外层。只替换其 view 与 views，移除闭包捕获旧 Flex 数字网格的
  内部布局回调，不重置外层位移、缩放或透明度。保留时间、时区、主题事件；
  AOD 按原生进度过渡至白色。没有新增轮询、秒级刷新或定位请求。
- 两个旧版视图和所有接口准备完成后才一起提交替换，提交异常恢复原字段。
  宿主布局不匹配、视图已挂载或构造失败时保留原时钟。第三方时钟若不使用
  DefaultClockFaceLayout，则保持其原样。
- `ClockPlacement` 适配实际显示的时钟和日期天气的约束、行高与末尾边距。
  位置计算转录 Q 的 `getExpandedClockPosition`：0.7 高度权重、通知高度减半及
  上下限，保留 30dp 通知间隔与 max(36dp,42dp+20dp+16dp) 顶部避让；另外针对
  当前屏幕设置 21% 的竖屏最高位置，使用 Android 17 指纹上方的通知区域边界。
  这两个数是设备适配，不是原 APK 的比例常数。普通通知只使整组移动，时钟及
  日期天气不缩放，超出可用空间的通知沿用宿主折叠。通知高度变化合并一次布局
  更新，300ms 同步移动时钟和日期；没有常驻轮询。原 AodBurnInLayer 的动态成员
  与布局快照一起映射到实际显示的视图，避免分组重新显示备用小钟或日期。

开关位于“锁屏息屏 → 安卓 10 锁屏时钟”，默认开启；关闭后重启系统界面
恢复原样。外围场景、日期/天气数据与解锁仍由 Android 17 管理，未整体替换锁屏。
93 项独立实机检查包含原生预览、真实 ConstraintLayout 几何、动态分组与通知
最高位置；真实窗口的截图与运行日志另保存在工作目录。

原 SystemUI 代码为 Android Open Source Project，Apache-2.0，见项目 LICENSE / NOTICE。
来源：https://android.googlesource.com/platform/frameworks/base/+/android10-release/packages/SystemUI/
