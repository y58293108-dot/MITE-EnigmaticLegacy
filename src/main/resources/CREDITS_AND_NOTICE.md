# 版权归属、授权声明与修改说明 (Credits, Authorization & Modification Notice)

## 1. 权利归属与非所有权声明 (Ownership Disclaimer & Upstream Attribution)

本项目 **MITE-EnigmaticLegacy (神秘遗物：MITE 二合一重制移植版)** 为面向 **Minecraft 1.6.4 MITE (FishModLoader v3.4.2)** 的**非商业、免费开源**移植与玩法适配衍生作品。移植开发者**不主张**对原版《神秘遗物 (Enigmatic Legacy)》及《神秘遗物扩展 (Enigmatic Addons)》原有美术资源、音效资源、世界观文案与原始设计的任何所有权，原作品的一切权利均归各自原作者所有：

1. **《神秘遗物 (Enigmatic Legacy)》 v2.30.1**
   - **原作者 (Creator & Owner)**: **Aizistral**
   - **适用许可协议**: *Enigmatic Legacy License, II Edition*（原版未修改协议全文见根目录 `LICENSE.md`）
   - **原版官方发布渠道 (Official Sources)**:
     - GitHub: https://github.com/Aizistral-Studios/Enigmatic-Legacy
     - CurseForge: https://www.curseforge.com/minecraft/mc-mods/enigmatic-legacy
     - Creator Website: https://aizistral.com
   - **原版美术与第三方音频署名 (Upstream Credits Preserved from Original `mods.toml`)**:
     - 美术协力: `frdovahkick`, `SkySem`, `SoulRacer65`
     - 灵感与致敬: *Terraria*, *Minecraft Dungeons*, *Botania* (`Vazkii`)
     - 音效署名:
       - *Cartoony Clangs (hit with spade)_16bit.wav* by **Timbre** — https://freesound.org/s/91696/ — License: **CC BY-NC 4.0**
       - *Shovel Thwack 1.wav* by **snardin42** — https://freesound.org/s/73200/ — License: **CC0**

2. **《神秘遗物扩展 (Enigmatic Addons)》 v1.2.7**
   - **原作者 (Creator & Owner)**: **Auviotre**
   - **授权说明**: 本移植版中所包含的《神秘遗物扩展》相关贴图、物品命名与设定内容**已获得原作者 Auviotre 的明确授权许可**用于非商业免费分享。
   - **原版官方发布渠道 (Official Sources)**:
     - GitHub: https://github.com/Auviotre/Enigmatic-Addons
     - CurseForge: https://www.curseforge.com/minecraft/mc-mods/enigmatic-addons
     - MC百科: https://www.mcmod.cn/class/15073.html

3. **MITE 生态前置模组致谢 (MITE Prerequisite Mods — Not Bundled)**
   - 本模组不内置、不二次分发任何前置模组文件，仅在运行时通过公开接口联动：
     - **FishModLoader**: `xiaoyu233` 等社区开发者
     - **[饰品栏] Baubles (MITE)**: `limingzxc`, `Inf1nlty`
     - **[鞘翅] Elytra (MITE)**: `Inf1nlty` (https://github.com/Inf1nlty/Elytra-MITE)

## 2. 针对原作品的修改与 MITE 适配说明 (Explicit Indication of Modifications)

依据 *Enigmatic Legacy License, II Edition* 第 **IV.3 条**，现明确说明本项目对原版作品所做的全部移植与修改内容：

1. **全量净室重写 Java 代码**: 全部 53 个 Java 17 源文件（含 26 个针对 MITE 1.6.4、Baubles 与 Elytra 的 Mixin）均针对 Minecraft 1.6.4 MITE 与 FishModLoader v3.4.2 从零独立编写，未使用 1.20.1 Forge 代码。
2. **资源格式与 UI 适配**:
   - 将原版方块/物品纹理、音效与中英文语言键值转换为 1.6.4 MITE 资源目录结构，并将《壮丽鞘翅》《混沌之傲》翼面纹理解析重排为 MITE Elytra `64×32` 3D 翅膀贴图规格；
   - 基于 MITE 版 Baubles 面板风格绘制无缝向下延伸圆角边框与 16×16 像素剪影槽位图集（`baubles_extension.png`），扩展出独立**术石栏位（默认 1 个）**、**卷轴栏位（默认 1 个，虚无之书永久 +1，佩戴建筑师的青睐 +1，上限 3 个）**、**额外戒指栏（天体果实永久 +1）**与**额外护符栏（佩戴锻造者的宝石/无暇锻造之石互斥 +1）**。
3. **MITE 专属数值与机制调整**:
   - 移除不适配 1.6.4 MITE 的 4 个非完整立方体方块（维度锚、永恒蛋糕、大灯笼、菌光体灯笼）及 3 件物品（噬咒之书、魔法石英权杖、寂灭之决），现包含 3 个完整方块与 136 件物品；
   - **古旧书袋**：改为右键开启 9 格持久化魔法书袋容器，内部存放指定典籍/指南时置于背包或末影箱内即可获得被动效果；
   - **虚伪审判**：作为七咒被动典籍，生效时使所受伤害与造成伤害均转化为无视护甲的真实伤害；
   - **禁忌之果 & 不洁圣杯**：吃下禁忌之果后饥饿值永不下降、一切生命恢复效果降低 50%；仅在同时佩戴七咒之戒（或救赎之戒）且已吃下禁忌之果时饮用不洁圣杯才获得正面增益；
   - **9 颗术石与末影之屠**：完整保留 9 颗术石的原版正负面双刃剑词条，海洋意志适配 MITE 水体推进物理，末影之屠攻击命中封锁末影人瞬移 20 秒；
   - **精美戒指 & 饕餮之锅 & 邪恶精髓 & 配方适配**：精美戒指佩戴 +1 幸运并令僵尸猪人中立；手持饕餮之锅附加饥饿 II；邪恶精髓仅由击杀凋灵掉落；灵魂粉、兽友指南（改用马铃薯）、古旧书袋及壮丽鞘翅配方均已适配 MITE 1.6.4 物品体系。

## 3. 开源与再分发许可条款 (Open-Source & Non-Commercial Copyleft Terms)

- 本项目遵循 **Enigmatic Legacy License, II Edition**（见 `LICENSE.md`）公开全部源代码，仅限**非商业用途**免费分发，严禁将本模组用于任何收费下载、付费整合包售卖、广告短链牟利或商业变现。
- 任何复制、修改、整合或基于本项目继续开发的衍生作品，必须同样保持**非商业免费**、**明确标注原作者 Aizistral 与 Auviotre 归属**、**注明所做修改**，并按相同条款**公开完整源代码**。
