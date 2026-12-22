# MITE-EnigmaticLegacy (神秘遗物：MITE 1.6.4 二合一开源移植版)

> **版权与授权声明 (Copyright & Authorization Notice)**
> - 本项目为 **Minecraft 1.6.4 MITE (FishModLoader v3.4.2)** 平台的**非官方、非商业、免费开源**重制移植与魔改版本。移植者不拥有原版作品的知识产权：
>   - **《神秘遗物 (Enigmatic Legacy)》** 原作者为 **Aizistral**（[GitHub 官方仓库](https://github.com/Aizistral-Studios/Enigmatic-Legacy) / [CurseForge 官方主页](https://www.curseforge.com/minecraft/mc-mods/enigmatic-legacy)），本项目依据 **Enigmatic Legacy License, II Edition**（原版未修改全文见 [`LICENSE.md`](./LICENSE.md)）开源发布。
>   - **《神秘遗物扩展 (Enigmatic Addons)》** 原作者为 **Auviotre**（[GitHub 官方仓库](https://github.com/Auviotre/Enigmatic-Addons) / [MC百科主页](https://www.mcmod.cn/class/15073.html)），本项目所含附属贴图与设定内容**已获得原作者 Auviotre 授权许可**。
> - 严禁将本模组用于任何商业售卖、付费下载或广告短链变现；任何基于本项目的修改或衍生分发均须遵守 [`LICENSE.md`](./LICENSE.md) 与 [`CREDITS_AND_NOTICE.md`](./CREDITS_AND_NOTICE.md) 中的同名开源与署名条款。

## 运行环境与必需前置

- **游戏与加载器**: Minecraft `1.6.4-MITE` + `FishModLoader >= 3.4.2`（需搭配 `锈铁核心 Rusted Iron Core`）
- **必需前置模组**（请放入 `mods/` 目录，本仓库及发布包不内置前置 JAR）：
  1. `[饰品栏] Baubles >= 1.1.3`（作者：`limingzxc`, `Inf1nlty`）
  2. `[鞘翅] Elytra >= 1.0.1`（作者：`Inf1nlty`）

## 核心特性与 MITE 版改动清单

1. **无缝扩展 18 槽饰品栏 UI**：在原 12 格 Baubles 基础上无缝向下延伸原生圆角面板与像素剪影槽位——独立**术石栏（1 格）**、独立**卷轴栏（默认 1 格，右键使用虚无之书永久 +1，佩戴建筑师的青睐 +1，上限 3 格）**、**额外戒指栏（食用天体果实永久 +1）**、**额外护符栏（佩戴锻造者的宝石或无暇锻造之石互斥 +1）**。
2. **七咒与救赎完整体系**：出生获赠七咒之戒，完整实装七重诅咒、七重祝福与 99.5% 七咒洗礼进度判定，支持神圣之石升华救赎之戒、邪恶之石近岩浆焚戒，所有遗物饰品严格遵循原版同种唯一佩戴与互斥规则。
3. **古旧书袋与典籍被动体系**：右键开启 9 格持久化魔法书袋，可存入《启示之证》《虚伪审判》《无止之言》《倒转之启》《恩惠之典》《血腥狩猎手册》《野猎指南》《兽友指南》《生灵颂词》并在背包/末影箱中直接生效；其中《虚伪审判》将受到与造成的伤害全部转化为真实伤害。
4. **九大术石双刃剑与末影之屠**：完整实装失落引擎、忘却冰晶、复苏之叶、虚空珍珠、星云之眼、天使之祝、海洋意志（适配 MITE 水下高速推进）、烈焰之核、魔像之心的全部主动技（默认 `N` 键）、被动增益与原版负面代价；《末影之屠》命中末影人封锁其瞬移 20 秒。
5. **禁忌之果、不洁圣杯与鞘翅联动**：食用禁忌之果永久免疫饥饿下降但生命恢复减半，与七咒/救赎共鸣后饮用不洁圣杯方可获得狂暴正面增益；《壮丽鞘翅》与《混沌之傲》完美接入 MITE `[鞘翅]Elytra` 真实滑翔物理与背部 3D 翅膀渲染（支持背饰槽与胸甲槽）。
6. **精简与本地化适配**：移除不适配 1.6.4 的 4 个异形方块与 3 件物品，保留 3 个完整方块（以太矿石、以太块、星尘块）与 136 件完整汉化及紫金 Lore 提示词物品，全部配方与凋灵专属掉落（邪恶精髓）均已适配 MITE 生存流程。

## 目录结构与编译说明

- `LICENSE.md` — 原版未修改 *Enigmatic Legacy License, II Edition* 协议全文
- `CREDITS_AND_NOTICE.md` — 完整版权归属、Auviotre 授权声明、第三方音效署名与改动明细
- `src/main/java/org/moddedmite/enigmatic/` — 全部 53 个 Java 17 源代码文件（含 26 个 Mixin）
- `src/main/resources/` — `fml.mod.json`、`enigmaticlegacy.mixins.json` 及全部贴图、音效与语言资源

使用 JDK 17 将 `1.6.4-MITE.jar`、`FishModLoader-v3.4.2.jar`、`[饰品栏]Baubles-1.1.3.jar`、`[鞘翅]Elytra-v1.0.1.jar` 与客户端 LWJGL 加入编译类路径（`-cp`），即可编译 `src/main/java` 并与 `src/main/resources`、`LICENSE.md`、`CREDITS_AND_NOTICE.md` 一起打包为模组 JAR。
