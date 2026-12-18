# Paper 26.2 房间同步改动

[← mpsync](README.md)　/　[配置说明](配置说明.md)　/　[指令大全](指令大全.md)

**2026-12-16**　由 ex55kk 维护的非官方分支。基于 [MuoniumPlayer Team 的 mpsync](https://github.com/zihe114514/mpsync/tree/ab24ca17040dbeba666f1ad07ba90c100867b94a)。保留原有署名与第三方许可证。新增分轨代码采用 Apache-2.0。

房间的增益和预设由 [StemMix](core/src/main/java/yun/shan/mpsync/room/StemMix.java) 表示。[StemRoom](core/src/main/java/yun/shan/mpsync/room/StemRoom.java) 处理权限、状态上报和等待逻辑。对应测试见 [StemRoomTest](core-test/src/test/java/yun/shan/mpsync/room/StemRoomTest.java)。

## 修改过的上游文件

- `26.2paper/build.gradle` 随包附带许可和声明
- `26.2paper/src/main/resources/plugin.yml`
- `core/src/main/java/yun/shan/mpsync/command/MpTextCommands.java`
- `core/src/main/java/yun/shan/mpsync/config/MpConfig.java`
- `core/src/main/java/yun/shan/mpsync/platform/MpPlatform.java`
- `core/src/main/java/yun/shan/mpsync/room/Room.java`
- `core/src/main/java/yun/shan/mpsync/room/RoomManager.java`
- `paper-common/src/main/java/yun/shan/mpsync/paper/PaperPlatform.java`

## 新增代码及资源

- `core-test/src/test/java/yun/shan/mpsync/room/StemRoomTest.java`
- `core/src/main/java/yun/shan/mpsync/room/StemMix.java`
- `core/src/main/java/yun/shan/mpsync/room/StemRoom.java`
