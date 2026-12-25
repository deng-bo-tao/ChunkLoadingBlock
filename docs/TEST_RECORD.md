# 测试记录 / Test Record

日期：2026-12-25 · 版本：1.1.1（修正玩家存在模拟为方块中心假玩家、24–128 格原版刷怪范围；核心区块功能测试在 1.0.0 构建上完成，1.0.1 加入肖像，1.0.2 加入创造标签页/配方书解锁并修正文档，1.0.3 统一署名，1.1.0 加入自然刷怪模拟）

## 环境

- 操作系统：Windows，PowerShell
- 构建/运行 JDK：21.0.13.1+2；Forge 1.20.1 的 ForgeGradle 构建额外使用 BellSoft JDK 17.0.13
- Gradle：8.14
- Fabric：Loader 0.16.9；1.21.1 使用 Fabric API `0.116.19+1.21.1`，1.20.1 使用 Fabric API `0.92.0+1.20.1`
- NeoForge 1.21.1：21.1.268 专用服务器
- NeoForge 47.1.106（Minecraft 1.20.1）专用服务器
- Forge 1.21.1：52.0.53（ForgeGradle 6 编译；运行时烟测见下方）
- Forge 1.20.1：47.4.0（ForgeGradle 6 编译并重混淆到 SRG）

## 专用服务器功能测试

测试使用 RCON 执行原版与模组命令，没有玩家客户端在线。这样可以直接验证服务端的方块生命周期、半径命令和原版强制加载区块集合。

每个环境执行的命令序列：

```text
forceload add 0 0
setblock 0 100 0 chunkloadingblock:chunk_loading_block
chunkloadingblock set 0 100 0 2
forceload query
setblock 0 100 0 minecraft:air
forceload query
forceload remove 0 0
```

### 结果

| 环境 | 模组加载 / Done | 半径 2 后强制加载区块数 | 移除方块后 | 备注 |
|---|---|---:|---|---|
| Fabric 1.21.1 | 通过 | 12 | 只剩 `[0,0]` 基线 | 另做重启持久性测试，见下 |
| Fabric 1.20.1 | 通过 | 12 | 只剩 `[0,0]` 基线 | Fabric API 0.92.0 与 Loader 0.16.9 下启动 |
| NeoForge 1.21.1 | 通过 | 12 | 只剩 `[0,0]` 基线 | NeoForge 21.1.268 |
| Forge 1.20.1 JAR（在 NeoForge 47.1.106 上） | 通过 | 12 | 只剩 `[0,0]` 基线 | 双构造器修复后重新验证 |
| NeoForge 1.20.1 文件 | 与 Forge 1.20.1 JAR 字节相同 | 同左 | 同左 | 由同一构建复制 |
| Forge 1.21.1 | 编译成功（ForgeGradle 6 + Forge 52.0.53） | — | — | 运行时烟测未完成，见下方“未完成/边界项目” |

半径 2、方块位于 `(0, 100, 0)` 时，12 个强制加载区块为：

```text
[0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
```

说明：方块几何中心是 `(0.5, 0.5)`；半径为 `2 × 16 = 32` 方块。区块 `[1,1]` 的中心 `(24,24)` 到方块中心距离约 33.2，大于 32；`[-2,0]` 中心 `(-24,8)` 距离约 25.7，小于 32。因此结果是 12 个区块而不是 5×5 正方形，验证了按区块中心判定的圆形范围。

### Fabric 1.21.1 重启持久性测试

1. 在有 `/forceload add 0 0` 基线的世界中放置方块并设置半径 2；`/forceload query` 显示 12 个区块。
2. 执行 `/stop` 停服，再启动服务器；`/forceload query` 仍显示同样的 12 个区块（原版强制加载数据 + 模组记录文件共同恢复）。
3. 在重启后的服务器执行 `/setblock 0 100 0 minecraft:air`；`/forceload query` 显示没有强制加载区块。由于 `[0,0]` 与半径内的区块重叠，它在重启后被归入本模组的记录并随方块一起释放。

该测试验证了：

- 方块记录（`world/data/chunkloadingblock.json`）与半径状态在重启后仍存在；
- 服务器重启后移除方块可以正确释放其区块；
- 与 `/forceload` 重叠的区块在重启后可能被视为本模组的区块，这是已知限制。

### 编译与打包检查

