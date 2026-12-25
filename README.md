# MITE-EnigmaticLegacy (神秘遗物：MITE 1.6.4 二合一开源移植版 v1.2.14)

> **版权与授权声明 (Copyright & Authorization Notice)**
> - 本项目为 **Minecraft 1.6.4 MITE (FishModLoader v3.4.2+)** 平台的**非官方、非商业、免费开源**重制移植与魔改版本。移植者不拥有原版作品的知识产权：
>   - **《神秘遗物 (Enigmatic Legacy)》** 原作者为 **Aizistral**（[GitHub 官方仓库](https://github.com/Aizistral-Studios/Enigmatic-Legacy) / [CurseForge 官方主页](https://www.curseforge.com/minecraft/mc-mods/enigmatic-legacy)），本项目依据 **Enigmatic Legacy License, II Edition**（原版未修改全文见 [`LICENSE.md`](./LICENSE.md)）开源发布。
>   - **《神秘遗物扩展 (Enigmatic Addons)》** 原作者为 **Auviotre**（[GitHub 官方仓库](https://github.com/Auviotre/Enigmatic-Addons) / [MC百科主页](https://www.mcmod.cn/class/15073.html)），本项目所含附属贴图与设定内容**已获得原作者 Auviotre 授权许可**。
> - 严禁将本模组用于任何商业售卖、付费下载或广告短链变现；任何基于本项目的修改或衍生分发均须遵守 [`LICENSE.md`](./LICENSE.md) 与 [`CREDITS_AND_NOTICE.md`](./CREDITS_AND_NOTICE.md) 中的同名开源与署名条款。

## 运行环境与前置说明

- **游戏与加载器**: Minecraft `1.6.4-MITE` + `FishModLoader >= 3.4.2`（搭配 `锈铁核心 Rusted Iron Core`）
- **必需前置模组**（请放入 `mods/` 目录）：
  1. `[饰品栏] Baubles >= 1.1.3`（作者：`limingzxc`, `Inf1nlty`）
  2. `[鞘翅] Elytra >= 1.0.1`（作者：`Inf1nlty`）
- **已验证深度软兼容模组**（可选安装，未安装时本模组亦可 100% 独立运行）：
  - `[匠魂] tconstruct-mite` & `tconstruct-mite-emi`（全面放行以太套装、三种鞘翅及全部遗物神兵的工作台合成与 EMI 索引/配方树/一键填充）
  - `[黄昏重生] mite-itf-reborn`（自动联动乌鲁金属配方并强化黄昏重生新 Boss 巫妖阶段战与专属掉落）
  - `EMI`（内置原生 `EmiPluginEnigmatic` 全配方、战利品与特殊转化索引支持）

## 核心特性与 MITE 版改动清单

1. **无缝扩展 18 槽饰品栏 UI**：在原 12 格 Baubles 基础上无缝向下延伸原生圆角面板与像素剪影槽位——独立**术石栏（1 格）**、独立**卷轴栏（默认 1 格，上限 3 格）**、**额外戒指栏（食用天体果实永久 +1）**、**额外护符栏（佩戴锻造者的宝石或无暇锻造之石互斥 +1）**。
2. **七咒与救赎完整体系**：出生获赠七咒之戒与《启示之证》（+4 伤害 / 1600 耐久过渡秘火书册，残卷自动锁耐久不碎裂），完整实装七重诅咒、七重祝福与 99.5% 七咒洗礼进度判定，支持神圣之石升华救赎之戒、邪恶之石近岩浆焚戒。
3. **古旧书袋与典籍被动体系**：右键开启 9 格持久化魔法书袋，存入各类秘典与指南即可在背包中直接生效。
4. **九大术石、神兵遗物与鞘翅滑翔**：完整实装九大术石主动技（默认 `N` 键）与被动双刃剑机制；《壮丽鞘翅》与《混沌之傲》原生接入 `[鞘翅]Elytra` 滑翔物理与 3D 翅膀渲染。
5. **纯正 MITE 硬核堆叠与全生存获取**：全部 141 件方块/物品（3 个方块 + 138 件物品）严格遵循 MITE 1.6.4 硬核堆叠上限（`1` / `4` / `8` / `16` / `32`，无 64 堆叠违和项），所有配方、地牢战利品与首领掉落均完整闭环。

## 仓库目录结构与编译说明

- `LICENSE.md` — 原版未修改 *Enigmatic Legacy License, II Edition* 协议全文
- `CREDITS_AND_NOTICE.md` — 完整版权归属、Auviotre 授权声明、音效署名与改动明细
- `src/main/java/org/moddedmite/enigmatic/` — 全部 87 个 Java 17 源代码文件（含 51 个 Mixin）
- `compile_stubs/` — 仅用于离线编译期引用的轻量接口桩（共 22 个 `.java`，**严禁打包进最终模组 JAR**）
- `src/main/resources/` — `fml.mod.json`、`enigmaticlegacy.mixins.json` 及全部贴图、76 个单声道音效与语言资源
- `release/MITE-EnigmaticLegacy-1.2.14-FML3.4.2.jar` — 预编译可直接放入 `mods/` 使用的模组构建成品

使用 JDK 17 先将 `compile_stubs/` 编译至独立临时目录，再将其与 `1.6.4-MITE.jar`、`FishModLoader-v3.4.2.jar`、`[饰品栏]Baubles-1.1.3.jar`、`[鞘翅]Elytra-v1.0.1.jar` 加入 `-cp` 编译 `src/main/java/`，最后仅将模组编译产物与 `src/main/resources/` 打包即可生成纯净无桩泄漏的模组 JAR。
