# v1_8_R3 本地化链路审计

本仓库开始时仅包含 `DEV.md`，没有目标 Paper fork、CraftBukkit patch 或服务端 jar 源码。因此，下表把可由兼容插件安全处理的路径与必须等待目标 fork 源码后才能下结论的路径分开；不把“API 返回 String”当作已经发生最终 flatten 的证据。

| 消息类型 | 原版 translation key | 当前是否保留 translate | 是否修复 | 本项目处理方式 |
|---|---|---:|---:|---|
| Join | `multiplayer.player.joined` | Bukkit 事件暴露为 String | 是，P0 | 仅严格匹配默认 legacy 文本时取消默认广播，并发送 NMS `ChatMessage` |
| Renamed Join | `multiplayer.player.joined.renamed` | Bukkit 事件暴露为 String | 是，窄回退 | 仅匹配黄色、当前显示名、完整固定格式和合法旧用户名时恢复两个 component 参数 |
| Quit | `multiplayer.player.left` | Bukkit 事件暴露为 String | 是，P0 | 同 Join |
| Death | `death.*` | 未检查目标 fork 的 `CombatTracker` 回退链 | 否 | 不介入，避免破坏原始 component 或自定义消息 |
| Achievement | `chat.type.achievement` | 未检查目标 fork patch | 否 | 不介入 |
| Achievement revoked | `chat.type.achievement.taken` | 未检查目标 fork patch | 否 | 不介入 |
| Vanilla command feedback | `commands.*` | 未检查目标 fork 命令发送链 | 否 | 不介入 |
| Login denial | 依具体 1.8.8 实现 | Spigot 配置为 String 的路径不能假冒原版 key | 否 | 不介入 |
| Kick reason | 依来源而定 | 来源不可由 Bukkit String 安全还原 | 否 | 不介入 |

## 已实现链路

```text
PlayerJoinEvent / PlayerQuitEvent legacy String
  -> MONITOR 阶段检查最终事件值
  -> null：保持不广播
  -> 与默认值不完全相同：保留第三方插件文本
  -> 与默认值完全相同：发送 ChatMessage(translation key, display-name component)
  -> 成功后把 Bukkit 事件消息设为 null，避免重复广播
  -> NMS 发送失败：保留原事件消息作为降级
```

匹配只覆盖 Join/Quit 两个稳定、已确认的默认英文格式，并同时校验黄色、完整文本和玩家显示名/名称。它不是通用英文到 translation key 的映射器。

## 仍需目标 Paper fork 才能完成的审计

需要提供实际 Paper/Spigot 1.8.8 fork 源码或完整 patch 集后，逐项搜索 `DEV.md` 指定符号，重点确认：

- `PlayerList` 在 Join/Quit 事件前后的 component-to-String 转换和广播顺序；
- Death 是否在事件文本未修改时重新使用 `CombatTracker#getDeathMessage()`；
- Achievement 与 NMS commands 是否已经直接发送 `ChatMessage`；
- Login/Kick 原因来自原版 component、Spigot 可配置 String，还是插件 String。

在这些结论出现前开启对应功能会违反“不破坏自定义消息”和“不根据英文大规模反推 translation key”的约束，所以本版本有意不提供这些开关。
