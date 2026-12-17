# Scene Manager

基于 Shizuku 的 Scene 辅助管理工具，采用 Material Design 3 设计风格。

> 本项目为独立开源工具，与 Scene 及 嘟嘟斯基 无任何关联。

## 构建方法

### 环境要求

- JDK 25（或兼容 Gradle 9.6 的 JDK）
- Android SDK（`compileSdk 37`）

### 本地构建

```bash
# 构建 Debug 通用包 (universal)
./gradlew assembleDebug

# 构建 Release 通用包 (universal)
./gradlew assembleRelease
```

按指定 ABI 组合构建（通过 `abiFilters` 参数传入）：

```bash
./gradlew assembleDebug -PabiFilters="arm64-v8a,armeabi-v7a"
```

<!--
指定 Tag 版本号构建：

```bash
./gradlew assembleRelease -PreleaseTag="v1.1.1-Canary"
```
-->

## 许可证

[MIT License](LICENSE)
