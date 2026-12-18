# 空间桌面 SpatialDesk

PICO 空间应用大赛参赛作品（Spatial 空间应用创作 · Android Kotlin Compose 赛道）。

## 创意
在空间计算里，窗口不该是堆叠遮挡的，而应围绕人展开。SpatialDesk 把一块横屏空间拆成三个并排的"空间窗口"：**任务、专注、笔记**同框可见、互不遮挡，模拟空间多窗口桌面：点任意窗口即成为焦点窗（高亮边框+焦点标记），视线不用在应用之间来回切换。

## 功能闭环
- 📋 **任务窗口**：预置今日任务，点按打勾/取消，✕删除，底部输入添加新任务；顶栏实时显示完成数与进度条。
- 🎯 **专注窗口**：25 分钟番茄钟（可切 5 分钟），开始/暂停/重置，结束自动计一轮并回到 25:00；顶栏累计专注轮数。
- 📝 **笔记窗口**：随手记录灵感，实时字数，保存后确认提示。
- 🕐 顶栏实时时钟 + 今日完成 + 专注轮数，一眼看清状态。
- 闭环：定任务 → 开专注 → 记灵感 → 勾掉任务 → 进度条推进。

## 用法
打开即用（横屏）。点窗口聚焦，点任务打勾，专注窗点"开始专注"，笔记窗输入后点"保存笔记"。

## 技术
Kotlin + Jetpack Compose (Material 3)，单 Activity，状态用 Compose remember/mutableStateList 管理，协程驱动时钟与计时。minSdk 26，targetSdk 34。

## 构建
需要 JDK 17 与 Android SDK 34：
```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

作者：吴金炜（个人开发者，广东汕头）· AI 辅助开发
