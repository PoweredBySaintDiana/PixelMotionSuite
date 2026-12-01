# Pixel Motion Suite v2.4

用于 LSPosed 的 Android 模块，为 Pixel 启动器带来接近 Android 10 / 11 的桌面动效、多任务 Dock 和十秒全屏息屏壁纸。

[下载最新版](https://github.com/PoweredBySaintDiana/PixelMotionSuite/releases/latest) · [更新说明](releases/v2.4.md) · [作者酷安主页](https://www.coolapk.com/u/39629892)

## 适配范围

当前适配 Android 17 / API 37，以及 Pixel Launcher 17（versionCode 907）。依赖这些版本的内部实现，其他启动器或系统版本尚未验证。

启动页图标分层与 Dock 小窗启动依托另行安装的 [NativeComplements（类原生补全计划）](https://github.com/AIXINJUELUOAI/NativeComplements)。已核对版本 0.13.3（292）；项目不内置该模块或图标包。其他功能可独立使用。

## 主要功能

- **桌面动画**：Android 10 风格的图标打开时序、分层图标回弹、斜抛回桌和桌面翻页回弹。桌面元素下沉随手势速度变化，回到底栏图标时底栏获得更明显的整体下沉。
- **应用内容随窗口缩放**：独立开关，默认开启。应用已运行、打开动画直接显示应用内容时，内容随窗口一起放大；关闭后恢复系统裁切展开。系统启动页沿用原有处理。
- **启动页图标分层**：从类原生补全计划当前图标快照获取前后景，以背景主色填满启动页，中央仅显示前景；支持桌面、固定底栏和抽屉的普通应用入口。
- **多任务 Dock**：跟手显示，松手后图标随机错峰飞向落点并超出回弹。图标和搜索栏共用 450ms 移动曲线，图标起步间隔 15ms；横屏固定在画面右侧，位于卡片与屏幕边界之间。
- **多任务卡片**：应用内上滑停顿和桌面直接上滑均使用 450ms 入场，伸展约 270ms、回弹约 180ms。支持 Dock 应用自选顺序、轮换和小窗启动。
- **全屏息屏壁纸**：按电源键和黑屏抬手进入可见息显后，最多显示十秒，再进入黑屏 Doze；提前亮屏取消计时。可切换深色遮罩及息显面板亮度请求。
- **设置与关于**：分别管理桌面、多任务和息屏功能，并提供项目主页与作者酷安链接。

## 安装

1. 从 [Releases](https://github.com/PoweredBySaintDiana/PixelMotionSuite/releases) 下载 APK，安装或同签名覆盖升级。
2. 在 LSPosed 中启用模块。桌面和多任务功能选择 **Pixel 启动器**；启动页分层及息屏功能选择 **Android 系统、系统界面**；Dock 小窗启动还需系统界面作用域。
3. 使用分层启动页时，在类原生补全计划中启用图标功能、配置分层图标，并启用它的系统界面作用域。使用小窗时完成该模块的小窗配置。
4. 安装或升级后重启手机，使所有作用域加载同一版本。之后修改桌面与 Dock 开关按应用内提示重启启动器；小窗相关配置还需重启系统界面。

已有开关与自选应用顺序会保留。“应用内容随窗口缩放”切换后需重启启动器。

## 功能说明

启动页分层仅处理同一用户从普通应用图标打开的系统启动页。应用自定义启动图、品牌图、任务快照、通知、快捷方式及文件夹入口保持系统行为；没有完整图层或依赖未就绪时回退到系统启动页。冷启动适合观察启动页分层；已运行应用的再次打开适合观察内容随窗口缩放。

息屏功能基于 [Cheese-nya/aod-wallpaper](https://github.com/Cheese-nya/aod-wallpaper) 适配，不替换系统 APK。具体壁纸画面及面板亮度仍受系统、壁纸引擎和硬件影响。十秒到期请求黑屏 Doze，不强制整机进入深度空闲。

不可见或锁屏时暂停 Dock 刷新和无效清理重试，重新显示后恢复。正式构建关闭逐次手势诊断；当前版本没有增加图标轮询、图层广播或另一份持久图标缓存。

## 源码构建与验证

Windows 构建需要 Python 3、Java、Eclipse ECJ、Android D8、AAPT2 和 Android 平台资源。工具目录结构：

```text
tools/
  jre/                    # 含 java.exe 的 Java 运行环境
  ecj.jar
  r8.jar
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
