# 原创声明 / Originality Statement

## 中文

**《区块加载方块》（Chunk Loading Block）** 的 Java 代码、区块加载规则、配置界面设计、数据结构与文档均由 **deng-bo-tao** 原创编写。

- 本模组没有复制、粘贴或改写其他模组的源代码。
- 方块材质由 Git 作者 **deng-bo-tao** 提供并用于本模组；已缩放为 64×64 的方块纹理。
- 模组肖像 / 图标由 Git 作者 **deng-bo-tao** 提供；已裁边缩放为 512×512 的 `assets/icon.png`，原图保存在 `assets/portrait.png`。
- 运行时使用 Minecraft 原版 API、Fabric Loader / Fabric API、Forge API、NeoForge API；1.1.0 的自然刷怪/防消失模拟使用 Mixin。没有内置第三方模组代码或库。
- 实现方式：原版 `ServerLevel#setChunkForced` / `getForcedChunks` 管理常加载区块；`data/chunkloadingblock.json` 保存每个加载方块的位置与半径；方块状态 `radius` 属性同步半径；客户端配置界面通过内部命令把新半径交给服务端。
- 许可证：MIT。

本声明与 [README.md](README.md) 顶部的原创声明、[LICENSE](LICENSE) 共同适用于本仓库全部原创内容。

## English

The Java code, chunk-loading rules, configuration-screen design, data structures, and documentation of **Chunk Loading Block** were written originally by **deng-bo-tao**.

- No source code from other mods was copied, pasted, or adapted.
- The block texture was provided by the Git author, **deng-bo-tao**, for this mod and was resized to a 64×64 block texture.
- The mod portrait / icon was provided by the Git author, **deng-bo-tao**; it was cropped and resized to a 512×512 `assets/icon.png`, with the original kept at `assets/portrait.png`.
- The mod uses Minecraft vanilla APIs, the Fabric Loader / Fabric API, Forge API, and NeoForge API; version 1.1.0 uses Mixins for natural-spawn/despawn player-presence simulation. It contains no third-party mod code or libraries.
- Implementation: vanilla `ServerLevel#setChunkForced` / `getForcedChunks` manage the loaded chunks; `data/chunkloadingblock.json` stores each loader block's position and radius; the block-state `radius` property synchronises the radius; the client configuration screen sends the new radius to the server through an internal command.
- License: MIT.

This statement, together with the originality notice at the top of [README.md](README.md) and [LICENSE](LICENSE), applies to all original content in this repository.
