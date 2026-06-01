# EMaT-DailyTask (EMaT 修考每日打卡) 🎯

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.x-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-blue.svg)](https://developer.android.com/jetpack/compose)

`EMaT-DailyTask` 是一款专为**日本情报工学修士（Master）入学考试**定制的数学核心课（EMaT 范围）真题刷题与每日打卡管理 Android 应用。本应用旨在通过结构化的任务追踪，帮助备考学生高效攻克日本国公立大学院所要求的数学难关。

---

## 🗺️ 备考核心模块 (Scope)

本应用紧扣日本修士入学考试数学核心科目（共计 399 问），将复习进度科学划分为三大核心知识块：

* **微分積分 (Calculus) —— 113问**：覆盖极限、一元/多元微积分、微分方程等核心考点。
* **線形代数 (Linear Algebra) —— 100问**：包含矩阵运算、线性空间、特征值与特征向量、对角化等核心矩阵理论。
* **確率・統計 (Probability & Statistics) —— 96问**：涵盖概率分布、期望与方差、大数定律、参数估计与假设检验。

---

## ✨ 应用功能特性 (Features)

* 📱 **多维可视化打卡**：基于 Jetpack Compose 构建的高清响应式网格进度面板（CheckList），深度还原大容量题库的攻克历程，已刷题目一目了然。
* 📊 **历史记录与分类管理**：支持按“年份 + 科目 + 题号”（如：*2012年 線形代数 - Q3*）动态持久化记录每一次打卡成果，支持一键撤销与删除误触。
* 🛡️ **本地架构本地持久化**：基于 Android 官方推荐架构，采用 **Room Database** 配合 **Repository 模式** 确保刷题数据本地离线安全存储，无数据丢失风险。
* 🎨 **AAPT2 规范现代化图标**：定制化设计的矢量应用图标（Vector Logo），抽象融合了微积分曲线与几何多边形矩阵，契合学术与极客审美。

"打卡日界点为GMT+8 时间 08:00，尊重你的作息，不鼓励熬夜刷题。"

---

## 🛠️ 技术栈与架构 (Tech Stack)

* **开发语言**：Kotlin
* **UI 框架**：Jetpack Compose (声明式 UI 布局)
* **架构模式**：MVVM (Model-View-ViewModel)
* **异步与流**：Kotlin Coroutines & StateFlow (状态驱动 UI 渲染)
* **本地数据库**：Room Database (SQLite 嵌入式持久化)
* **依赖管理**：Gradle Version Catalog (`libs.versions.toml`)

---

## 📦 编译与打包指南 (Build & Installation)

### 前置要求
* Android Studio Jellyfish | 2024.1.1 或更高版本
* JDK 17+ (项目已配置标准 `JAVA_HOME` 环境变量)
* Gradle 8.7+

### 编译步骤
1.  使用 Android Studio 克隆或打开本项目 `EMaT-DailyTask`。
2.  等待 Gradle Sync 完成，确保所有外部依赖下载完毕。
3.  点击顶部菜单栏 `Build` -> `Make Project` 进行代码编译。

### 生成安装包 (APK)
* **测试版 APK**：点击 `Build` -> `Build Bundle(s) / APK(s)` -> `Build APK(s)`，编译完成后点击右下角 `locate` 即可获取 `app-debug.apk`。
* **正式发布版 APK**：点击 `Build` -> `Generate Signed Bundle / APK...`，选择 `APK` 并在配置或创建本地密钥（KeyStore）后，Variant 选择 `release` 导出 `app-release.apk`。

---

## 📈 备考战略构想

> *"Spontaneous Order & Path Integral"* —— 每一道真题的推进，都是向目标地方国公立大学院（如山口大学等）迈进的坚实一步。材料套磁与校内考笔试复习并重，长期在日定居从每天的清晨打卡开始。
