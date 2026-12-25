# 更新日志 / Changelog

## 1.1.1 — 2026-12-25

- 修正玩家存在模拟：虚拟假玩家的位置改为**加载方块中心**，自然刷怪严格沿用原版 24–128 格（按生物类别为 128 格或其他消失距离）的附近玩家规则；不再把整个加载圆内的所有区块都当作玩家附近。
- `ChunkMap#anyPlayerCloseEnoughForSpawning` 的模拟使用原版同款水平 128 格判定；`NaturalSpawner` 与 `Mob#checkDespawn` 取“真实玩家与方块中心假玩家”的较近距离，使刷怪/消失行为与原版玩家在方块中心一致。
- 六个 JAR 重新构建并发布 `v1.1.1`；修复同步到文档与测试记录。

## 1.1.0 — 2026-12-25（1.1.1 已修正假玩家位置与刷怪距离）

- 新增**玩家存在模拟（自然刷怪）**：加载圆内区块被视为有玩家在附近，不再需要真实玩家靠近这些区块；原版自然刷怪概率、群系/光照/难度、全局上限仍照常工作。
- 加载范围内的自然生物不再仅因真实玩家距离远而消失（`Mob#checkDespawn` 的距离判定）。
- 通过三个 Mixin 实现：`ChunkMap#anyPlayerCloseEnoughForSpawning`、`NaturalSpawner#spawnCategoryForPosition` 的两个玩家距离判定、`Mob#checkDespawn`。
- 1.20.1 Forge/NeoForge 运行时使用 SRG 命名的专用 Mixin 类；Fabric 使用 Loom 生成的 refmap；NeoForge 1.21.1/Forge 1.21.1 使用命名 Mixin。
- 限制：同一维度至少需要一名在线玩家；不生成假玩家；村庄、幻翼等依赖真实玩家状态的机制不在模拟范围内。
- 六个 JAR 重新构建；Fabric 1.21.1、NeoForge 1.21.1 与 1.20.1 Forge/NeoForge 共用 JAR（NeoForge 47.1.106）启动时 Mixin 加载通过。自然刷怪未能在自动测试中实机验证（无在线测试玩家）。
- 保留 1.0.3 的署名统一改动。

## 1.0.3 — 2026-12-25

- 统一素材来源署名：方块材质与模组肖像均标注为 Git 作者 **deng-bo-tao** 提供；README、ORIGINALITY、测试记录、Release 说明与仓库简介同步修正。
- 玩法代码与 1.0.2 相同；六个 JAR 重新构建并更新校验和。

## 1.0.2 — 2026-12-25

- 修复玩家“找不到方块”：将方块物品加入原版“建筑方块”创造标签页：
  - Fabric：`ItemGroupEvents.modifyEntriesEvent`；
  - Forge 1.20.1 / 1.21.1 与 NeoForge 1.21.1：`BuildCreativeModeTabContentsEvent`。
- 新增配方解锁进度：获得泥土后，配方书会显示“区块加载方块”的配方。
- 六个 JAR 重新构建并上传 GitHub / Release `v1.0.2`。
- 文档核对与修正：
  - 删除 README 中“已复制到本地实例”等仅属于本机的描述；
  - 构建说明不再写死本机 JDK 路径，并说明 `tools/build_neoforge.py` 是本地离线脚本；
  - 明确区分“已运行时验证的平台”与“仅编译验证的平台”（1.21.1 Forge 目前仅编译验证；1.20.1 Forge JAR 是在 NeoForge 47.1.106 上验证）；
  - 明确取消强制加载后，玩家附近的区块仍会因玩家自身加载范围保持加载；
  - 澄清与 `/forceload` 重叠时的外部基线只在当前服务器运行期间保留，不跨重启；
  - 将“全部泥土属性”等可能过度断言的表述改为列出的基础属性继承说明。

## 1.0.1 — 2026-12-25

- 接入 Git 作者 **deng-bo-tao** 提供的模组肖像：裁边为 512×512 的 `icon.png`，用于 Fabric `icon`、Forge / NeoForge `logoFile` 与 README 展示。
- 首次上传 Git 仓库并发布 GitHub Release `v1.0.1`。
- 功能与 1.0.0 相同；六个版本重新构建并更新交付包与校验和。

## 1.0.0 — 2026-12-25

首次发布 / Initial release.

### 新增

- 新增方块“区块加载方块”（`chunkloadingblock:chunk_loading_block`），继承原版泥土属性，仅音效改为石头。
- 右键方块打开“区块加载配置”界面；单个半径输入框，范围 0–32 区块，默认 0。
- 以方块精确位置为圆心的圆形区块常加载：按区块中心是否落在半径 `半径 × 16` 方块的圆内判定。
- 每个加载方块的半径与位置持久化；多个加载方块按并集计算；破坏方块释放不再需要的区块；服务器重启恢复。
- 一份泥土 → 一个区块加载方块的无序合成配方。
- 方块战利品表掉落自身。
- 中文 / 英文本地化，64×64 Git 作者提供材质。
- 六个构建：Fabric / Forge / NeoForge × Minecraft 1.21.1 / 1.20.1。

### 说明

- 1.20.1 的 Forge 与 NeoForge 共用同一个二进制 JAR。
- 实现语言为 Java；本模组不需要本地原生库。
