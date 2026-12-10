# Android 10 返回箭头移植

`smali/` 的 43 个类直接提取自用户提供的 `系统界面_10.apk`，包括
`NavigationBarEdgePanel`、内部类及 lambda、其使用的 AndroidX 弹簧和 collection 类。
未改写绘制、触摸算法、动画指令或常数。原包 SHA256、每类规范化 smali 的
SHA256 及别名表记录在 `provenance.json`。`test/classic_back.py` 还原别名后逐类
核对哈希，同时检查内部依赖闭合，避免后续维护静默修改原始效果。

构建时 `tools/BuildLegacyBack.java` 使用 Apktool 3 的 SmaliBuilder，直接生成
`classes2.dex`；其余 Java 兼容代码仍由原构建流程生成 `classes.dex`。
不打包或替换完整 SystemUI APK。

兼容层位于 `src/dev/pixelsuite/back/`：

- `LegacySupport` 连接原来的尺寸、主题色、震动与公开 API；不重写弹簧。
- `ClassicBack` 把原 View 放入 Android 17 的返回指示器窗口，转交触摸与
  系统原有的返回/取消回调。针对本项目适配的 SystemUI 17，解除三个宿主
  调用处的预编译内联，避免设置窗口、选择左右侧和销毁逻辑绕过接管点。
- Android 10 共用 UP/CANCEL 路径；兼容层在 CANCEL 前清除触发状态，多指
  输入取消整个手势，防止 Android 17 取消输入时误返回。销毁时回收 tracker、
  取消原弹簧、淡出及颜色动画并移除窗口。
- 关闭旧版可选的加宽保护描边，避免白边和收在屏幕外时的一像素边线。
  `BackContrast` 复用 Android 17 的 `RegionSamplingHelper`，用原 APK 的
  `adjustRectToBoundingBox` 取样区域及 `setIsDark` 配色。仅在手势期间采样，
  松手或取消即停止，不增加轮询或常驻工作线程。接口不可用时使用系统主题色。
  取样框随触摸更新；第一次颜色回报直接生效，其后变色才播放原配色动画。
  手势开始读取当前屏幕尺寸，避免旋转后沿用旧尺寸导致取样越界。

“安卓 10 返回手势箭头”默认开启；开关影响系统界面，切换后需重启系统界面
或手机。关闭时不安装这些钩子。宿主接口不匹配或初始窗口接管失败时保留
原生指示器。本适配面向目前提供的 Android 17 SystemUI，不声明兼容所有 ROM。

原始 SystemUI 与 AndroidX 代码保留 Apache License 2.0 许可，见项目 `LICENSE`
与 `NOTICE`。
