# 静界 ANC · Android 单频抵消实验

[下载 v0.3 调试 APK](releases/v0.3/QuietSpace-ANC-0.3.apk) · [全部版本](releases)

先点「静默检测嗡鸣」，无需耳机。8 秒后查看锁定次数和麦克风电平。此功能不发声。实际抵消使用「检测并开始实验」，输出初始为零。未验证真机耳内降噪量，错误相位可能增强声音。

| 版本 | 变化 |
|---|---|
| v0.3 | 20–320 Hz，多候选峰、静默检测 |
| v0.2 | 混合噪声检测和相位稳定性判断 |
| v0.1 | 单频检测、反相合成、手动补偿 |

安卓 8+ 调试包。仅作台架实验。先接一副耳机并断开其他音频设备，应用选择首个匹配的外接输出，USB 声卡和蓝牙音箱也可能匹配。核对设备名称。优先请求内置麦克风。部分设备会抑制低频或不支持该录放组合。

用独立扬声器产生稳定低频声，将测量麦克风固定在耳机耦合器内。保持手机、耳机、声源静止，先记录未开启时目标频点电平。调低媒体音量，授权后点击检测。锁定后小幅增加输出，调整相位寻找最低电平，再微调幅度。若变响立即停止。重复开关对比并分别测左右耳。应用不提供耳内测量，不建议直接佩戴调试。

每轮扫描 1 秒，200 ms 一帧，最小二乘估相，预测下一帧并反相，补偿滑块用于修正未知传播及缓冲延迟。单声道，无反馈，输出缓冲可能使停止延后。每轮重置输出，重新连接需重新标定。

Windows PowerShell 7 设置 JAVA_HOME 为 JDK 17，ANDROID_HOME 为含 platform 35 和 build-tools 35.0.0 的 SDK，运行 ./build.ps1。输出 build/QuietSpace.apk，密钥本地生成。将 JDK bin 加入 PATH 后运行
    javac -cp build/classes -d build/classes Test.java
    java -cp build/classes cn.quietspace.tone.Test
测试只模拟理想下一帧，无实际硬件延迟。

0.2 版增加 200 ms 预热及最多三次 每轮扫描 1 秒。候选单频能量占比至少 0.5%，同时检查绝对强度和五段相位连续性。dBFS 为数字电平，非耳边声压。未锁定时不播放。
    javac -cp build/classes -d build/classes Mixed.java
    java -cp build/classes cn.quietspace.tone.Mixed

0.3 版以此为准。扫描 20–320 Hz，依次检查最多五个候选峰，门槛 0.4% 并要求五段稳定。静默检测无需耳机，八轮独立检测，不保存录音、不播放声音，锁定次数不代表同一频率连续稳定。优先使用设备声明支持的未处理输入。实际抵消仍需单独校准。
    javac -cp build/classes -d build/classes Hum.java
    java -cp build/classes cn.quietspace.tone.Hum

