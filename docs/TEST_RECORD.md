# 测试记录 / Test Record

日期：2026-12-25 · 版本：1.0.1（上传 Git 后由 1.0.0 递增；功能测试在 1.0.0 构建上完成，随后重新构建 1.0.1 并补充启动烟测）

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
| Forge 1.21.1 | 编译成功（ForgeGradle 6 + Forge 52.0.53） | — | — | 运行时烟测状态见下方“运行时测试进行中” |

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
- **依赖**：Fabric 版本依赖 Fabric API（命令注册回调）。1.20.1 测试时 Fabric API 0.92.4+ 要求 Loader >= 0.16.10，因此使用 0.92.0；用户环境请使用与自身 Loader 匹配的版本。
- 方块纹理按用户提供的 1536×1536 素材缩放到 64×64，工程中两份版本目录各有一份。
- 模组肖像按用户提供的 1536×1536 素材裁边缩放到 512×512，作为 `icon.png` 接入 Fabric `icon`、Forge / NeoForge `logoFile`，并作为 README 顶部图片；原图保存在 `assets/portrait.png`。
- **1.0.1 补充烟测**：加入肖像/版本号后重新构建六个 JAR；Fabric 1.21.1 与 NeoForge 1.21.1 专用服务器分别显示 `chunkloadingblock 1.0.1` 并 `Done`。1.0.1 未改变任何玩法代码。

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
