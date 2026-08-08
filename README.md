# ClientTranslationRestorer

面向 Paper/Spigot 1.8.8（NMS `v1_8_R3`）的轻量插件。它把仍保持原版默认语义的加入/退出消息重新发送为 Minecraft `translate` 组件，使 `en_US`、`zh_CN`、`zh_TW`、`ja_JP` 等客户端各自完成本地化。

## 行为边界

- 只恢复严格匹配服务端原版默认格式的 Join/Quit/Renamed Join 消息。
- 第三方插件修改后的消息原样保留。
- 事件消息为 `null` 时仍然不广播。
- 不读取玩家 locale，不携带语言表，不硬编码中文。
- 不处理聊天、MOTD、TAB、计分板或其他插件的业务文本。
- Death、Achievement、Commands、Login/Kick 尚未在目标 Paper fork 源码中验证，因此本版本不介入。

## 构建与安装

需要 JDK 8+ 和 Maven：

```text
mvn clean package
```

把 `target/ClientTranslationRestorer-1.0.0.jar` 放入服务端 `plugins/`，重启服务端。插件会在非 `v1_8_R3` 服务端上拒绝启用，避免错误地吞掉消息。

## 验证

1. 同时使用 `en_US`、`zh_CN`、`zh_TW`、`ja_JP` 客户端登录，确认同一 Join/Quit 广播按各自语言显示。
2. 用测试监听器设置自定义 Join/Quit 文本，确认文本未被替换。
3. 设置 Join/Quit 消息为 `null`，确认没有广播。
4. 将 `restore-client-localization.debug` 设为 `true`，在控制台检查 `[LocalizationAudit]` 日志。
5. 抓取 `PacketPlayOutChat` JSON，确认默认消息包含 `"translate":"multiplayer.player.joined"`、`"translate":"multiplayer.player.joined.renamed"` 或 `"translate":"multiplayer.player.left"`。