- Fabric 两个项目：`gradle build` 成功；JAR 包含 `fabric.mod.json`、类、资源、配方与战利品表。
- Forge 两个项目：ForgeGradle 6 构建成功；1.20.1 的 JAR 重混淆为 SRG（`javap` 可见 `m_6227_`、`m_6807_`、`m_6810_` 等方法名，而非 Mojmap 名称）。
- NeoForge 1.21.1：`tools/build_neoforge.py 1.21.1` 使用 javac 21 编译并打包成功，JAR 内包含 `META-INF/neoforge.mods.toml`。
- 语言文件 JSON 解析通过；服务器启动时 `chunkloadingblock` 数据包自动加载，没有配方/战利品表解析报错。
- Fabric 1.21.1 上用 `/loot spawn 0 100 0 loot chunkloadingblock:blocks/chunk_loading_block` 实测返回 `Dropped 1 [Chunk Loading Block]`，确认掉落表可以解析并产出自身且语言文件生效。
- 1.20.1 Forge JAR 的 `(FMLJavaModLoadingContext)` 构造器用于 Forge 47.4.0；`(IEventBus)` 构造器用于 NeoForge 47.1.106。两个构造器调用同一初始化逻辑。

## 未完成/边界项目

- **配置界面实机点击**：未在自动测试中启动 1.21.1/1.20.1 客户端并点击方块。已通过 `javap -c` 检查两个版本的 `MultiPlayerGameMode.performUseItemOn`：1.20.1 会调用 `BlockState.use(...)`，1.21.1 会先调用 `useItemOn(...)` 并在 `PASS_TO_DEFAULT_BLOCK_INTERACTION` 后调用 `useWithoutItem(...)`；本模组的客户端分支会在这些调用中打开界面。保存时调用 `ClientPacketListener.sendCommand("chunkloadingblock set ...")`，两个版本均存在该方法。服务端命令与半径保存已经用 RCON 验证。
- **配方实际合成**：未在测试客户端里手动用泥土合成；服务端加载数据包未报错，配方 JSON 与掉落 JSON 使用各自版本格式（1.20.1 `recipes` / `loot_tables`，1.21.1 `recipe` / `loot_table`）。战利品表已用 1.21.1 的 `/loot` 命令实测通过。
- **Forge 1.21.1 运行时**：ForgeGradle 已成功解析依赖并编译 Forge 52.0.53 版本；本次自动化的 `runServer` 在下载 Minecraft 客户端资源时耗时较长，未在收尾前完成 `Done`，因此没有把它计作运行时通过。1.20.1 Forge JAR 在 NeoForge 47.1.106 上完成运行时测试；未单独安装实际 Forge 47.4.0 服务器。
- **依赖**：Fabric 版本依赖 Fabric API（命令注册回调；1.0.2 起还使用“建筑方块”创造标签页回调）。1.20.1 测试时 Fabric API 0.92.4+ 要求 Loader >= 0.16.10，因此使用 0.92.0；请使用与自身 Loader 匹配的版本。
- 方块纹理按 Git 作者 **deng-bo-tao** 提供的 1536×1536 素材缩放到 64×64，工程中两份版本目录各有一份。
- 模组肖像按 Git 作者 **deng-bo-tao** 提供的 1536×1536 素材裁边缩放到 512×512，作为 `icon.png` 接入 Fabric `icon`、Forge / NeoForge `logoFile`，并作为 README 顶部图片；原图保存在 `assets/portrait.png`。
- **1.0.1 补充烟测**：加入肖像/版本号后重新构建六个 JAR；Fabric 1.21.1 与 NeoForge 1.21.1 专用服务器分别显示 `chunkloadingblock 1.0.1` 并 `Done`。1.0.1 未改变任何玩法代码。

## 1.0.2 修复与上传（2026-12-25）

玩家反馈“找不到方块”。根因有两个：

1. 方块物品没有加入任何创造模式物品栏，所以在创造模式里搜索不到。
2. 自定义配方没有解锁进度，生存模式获得泥土后配方书不会显示该配方（虽然工作台直接放入泥土仍可合成）。

修复：

