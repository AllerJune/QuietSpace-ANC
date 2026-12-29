# 静界 QuietSpace · 2.0 Alpha 1

[安卓调试 APK](releases/v2.0-alpha1/QuietSpace-2.0-alpha1.apk) · [源码包](releases/v2.0-alpha1/QuietSpace-2.0-alpha1-source.zip) · [历史版本](releases) · [地铁测试方法](releases/v0.12/QuietSpace-0.12-test.md)

**实验版，尚未验证真实佩戴降噪。** 约 555 ms 延迟下，地铁实录离线叠加测试改善 0 dB。请取下耳机、调低通话和媒体音量后进行台架测试。错误相位可能增强噪声。

## 使用
打开首页开启连接监听，授权麦克风及通知。服务运行时接入设备，自动尝试蓝牙通话输入，失败后尝试手机麦克风和媒体输出。手机重启或系统终止服务后需重新开启。首页和通知可停止。断开最后一个支持设备后停止采音。不调用原生 ANC，不保存录音。
通话模式可能降低音质、影响其他应用。只连接一副耳机，避免蓝牙音箱。自动模式不要求手动调相。测点实验独立运行。
## 技术范围
* Android 12 起使用 setCommunicationDevice，旧系统尝试 SCO。仅尝试唯一且名称匹配的通话设备。录放请求为单声道 16 kHz PCM16，不支持该格式时可能回退。通过 getRoutedDevice 校验当前输入输出。
* 当两路录音分别来自蓝牙和手机内置输入且参考有非零样本时，手机频谱用作交叉检查。仅检查相近峰值，不假定两路时钟同步。路由或录音失败时可退回单路。实际双录能力因机型而异，未做真机验证。
* FFT 多频预测加入逐频率标量卡尔曼跟踪。使用历史相位误差限制输出。没有耳内误差反馈，未实现耳内 FxLMS 或神经网络。通话麦克风可能过滤低频，无法保证有效输出。
## 验证
合成双通道测试中，100 Hz 主路配 100 Hz 参考有 121/160 帧非零输出，配 180 Hz 参考为 0/160。输出比例不代表降噪率。沿用 v0.12 的纽约地铁样本，仅离线使用。555.06 ms 固定预测跨度下 0/276 帧非零，改善 0 dB。
Windows PowerShell 7，JDK 17，Android SDK platform 35、build-tools 35.0.0。设置 JAVA_HOME、ANDROID_HOME 并将 JDK bin 加入 PATH。构建自动生成本地调试密钥。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes200 -d build/tests Test.java AlphaTest.java MetroTest.java
    java -cp "build/classes200;build/tests" cn.quietspace.tone.AlphaTest

