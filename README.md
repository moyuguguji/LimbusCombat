# Limbus Combat

[中文](#中文简介) | [English](#english)

---

## 中文简介

适用于 **Minecraft 1.21.1 (NeoForge 21.1.252)** 的战斗机制模组，将《边狱公司》（Limbus Company）的**斩击 / 穿刺 / 打击**抗性、伤害计算与**混乱（Stagger）**机制引入 Minecraft。

### 主要功能
- **三系物理抗性**：引入斩击（Slash）、穿刺（Pierce）、打击（Blunt）三种伤害类型与对应抗性倍率。
- **伤害计算与混乱机制**：依据目标抗性计算实际伤害，并支持混乱值/混乱状态触发机制。
- **多模组兼容**：包含针对 `Jade`、`Neat`、`Field Guide`、`Enhanced Boss Bars`、`Lyra`、`Summoner`、`Damage Info` 等模组的集成支持。

### 构建方式
```powershell
.\gradlew.bat build
```

### 许可证与素材声明
- **源代码**：本项目原创源代码采用 [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) 协议开源，详见 [LICENSE](LICENSE)。
- **第三方游戏素材声明**：本项目为非商业粉丝向/学习向衍生作品。仓库内 `src/main/resources/assets/limbus_combat/textures/` 下的部分界面与状态效果图标（如 `gui/` 中的 `slash`、`pierce`、`blunt` 图标及 `mob_effect/` 中的相关状态图标）源自游戏《边狱公司》（*Limbus Company*），其版权归 **Project Moon** 所有，**不适用**本项目的 CC BY-NC-SA 4.0 开源协议。如权利方认为存在侵权或需要移除，请联系作者，相关素材将立即删除或替换为原创素材。

---

## English

A combat overhaul mod for **Minecraft 1.21.1 (NeoForge 21.1.252)** that brings **Limbus Company** Slash/Pierce/Blunt resistances, damage calculation, and **Stagger** mechanics to Minecraft.

### Key Features
- **Three Damage Types & Resistances**: Adds Slash, Pierce, and Blunt damage types with resistance multipliers.
- **Damage Calculation & Stagger Mechanics**: Calculates damage against target resistances and implements Stagger thresholds/states.
- **Mod Integrations**: Supports compatibility with `Jade`, `Neat`, `Field Guide`, `Enhanced Boss Bars`, `Lyra`, `Summoner`, and `Damage Info`.

### Build & Run
```powershell
.\gradlew.bat build
```

### License & Third-Party Assets Disclaimer
- **Source Code**: Original source code in this repository is licensed under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). See [LICENSE](LICENSE) for details.
- **Third-Party Game Assets**: This is a non-commercial fan project. Certain GUI and status effect icon assets under `src/main/resources/assets/limbus_combat/textures/` (including `gui/` icons for `slash`, `pierce`, `blunt`, and related `mob_effect/` icons) originate from *Limbus Company*. All rights to those assets belong to **Project Moon**, and they are **NOT** covered by the CC BY-NC-SA 4.0 license. If the copyright holder requests removal, the assets will be promptly removed or replaced with original artwork.
