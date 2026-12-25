# 区块加载方块 / Chunk Loading Block

<p align="center"><img src="assets/icon.png" alt="区块加载方块模组肖像" width="230"></p>

> **原创声明**：本模组的代码、玩法设计与文档由 **deng-bo-tao** 原创编写；方块材质与模组肖像由 Git 作者 **deng-bo-tao** 提供并用于本模组。未复制其他模组的代码。详见 [ORIGINALITY.md](ORIGINALITY.md)。

**版本：1.1.1** · **mod id：`chunkloadingblock`** · 作者：deng-bo-tao · 许可：MIT

GitHub：[deng-bo-tao/ChunkLoadingBlock](https://github.com/deng-bo-tao/ChunkLoadingBlock) · Release：[v1.1.1](https://github.com/deng-bo-tao/ChunkLoadingBlock/releases/tag/v1.1.1)

一个泥土属性、石头音效的方块：右键设置以它为中心的圆形区块常加载范围；默认半径 0（不加载）；挖掉方块会释放它加载的区块。用一份泥土即可合成一个。

## 支持矩阵

| Minecraft | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.21.1 | `chunkloadingblock-fabric-1.21.1-1.1.1.jar` | `chunkloadingblock-forge-1.21.1-1.1.1.jar` | `chunkloadingblock-neoforge-1.21.1-1.1.1.jar` |
| 1.20.1 | `chunkloadingblock-fabric-1.20.1-1.1.1.jar` | `chunkloadingblock-forge-1.20.1-1.1.1.jar` | `chunkloadingblock-neoforge-1.20.1-1.1.1.jar` |

- **Fabric** 需要 Fabric API；1.21.1 测试使用 `0.116.19+1.21.1`，1.20.1 测试使用 `0.92.0+1.20.1`。本模组使用 Fabric API 的命令注册回调与“建筑方块”创造标签页回调。
- **1.20.1 的 Forge 与 NeoForge 文件是同一份二进制**：Forge 47.4.0 与 NeoForge 47.1.x 都使用 `net.minecraftforge.*` API，本模组同时提供两种模组构造器，因此两边的 JAR 字节相同，任选一个即可。1.21.1 的 Forge 与 NeoForge 分开构建。
- 将对应 JAR 放入实例的 `mods` 文件夹并重启游戏；Fabric 版本还需安装 Fabric API。**各平台实际完成到哪一步的验证，请看下方“测试状态”**。
- 1.21.1 Forge JAR 已编译，但本次自动化没有完成 Forge 专用服启动验证；1.20.1 Forge/NeoForge JAR 是在 NeoForge 47.1.106 上运行的，没有单独启动实际 Forge 47.4.0 服务器。

## 功能

- **方块属性**：继承原版泥土的基础方块属性（硬度、爆炸抗性、地图颜色、工具/掉落规则等）；1.20.1 使用 `Properties.copy`，1.21.1 使用 `ofFullCopy`，随后只把音效改为石头（`SoundType.STONE`）。
- **合成**：工作台无序配方，消耗 **1 个泥土**，产出 **1 个区块加载方块**。
- **掉落**：方块战利品表掉落自身（受爆炸存活条件保护）。
- **右键配置**：客户端右键方块打开“区块加载配置”界面；只有一个数值输入框（加载半径），点击保存后发送到服务器生效。输入范围 **0–32**，默认为 **0**。
- **圆形常加载**：半径单位为**区块**；以方块精确位置 `(x+0.5, z+0.5)` 为圆心，以 `半径 × 16` 为半径（方块单位）画圆；**区块中心**落在圆内（含边界）的区块会被常加载。半径 0 不加载任何区块。
  - 由于按区块中心判定，边缘是阶梯状的圆形，不是正方形。
  - 例：方块放在 `(0, 100, 0)`、半径 2 时，测试中共加载 12 个区块：`[0,-2] [-1,-2] [0,-1] [1,-1] [-2,-1] [-1,-1] [0,0] [1,0] [-2,0] [-1,0] [0,1] [-1,1]`。
  - 半径越大加载越多（近似 `πr²` 个区块）；半径 32 会加载大量区块，请根据服务器性能谨慎设置。
- **挖掉即释放**：方块被破坏（实际移除）时，把它从加载记录中删除并重新计算本维度仍需要的区块；仍被其他区块加载方块需要的重叠区块会保留。**卸载是取消强制加载**：方块周围仍在玩家模拟/渲染范围内的区块本来就会继续加载，这是正常现象；请用 `/forceload query` 或走到足够远后再确认。
- **玩家存在模拟（自然刷怪）**：从 1.1.1 起，每个已设置半径的加载方块都会在**方块中心位置**作为一个虚拟假玩家（不生成真实的假玩家实体）。自然刷怪沿用原版距离规则：刷怪点距假玩家位置 **超过 24 格且不超过对应生物类别的消失距离（通常为 128 格）** 才会自然刷怪；超过 128 格的加载区块不会因假玩家而刷怪。模拟生物在假玩家附近的消失/不消失计时也按原版距离（32 格内重置、32–128 格可随机消失、超过 128 格消失）与原版全局上限、生物群系、光照、难度和概率一起工作。**服务器同一维度至少需要一名在线玩家**，原版自然刷怪计数和最近玩家检查才会通过；无人在线时不保证自然刷怪。村庄、幻翼等依赖真实玩家状态的机制不在模拟范围内。
- **重叠与持久化**：多个加载方块可以重叠，按并集强制加载；记录保存在世界目录的 `data/chunkloadingblock.json`，正常停服重启后恢复。首次使用时会读取已有的强制加载区块：当前记录所需的区块算作本模组的区块，其余作为外部基线保留。**外部基线只在当前服务器运行期间保留**；重启后，与 `/forceload` 等外部来源重叠的区块可能被归入本模组，并在挖掉方块时一并释放。建议不要把本模组与同一区域的 `/forceload` 混用。
- **创造模式物品栏 / 配方书**：方块已加入原版“建筑方块”创造标签页，创造模式搜索“区块加载方块”即可找到；生存模式获得泥土后，配方解锁进度会让配方书显示该配方。也可以用 `/give @s chunkloadingblock:chunk_loading_block` 直接获取。
- **模组肖像 / 图标**：Git 作者 **deng-bo-tao** 提供的肖像已裁边缩放为 512×512 的 [assets/icon.png](assets/icon.png)，接入 Fabric `icon`、Forge / NeoForge `logoFile` 以及 README；原图保存在 [assets/portrait.png](assets/portrait.png)。

## 配置界面与内部命令

右键方块会打开一个小界面（标题“区块加载配置”），包含：

- 加载半径输入框（区块数，0–32）
- “保存并关闭”和“取消”按钮
- 方块坐标与提示文字

实现方式：服务端注册内部命令 `/chunkloadingblock set <x> <y> <z> <radius>`，界面保存时由客户端发送该命令；服务端校验坐标处确实是本模组的方块，把半径写入方块状态并更新常加载记录。该命令不要求 OP 权限，因为它是界面保存的实现方式，并且只能修改已存在的区块加载方块；普通玩家无法通过它修改其他方块或获取物品。

方块状态中的 `radius` 属性（0–32）会自动同步到客户端，所以重新打开界面会显示当前半径。

## 从源码构建

需要 JDK 21；1.20.1 Forge 的 ForgeGradle 构建需要 JDK 17 来运行 Gradle；Gradle 8.14 或项目自带 wrapper。构建脚本的 `JAVA_HOME` 请指向你机器上的对应 JDK。

```powershell
# Fabric 1.21.1 / 1.20.1
cd platforms/fabric-1.21.1
.\gradlew.bat build
cd ../fabric-1.20.1
.\gradlew.bat build

# Forge 1.21.1（ForgeGradle 6，Forge 52.0.53，运行时官方 Mojang 映射）
cd ../forge-1.21.1
.\gradlew.bat build

# Forge 1.20.1（ForgeGradle 6，Forge 47.4.0；用 JDK 17 运行 Gradle，编译目标 Java 17）
$env:JAVA_HOME = '<你的 JDK 17 目录>'
cd ../forge-1.20.1
.\gradlew.bat build

# NeoForge 1.21.1（本地离线 javac + 打包，JDK 21）
cd ../..
python tools/build_neoforge.py 1.21.1

# 1.20.1 NeoForge 与 Forge 共用一个二进制
Copy-Item release/chunkloadingblock-forge-1.20.1-1.1.1.jar release/chunkloadingblock-neoforge-1.20.1-1.1.1.jar
```

NeoForge 1.20.1 不需要单独工程：Forge 1.20.1 的 SRG 重混淆 JAR 同时兼容 NeoForge 47.1.x；已用 NeoForge 47.1.106 专用服务器启动并验证命令/区块加载。

`tools/build_neoforge.py` 是为本地环境编写的离线构建脚本，默认路径指向本机（`E:\mc\...`），可通过环境变量调整；它不是通用一键构建。非本地环境通常使用 IDE/NeoForge 开发环境编译同样的源码。

## 测试状态

- **1.1.1**：修正玩家存在模拟：虚拟假玩家固定在**加载方块中心**，只影响原版 24–128 格距离规则内的自然刷怪与对应消失判定，而不是把整个加载圆都当成玩家附近。六个 JAR 重新构建；Fabric 1.21.1、NeoForge 1.21.1、NeoForge 47.1.106（1.20.1 Forge/NeoForge 共用 JAR）Mixin 加载/服务器启动通过。**自然刷怪的实机验证未完成**：自动测试环境没有可用的在线测试玩家，无法触发原版自然刷怪；需要至少一名同维度在线玩家才能验证。
- **1.1.0**：首次加入玩家存在模拟 Mixin（1.1.1 修正了位置和距离规则）。
- **1.0.3**：统一素材来源署名为 Git 作者 deng-bo-tao；只改文档/版本号，玩法代码与 1.0.2 相同。六个 JAR 已重新构建。
- **1.0.2**：六个 JAR 已重新构建。Fabric 1.21.1 与 NeoForge 1.21.1 专用服启动、进度加载与 `Done` 通过；1.20.1 Forge/NeoForge JAR（在 NeoForge 47.1.106 上）启动、进度加载与 `Done` 通过。1.0.2 的改动是创造标签页、配方书解锁进度、文档修正与版本号。
- **服务端功能测试（1.0.0 / 1.0.1 构建，区块逻辑未变）**：Fabric 1.21.1、Fabric 1.20.1、NeoForge 1.21.1、以及 1.20.1 Forge JAR 在 NeoForge 47.1.106 上通过放置方块、设置半径 2、`/forceload query` 验证 12 个区块、移除方块、验证只剩事先 `/forceload` 的基线区块。Fabric 1.21.1 还验证了停服重启后 12 个区块保留、移除方块后释放。
- **数据包**：配方、战利品表、模型、语言文件、进度加载无报错。Fabric 1.21.1 上 `/loot spawn ... loot chunkloadingblock:blocks/chunk_loading_block` 实测掉落 1 个“Chunk Loading Block”；1.21.1 加载共 1400 个 advancements，1.20.1 加载共 1272 个。配方尚未在客户端里手动合成验证。
- **配置界面**：通过编译，并通过 1.20.1/1.21.1 客户端 `MultiPlayerGameMode` 字节码确认客户端右键会调用 `use` / `useWithoutItem`；未做自动化实机点击截图。创造模式标签页与配方书的客户端显示也未做自动化点击验证。
- **Forge 1.21.1**：JAR 已用 ForgeGradle 6.0 + Forge 52.0.53 编译成功；专用服启动烟测在本次自动化中因资源下载耗时未完成（见测试记录）。**实际 Forge 47.4.0 独立服务器未单独验证**；1.20.1 的 Forge/NeoForge 共用 JAR 已验证可在 NeoForge 47.1.106 上运行，但其 Forge 47.4 构造器只经过编译验证。
- **已测试与未测试平台**：Fabric 1.21.1/1.20.1、NeoForge 1.21.1 有运行时验证；1.21.1 Forge 仅有编译验证。请在对应加载器里先备份存档测试。

详细记录见 [docs/TEST_RECORD.md](docs/TEST_RECORD.md)。

## 已知限制

- 半径上限为 32 区块；超出的值在界面中被拒绝，命令参数范围同样限制在 0–32。
- 圆形按区块中心判定，边界有阶梯感；如果你希望“按方块圆周相交”或“半径单位为方块”，需要另行调整规则。
- 强制加载通过原版 `ServerLevel#setChunkForced` 与 `getForcedChunks` 管理；1.1.0 的自然刷怪/防消失模拟使用三个 Mixin（ChunkMap、NaturalSpawner、Mob）。与 `/forceload` 等外部来源在**同一区块**上叠加时，所有权可能互相影响，且外部基线不跨重启保留。建议不要在同一区域混用。
- **玩家存在模拟的边界**：它是位于加载方块中心、只参与原版附近玩家距离判定的虚拟假玩家；需要同一维度至少一名在线玩家；不生成真实假玩家（因此村庄声望、幻翼等依赖真实玩家状态的特殊机制不在模拟范围内）。同维度无人在线时原版自然刷怪计数为 0，不会自然刷怪。
- 移除本模组前，请先挖掉所有区块加载方块，以免遗留原版强制加载区块。
- 方块材质由 Git 作者 **deng-bo-tao** 提供，已缩放为 64×64 的 `assets/chunkloadingblock/textures/block/chunk_loading_block.png`；模组肖像原图保存在 `assets/portrait.png`。

## 许可

MIT License，见 [LICENSE](LICENSE)。其余代码、玩法设计与文档由 deng-bo-tao 原创。
