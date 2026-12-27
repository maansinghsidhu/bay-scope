# BayScope 隐私政策

**生效日期:** 2026年12月  
**开发者:** Northfield Software LTD (Maani Singh)  
**地址:** 89 Queens Head Road, Birmingham, United Kingdom  
**联系邮箱:** maanindersinghsidhu@gmail.com  
**软件包 ID:** `com.northfield.bayscope`

## 1. 离线优先设计与本地数据存储
BayScope 默认离线运行。SAE J2012 故障码解码、冻结帧合理性计算以及发动机舱视觉磨损图谱完全在您的设备上运行，无需将诊断条目传输到任何服务器。车辆档案、诊断会话和视觉工位检查均使用 Android Room 和 Jetpack DataStore 本地存储在您的设备上。

## 2. 可选的 AI 工位照片分诊 (Pro 版)
当您明确选择拍摄或挑选一张发动机舱图片并点击“运行 AI 工位分诊”时，所选照片、输入的 OBD-II 故障码、冻结帧摘要以及可选的观测备注将通过 TLS 发送到 Firebase AI Logic (`gemini-2.5-flash`)，仅用于生成诊断检查建议。相机和相册权限仅在您点击相机或相册时请求，BayScope 不会出售这些图片，也不会将其用于广告。

## 3. 可选的多设备车库同步 (Pro 版)
使用 Google 登录（通过 Android Credential Manager）并启用 Cloud Firestore 车库同步完全是可选的。如果您选择登录租户 `bay-scope-22qfd` 并触发云同步，您的电子邮箱、用户 UID、车辆档案和保存的诊断会话将存储在您认证账户路径下的租户隔离 Cloud Firestore 数据库 (`bay-scope`) 中，以便您跨设备访问车库日志。您可以随时退出登录并继续离线使用 BayScope。

## 4. Google Play 计费与订阅
Pro 订阅及终身升级 (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) 均由 Google Play 计费独家处理。Northfield Software LTD 绝不收集或存储您的支付卡或银行账户详细信息。

## 5. 导出、备份与数据删除
纯文本机修工备注、CSV 日志、机修工交接 PDF 简报和 JSON 车库备份仅在您主动发起导出时在设备上创建。您随时可以在应用内或通过 Android 系统设置删除保存的会话、检查或本地应用数据，或者发送邮件至 maanindersinghsidhu@gmail.com 请求删除云同步的 Firestore 记录。

## 6. 儿童隐私与政策更新
BayScope 是一款不面向 13 岁以下儿童的汽车工坊工具。本政策的更新将发布在 `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`。
