# 区块加载方块 / Chunk Loading Block

<p align="center"><img src="assets/icon.png" alt="区块加载方块模组肖像" width="230"></p>

> **原创声明**：本模组的代码、玩法设计与文档由 **deng-bo-tao** 原创编写；方块材质由用户提供并用于本模组。未复制其他模组的代码。详见 [ORIGINALITY.md](ORIGINALITY.md)。

**版本：1.0.1** · **mod id：`chunkloadingblock`** · 作者：deng-bo-tao · 许可：MIT

GitHub：[deng-bo-tao/ChunkLoadingBlock](https://github.com/deng-bo-tao/ChunkLoadingBlock) · Release：[v1.0.1](https://github.com/deng-bo-tao/ChunkLoadingBlock/releases/tag/v1.0.1)

一个泥土属性、石头音效的方块：右键设置以它为中心的圆形区块常加载范围；默认半径 0（不加载）；挖掉方块会释放它加载的区块。用一份泥土即可合成一个。

## 支持矩阵

| Minecraft | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.21.1 | `chunkloadingblock-fabric-1.21.1-1.0.1.jar` | `chunkloadingblock-forge-1.21.1-1.0.1.jar` | `chunkloadingblock-neoforge-1.21.1-1.0.1.jar` |
| 1.20.1 | `chunkloadingblock-fabric-1.20.1-1.0.1.jar` | `chunkloadingblock-forge-1.20.1-1.0.1.jar` | `chunkloadingblock-neoforge-1.20.1-1.0.1.jar` |

- **Fabric** 需要安装 Fabric API；1.21.1 测试使用 `0.116.19+1.21.1`，1.20.1 测试使用 `0.92.0+1.20.1`（模组只使用 Fabric API 的命令注册回调）。
- **1.20.1 的 Forge 与 NeoForge 文件是同一份二进制**：Forge 47.4.0 与 NeoForge 47.1.x 都使用 `net.minecraftforge.*` API，本模组同时提供两种模组构造器，因此两边的 JAR 字节相同，任选一个即可。1.21.1 的 Forge 与 NeoForge 分开构建。
- 将对应 JAR 放进实例的 `mods` 文件夹并重启游戏。1.21.1 的 Fabric / NeoForge 版本已复制到相应的本地实例；1.20.1 没有本地实例，仅提供文件。

## 功能

- **方块属性**：直接复制原版泥土的全部方块属性（硬度、爆炸抗性、工具/掉落规则、地图颜色、音效以外的其他属性等），只把音效改为石头（`SoundType.STONE`）。
- **合成**：工作台无序配方，消耗 **1 个泥土**，产出 **1 个区块加载方块**。
- **掉落**：方块战利品表掉落自身（受爆炸存活条件保护）。
- **右键配置**：客户端右键方块打开“区块加载配置”界面；只有一个数值输入框（加载半径），点击保存后发送到服务器生效。输入范围 **0–32**，默认为 **0**。
- **圆形常加载**：半径单位为**区块**；以方块精确位置 `(x+0.5, z+0.5)` 为圆心，以 `半径 × 16` 为半径（方块单位）画圆；**区块中心**落在圆内（含边界）的区块会被常加载。半径 0 不加载任何区块。
  - 由于按区块中心判定，边缘是阶梯状的圆形，不是正方形。
  - 例：方块放在 `(0, 100, 0)`、半径 2 时，测试中共加载 12 个区块：`[0,-2] [-1,-2] [0,-1] [1,-1] [-2,-1] [-1,-1] [0,0] [1,0] [-2,0] [-1,0] [0,1] [-1,1]`。
  - 半径越大加载越多（近似 `πr²` 个区块）；半径 32 会加载大量区块，请根据服务器性能谨慎设置。
- **挖掉即释放**：方块被破坏（生存挖掘、创造破坏、爆炸等导致方块实际移除）时，把它从加载记录中删除并重新计算本维度仍需要的区块；仍被其他区块加载方块需要的重叠区块会保留。
- **重叠与持久化**：多个加载方块可以重叠，按并集强制加载；记录保存在世界目录的 `data/chunkloadingblock.json`，原版的强制加载数据由游戏保存，服务器重启后自动恢复。首次使用时会读取已有的强制加载区块，将当前记录所需的区块认作本模组的区块，其余保留为外部基线。
- **未加入创造模式物品栏**：请用泥土合成，或在创造模式使用 `/give @s chunkloadingblock:chunk_loading_block`。
- **模组肖像 / 图标**：用户提供的肖像已裁边缩放为 512×512 的 [assets/icon.png](assets/icon.png)，接入 Fabric `icon`、Forge / NeoForge `logoFile` 以及 README；原图保存在 [assets/portrait.png](assets/portrait.png)。

## 配置界面与内部命令

右键方块会打开一个小界面（标题“区块加载配置”），包含：

- 加载半径输入框（区块数，0–32）
- “保存并关闭”和“取消”按钮
- 方块坐标与提示文字

实现方式：服务端注册内部命令 `/chunkloadingblock set <x> <y> <z> <radius>`，界面保存时由客户端发送该命令；服务端校验坐标处确实是本模组的方块，把半径写入方块状态并更新常加载记录。该命令不要求 OP 权限，因为它是界面保存的实现方式，并且只能修改已存在的区块加载方块；普通玩家无法通过它修改其他方块或获取物品。

方块状态中的 `radius` 属性（0–32）会自动同步到客户端，所以重新打开界面会显示当前半径。

## 从源码构建

需要 JDK 21；1.20.1 Forge 的 ForgeGradle 构建另需 JDK 17（测试用 BellSoft JDK 17.0.13）。Gradle 8.14。

```powershell
# Fabric 1.21.1
cd platforms/fabric-1.21.1
gradle build

# Fabric 1.20.1
cd platforms/fabric-1.20.1
gradle build

# Forge 1.21.1（ForgeGradle 6，Forge 52.0.53，运行时官方 Mojang 映射）
cd platforms/forge-1.21.1
gradle build

# Forge 1.20.1（ForgeGradle 6，Forge 47.4.0；用 JDK 17 启动 Gradle，编译目标 Java 17）
$env:JAVA_HOME = 'E:\mc\_jdk\jdk-17.0.13'
cd platforms/forge-1.20.1
gradle build

# NeoForge 1.21.1（直接 javac + 打包，JDK 21）
cd ../..
python tools/build_neoforge.py 1.21.1

# 1.20.1 NeoForge 与 Forge 共用一个二进制
Copy-Item release/chunkloadingblock-forge-1.20.1-1.0.1.jar release/chunkloadingblock-neoforge-1.20.1-1.0.1.jar
```

NeoForge 1.20.1 不需要单独工程：Forge 1.20.1 的 SRG 重混淆 JAR 同时兼容 NeoForge 47.1.x；已用 NeoForge 47.1.106 专用服务器启动并验证命令/区块加载。

## 测试状态

- 六个 JAR 均已构建。
- 1.0.1（加入肖像图标并部署 GitHub）重新构建全部六个 JAR；Fabric 1.21.1 与 NeoForge 1.21.1 的 1.0.1 专用服启动烟测通过。
- 专用服务器命令测试通过：Fabric 1.21.1、Fabric 1.20.1、NeoForge 1.21.1、以及 1.20.1 Forge JAR 在 NeoForge 47.1.106 上。测试步骤包括放置方块、设置半径 2、`/forceload query` 验证 12 个区块、移除方块、验证只剩事先 `/forceload` 的基线区块。
- Fabric 1.21.1 还验证了**停服重启后 12 个常加载区块保留**、移除方块后释放。
- 数据包（配方、战利品表、模型、语言文件）加载无报错；Fabric 1.21.1 上用 `/loot spawn ... loot chunkloadingblock:blocks/chunk_loading_block` 实测掉落 1 个“Chunk Loading Block”；配方尚未在客户端里手动合成验证。
- 配置界面通过编译，并通过 1.20.1/1.21.1 客户端 `MultiPlayerGameMode` 字节码确认客户端右键会调用 `use` / `useWithoutItem`；未做自动化实机点击截图。
- 1.21.1 Forge JAR 已用 ForgeGradle 6.0 + Forge 52.0.53 编译成功；其专用服启动烟测在本次自动化中因资源下载耗时未完成（见测试记录）。1.20.1 Forge JAR 已在兼容的 NeoForge 47.1.106 上运行；实际 Forge 47.4.0 的独立启动未单独验证，但 JAR 同时提供 Forge 47.4 要求的 `FMLJavaModLoadingContext` 构造器。

详细记录见 [docs/TEST_RECORD.md](docs/TEST_RECORD.md)。

## 已知限制

- 半径上限为 32 区块（防止输入异常巨大数值）；超出的值在界面中被拒绝，命令参数范围同样限制在 0–32。
- 圆形按区块中心判定，边界有阶梯感；如果你希望“按方块圆周相交”或“半径单位为方块”，需要另行调整规则。
- 强制加载通过原版 `ServerLevel#setChunkForced` 与 `getForcedChunks` 管理，没有 Mixin；与其他方式（`/forceload`、其他模组的区块加载器）在**同一区块**上叠加时，所有权可能互相影响。建议不要把本模组与同一区域的 `/forceload` 混用。其余已加载的原版强制区块会作为外部基线保留。
- 移除本模组前，请先挖掉所有区块加载方块，以免遗留原版强制加载区块。
- 方块材质用户提供，已缩放为 64×64 的 `assets/chunkloadingblock/textures/block/chunk_loading_block.png`。

## 许可

MIT License，见 [LICENSE](LICENSE)。方块材质来自用户提供；其余代码与文档由 deng-bo-tao 原创。
