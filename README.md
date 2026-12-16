# mpsync AI Stem

Minecraft Java 26.2 · Paper · Java 25

基于 [MusicParty / mpsync](https://github.com/zihe114514/mpsync) 的非官方分支。让一起听房间的成员同步人声、鼓声、贝斯和其他乐器的音量。服务器管理房间权限、时间和准备状态。音频下载、HTDemucs 推理与实时混音由各客户端完成。

## 安装

1. 从 [Releases](../../releases) 下载插件 JAR。停服，备份 plugins/MusicParty，移出旧版 MusicParty，再将新文件放入 plugins。
2. 启动 Paper 26.2，确认控制台出现 MusicParty ready。按需编辑 plugins/MusicParty/mpsync.json 并重启。服务端无需 Python 或 GPU。
3. 玩家使用[配套客户端](https://github.com/ex55kk/MuoniumPlayer-AI-Stem)，执行 `/mp create 试听`，再执行 `/mp stem preset karaoke`。用 `/mp stem status` 检查准备状态。旧端默认可加入并播放原声。

## 房间管理

默认跟随房主。独立模式允许每人单独调整，统一模式由房主或管理员管理。严格策略按配置等待参与成员，超时后放行。公共频道默认限制管理权限。详见[指令](指令大全.md)和[配置](配置说明.md)。

## 构建与测试

使用 JDK 25，在 26.2paper 目录运行 `./gradlew jar`，产物位于 build/libs。在 core-test 目录运行 `./gradlew test`。Windows 使用 gradlew.bat。测试覆盖权限、重连、合并更新、旧端协商和等待机制。双客户端真实联机试听仍待验证。

## 许可与署名

由 [ex55kk](https://github.com/ex55kk) 维护的非官方修改版。原作 © 2026 MuoniumPlayer Team（云杉、心事抱抱、N0ne、eyz2021）。保留原作者和贡献者署名。与上游团队、Mojang、Microsoft 及音乐平台无官方隶属或背书关系。仅用于获授权的音源，请遵守各平台条款。

本仓库的分轨改动采用 [Apache-2.0](LICENSE)。请随再分发保留 [NOTICE](NOTICE)、原许可及署名，显著标明后续修改。上游基线和文件清单见 [CHANGES.md](CHANGES.md)。第三方代码及资源仍按各自的许可证授权。

Gradle Wrapper 由 Gradle 项目提供，使用 Apache-2.0。Paper API 仅用于编译。保留上游插件名 MusicParty，避免同时加载两个版本。
