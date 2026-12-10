# Pixel Motion Suite 2.5

本开发线从 2.4.1-test38 的已保存源码重新开始，保留当时的桌面动画、状态栏、锁屏时钟、助手边角、圆角、配色与网络定位功能。新增独立的“安卓 11 磁贴图标”开关、旧时钟模式下的锁屏天气/耳机摘要，以及普通桌面的助手边角提示；不包含之前尝试的旧版控制中心面板、播放器、通知框架或下拉曲线。

开启“安卓 11 磁贴图标”后重启系统界面生效。锁屏摘要随旧版时钟开启，显示在日期与气温下方。白天显示“今日 22°C / 16°C · 大部多云”。晚间保留“东莞市明天的最高气温为 21°C”之类的主句，省略气温对比和重复的日期前缀。连接耳机时显示耳机名与电量。

在“桌面动画 → 系统外观”可设置竖屏音量条的位置和长度。位置以原位为 0 dp，负值向上，正值向下，默认长度为 254 dp。保存后重启系统界面生效。

源码基线与验证方式见 [BASELINE.md](BASELINE.md)。

用于 LSPosed 的 Android 模块，为 Pixel 启动器带来接近 Android 10 / 11 的桌面动效、多任务 Dock 和十秒全屏息屏壁纸。

[下载最新版](https://github.com/PoweredBySaintDiana/PixelMotionSuite/releases/latest) · [更新说明](releases/v2.5.md) · [作者酷安主页](https://www.coolapk.com/u/39629892)

## 适配范围

当前适配 Android 17 / API 37，以及 Pixel Launcher 17（versionCode 907）。依赖这些版本的内部实现，其他启动器或系统版本尚未验证。

启动页图标分层与 Dock 小窗启动依托另行安装的 [NativeComplements（类原生补全计划）](https://github.com/AIXINJUELUOAI/NativeComplements)。已核对版本 0.13.3（292）；项目不内置该模块或图标包。其他功能可独立使用。

## 主要功能

- **桌面动画**：Android 10 风格的图标打开时序、分层图标回弹、斜抛回桌和桌面翻页回弹。桌面元素下沉随手势速度变化，回到底栏图标时底栏获得更明显的整体下沉。回桌尚未结束时，横向翻页一经启动器识别就结束关闭图标动画、清除桌面回弹位移；普通轻触仍保留现有过渡。本地测试版可用“最低下沉强度”滑块调整基础距离（0–60dp，默认 22dp），重启启动器生效。
- **应用内容随窗口缩放**：独立开关，默认开启。应用已运行、打开动画直接显示应用内容时，内容随窗口一起放大；关闭后恢复系统裁切展开。系统启动页沿用原有处理。
- **启动页图标分层**：从类原生补全计划当前图标快照获取前后景，以背景主色填满启动页，中央仅显示前景；支持桌面、固定底栏和抽屉的普通应用入口。
- **多任务 Dock**：跟手显示，松手后图标随机错峰飞向落点并超出回弹。图标和搜索栏共用 450ms 移动曲线，图标起步间隔 15ms；横屏固定在画面右侧，位于卡片与屏幕边界之间。
- **多任务卡片**：应用内上滑停顿和桌面直接上滑均使用 450ms 入场，伸展约 270ms、回弹约 180ms。支持 Dock 应用自选顺序、轮换和小窗启动。
- **全屏息屏壁纸**：按电源键和黑屏抬手进入可见息显后，最多显示十秒，再进入黑屏 Doze；提前亮屏取消计时。可切换深色遮罩及息显面板亮度请求。
- **安卓 10 锁屏时钟（本地测试版）**：直接移入旧 APK 的单行数字布局、大小/字重切换代码和样式，保留安卓 17 的日期、天气、时钟场景及防烧屏位移。“锁屏息屏”页独立开关，切换后可用同页按钮重启系统界面。
- **安卓 10 助手边角提示（本地测试版）**：复用旧 APK 的左右下角弧线与四段回弹动画，在亮屏锁屏与普通桌面显示。桌面提示随导航条反色，进入应用、抽屉、多任务、下拉面板或息屏时隐藏。识别和呼出沿用系统流程；已明确关闭系统“滑动呼出助理”时仍尊重该设置。“锁屏息屏”页沿用同一开关，切换后重启桌面与系统界面生效。来源见 [legacy-assist](pixel-suite/legacy-assist/README.md)。
- **系统圆角与固定配色（本地候选版，待实机验证）**：统一圆角默认 8dp，可选 2/4/8/12/20/32dp；谷歌蓝强调色、浅色白底、深色中性黑灰底，两个开关独立管理。通过原生主题覆盖流程同步框架对话框资源，适配 SystemUI 和多任务卡片的专用资源。当前仅完成外观基础，尚未替换安卓 17 的下拉面板布局。说明见 [appearance](pixel-suite/src/dev/pixelsuite/appearance/README.md)。
- **网络模式磁贴（本地测试版）**：整合 PixelNetworkTile 1.1.0，在磁贴图标直接显示当前 2G / 3G / 4G / 4G+ / 5G / 5G+，适用于隐藏文字的小磁贴布局。点击或长按选择 SIM、允许制式或恢复原策略，连接 Wi-Fi 时仍能查看蜂窝制式。
- **Google 定位修复（本地测试版）**：整合 GoogleLocationGuard 1.1.0，可选让 Google 网络定位仅采用真实基站候选，排除 Wi-Fi 坐标。GPS 与原生融合定位保留；无有效基站时等待，不固定位置、不请求额外 GPS。默认关闭，可在“网络定位”页开启。
- **设置与关于**：分别管理桌面、多任务和息屏功能，并提供项目主页与作者酷安链接。

## 安装

1. 从 [Releases](https://github.com/PoweredBySaintDiana/PixelMotionSuite/releases) 下载 APK，安装或同签名覆盖升级。
2. 在 LSPosed 中启用模块。桌面和多任务功能选择 **Pixel 启动器**；启动页分层及息屏功能选择 **Android 系统、系统界面**；Dock 小窗启动还需系统界面作用域。
3. 使用分层启动页时，在类原生补全计划中启用图标功能、配置分层图标，并启用它的系统界面作用域。使用小窗时完成该模块的小窗配置。
4. 首次安装或涉及系统框架的升级后重启手机，使所有作用域加载同一版本。之后可在各设置页使用对应重启按钮：桌面、系统界面、两者一起，或 Google 定位服务。首次使用需在 KernelSU / Magisk 中授予 Pixel Motion Suite Root 权限。系统界面重启会短暂黑屏或返回锁屏；Google 服务会短暂中断。

已有开关与自选应用顺序会保留。“应用内容随窗口缩放”切换后需重启启动器。

本地测试版的“桌面动画 → 安卓 11 壁纸缩放”恢复旧版应用/多任务到桌面的
完整壁纸缩放行程，回桌沿用原生手势进度与动画时序，不改变模糊深度。
test29 同时补回普通图标打开时的 450ms 壁纸缩小动画，与窗口共用开始延迟和
取消处理，快速返回由原生景深接管。保留原生启动背景模糊和系统实际缩放幅度，
test33 已撤回 test32 的两倍增强。从 test32 升级需先重启手机以移除已加载的
系统端增强；之后切换开关仅需重启桌面。默认开启，关闭恢复系统效果。
其他模块的“允许壁纸缩放”也需开启；
若另一个模块将缩放固定或关闭，本功能不会绕过该设置。

本地测试版另有“桌面动画 → 安卓 10 返回手势箭头”开关，默认开启，需要系统界面作用域。切换后重启系统界面或手机，关闭后恢复系统样式。直接复用 Android 10 APK 的箭头、触摸计算和弹簧代码；来源与兼容层说明见 [legacy-back](pixel-suite/legacy-back/README.md)。

本地测试版也提供“桌面动画 → 安卓 10 状态栏图标”，默认开启。覆盖普通状态栏、
锁屏和下拉面板的状态图标、Wi-Fi、移动信号和竖向电池；保留系统深浅配色和电量策略。
尺寸统一从系统加载入口读取，切换横竖屏或重新加载主题时无需等待信号刷新。
切换后重启系统界面或手机，关闭后恢复系统样式。来源和适配说明见
[legacy-status](pixel-suite/legacy-status/README.md)。控制中心磁贴和布局尚未移植。

“桌面动画 → 安卓 10 手势导航条”默认开启：横条 72dp × 2dp，距底边 6dp，
绘制窗口高 16dp。当前手机的 Pixel 启动器导航条悬浮显示，导航栏仅占 1 个物理
像素，并按底部/左侧/右侧保留系统收起所需的方向信息，保留原手势识别区域。适配 Pixel 启动器和系统界面两条绘制入口，切换后
重启 Pixel 启动器与系统界面；关闭后恢复系统尺寸。

### 网络与定位

本地测试版在“网络定位”页提供内置磁贴的添加入口，以及独立的“网络定位仅使用基站”开关。网络磁贴需要系统界面作用域；定位修复额外需要 **Google Play 服务** 作用域，切换后可用页面内“重启 Google 定位服务”按钮，随后刷新天气或请求定位。整合版不依赖 KernelSU 的定位启用标记，也不需要另外刷入定位修复包。

### 页面内重启（2.4.1-test17）

桌面动画页可单独重启 Pixel 启动器、系统界面，或同时重启两者；多任务页提供桌面与组合重启，息屏页提供系统界面重启，网络页提供系统界面及 Google 定位服务重启。操作在后台执行，页面显示结果，进行中禁用重复点击；Root 拒绝、等待授权超时和进程未恢复分别提示，不把发出请求当作重启成功。

只向固定名称的目标进程发送 TERM，由 Android 负责恢复；Google 仅处理主进程和 persistent 进程，不使用强行停止、不清缓存或数据。不接收任意命令、包名或 PID。没有开机服务、定时重启或保活；未点击时不申请 Root。Android 系统框架不能独立重启，首次加载或涉及它的升级仍需整机重启；息屏开关原有即时保存方式保留。

从独立版迁移时，先启用整合版对应功能和作用域，停用 LSPosed 中的“Pixel 网络模式”和“Google 定位校验”，再重启。旧磁贴组件与整合版组件不同：重新添加 PixelMotionSuite 提供的“网络模式”，移除旧磁贴。已有每张 SIM 的原网络策略仍保存在相同的 SystemUI 私有记录中，可继续恢复；不会切换默认上网卡，也不会在升级时改写允许制式。旧定位 KernelSU 包可在确认整合版工作后停用；其卸载脚本只处理旧独立 APK。

当前制式来自所选 SIM 的注册状态与系统显示信息，5G NSA 会结合系统的覆盖类型判断，5G 标识可能含运营商显示策略与切网保持时间。磁贴可见时监听变化，收起即注销监听，没有后台轮询。允许制式与当前驻网结果分开显示。

定位修复目前仅支持 Google Play 服务 **26.46.32（264632035）** 和 **26.48.31（264831035）**。其他版本停止修改并在状态页提示未适配，不能保证 Google 自动更新后仍有效。室内基站精度可能低于 Wi-Fi 定位；它保留最近两分钟、误差不超过 30km 的真实候选，基站本身也可能不准。状态页只记录计数与加载状态，不保存坐标或 Wi-Fi 标识，没有新增定位请求、轮询或唤醒锁。Twilight Loop Fix 仍独立，未移入本 APK。

## 功能说明

锁屏时钟移植复用原 APK 的 9 个类和 TextClock 布局，保留原字距和格式。
原资源为 54dp / 24dp；按本机字体和用户提供的安卓 11 参考图，兼容层将常规时钟
调整为 44dp。普通通知不触发小钟：同一时钟与日期天气整组上移，位置计算沿用 Q
的高度权重和上下限，并针对当前屏幕设置最高位置。日期天气去掉多余行高与末尾边距。
test35 按用户的 Android 11 参考图，在无通知时将可见数字的中心放在屏高约 36%，
时钟与日期额外间距为 12dp。
数字使用白色填充及原版 5px、半透明黑色渐隐阴影，随 doze 淡出；已移除 test33
的硬描边。预报和耳机电量摘要在日期下方居中。
仍使用 Android 17 的通知折叠、解锁与原生防烧屏机制，不整体替换锁屏；字体来自
设备 headline 配置，不包含旧 ROM 字体。没有新增防烧屏计时器、秒刷或唤醒锁。
预览外层使用宿主资源，避免系统预览误读模块资源导致崩溃。
原代码与资源的来源、适配边界见 [legacy-clock](pixel-suite/legacy-clock/README.md)。

启动页分层仅处理同一用户从普通应用图标打开的系统启动页。应用自定义启动图、品牌图、任务快照、通知、快捷方式及文件夹入口保持系统行为；没有完整图层或依赖未就绪时回退到系统启动页。冷启动适合观察启动页分层；已运行应用的再次打开适合观察内容随窗口缩放。

息屏功能基于 [Cheese-nya/aod-wallpaper](https://github.com/Cheese-nya/aod-wallpaper) 适配，不替换系统 APK。具体壁纸画面及面板亮度仍受系统、壁纸引擎和硬件影响。十秒到期请求黑屏 Doze，不强制整机进入深度空闲。

不可见或锁屏时暂停 Dock 刷新和无效清理重试，重新显示后恢复。正式构建关闭逐次手势诊断；当前版本没有增加图标轮询、图层广播或另一份持久图标缓存。

## 源码构建与验证

Windows 构建需要 Python 3、Java、Eclipse ECJ、Android D8、AAPT2、Apktool 3（含 SmaliBuilder）和 Android 平台资源。工具目录结构：

```text
tools/
  jre/                    # 含 java.exe 的 Java 运行环境
  ecj.jar
  r8.jar
  apktool.jar             # 组装原 APK 移植类至 classes2.dex / classes3.dex
                          # 时钟移植类位于 classes4.dex
  aapt2.exe
  platform-35/android.jar  # Java 编译用公开 API
  framework.jar           # Android 平台资源表，供 AAPT2 链接
```

```powershell
python assemble.py <工具目录> unsigned.apk
```

构建结果需要自行签名。源码不包含发布签名密钥，自行签名的安装包不能覆盖官方签名版本。

主要回归检查：

```powershell
python test/opening_content.py <工具目录>
python test/network_location.py <工具目录>
python test/scope_restart.py <工具目录>
python test/classic_back.py <工具目录>
python test/classic_clock.py
python test/classic_navigation.py <工具目录>
python test/status_icons.py <工具目录>
python test/classic_status.py <工具目录>
python test/status_icon_sizing.py <工具目录>
python test/classic_battery.py <工具目录>
python test/classic_battery_compose.py <工具目录>
python test/home_interruption.py <工具目录>
python test/workspace_motion.py <工具目录>
python test/home_fling.py <工具目录>
python test/dock_icon_entrance.py <工具目录>
python test/dock_reveal.py <工具目录>
python test/recents_entry_timing.py <工具目录>
python test/dock_edge.py <工具目录>
python test/idle_work.py <工具目录>
python test/splash.py <工具目录>
python test/port.py <工具目录>
python test/run.py <工具目录>
python test/controls.py <工具目录>
node test/motion-ui.js
```

可选设备图层检查：`python test/splash_device.py <工具目录> <ADB序列号>`、`python test/native_icons_device.py <工具目录> <ADB序列号>`。后者在可控宿主中执行真实钩子，并核对手机所装依赖的接口，不安装模块、不另建图标宿主。

历史改动、测试版本参数和实机验证记录见 [CHANGELOG.md](CHANGELOG.md)。

## 开源许可

原创代码以 [Apache License 2.0](LICENSE) 发布。第三方作品保留各自许可，详见 [NOTICE](NOTICE)。
