<h1 align="center"><img src="docs/header.svg" alt="mpsync AI Stem · Paper 一起听房间" width="100%"></h1>

**[下载服务端插件](https://github.com/ex55kk/mpsync-AI-Stem/releases/download/v26.2-stem.1/mpsync-26.2-Stem.jar)**　·　[配套客户端](https://github.com/ex55kk/MuoniumPlayer-AI-Stem)　·　[指令大全](指令大全.md)　·　[配置说明](配置说明.md)

同一首歌，主唱想听纯伴奏，刚学会副歌的朋友想留一点原唱。开个「一起听」房间，房主先调好一版，其他人可以跟着听，也可以自己改。

这是 [MusicParty / mpsync](https://github.com/zihe114514/mpsync) 的非官方 Paper 26.2 分支。服务端管房间、播放时间和混音参数。每台客户端各自获取音频、跑 HTDemucs、混合四条音轨。**服务器不用装 Python，也不用显卡。**

## 先把两端装对

| 谁来装 | 装在哪里 | 怎么确认 |
| --- | --- | --- |
| 服主 | Java 25，Paper 26.2。停服备份 `plugins/MusicParty/`，移走旧版 MusicParty，把 [mpsync-26.2-Stem.jar](https://github.com/ex55kk/mpsync-AI-Stem/releases/tag/v26.2-stem.1) 放进 `plugins/` | 开服后看控制台有没有 `MusicParty ready` |
| 想调音的玩家 | 安装 [Fabric 客户端补丁](https://github.com/ex55kk/MuoniumPlayer-AI-Stem)，在游戏里下载模型和运行组件 | 先独自播放一首歌，切换原声和 KTV，听听区别 |

旧版客户端默认也能进房，但只能听原声。改服务端设置时编辑 [mpsync.json 的分轨字段](配置说明.md)，保存后重启。

## 两个人试一首歌

1. 房主在游戏里输入 `/mp create 试听`，把邀请码发给朋友。
2. 朋友输入 `/mp join 邀请码`，把最后三个字换成收到的码。
3. 在播放器里选一首双方都能完整播放的歌。房主输入 `/mp stem preset karaoke`，再用 `/mp stem status` 看每个人的进度。
4. 想给大家留点原唱就输入 `/mp stem vocal 30`。唱完用 `/mp stem off` 关闭分轨，下次还能沿用刚才的比例。

## 谁来调音

| 房间模式 | 房主输入 | 适合的场合 |
| --- | --- | --- |
| 跟随，默认 | `/mp stem mode follow` | 大家先听同一版，想自己调的人可以退出跟随 |
| 独立 | `/mp stem mode local` | 一个人练唱，另一个人听贝斯 |
| 统一 | `/mp stem mode locked` | 排练时由房主或获授权的管理员调音。成员仍能调自己的总音量和静音 |

**进度慢怎么办？** 默认 `smooth` 先播，分轨算到当前位置就淡入。要等大家准备好再开唱，可以在切歌前用 `/mp stem policy strict`。默认最多等 90 秒，`/mp stem skip` 只跳过等待，歌还接着放。公共频道默认限制管理权限。

## 构建与测试

在仓库根目录用 JDK 25 运行以下命令。Windows 用 `gradlew.bat`，Linux 或 macOS 把它换成 `sh gradlew`。

```powershell
cd 26.2paper
.\gradlew.bat jar
cd ../core-test
.\gradlew.bat test
```

插件在 `26.2paper/build/libs/`。测试覆盖权限、重连、合并更新、旧端协商和等待机制。双客户端实际联机试听仍待验证。见 [改动清单](CHANGES.md)。

## 许可与署名

由 [ex55kk](https://github.com/ex55kk) 维护的非官方修改版。原作 © 2026 MuoniumPlayer Team（云杉、心事抱抱、N0ne、eyz2021）。保留原作者和贡献者署名。与上游团队、Mojang、Microsoft 及音乐平台无官方隶属或背书关系。仅用于获授权的音源，请遵守各平台条款。

本仓库的分轨改动采用 [Apache-2.0](LICENSE)。请随再分发保留 [NOTICE](NOTICE)、原许可及署名，显著标明后续修改。上游基线和文件清单见 [CHANGES.md](CHANGES.md)。第三方代码及资源仍按各自的许可证授权。

Gradle Wrapper 由 Gradle 项目提供，使用 Apache-2.0。Paper API 仅用于编译。保留上游插件名 MusicParty，避免同时加载两个版本。
