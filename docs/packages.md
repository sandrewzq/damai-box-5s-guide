# 软件来源及本地核验记录

[返回指南](../README.md) · 2027-01-01 快照。按下表改文件名即可跟随命令。只在本机改名，未修改 APK 内容。MyTV 和映湾的版本号与原机记录相符，HDMIBoot 取自原工程发行包。其余五个应用的原机小版本没有留存，以下为本次取得的样包。

| 本地文件 | 包名 | versionName (versionCode) | 最低 API | 原生库 ABI | 验签通过 |
| --- | --- | --- | ---: | --- | --- |
| Emotn.apk | `com.oversea.aslauncher` | 1.1.0.2 (47) | 21 | - | v1, v2 |
| MyTV.apk | `top.yogiczy.mytv.tv` | 2.2.7 (2) | 21 | arm64-v8a,armeabi-v7a | v1, v2 |
| LaunchOnBoot.apk | `news.androidtv.launchonboot` | 1.1.3 (12) | 21 | - | v1 |
| CastBay.apk | `com.weenas.castbay` | 1.16.2 (147) | 23 | arm64-v8a,armeabi-v7a | v1, v2 |
| BiliTV.apk | `com.xiaodianshi.tv.yst` | 1.9.0.2 (109002) | 17 | armeabi-v7a | v1, v2, v3 |
| MangoTV.apk | `com.starcor.mango` | 7.1.701.383.3.DBEI_TVAPP.0.0_Release (26080318) | 14 | arm64-v8a,armeabi-v7a | v1, v2 |
| MiguTV.apk | `cn.miguvideo.migutv` | 2.0.5.0001.DB090214 (10205001) | 17 | armeabi-v7a | v1, v2 |
| HDMIBoot.apk | `local.db52c7.hdmiboot` | 1.0 (1) | 29 | - | v3 |

`-` 表示 aapt 未列出原生库 ABI。其余均含 32 位 ARM，所有包最低 API 不高于 29。七个第三方应用均有电视 Leanback 入口，Emotn 另有 HOME，HDMIBoot 无桌面入口。这里只做静态检查，不保证安装、启动、播放、会员资格或服务可用。完整文件与签名证书 SHA-256 在 [apks.tsv](apks.tsv)。

## 获取同一批文件

- **Emotn UI** · [官网](https://app.emotn.com/ui/) 提供的 [1.1.0.2 APK](https://zmautoapp.dangsfly.com/20260711/6a51fff5b0db3.apke8f2.apk)。摘要与原记录一致。
- **我的电视** · [MyTV tv2.2.7 发布页](https://github.com/yaoxieyoulei/mytv-android/releases/tag/tv2.2.7)，Assets 选择 `mytv-android-tv-2.2.7-all-sdk21.apk`。本次使用 [GitHub 官方资源 API](https://api.github.com/repos/yaoxieyoulei/mytv-android/releases/assets/211708623)，大小 4,662,772 字节。该资源没有发布端 digest，摘要为本地计算。
- **Launch on Boot** · [F-Droid 1.1.3 (12)](https://f-droid.org/en/packages/news.androidtv.launchonboot/) 的 `news.androidtv.launchonboot_12.apk`。本次取自[清华 F-Droid 镜像](https://mirrors.tuna.tsinghua.edu.cn/fdroid/repo/news.androidtv.launchonboot_12.apk)，用签名 entry.jar 中的摘要核对 index-v2.json，再对照索引中的 APK 大小与 SHA-256。旧版仅 v1 签名。仅声明开机广播权限。
- **映湾投屏** · [CastBay v1.16.2 发布页](https://github.com/weenas/castbay/releases/tag/v1.16.2)，选 `CastBay-1.16.2.apk`。本次取自 [GitHub 官方资源 API](https://api.github.com/repos/weenas/castbay/releases/assets/963414688)，文件与签名证书 SHA-256 均匹配发布说明。
- **云视听小电视** · [ZNDS 当贝电视应用页](https://down.znds.com/apk/tv/2018/0426/6289.html) 的 [1.9.0.2 下载](https://apps.dangbei.net/down/20261223/ystxds_1.9.0.2_dangbei.apk)。
- **芒果 TV** · [ZNDS 当贝电视应用页](https://down.znds.com/apk/tv/2015/0203/1613.html) 的 [7.1.701 下载](https://apps.dangbei.net/down/20260813/mgtvDBEI_7.1.701_dangbei.apk)，完整渠道版本见表。
- **咪视界（咪咕）** · [ZNDS 当贝电视应用页](https://down.znds.com/apk/tv/2022/1111/8307.html) 的 [2.0.5.0001 下载](https://apps.dangbei.net/down/20261120/msj_2.0.5.0001.DB090214_dangbei.apk)。
- **HDMIBoot** · [自制工具及构建说明](../hdmiboot/README.md)。原版文件 SHA-256 为 `9bb223291695825df91880f736f8be9b11dc0be35f6be77f03ad1fa21c1cd5b7`。自签构建按自己的证书核对。

浏览器下载 GitHub 文件优先使用发布页。网络受限时，可在根目录用官方 API 获取指定附件，例如下面两条。下载完成后先核验。版本更新、渠道换包、链接失效时请回到上游确认，勿用同名手机包或来路不明的改版。

```sh
mkdir -p apks
curl -fL -H 'Accept: application/octet-stream' https://api.github.com/repos/yaoxieyoulei/mytv-android/releases/assets/211708623 -o apks/MyTV.apk
curl -fL -H 'Accept: application/octet-stream' https://api.github.com/repos/weenas/castbay/releases/assets/963414688 -o apks/CastBay.apk
```

## 复核

已用 Android SDK Build-Tools 36.0.0 的 aapt 和 [apksigner](https://developer.android.com/tools/apksigner) 检查。安装 JDK 17、对应 SDK 工具和 Python 3.9+，设置 `ANDROID_HOME` 后在根目录运行。下面第一行可只检查已有文件，省略文件名则检查全部八包。

```sh
python3 tools/verify_apks.py Emotn.apk MyTV.apk LaunchOnBoot.apk
BT="$ANDROID_HOME/build-tools/36.0.0"
"$BT/aapt" dump badging apks/MyTV.apk
"$BT/apksigner" verify --verbose --print-certs apks/MyTV.apk
shasum -a 256 apks/MyTV.apk
```

六个同时支持 v1 与 v2 的包有 META-INF 部分条目未受 JAR 签名保护的警告，验签仍通过。核验工具另按 API 29 单独验证。签名验证确认文件的签名完整性，不能独立证明发布者身份或代码安全。三款点播包的哈希和签名指纹为商店样本本地记录，未获开发者独立摘要。

## 权利与发布范围

MyTV 项目附 [MIT](https://github.com/yaoxieyoulei/mytv-android/blob/tv2.2.7/LICENSE)，Launch on Boot 由 F-Droid 标注 MIT（[上游](https://github.com/ITVlab/Launch-On-Boot)），映湾项目附 [GNU GPL v3](https://github.com/weenas/castbay/blob/v1.16.2/LICENSE)。项目许可、依赖、商标和二进制再分发条件需分别核对。Emotn 与三款点播应用依各自用户协议和服务条款使用。未取得额外再分发许可。

本项目文档、自制源码及脚本未指定开源许可证，由权利人自行决定是否授权和发布。公开树只含说明、工具、源码、校验记录和保留域名占位示例。个人备份中的 APK 与实际频道地址请留在本地，勿作为 GitHub 附件或公开下载。清单不含节目内容，公开可访问不代表有播放或转播许可。
