# Scene Manager (Scene管理器)
## 权限与全局约束

- 使用 [Shizuku](https://github.com/RikkaApps/Shizuku/) 执行高权限操作（在 `AndroidManifest.xml` 中注册 `rikka.shizuku.ShizukuProvider`）。
- 全局处理 Shizuku 状态检查：在需要 Shizuku 的场景（或进入管理/工具页时），若 Shizuku 未安装、未激活（服务未运行）或未授权，及时提示用户前往 Shizuku 激活或在本应用内发起授权。
- 使用 `<queries>` 声明获取 `com.omarea.vtools` 和 `moe.shizuku.privileged.api` 软件包的信息。
- 不静态申请 `QUERY_ALL_PACKAGES` 权限（Android 中该权限无法在进入高级模式时动态请求）；当用户在高级模式配置自定义 Scene 包名时，通过 Shizuku shell（如 `pm list packages` / `dumpsys package`）查询其安装状态和版本。
- 检查及执行 `/storage/emulated/0/Android/data/<包名>/up.sh` 均通过 Shizuku shell 完成，本应用不申请存储权限。

## 页面
1. 主活动（底部导航栏切换 `主页`、`管理`、`工具`、`设置`）
    - 主页
    - 管理
    - 工具
    - 设置
2. "关于"活动（独立 Activity）
    - 合规信息(项目与 Scene 、嘟嘟斯基 无关)
    - 许可证(MIT)
3. "高级"活动（独立 Activity）
    - 配置自定义的 scene 包名
4. 桌面快捷方式（App Shortcuts，长按应用图标弹出菜单）
    - 提供 `管理`、`工具`、`设置`、`关于` 四个静态快捷方式（`shortcuts.xml`），图标使用对应的 MD3 图标。
    - 点击 `管理`、`工具`、`设置` 时打开主活动并直接切换到对应标签页（同时兼容冷启动 `onCreate` 与热启动 `onNewIntent`）；点击 `关于` 时跳转到“关于”活动页面。

### 主页

摆放 `管理`、`工具`、`设置`、`关于` 的跳转按钮（点击切换到对应标签页或拉起对应 Activity）

### 管理

#### Scene

版本(获取设备中当前配置的 Scene 包名安装状态(已安装和未安装)和版本；默认通过 `<queries>` 查询，自定义包名时通过 Shizuku shell 查询)

按钮:
- 打开（未安装或无 Launcher 入口时禁用或给出提示）
- 启动（通过 Shizuku shell 检查 `/storage/emulated/0/Android/data/<包名>/up.sh` 是否存在，找不到文件时提示用户先启动一次 Scene；存在则通过 Shizuku 执行，注意处理后台进程管道阻塞并展示执行结果）
- 应用信息（拉起系统设置的应用信息页）
- 更多(折叠):
  - 强行停止（仅在应用获得 Shizuku 授权时可用，否则点击弹出提示；通过 Shizuku 执行 `am force-stop <包名>` 停止目标应用并展示执行结果）
  - 卸载（有 Shizuku 授权时二次确认后使用 shell `pm uninstall` 卸载；无 Shizuku 授权时拉起系统卸载界面 `ACTION_DELETE`，需在 Manifest 声明 `REQUEST_DELETE_PACKAGES` 权限）
  - 清除数据（仅在应用获得 Shizuku 授权时可用，否则点击弹出提示；执行 `pm clear` 前需要二次确认）

分组链接区域（符合 MD3 规范的 `OutlinedGroupBox` 分组，每个分组内包含 `打开` 与 `复制链接` 两个按钮）:
- 官网（`https://omarea.com/`）
- 下载（`https://omarea.com/#/platform`）

#### shizuku

状态与版本(显示 Shizuku 运行与授权状态：未安装 / 未运行 / 已运行未授权 / 已授权，以及 `moe.shizuku.privileged.api` 版本)

按钮: 打开、申请授权（未授权时触发 Shizuku 权限请求）、开发人员选项(跳转到设置的开发人员选项)

第二行: [官网](https://shizuku.rikka.app/)、[GitHub Release](https://github.com/RikkaApps/Shizuku/releases)、[Google Play](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api)

### 工具

#### scene-daemon

> 需要激活并授权 Shizuku

显示 `/data/local/tmp/scene-daemon` 文件是否存在

如果存在则继续显示文件：所有者、所属组、`rwx` 权限状态(所有者 / 所属组 / 其他用户 3 组)

按钮:
- 删除文件(需要二次确认)
- 写空文件(需要二次确认；不存在则创建空文件，已存在则清空覆写)

操作完成后自动刷新文件状态；若因文件归属 `root` 等原因导致 ADB 权限的 Shizuku 无权操作（`Permission denied`），给出明确错误提示。

### 设置

#### 主题

默认折叠；默认跟随系统，支持配置为 跟随系统(Android 10+，Android 8.0–9.0 设备上自动回退为浅色模式)、浅色模式、深色模式

#### OLED 纯黑模式

置于「主题」下方、「颜色」上方；默认关闭，开启后仅在深色模式下将背景与表面层级替换为纯黑/近黑 OLED 配色

#### 颜色

默认折叠；支持配置为：
- 默认（薄荷绿 MD3 配色）
- 跟随系统（Android 12+ 使用系统动态取色，低版本回退为薄荷绿）
- 自定义（支持输入 6 位十六进制哈希颜色如 `#006C4C` 并实时预览，动态生成 MD3 色板）

#### 语言

默认折叠；默认跟随系统，支持 `zh-CN`、`zh-TW`、`zh-HK`、`en-US` 应用内切换，并通过 `AppCompatDelegate.setApplicationLocales` 与 Android 13+ 系统语言设置双向同步（同时提供系统语言设置跳转入口）；应用名称同步实现国际化（中文为 `Scene 管理器`，`en-US` 保持 `Scene Manager`）

#### 高级

跳转到 高级 活动页面

#### 关于

跳转到 关于 活动页面

### 高级

提供自定义 scene 包名，默认填充的是 `com.omarea.vtools` 包名(输入框支持重置)

保存时校验包名格式合法性（非空且符合 Android 包名规范 `^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$`），防止非法字符引发命令注入或异常

修改后外部检测、sh 脚本路径等所有涉及该包名的地方均使用用户输入的 scene 包名

### 关于

- 合规信息(项目与 Scene 、嘟嘟斯基 无关)
- [GitHub仓库](https://github.com/anjisuan608/Scene-Manager)、许可证(MIT)
- copyright(根据 GitHub 仓库的用户/组织部分 `anjisuan608` 填充，并与仓库 `LICENSE` 保持一致)

## 外观

使用 MD3 设计风格

默认主题色为薄荷绿（支持在设置中切换为跟随系统动态取色或自定义哈希颜色，以及深色模式下的 OLED 纯黑模式）

底栏高度调整为标准高度的 75%（`60dp`），并适配平板端（宽度 `>= 600dp` 时切换为左侧 `NavigationRail` 与多列/居中最大宽度布局）

图标使用 Google MD3 Icon，应用图标支持 Android 13+ 自适应单色风格化（`<monochrome>`）

支持预测性返回

添加切换页面时的过渡动画

## README

仅写简短的简介，主要说明构建方法

## 构建
### 本地

按照默认方法构建一个 universal 通用包(`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`)

### GitHub Actions

通过 Push 、 PR 、 Tag 触发

使用 bell-sw 的 Java 25

构建目标（当项目无 `.so` 原生库时产物本身即架构无关的 universal 包；若后续引入 `.so`，通过 Gradle 参数动态传入 `abiFilters` 分别构建以下 ABI 组合，避免 `splits.abi` 无法组合多 ABI 的限制）：
- universal (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`)
- armv8a (`arm64-v8a`)
- armv7a (`armeabi-v7a`)
- x86_64 (`x86_64`)
- x86 (`x86`)
- armv8a + armv7a (`arm64-v8a`, `armeabi-v7a`)
- x86_64 + x86 (`x86_64`, `x86`)
- armv8a + x86_64 (`arm64-v8a`, `x86_64`)
- armv7a + x86 (`armeabi-v7a`, `x86`)

Summary 使用标准 Gradle 输出；Push / PR 构建使用 Debug 签名，Tag 发布构建若配置了签名 Secrets 则使用正式签名（否则使用 Debug 签名）。

产物与发布：
- 无论是 CI 构建（Workflow Artifacts）还是 Tag Release，均仅收集**包含签名证书、可直接安装**的 APK 文件（排除未签名的 `-unsigned.apk`）。
- 推送 Tag 时自动触发 GitHub Release 流程：
  - 标题格式：`Scene Manager - <tag名称>`（例如 `Scene Manager - v1.1.1-Canary`）
  - 发行说明：使用对应提交的提交信息（Commit Message）
  - 附件文件：直接上传所有构建产物 APK 文件（不要打包为压缩包）

### 版本
#### versionName

##### 本地构建、Push触发的CI、PR触发的CI
构建日期和时间，统一使用 `UTC+8` 时区(例如 `2026.12.12.16.32.48`)

##### tag 触发的CI构建

校验并提取合法的 tag 名称(匹配 `^v?(\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?)$`，过滤前缀 `v`；若 tag 格式不合法则 CI 构建失败退出)

例如 tag `v1.1.1-Canary` -> `versionName`: `1.1.1-Canary`

#### versionCode

始终为构建时的 Unix 分钟戳（注意：同一分钟内的重复构建会生成相同的 `versionCode`）