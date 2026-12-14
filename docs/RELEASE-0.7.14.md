# 果糕逻辑 · Guogaology v0.7.14

本次发布汇总 v0.7.3 以来的更新，重做八个群系的地景和巨构建筑，加入可用刷怪蛋召唤的分枝海德拉，并修复菜单内物品在死亡后丢失的问题。

**升级前请备份存档。** 旧区块会保留原貌。里界与地府的地形采样和建筑选址已有变化，新旧区块交界处可能出现地形接缝或半座建筑。想看到完整的新布局，建议新建世界。

## 玩法与世界

- **分枝海德拉**有两个阶段。每次斩首都可能引发分枝复制，若下一次复制会超过 200 个头，就会触发爆炸并重置。当前仅提供创造模式刷怪蛋，生存世界不会自然生成。建议在远离建筑的地方体验。
- **八个群系**重做地形、地物、巨构轮廓及入口，调整 LHO 的空旷感和果糕地府的氛围。修复岩层侵入大厅、树根悬空和部分 Astra 屋顶开口。
- **紫菜桌高原**增加 iBLP 桌，减少竖琴。生成时为完整桌面、桌腿和演奏空间留位，减少其他地物穿插。
- **传送门**分步准备落点区块，减少等待时的卡顿。首次探索仍需等待地形生成。

## 修复与美术

- **死亡掉落**修复编辑扽西手稿、使用果糕灯塑形台或强化台时死亡丢物的问题，涵盖光标、输入槽和挖掘图案编辑页。联机需要服务端更新。此前已经丢失的物品无法自动找回。
- **工具和物品**修复范围镐耐久将尽时主方块可能没有掉落、部分装备损坏时未返还晶核，以及部分旧物品无法堆叠的问题。修正木门、椅子、树苗、树叶和部分木制品配方。
- **外观**更新方块模型、纹理、晶核图标和装备美术。移除四套胸甲手腕处的悬空面，校正归途签等物品图标和拉弓动画。
- **RRV** 修正 26.3 客户端将蛋糕、南瓜派的堆肥成功率显示为 1% 的问题。实际成功率仍为 100%，无需安装 RRV。

## 安装

按 Minecraft 版本选择 **一个** Fabric JAR，并安装匹配的 Fabric API。联机请同步更新客户端和服务端。1.21.1、1.21.11 使用 Java 21，26.2、26.3 使用 Java 25。26.2 和 26.3 已在独立客户端及服务端实测，两个 1.21.x 版本通过构建与产物校验。附件包含完整源码和 SHA-256 校验清单。

感谢 @8266 等人帮忙测试。

## English

This release brings the changes since v0.7.3 to all four Fabric builds. It reworks eight biomes and their landmarks, adds the two-phase Branching Hydra as a creative spawn egg, and updates block and item art. The Hydra explodes and resets if a split would exceed 200 heads. Try it away from builds.

**Back up your world first.** Existing chunks stay intact. Changes in terrain sampling and landmark placement can leave seams or partial structures where old and new chunks meet.

Update both the server and clients to fix item loss on death in the manuscript, lamp shaper and enhancement menus. Previously lost items cannot be recovered automatically. Other fixes cover portal stalls, mining drops, core recovery, wood and sapling behavior, floating chestplate cuffs, and the cake and pumpkin pie composting display in RRV on 26.3.

Choose one JAR for your Minecraft version and install the matching Fabric API. Use Java 21 for 1.21.1 or 1.21.11 and Java 25 for 26.2 or 26.3. We tested 26.2 and 26.3 in game on clients and dedicated servers. The 1.21.x builds passed build and package checks.
