# HDMIBoot 1.0 · 仅处理开机后的 HDMI 无声

**适用条件必须同时满足**。底标与系统型号是 DB52C7，Android 10，开机标志有声、进系统后多个应用无声，播放时输出仅为 `AUDIO_CODEC`。代码本身没有机型白名单，安装前由操作者核对。只坏一个台、读数为空、已含 HDMI、其他输出或其他固件表现不明时都跳过。先查静音、音量、HDMI 输入和线缆，换台并试另一款播放器。

## 安装前只读检查

沿用[主指南](../README.md)里已确认的 `TV`。保持视频播放，调低电视和模拟音箱音量，避免突然出声。

```sh
adb -s "$TV" shell getprop ro.product.model
adb -s "$TV" shell getprop ro.build.version.release
adb -s "$TV" shell getprop vendor.audio.output.active
```

## 自己构建

macOS 或 Linux，使用 Bash、JDK 17、zip、shasum。用 Android SDK Manager 安装 Platform 35 与 Build-Tools 35.0.0、36.0.0。前者沿用原工程编译和签名，后者复核。设好指向 SDK 的 `ANDROID_HOME` 与指向 JDK 17 的 `JAVA_HOME`。若已安装命令行工具，可执行 `sdkmanager "platforms;android-35" "build-tools;35.0.0" "build-tools;36.0.0"`。依赖就绪后构建不访问网络。

在项目根目录执行。第一次创建自己的签名，按提示输入独立口令，备份到仓库外的安全位置。后续沿用同一个文件和别名，勿将密钥或口令交给别人。

```sh
umask 077
export HDMI_KEYSTORE="$HOME/.local/share/hdmiboot-personal/signing.p12"
mkdir -p "$(dirname "$HDMI_KEYSTORE")"
if [ ! -e "$HDMI_KEYSTORE" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -alias hdmi -keystore "$HDMI_KEYSTORE" \
    -storetype PKCS12 -keyalg RSA -keysize 3072 -validity 10950 -dname "CN=HDMI Local"
fi
bash hdmiboot/build.sh
```

脚本先编译 Java 并运行 `test/RouteTest.java` 的正反例，再用 D8 生成 DEX、AAPT2 链接清单、zip 合并、zipalign 对齐、apksigner 签名并验签，列出权限与文件摘要。成功时显示 `Route checks passed`、`Verifies`，输出 `hdmiboot/dist/HDMIBoot.apk`。本次在临时目录用新签名构建，解压后 `classes.dex`、`AndroidManifest.xml` 和 `resources.arsc` 与原版逐字节相同。签名和时间戳会影响整包摘要。自己的版本不能直接覆盖另一签名的同名包。

## 仅满足上述条件时安装

在项目根目录二选一。默认使用自编版。使用个人备份原版时先改用注释中的路径，对照[核验清单](../docs/packages.md)。设备上已有同名应用时先核对签名并决定是否保留，勿强行覆盖。

```sh
APK=hdmiboot/dist/HDMIBoot.apk
# APK=apks/HDMIBoot.apk
shasum -a 256 "$APK"
adb -s "$TV" install "$APK"
```

看到 `Success` 后显式激活一次，无桌面图标。会立即检查当前输出。先听实际声音，再正常重启两次，每次等待开机广播和复核完成。自动测试期间不要再次手动激活。

```sh
adb -s "$TV" shell am start -n local.db52c7.hdmiboot/.Activate
adb -s "$TV" shell getprop vendor.audio.output.active
adb -s "$TV" shell logcat -d -v monotonic -s DB52HDMI
```

重启后如需重连，复查设备再执行后两行。原机变为 `AUDIO_CODEC,AUDIO_HDMI`。路由日志只能说明输出选择，是否有声要试听。强行停止会影响下次接收广播，可重新激活。无效或有副作用时卸载并重启，当前路由可能保留到系统重新选择。

```sh
adb -s "$TV" uninstall local.db52c7.hdmiboot
```

## 它做了什么

- [清单](AndroidManifest.xml) 的包名为 `local.db52c7.hdmiboot`，min/target API 29。只请求修改音频设置、接收开机完成广播两项权限。无网络、常驻服务或悬浮窗。[Activate](src/local/db52c7/hdmiboot/Activate.java) 要求调用者具备系统 DUMP 权限，供 ADB shell 显式调用，操作后即退出。
- [Route](src/local/db52c7/hdmiboot/Route.java) 通过 AudioManager 查询厂商参数 `audio_devices_out_active`，兼容末尾等号、分号或重复的 CODEC。仅在所有项都是 `AUDIO_CODEC` 时写入 `AUDIO_CODEC,AUDIO_HDMI`。不调音量。安装前查询的系统属性只供诊断。
- [BootReceiver](src/local/db52c7/hdmiboot/BootReceiver.java) 收到 BOOT_COMPLETED 立即检查，12 秒后用非唤醒闹钟复核。若在系统启动第 68 秒前收到广播，还在开机约第 90 秒复核，以应对原机约第 71 秒可能发生的重置。迟到 60 秒及以上跳过。不会持续监听拔插或待机唤醒。厂商为何误判 HDMI 连接尚未确定。
