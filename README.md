# 静界 v0.7 · 蓝牙时序实验

[下载调试 APK](releases/v0.7/QuietSpace-ANC-0.7.apk) · [源码包](releases/v0.7/QuietSpace-ANC-0.7-source.zip) · [历史版本](releases)

安卓 8+。首页开启自动模式后，连接音频设备即可自动检测并尝试输出，离开首页停止。请取下耳机，先在测试台低音量验证。错误相位可能增强噪声。蓝牙音箱也可能匹配。
当 30–250 Hz 稳定单频满足条件时，基于八帧录放预测跨度的均值合成反相声。已经同步时容忍最多两帧缺失，持续缺失、跳变或失锁仍静音。软件不测量耳内声压。非静音帧比例不代表实际降噪效果。
模拟固定延迟 250 ms，每 17 帧缺失一次时间戳，其他帧交替偏移正负 0.04 个周期。50、100、200 Hz 各 200 帧，旧时序判定均输出 0 帧，新版各输出 189 帧。未验证真实蓝牙耳机延迟与耳内衰减。
Windows PowerShell 7 设置 JAVA_HOME 指向 JDK 17，ANDROID_HOME 指向含 platform 35 和 build-tools 35.0.0 的 SDK，JDK bin 加入 PATH。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes7 -d build/tests7 Test.java BluetoothTest.java TimingTest.java ReportTest.java Mixed.java Hum.java AutoTest.java
    java -cp "build/classes7;build/tests7" cn.quietspace.tone.BluetoothTest

