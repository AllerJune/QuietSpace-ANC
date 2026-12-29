# 静界 1.0 RC2 · 连接监听实验

[安卓调试 APK](releases/v1.0-rc2/QuietSpace-1.0-rc2.apk) · [源码包](releases/v1.0-rc2/QuietSpace-1.0-rc2-source.zip) · [历史版本](releases) · [地铁测试方法](releases/v0.12/QuietSpace-0.12-test.md)
未达到佩戴时 3–6 dB 的验收目标。普通蓝牙媒体输出不能提供耳内残余声压。相位不匹配可能增强声音。先取下耳机并调低音量，不作听力防护用。

在应用前台点开启连接监听，授权麦克风并允许通知。只要该服务保持运行，锁屏或切换应用后仍会监听设备变化。优先选择蓝牙 A2DP 或 BLE 耳机，也可能匹配蓝牙音箱；其次为有线、USB 耳机。若没有匹配的设备，停止录放。连接后自动预测稳定低频，无需手动调相。常驻通知或首页可以停止服务。系统杀进程、重启或手动停止后需再次开启。自检及台架实验会停止服务。音频在本机内存处理，不写入录音。
本次变动是服务生命周期和设备选择。自动引擎仍为 Metro.java，未使用耳机原生 ANC。纽约地铁实录在 555.06 ms 模拟延迟下输出 0/276 帧，能量变化 0 dB。固定测点模式仅供开发验证，不能用于推断佩戴效果。
Windows PowerShell 7，JDK 17，Android SDK platform 35 和 build-tools 35.0.0，设置 JAVA_HOME 和 ANDROID_HOME，并把 JDK bin 加入 PATH。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes101 -d build/tests RouteTest.java LoopTest.java
    java -cp "build/classes101;build/tests" cn.quietspace.tone.RouteTest
设备类型优先级和信号仿真已测试。尚未验证 Android 真机、蓝牙断连及锁屏行为。

