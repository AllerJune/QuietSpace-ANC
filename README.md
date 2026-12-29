# 静界 v0.12 · 多频预测实验

[下载调试 APK](releases/v0.12/QuietSpace-ANC-0.12.apk) · [源码包](releases/v0.12/QuietSpace-ANC-0.12-source.zip) · [历史版本](releases) · [地铁实录测试报告](releases/v0.12/QuietSpace-0.12-test.md)

本版未实现有效地铁降噪。只作台架测试，先取下耳机并调低媒体音量，错误相位可能增强声音。首次授权并选择开启后，首页在连接外接音频设备时自动分析。离开首页会停止。自动路径为 Auto.java、ClockFit.java 和 Metro.java。旧版单频测试不代表新版效果。
每 50 ms 对过去 1.024 秒降采样数据做加窗 FFT，在 30–250 Hz 检查相位预测一致性，最多合成四个分量。系统时序不可靠或缺少连续稳定分量时不发声。未测量耳内残余噪声。
## 可复现实验
素材来自 otto-yamamoto，NYC Subway train inside vc，2012，CC BY-SA 2.0。仅离线提取单声道用于分析，媒体未放入 APK 或源码包。
https://commons.wikimedia.org/wiki/File:NYC_Subway_train_inside_vc.ogv
https://creativecommons.org/licenses/by-sa/2.0/
原件 SHA256 231EBDDAECE198EE493A4352739113C7F657508B072A71A2580BAAB2CD2BF4B6
下载原件并改名为 ny.ogv。JDK 17 和 ffmpeg 在 PATH 下运行：
    ffmpeg -i ny.ogv -vn -ac 1 -ar 16000 -f s16le ny.pcm
    javac -encoding UTF-8 -d . Metro.java MetroTest.java
    java cn.quietspace.tone.MetroTest ny.pcm
MetroTest 在 14.40 秒实录上按时间顺序输入 800 样本块，用固定延迟将预测输出与未来原信号等增益相加，计算全段 10 log10(叠加能量/原始能量)。理想数字模型，不含手机、耳机频响、路由、时钟漂移和传播路径。以同一段录音调试并评估，不能推断其他场景。
|模型输入|延迟|输出帧|能量变化|
|---|---:|---:|---:|
|纽约地铁|555.0625 ms|0/276|0 dB|
|纽约地铁|250 ms|10/283|+0.00000064 dB|
|纽约地铁|100 ms|59/286|−0.00000564 dB|
|合成 50 + 120 Hz|555.0625 ms|237/276|−0.902 dB|

Windows PowerShell 7 配置 JAVA_HOME 为 JDK 17、ANDROID_HOME 为含 platform 35 和 build-tools 35.0.0 的 SDK，执行 ./build.ps1。构建会生成本地调试密钥。

