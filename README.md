# 静界 v0.11 · 混合噪声实验

[下载调试 APK](releases/v0.11/QuietSpace-ANC-0.11.apk) · [源码包](releases/v0.11/QuietSpace-ANC-0.11-source.zip) · [历史版本](releases)

Android 8+。先取下耳机，调低媒体音量，在测试台验证。相位错误可能增强噪声。首页开启自动模式后，连接设备即可分析。非静音帧比例不能表示耳内降噪量。
常规搜索未锁定且总电平较高时，检查相邻两秒的频率和相位一致性，并用 400 ms 窗口跟踪。锁频后阻因显示最近一次失败记录。SceneTest 用合成信号，不能表示耳内降噪效果。
自动模式的数字输入门槛为 -96.3 dBFS，弱单频能量占比下限 0.25%，弱信号相位窗口 400 ms。通过稳定性检查后的弱信号合成目标峰值最低 2 个 PCM 单位，最大值仍为 48。数值不代表声压。检测仍要求 30–250 Hz 稳定单频。
PowerShell 7 配置 JDK 17、Android SDK platform 35 和 build-tools 35.0.0，设置 JAVA_HOME、ANDROID_HOME，并把 JDK bin 加入 PATH。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes7 -d build/tests7 SensitivityTest.java SceneTest.java
    java -cp "build/classes7;build/tests7" cn.quietspace.tone.SensitivityTest


