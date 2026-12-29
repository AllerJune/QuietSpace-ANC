# 静界 2.1 Alpha 1 · 地铁低频实验

[下载调试 APK](releases/v2.1-alpha1/QuietSpace-2.1-alpha1.apk) · [源码包](releases/v2.1-alpha1/QuietSpace-2.1-alpha1-source.zip) · [测试报告](RailTest.md) · [历史版本](releases)

**未实现佩戴时降低 3–6 dB。** 真实地铁录音的离线结果为 0 dB。只供台架实验，切勿将其作为听力保护。先取下耳机并调低通话和媒体音量，错误相位可能使环境声变响。

## 连接方式
安卓 8+。从首页开启连接监听并允许麦克风和通知。监听服务运行期间连接耳机后自动运行，无需手动调相，不调用原生 ANC。系统结束服务或重启后重新开启。尝试蓝牙通话输入和手机参考，不支持时回退单路。通话模式可能改变音质。无稳定分量时保持静默。首页及通知可停止，音频不写盘。
## 改动
在 FFT 和卡尔曼跟踪之后，用最近 200 ms 的独立短窗估计与历史预测比较，检查幅度和相位。短窗和长窗的数据可能重叠。修正抽取采样中心偏移，最多跟踪四条低频，合成总峰值上限 48/32768。单分量增益较 2.0 提高，不能推断耳内声压。初始预写从 3 块调整为 2 块，欠载后尝试补充缓冲。实际蓝牙延迟未测。
## 复现
设置 JAVA_HOME（JDK 17）、ANDROID_HOME（platform 35 和 build-tools 35.0.0），JDK bin 加入 PATH。Windows PowerShell 7 下运行以下命令。构建生成本地调试密钥。
    ./build.ps1
    javac -encoding UTF-8 -cp build/classes210 -d build/tests RailTest.java
    java -cp "build/classes210;build/tests" cn.quietspace.tone.RailTest ny.pcm

见同包 RailTest.md 获取样本来源和完整结果。

