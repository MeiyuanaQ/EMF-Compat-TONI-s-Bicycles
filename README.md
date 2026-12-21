> [中文版本介绍见页面底部](#中文版本)。

# EMF Compat: TONI's Bicycles

Allows **TONI's Bicycles** riding poses to work correctly with animated **EMF player models**.

This is a small client-side compatibility mod. While a player is riding a bicycle, it preserves the head, body, arm, and leg riding poses calculated by TONI's Bicycles, preventing them from being overridden by player animations from EMF resource packs.

This mod only handles player model animation compatibility. **It does not add bicycles, items, or recipes, and it does not change the bicycles' own functionality.**

## Features

- Keeps the player's riding pose correct while riding a bicycle.
- Works with resource packs that animate EMF player models—no need to disable player animations.
- Uses **EMF Compat: Core** to merge riding poses after resource-pack animations.
- Restores normal animations after the player dismounts.
- Can be toggled through the unified EMF Compat: Core configuration screen.
- Client-side only; servers do not need to install this compatibility mod.

## Currently Supported Versions

| Component | Version |
| --- | --- |
| Minecraft | Java Edition 1.21.1 |
| Mod loader | NeoForge 21.1.234 or newer |
| TONI's Bicycles | 1.0.10 or newer |
| Entity Model Features | 3.3.2 or newer |
| EMF Compat: Core | 2.4.0 or newer |

## Required Dependencies

Before installing this mod, make sure you have installed:

- [TONI's Bicycles](https://www.curseforge.com/minecraft/mc-mods/tonis-bicycles)
- [Entity Model Features (EMF)](https://www.curseforge.com/minecraft/mc-mods/entity-model-features)
- [EMF Compat: Core](https://www.curseforge.com/minecraft/mc-mods/emf-compat-core)

**EMF Compat: Core is a required dependency.** It provides the pose capture, merging, and unified configuration features used by this mod. This mod cannot work correctly without it.

## Usage

1. Install the dependencies listed above and this mod.
2. Enter the game and ride a bicycle from TONI's Bicycles.
3. The player model will display the correct riding pose while retaining the EMF resource-pack animations.

To disable the compatibility feature, go to:

**Mods → EMF Compat: Core → Config → Bicycles_anim → EMF compatibility**

When disabled, EMF player animations will override the bicycle riding poses again.

## Special Thanks

### stradat

Special thanks to **[stradat](https://www.curseforge.com/members/stradat/projects)** for creating the **EMF Compat** series and providing **[EMF Compat: Core](https://www.curseforge.com/minecraft/mc-mods/emf-compat-core)** as a compatibility framework.

This mod uses **EMF Compat: Core** as a required dependency. **Its icon and parts of this description are inspired by and adapted from stradat's EMF Compat series.** Their clear design, implementation ideas, and compatibility framework provided important inspiration and the foundation for this mod.

### Toni_Carter

Special thanks to **[Toni_Carter](https://www.curseforge.com/members/toni_carter/projects)** for creating **[TONI's Bicycles](https://www.curseforge.com/minecraft/mc-mods/tonis-bicycles)**.

This enjoyable bicycle mod is the reason this compatibility mod exists. Thank you for creating its varied bicycles, riding animations, and related gameplay content.

## Development

This mod was developed with assistance from **Kimi K3.1 Pro** and **Qwen4-Max**, including the compatibility logic, tests, and project content.

---

# 中文版本

## EMF Compat: TONI's Bicycles

让 **TONI's Bicycles** 的骑乘姿势能够正确配合带动画的 **EMF 玩家模型**。

这是一个小型客户端兼容模组。当玩家骑自行车时，它会保留 TONI's Bicycles 计算的头部、身体、手臂和腿部骑乘姿势，避免这些姿势被 EMF 资源包的玩家动画覆盖。

本模组只处理玩家模型动画兼容，**不会添加新的自行车、物品或配方，也不会修改自行车本身的功能**。

### 功能

- 骑自行车时保持正确的玩家骑乘姿势。
- 兼容使用 EMF 玩家动画的资源包，无需关闭玩家动画。
- 通过 **EMF Compat: Core** 在资源包动画之后合并骑乘姿势。
- 离开自行车后恢复正常动画。
- 支持通过 EMF Compat: Core 的统一配置界面开关兼容功能。
- 仅在客户端生效，服务端无需安装本兼容模组。

### 当前支持版本

| 项目 | 版本 |
| --- | --- |
| Minecraft | Java Edition 1.21.1 |
| 模组加载器 | NeoForge 21.1.234 或更高版本 |
| TONI's Bicycles | 1.0.10 或更高版本 |
| Entity Model Features | 3.3.2 或更高版本 |
| EMF Compat: Core | 2.4.0 或更高版本 |

### 必需前置

安装本模组前，请确保已安装：

- [TONI's Bicycles](https://www.curseforge.com/minecraft/mc-mods/tonis-bicycles)
- [Entity Model Features（EMF）](https://www.curseforge.com/minecraft/mc-mods/entity-model-features)
- [EMF Compat: Core](https://www.curseforge.com/minecraft/mc-mods/emf-compat-core)

其中，**EMF Compat: Core 是必需前置**。它提供本模组使用的姿势保存、合并与统一配置功能；缺少该前置时，本模组无法正常工作。

### 使用方法

1. 安装上述前置模组与本模组。
2. 进入游戏并骑上 TONI's Bicycles 中的自行车。
3. 玩家模型会在保留 EMF 资源包动画的同时，正确显示骑乘姿势。

如需关闭兼容功能，可进入：

**模组列表 → EMF Compat: Core → 配置 → Bicycles_anim → EMF compatibility**

关闭后，EMF 玩家动画将重新覆盖自行车的骑乘姿势。

### 特别鸣谢

#### stradat

特别感谢 **[stradat](https://www.curseforge.com/members/stradat/projects)** 创作 **EMF Compat** 系列模组，并提供 **[EMF Compat: Core](https://www.curseforge.com/minecraft/mc-mods/emf-compat-core)** 作为兼容框架。

本模组使用 **EMF Compat: Core** 作为必需前置；**模组图标与部分介绍内容借鉴了 stradat 的 EMF Compat 系列模组**。感谢其清晰的设计、实现思路与兼容框架，为本模组提供了重要参考和基础支持。

#### Toni_Carter

特别感谢 **[Toni_Carter](https://www.curseforge.com/members/toni_carter/projects)** 带来 **[TONI's Bicycles](https://www.curseforge.com/minecraft/mc-mods/tonis-bicycles)**。

这个富有乐趣的自行车模组是本兼容模组存在的基础。感谢作者制作了丰富的自行车、骑乘动作与相关游戏内容。

### 开发说明

本模组使用 **Kimi K3.1 Pro** 和 **Qwen4-Max** 辅助完成，包括兼容逻辑的实现、测试及项目内容整理。
