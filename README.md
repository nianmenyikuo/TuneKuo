# TuneKuo 🎵

![界面语言](https://img.shields.io/badge/界面语言-中文%20%7C%20English%20%7C%20日本語-red) ![平台](https://img.shields.io/badge/平台-Android%207.0%2B%20%7C%20Windows%2010%2F11%20%7C%20Linux-green) ![架构](https://img.shields.io/badge/架构-armeabi--v7a%20%7C%20arm64--v8a%20%7C%20x64-blue)

本地音乐播放器，手机（Android）和电脑（Windows / Linux）两端都有。基于 libVLC 解码，全格式通吃——DSD (DSF/DFF)、APE、FLAC、杜比 TrueHD 等都能播。

**界面语言：简体中文 / English / 日本語**，两端都能在设置页里随时切换。

## 功能

- **全格式播放**：libVLC 自带解码器，无损与杜比码流均可播放
- **四种播放模式**：顺序 / 列表循环 / 单曲循环 / 随机
- **按文件夹分类**：「歌曲 / 文件夹」双视图切换，文件夹逐级浏览；点歌播放所在目录的队列，长按 / 右键文件夹递归播放整个目录
- **锁屏与通知栏**：MediaSession 集成，锁屏显示歌名/封面/进度，支持线控与蓝牙耳机控制
- **专辑封面自动获取**：优先内嵌封面（ID3 APIC / FLAC PICTURE / M4A covr），其次同目录 cover.jpg 等常见命名
- **歌词显示**：内嵌歌词标签 + 同名 .lrc 文件双通道，全屏歌词页逐行高亮滚动、点行跳转
- **联网获取歌曲信息**：自动补全歌名/歌手/专辑/封面与带时间轴歌词，缓存后重扫依然生效（自己的标签与同名 .lrc 优先）
- **音乐搜索**：实时过滤歌名/歌手/专辑
- **重新扫描**：一键重扫本地音乐，新下载的歌不用重启 App
- **多选批量操作**：批量联网补全信息、批量删除（带二次确认）
- **设置页**：语言切换 / 版本号 / 问题反馈 / 日志入口
- **深色 UI**：深空配色 + 紫蓝主色，卡片式列表，底部迷你播放条（点击展开全屏播放页）

## 电脑版（Windows / Linux）

电脑端是独立的 Python + libVLC + tkinter 实现（源码在 `desktop/` 目录，Windows 与 Linux 共用同一份代码）。

- **下载安装**：见 [最新发布页](https://github.com/nianmenyikuo/TuneKuo/releases)，下载 `TuneKuo-Setup-*.exe` 双击安装（中文向导，安装包内自带解码引擎，无需另装 VLC）
- **可设为默认播放器**：安装时勾选「注册为音频播放器」，装完在 系统设置 → 应用 → 默认应用 里把音频文件关联到 TuneKuo
- **出错看日志**：设置页的「打开日志文件」直接打开日志（Windows 在 `%APPDATA%/TuneKuo/logs/`，Linux 在 `~/.config/TuneKuo/logs/`）

### Linux

```bash
sudo apt install vlc-plugin-base          # 解码引擎（Fedora: sudo dnf install vlc）
pip install -r desktop/requirements.txt   # python-vlc + Pillow
desktop/linux/run.sh                      # 开发态直接运行

desktop/linux/build.sh --install          # 用 PyInstaller 打成 dist/TuneKuo/
desktop/linux/install.sh                  # 装到 ~/.local，并注册成默认播放器
```

Release 里直接带 Linux 包：`TuneKuo-*-all.deb`（依赖系统 python3/vlc）和 `TuneKuo-*-x86_64.AppImage`（自带 libvlc 与插件，`chmod +x` 后双击即用）。

> 已知差异：Linux 上系统媒体键（▶⏸ ⏮ ⏭）暂时不可用（要额外的 MPRIS/D-Bus 支持）；界面字体自动挑系统里有的（Noto Sans CJK / 文泉驿）。

## 构建

**Android**：Android Studio 打开项目直接 Run，或命令行 `./gradlew assembleDebug`（首次会自动下载 Gradle 8.9）。版本号只有一个来源：仓库根 `VERSION`，Gradle 按 `major*10000 + minor*100 + patch` 换算 versionCode。APK 输出：`app/build/outputs/apk/debug/app-debug.apk`。

**Windows**：

```powershell
cd desktop
pip install -r requirements.txt
powershell -ExecutionPolicy Bypass -File build.ps1
```

`build.ps1` 会自动下载 64 位 VLC 解码库，打包出免安装目录 `dist/TuneKuo/`。想做成安装程序再跑 `python scripts/make_installer.py`（需先安装 Inno Setup 6）。

**CI**：打 tag 时 GitHub Actions 自动构建三端——Android APK、Linux deb/AppImage、Windows zip/安装程序（Windows 包由 CI 自动构建并上传到 Release）。

## 环境（Android）

- Kotlin / minSdk 24 / targetSdk 34
- 依赖：libVLC (org.videolan.android:libvlc)、AndroidX、MediaSessionCompat

## 说明

- 两端版本号都取自仓库根 `VERSION`，不用手改
- 32 位与 64 位 ABI 均支持（armeabi-v7a + arm64-v8a）
- 杜比 TrueHD/AC-3 码流解码播放正常
- 遇到 bug 或有功能建议 → [提交 Issue](https://github.com/nianmenyikuo/TuneKuo/issues/new/choose)（App 内设置页也有直达链接）
