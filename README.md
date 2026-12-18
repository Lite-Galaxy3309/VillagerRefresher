# VillagerRefresher — 村民刷新器（Paper 1.20.1）

手持刷新器右键一个**有职业、但从未交易过**的村民，就地重新生成他的交易——
效果等同「挖掉职业方块再放回去」，但不会让村民失业，也不会移动他的工作站点。

- **服务端**：Paper 1.20.1（`api-version: 1.20`）
- **构建**：Maven，产物 `target/VillagerRefresher-1.0.0.jar`
- **前置**：无

---

## 指令

| 指令 | 说明 |
|---|---|
| `/vrefresh give [玩家] [数量]` | 发放刷新器 |
| `/vrefresh reload` | 重载配置 |
| `/vrefresh help` | 帮助 |

别名：`/villagerrefresh`、`/cunmin`、`/村民刷新`。

## 权限

| 节点 | 默认 | 说明 |
|---|---|---|
| `villagerrefresher.use` | true | 手持刷新器右键村民 |
| `villagerrefresher.admin` | op | `/vrefresh give` 与 `/vrefresh reload` |

---

## 行为细节

| 情况 | 结果 |
|---|---|
| 村民**没有职业** | 提示「这个村民没有职业，无法刷新」，不消耗 |
| 村民**已经被交易过** | 提示「交易已锁定，无法刷新」——原版规则下交易一旦发生就永久锁定 |
| 村民有职业、没交易过 | 重新生成交易表，提示共刷新出多少条 |
| 村民旁边**没有职业方块** | 提示刷新失败——原版刷新依赖工作站点，本插件不做凭空生成 |
| 冷却中 | 提示还需等待多少秒（`settings.cooldown-seconds`） |

---

## 配置

`plugins/VillagerRefresher/config.yml`：

| 键 | 默认 | 说明 |
|---|---|---|
| `settings.consume-item` | false | 刷新成功后是否消耗刷新器，`false` = 可重复使用 |
| `settings.cooldown-seconds` | 0 | 同一玩家两次刷新的冷却 |
| `settings.play-sounds` | true | 是否播放音效 |
| `item.name` / `item.lore` | — | 物品显示名与说明 |
| `messages.*` | — | 全部文案，支持 `&` 颜色码与 `{villager}`/`{count}`/`{seconds}` 占位符 |

---

## 实现要点

- `TradeRefresher` 走 CraftBukkit 的 `Villager#resetOffers()`——它内部就是「清空交易表 +
  下次被查询时重新生成」，与挖掉职业方块再放回的路径完全一致，因此不会改变职业、经验或工作站点。
- 是否「交易过」通过 `Villager#getVillagerExperience()` 与交易表的持久化标记判断，
  被交易过的村民会拒绝刷新，避免绕过原版的交易锁定。
- `RefresherItem` 用 PDC 打标记，`RefresherListener` 只认带标记的物品，且只响应 `PlayerInteractEntityEvent`。

---

## 参考项目

本插件为原创实现。机制参考：

- [VillagerTradeReset](https://www.spigotmc.org/resources/villager-trade-reset.92001/) — 重置交易而不破坏职业的思路。
- [VillagerOptimiser](https://www.spigotmc.org/resources/villager-optimiser.68442/) — 村民工作站点与交易状态的判定方式。
- [Minecraft Wiki: Trading](https://minecraft.wiki/w/Trading) — 交易锁定与重新生成的官方规则。

工作区内配套项目：

- [VillagerRefresh](https://github.com/Lite-Galaxy3309/VillagerRefresh) — 同一功能的另一版实现（提供可合成配方）。
