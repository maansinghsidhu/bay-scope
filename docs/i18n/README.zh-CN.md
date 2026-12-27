# BayScope (`bay-scope`) - 中文

解码 OBD-II 故障码，并排检查火花塞、皮带和发动机油液泄漏。

## 概览
BayScope 是一款专为 DIY 机械师和专业维修技师打造的高级离线优先汽车诊断控制台。它将可靠的离线 SAE J2012 P/B/C/U 故障码解码器与冻结帧合理性计算以及交互式发动机舱磨损图谱完美结合。

## 核心功能
- **离线 SAE J2012 解码器**: 无需联网即可即时查询 P/B/C/U 故障码，提供严重程度评分和可能原因概率排序。
- **冻结帧合理性计算器**: 评估 STFT/LTFT 燃油修剪、热车冷却液斜率及充电电压，以发现隐藏的真空泄漏或节温器故障。
- **交互式 Bay 图谱**: 针对火花塞绝缘体沉积物、附件皮带裂纹以及油液泄漏鉴别的视觉对比指南。
- **会话记录与交接**: 记录诊断会话并导出简洁的纯文本或 CSV 机修工交接备注。
- **Pro Gemini 2.5 Flash 分诊 (Pro 版)**: 多模态 AI 发动机舱照片分析，将故障码与火花塞及油液状态相关联。
- **多设备车库同步**: 通过 Firebase Auth（Google 登录）和 Cloud Firestore 进行安全的车队备份。
- **品牌化机修工简报**: 生成结合实时 OBD 数据与带注释发动机舱检查照片的综合 PDF 报告。

## 架构与技术栈
- **UI**: Jetpack Compose、Material 3、Barlow Condensed & JetBrains Mono 字体，支持边缘到边缘显示。
- **架构**: 干净的 MVVM、Kotlin Coroutines & Flow、Room 本地数据库、DataStore 偏好设置。
- **双构建变体 (Dual Flavors)**: `foss`（100% 开源，零追踪器/无专有二进制文件）和 `play`（Google Play 计费 v8、Firebase Auth、Gemini AI）。

## 隐私政策
[BayScope 隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## 构建说明
```bash
# 编译 FOSS 调试版 APK
./gradlew :app:assembleFossDebug

# 运行单元测试和插桩测试
./gradlew :app:testFossDebugUnitTest
```

## 许可证
Apache-2.0 © 2026 Northfield Software LTD.
