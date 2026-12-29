# 静界 v0.9 · 蓝牙输出自检

[下载调试 APK](releases/v0.9/QuietSpace-ANC-0.9.apk) · [源码包](releases/v0.9/QuietSpace-ANC-0.9-source.zip) · [历史版本](releases)

先调低媒体音量，在首页点击耳机输出自检，核对设备后确认。两声短音独立于降噪算法。播放进度不能证明耳机实际出声。结束后点恢复自动模式，观察累计锁频、时序就绪及反相输出帧数。
安卓 8+。先取下耳机、调低媒体音量进行台架测试。自动模式在首页连接外接音频后启动。相位错误可能增强声音。非静音帧不代表耳内降噪。
自动搜索仅限 30–250 Hz。弱输入使用 200 ms 滚动相位估计，每 50 ms 更新；改变弱信号的数字增益，峰值上限仍为 48/32768。保留 v0.7 时序估算和失锁保护。
WeakTest 使用合成的 38.1 Hz 加噪信号及 527.5 ms 固定预测跨度，不代表真机效果。
Windows PowerShell 7，设置 JAVA_HOME 为 JDK 17、ANDROID_HOME 为含 platform 35 和 build-tools 35.0.0 的 SDK。JDK bin 加入 PATH。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes7 -d build/tests7 WeakTest.java ProbeTest.java
    java -cp "build/classes7;build/tests7" cn.quietspace.tone.WeakTest


