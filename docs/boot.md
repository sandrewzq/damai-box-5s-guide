# 桌面已经出来，直播还要等很久

[返回安装指南](../README.md) · 这一页可整页跳过。只有手动播放顺畅、开机最终能进直播、长时间卡在桌面且系统日志指向后台服务排队时，才考虑下列实验。此项不能修复坏源、权限不足或 HDMI 故障。

## 原机改造经过

早期用 WebTvLive 的 Gecko 版试播，北京卫视、CCTV-13 分别出现约 10.4 秒与 11.2 秒停顿，系统也有内存不足记录。改用 MyTV 后，同两台各约一分钟的采样未见超过 0.2 秒的画面间隔或播放中音频暂停。旧应用已移除，开机目标改成「我的电视」。这次短测不足以保证长时播放，也没有对 38 台逐一做同等测试。

桌面可操作后，启动工具仍在等开机广播。日志中前面多个后台服务各等约 15 秒。原机缩短全局等待后，桌面出现时间接近原值，直播首帧明显提前。

| 系统启动起算 | 桌面 | 直播首帧 | 桌面至首帧 | HDMI 双输出 |
| --- | ---: | ---: | ---: | ---: |
| 调整前 | 26.8 秒 | 75.5 秒 | 48.7 秒 | 125.5 秒 |
| 调整后第一次 | 27.5 秒 | 37.2 秒 | 9.7 秒 | 46.6 秒 |
| 调整后第二次 | 27.8 秒 | 37.0 秒 | 9.3 秒 | 46.9 秒 |

时间来自原机系统计时与日志，按原始时间戳计算后分别取整到十分之一秒。未计入电视启动、选输入及系统计时前的等待。音频列是路由状态，实际出声请现场确认。

## 先读取，原样保存结果

沿用主指南核对过的 `TV`，重启后复核目标。将第一条返回的完整原值与第二条实际生效值记在本机私密笔记中，不公开日志。

```sh
adb -s "$TV" shell settings get global activity_manager_constants
adb -s "$TV" shell dumpsys activity settings | grep service_bg_start_timeout
adb -s "$TV" logcat -b system -d | grep -E 'Waited long enough for|Resuming delayed broadcast'
```

**缺一项就停**。原机依次为 `null`（未设置）、`15000` 毫秒、启动广播前多次同类等待。还要确认手动能播、每次开机复现。已有参数、返回空白、系统不识别、记录不足、设备不是本例或不确定都保持原样。该项影响所有后台服务的启动调度，可能增加同时启动的负载、卡顿和不稳定性。

## 仅在符合前提并接受风险后试一次

以下命令重新读值，防止覆盖既有设置。不要批量执行本页。

```sh
current=$(adb -s "$TV" shell settings get global activity_manager_constants | tr -d '\r')
if [ "$current" = null ]; then
  adb -s "$TV" shell settings put global activity_manager_constants service_bg_start_timeout=1500
fi
```

重新读取前两项，确认只新增 `service_bg_start_timeout=1500` 且实际生效为 1500。用遥控器正常重启，测两次，记录从桌面到首帧的等待和声音、网络、点播、投屏表现。没有改善、未生效或出现异常就恢复。

## 恢复原值

**仅适用于笔记中原值明确为 `null`，且当前只有本次设置的情形。** 删除这一条完整的全局项即可回到固件默认值。

```sh
current=$(adb -s "$TV" shell settings get global activity_manager_constants | tr -d '\r')
if [ "$current" = 'service_bg_start_timeout=1500' ]; then
  adb -s "$TV" shell settings delete global activity_manager_constants
fi
```

重启，再读回 `null` 并核对生效值恢复到原来的 15000。若原来已有其他参数，本指南不应产生变更。若曾另外手动改过，先对比完整原值和现值，保留其他参数及后续新增的设置，只移除本次新增的字段或还原它原先的值。无法分辨时停止，勿整项删除或直接用旧快照覆盖。
