# 静界 v0.4

* v0.4  [调试 APK](releases/v0.4/QuietSpace-ANC-0.4.apk) · [源码包](releases/v0.4/QuietSpace-ANC-0.4-source.zip)
* [全部历史版本](releases)

Android 8+。打开应用并连接耳机，首次允许麦克风。默认首页持续静默检测 20–320 Hz。相邻两秒主频相差小于 1.5 Hz 时标记持续嗡鸣。拔掉最后一个支持的设备、暂停或离开首页停止自动检测。USB 声卡或蓝牙音箱也可能被系统识别。无后台自动启动。
首页没有耳内反馈，不播放反相信号或白噪声。实验页保留手动校准，仅限台架验证，错误相位可能增强噪声。未验证真实耳内衰减。

## 构建与测试

Windows PowerShell 7 设置 JAVA_HOME 指向 JDK 17，ANDROID_HOME 指向装有 platform 35 和 build-tools 35.0.0 的 SDK。运行 ./build.ps1 生成本地调试签名 APK。重新构建的密钥与分发包不同。

