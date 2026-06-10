# 戒律 (Precept)

<p align="center">
  <img src="https://img.shields.io/badge/Version-1.0.0-green" alt="Version">
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="License">
  <img src="https://img.shields.io/badge/Platform-Android-brightgreen" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Kotlin-purple" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-UI-orange" alt="Compose">
</p>

<p align="center">
  <strong>一个专注于戒色与自律习惯追踪的 Android 应用</strong><br>
  帮助用户建立健康生活方式，记录每一天的坚持与成长
</p>

---

## 💡 初衷

我本人年轻火气大，为了禁欲曾试过市面上不少类似的工具——比如「正气」App 和一些普通的记录工具。用了一段时间后总觉得不太满意：要么界面粗糙体验差，要么功能过于臃肿、塞了一堆个人暂时用不到的东西。

与其继续将就，不如自己动手写一个。目标很纯粹：**一个纯本地、界面干净、功能刚好够用的禁欲戒撸工具**。不搞花里胡哨的在线功能，所有数据都在手机本地，因为我没有服务器，但提供云备份。

写着写着发现功能也不算太差吧，自己一个人用实在太可惜。于是决定把它开源出来，分享给有同样需求的朋友们。希望戒律能帮到你——坚持每一天，成就更好的自己。

---

## ✨ 功能特性

### 📊 首页
- 连续打卡天数实时显示
- 今日事件列表与激励语录
- 快速添加事件入口

### 📝 记录
- 直观的日历视图，一目了然查看每日状态
- 18+ 自定义事件类型：成功禁欲、自慰/破戒、遗精、看黄、欲望来袭、运动等
- 每日详细记录与备注
- 事件图标自定义选择

### 📈 统计
- 周/月/年多维度图表分析
- 月度总结报告
- 事件热度排行统计
- 戒律评分趋势可视化

### ⚙️ 设置
- WebDAV 数据同步（测试/备份/恢复）
- 生物识别锁屏保护隐私
- 3 种 App 图标切换（A/B/C 风格）
- 数据导出功能
- 主题切换（亮色/暗色/跟随系统）
- 隐私政策与关于页

---

## 📱 界面预览

<p align="center">
  <img src="output/imagegen/ui截图/首页-记录页-统计页.png" alt="首页-记录页-统计页" width="800">
</p>

<p align="center">
  <img src="output/imagegen/ui截图/设置页.jpg" alt="设置页" width="400">
</p>
<p align="center">
  <img src="output/imagegen/ui截图/事件类型-icon.jpg" alt="事件类型图标" width="400">
</p>


---

## 🛠️ 技术栈

| 技术 | 用途 |
|------|------|
| **Kotlin** | 主要编程语言 |
| **Jetpack Compose** | 现代声明式 UI 框架 |
| **Room** | 本地数据库 ORM |
| **Hilt** | 依赖注入 |
| **OkHttp + WebDAV** | 云端数据同步 |
| **Biometric** | 生物识别认证 |
| **DataStore** | 偏好数据存储 |
| **Gson** | JSON 序列化 |

---

## 🚀 构建说明

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17+
- Android SDK 34+

### 构建步骤

1. **克隆仓库**
   `ash
   git clone https://github.com/Zatops/Precept.git
   cd precept
   `

2. **打开项目**
   - 启动 Android Studio
   - 选择 Open an Existing Project
   - 选择项目根目录

3. **同步依赖**
   - 等待 Gradle 自动同步完成
   - 如有提示，点击 Sync Now

4. **运行应用**
   - 连接 Android 设备或启动模拟器
   - 点击 Run 按钮或按 Shift + F10

---

## 📁 项目结构

`
precept/
├── app/
│   └── src/main/java/com/precept/app/
│       ├── data/           # 数据层（Room 数据库、Repository）
│       ├── di/             # Hilt 依赖注入模块
│       ├── ui/             # UI 层（Compose 页面）
│       │   ├── home/       # 首页
│       │   ├── record/     # 记录页
│       │   ├── stats/      # 统计页
│       │   └── settings/   # 设置页
│       └── PreceptApp.kt  # Application 类
├── gradle/                 # Gradle 配置
├── output/                 # UI 设计稿与截图
└── README.md
`

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (git checkout -b feature/AmazingFeature)
3. 提交更改 (git commit -m 'Add some AmazingFeature')
4. 推送到分支 (git push origin feature/AmazingFeature)
5. 创建 Pull Request

---

## 📄 许可证

本项目采用 [GNU General Public License v3.0](LICENSE) 许可证。

---

<p align="center">
  <sub>戒律 (Precept) — 坚持每一天，成就更好的自己</sub>
</p>