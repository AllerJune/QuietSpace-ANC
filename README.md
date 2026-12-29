# 静界 v0.6 · 自动模式诊断

首页显示最近 10 秒内写入非静音数据的帧比例及主要静默原因。请运行约 15 秒后查看。该比例不代表耳内降噪量。

* v0.6  [诊断 APK](releases/v0.6/QuietSpace-ANC-0.6.apk) · [源码包](releases/v0.6/QuietSpace-ANC-0.6-source.zip)

* v0.5  [调试 APK](releases/v0.5/QuietSpace-ANC-0.5.apk) · [源码包](releases/v0.5/QuietSpace-ANC-0.5-source.zip)
* v0.4  [调试 APK](releases/v0.4/QuietSpace-ANC-0.4.apk) · [源码包](releases/v0.4/QuietSpace-ANC-0.4-source.zip)
* [全部历史版本](releases)

**实验性功能，尚未验证耳内降噪效果。** v0.4 默认只检测，从 v0.5 起，在首次同意后可自动播放反相声。错误相位可能使声音变响，请先取下耳机进行台架测试。

Android 8+。先取下耳机做台架测量，确认媒体输出设备并调低音量。首次授权麦克风并选择开启自动模式，以后在首页连接外接设备会自动开始，蓝牙音箱、USB 声卡也可能被匹配。可点击立即停止或关闭自动启用。离开首页会停止自动模式，已排队的声音可能稍后停止。应用不保存录音。

## 工作原理与限制

每秒重选主频，使用系统录放时间戳和帧位置估计从采集到播放的时间。每 50 ms 估计麦克风相位并外推。限 30–250 Hz 的单个稳定音，连续五帧稳定后输出，缺失时间戳或失锁静音。输出峰值上限 48/32768，数字幅度不代表耳边声压。无法补偿未知的耳机声学传递函数和手机到耳朵的位置差，不具备耳内自校准。声音可能增强，不能当作听力防护。请用测量麦克风在固定耦合器内分别比较两耳开关前后的目标频点。未做实机测试。

## 构建与测试

Windows PowerShell 7 设置 JAVA_HOME 指向 JDK 17，ANDROID_HOME 指向含 platform 35 和 build-tools 35.0.0 的 SDK。执行 ./build.ps1。调试密钥在本地生成。将 JDK bin 加入 PATH 后测试

    javac -encoding UTF-8 -cp build/classes5 -d build/checks Test.java ReportTest.java TimingTest.java Mixed.java Hum.java AutoTest.java
    java -cp "build/classes5;build/checks" cn.quietspace.tone.TimingTest