- Fabric：在 `onInitialize` 中 `ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, "minecraft:building_blocks"))` 后 `entries.accept(item)`。
- Forge 1.20.1 / 1.21.1 与 NeoForge 1.21.1：在模组事件总线注册 `BuildCreativeModeTabContentsEvent` 监听器；`event.getTabKey().location()` 为 `minecraft:building_blocks` 时加入 `ITEM`。
- 新增进度 JSON：
  - 1.20.1：`data/chunkloadingblock/advancements/recipes/chunk_loading_block.json`，`items` 条件使用 `{"items":["minecraft:dirt"]}`；
  - 1.21.1：`data/chunkloadingblock/advancement/recipes/chunk_loading_block.json`，`items` 条件使用 `"items":"minecraft:dirt"`；
  - 奖励解锁配方 `chunkloadingblock:chunk_loading_block`。

验证：

- 六个 JAR 重新构建成功（Fabric Loom ×2、ForgeGradle ×2、NeoForge javac ×1，1.20.1 NeoForge 与 Forge 共用）。
- Fabric 1.21.1 专用服启动：`Loaded 1400 advancements`、`Done`；NeoForge 1.21.1 专用服启动：`Loaded 1400 advancements`、`Done`。
- **1.0.2 最终 JAR 启动烟测**：
  - Fabric 1.21.1：`Loaded 1400 advancements`、`Done`；
  - NeoForge 1.21.1：显示 `区块加载方块 (Chunk Loading Block) 1.0.2 (chunkloadingblock)`、`Loaded 1400 advancements`、`Done`；
  - 1.20.1 Forge JAR（在 NeoForge 47.1.106 上）：显示更新到 1.0.2、`Loaded 1272 advancements`、`Done`。
- 已安装到本地 1.21.1 Fabric / NeoForge 主实例；六个 1.0.2 JAR 已上传 GitHub / Release `v1.0.2`。
- 未做自动化客户端创造标签页点击；标签页与配方书解锁通过编译及数据包加载验证。
- **1.0.2 上传前文档核对**：修正了“只使用 Fabric API 命令回调”“1.21.1 Fabric/NeoForge 已复制到本地实例”“外部基线跨重启保留”“Forge 1.21.1 专用服测试进行中”等不准确或仅属本机的描述；README 不再写死本机 JDK 路径，并明确 1.21.1 Forge 目前仅编译验证、1.20.1 Forge JAR 是在 NeoForge 47.1.106 上验证。

## 1.0.3 署名统一（2026-12-25）

- 将文档、原创声明、测试记录与 Release 说明中所有不具名的素材提供方表述改为 **Git 作者 deng-bo-tao**。
- 六个 JAR 重新构建为 1.0.3（玩法代码与 1.0.2 相同），并重新发布 GitHub Release。

## 1.1.0 玩家存在模拟（2026-12-25；距离/位置规则有误，已在 1.1.1 修正）

需求：加载圆内的区块要模拟玩家在附近，至少要让自然刷怪等工作，而不是只做原版 `/forceload`。

实现：

- `common/.../mixin/ChunkMapMixin`：`@Inject` 到 `ChunkMap#anyPlayerCloseEnoughForSpawning` HEAD；加载圆内的区块直接允许进入原版自然刷怪循环。
- `common/.../mixin/NaturalSpawnerMixin`：对 `NaturalSpawner#spawnCategoryForPosition(...6 args...)` 内 `ServerLevel#getNearestPlayer(DDDDZ)` 和 `Player#distanceToSqr(DDD)` 做 `@Redirect`。加载圆内有玩家在线时用虚拟距离（32 格）替代远距离真实玩家，使 `isRightDistanceToPlayerAndSpawnPoint` 与 `isValidSpawnPostitionForType` 的玩家距离门槛通过；原版生物群系、光照、难度、概率、全局上限与局部上限保持不变。
- `common/.../mixin/MobMixin`：对 `Mob#checkDespawn` 的 `Entity#distanceToSqr(Entity)` 做 `@Redirect`；加载圆内自然生物用虚拟距离 32 格，避免真实玩家远离时立即消失。
- `ChunkLoaderPresence`：按 `ChunkLoaderManager` 的加载圆记录判定是否被覆盖；不创建假玩家，也不额外添加玩家区块 ticket。
- 1.20.1 Forge/NeoForge 共用 JAR 使用 `forge1201.mixin` 包的 SRG 命名 Mixin 类（`chunkloadingblock-forge1201.mixins.json`，通过 `MixinConfigs` manifest 载入）；Fabric 1.20.1/1.21.1 使用 Loom 生成的 refmap；NeoForge 1.21.1 通过 `neoforge.mods.toml` 的 `[[mixins]]` 载入；Forge 1.21.1 通过 `MixinConfigs` manifest 载入。

验证：

- Fabric 1.21.1 专用服：三个 Mixin 均加载进入目标类，`Done`，无异常；测试加载圆内有强制加载区块时未出现异常。
- NeoForge 1.21.1 专用服：三个 Mixin 均加载，`Done`。
- 1.20.1 Forge JAR（在 NeoForge 47.1.106 上）：三个 SRG Mixin 均加载，`Done`。
- Fabric 1.20.1：服务器启动 `Done`，无异常；此环境 Mixin 日志级别与 1.21.1 不同，未单独取得 Mixin 加载日志。
- **没有完成自然刷怪的实机验证**：自动测试服务器没有可用的在线测试玩家（曾尝试 Carpet bot，但与当前测试服务器的 Loader/Fabric API 组合不兼容，启动失败，已移除），无法让原版自然刷怪计数非零，也无法实际观察刷怪结果。
- 因此需要同维度至少一名在线玩家才能验证该功能；1.1.0 的实机刷怪效果与怪物生成后的行为需在真实客户端/有玩家在线的服务器中确认。

## 1.1.1 玩家存在模拟修正（2026-12-25）

反馈明确：假玩家应在**方块所在位置**，并且按原版 **24–128 格**规则自然刷怪。1.1.0 的实现把整个加载圆内都当成了“玩家附近”，无视了距离上限，这是错误的；1.1.1 修正如下：

- `ChunkMap#anyPlayerCloseEnoughForSpawning` 的模拟改为原版同款水平距离判定：区块中心到任一活动加载方块中心（`x+0.5, z+0.5`）的水平距离平方 `< 128² = 16384` 才返回允许；不是加载圆内的全部区块。
- `NaturalSpawner` 的 `virtualDistance` 返回“真实最近玩家距离”与“方块中心虚拟假玩家 3D 距离（`x+0.5,y+0.5,z+0.5`）”的较小值。原版随后仍要求距离平方 `> 24² = 576` 且不超过该生物分类的消失距离（通常为 128 格），所以只有距假玩家 24–128 格（部分生物类别按其原版上限）的加载区块会刷怪。
- `Mob#checkDespawn` 同样取真实玩家与方块中心假玩家的较近距离，沿用原版 32 格不消失范围、32–128 格随机消失判定和超过 128 格的消失判定。
- 只使用半径 `> 0` 的加载方块作为活动假玩家位置；不生成真实假玩家实体，需要同维度至少一名在线玩家。
- 六个 JAR 重新构建；Fabric 1.21.1、NeoForge 1.21.1 与 1.20.1 Forge/NeoForge 共用 JAR（NeoForge 47.1.106）中三个 Mixin 均加载，服务端 `Done`。
- **仍未完成自然刷怪实机验证**：测试服务器没有在线玩家。需要在同维度有在线玩家的客户端或服务器里验证 24–128 格的刷怪结果。

## 原始输出（压缩记录）

以下输出由测试时实际 RCON 返回整理，省略了空行与提示符：

```text
Fabric 1.21.1:
> forceload query (设置半径 2 后)
12 force loaded chunks were found in minecraft:overworld at: [0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
> setblock 0 100 0 minecraft:air
Changed the block at 0, 100, 0
> forceload query
A force loaded chunk was found in minecraft:overworld at: [0, 0]

Fabric 1.21.1（重启后）:
> forceload query
12 force loaded chunks were found in minecraft:overworld at: [0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
> setblock 0 100 0 minecraft:air
Changed the block at 0, 100, 0
> forceload query
No force loaded chunks were found in minecraft:overworld

Fabric 1.20.1:
12 force loaded chunks were found in minecraft:overworld at: [0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
设置环境方块为 air 后：A force loaded chunk was found in minecraft:overworld at: [0, 0]

NeoForge 1.21.1:
12 force loaded chunks were found in Overworld at: [0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
设置环境方块为 air 后：A force loaded chunk was found in Overworld at: [0, 0]

Forge 1.20.1 JAR on NeoForge 47.1.106:
12 force loaded chunks were found in minecraft:overworld at: [0, -2], [-1, -2], [0, -1], [1, -1], [-2, -1], [-1, -1], [0, 0], [1, 0], [-2, 0], [-1, 0], [0, 1], [-1, 1]
设置环境方块为 air 后：A force loaded chunk was found in minecraft:overworld at: [0, 0]
```
