<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1233804?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-cyber-goggles)
[![Modrinth](https://img.shields.io/modrinth/dt/create-cyber-goggles?logo=modrinth&label=&suffix=%20&style=flat&color=242629&labelColor=5ca424&logoColor=1c1c1c)](https://modrinth.com/mod/create-cyber-goggles)
[![License](https://img.shields.io/github/license/ForgeStove/CreateCyberGoggles?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateCyberGoggles?tab=readme-ov-file#MIT-1-ov-file)
[![Crowdin](https://badges.crowdin.net/create-cyber-goggles/localized.svg)](https://crowdin.com/project/create-cyber-goggles)
[![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/ForgeStove/CreateCyberGoggles)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

## 概述

**Create: Cyber Goggles** 是[**机械动力**](https://modrinth.com/mod/create)的客户端附属模组，为其提供了模块化的辅助功能。

## 功能

本模组的功能都能在配置里单独开关，下面按配置的分类列出主要内容。

**护目镜**：

- 高级信息显示：显示更完整的转速、应力、流速信息
- 精确数值：显示更多小数位，最大分数位数可配置
- 隐藏静态旋转信息：只保留仍在变化的内容
- 更好的工厂仪表：允许以更多方式连接、允许任意移动工厂仪表
- 更好的商店信息：优化桌布商店的信息显示与操作
- 渲染目标方块的旋转粒子

**工具提示**：

- 对以下会显示额外的内容：
- 容器、流体容器、末影箱、工具箱、剪贴板、地图、背罐、潜水靴、扳手、控制器、列表过滤器、属性过滤器
- 包裹、置物板、桌面（桌布）、置物台、机械手、石磨、粉碎控制器、红石请求器、工厂仪表

**叠加层**：

- 物品信息叠加层：在方块上渲染物品信息，可以切换主题与颜色
- 图解视图：对整个画面做像素化、描边处理，可以配置像素缩放与线条颜色

**边框渲染**：

- 渲染模拟盒与连接线，可以配置颜色与延时渲染时长

**蓝图**：

- 3D 预览：在蓝图桌旁显示所选蓝图的可旋转、可缩放预览
- 提示框预览：按住 Alt 悬停蓝图物品时，在提示框里显示 3D 预览
- 导出渲染图：一键把蓝图渲染成 PNG（默认 1024，按住 Shift 用 2048），可配置朝向与抗锯齿倍率、渲染流体
- Sable 支持：装有 [sable](https://modrinth.com/mod/sable) 时，蓝图里的子维度（飞船）也会一并预览与渲染
- 导出命令：`/ccg schematic export <文件名> [宽度] [朝向] [抗锯齿倍率]`
- 截断过长的蓝图文件名，避免溢出滚动框

**航空学**：

- 始终显示方块质量、摩擦力
- 受力覆盖层：为跟随的物理结构显示重力、升力、阻力、悬浮力、气球升力、推进力、磁力与质心标记，附带显示质量与力大小的 HUD 面板

**杂项**：

- 扳手、锁链传动轮增强
- 机械动力风格堆叠数字、蓝图名称修复、递归扫描蓝图、无限编辑框长度
- 仓储请求与红石请求器的快捷操作、JEI 配方转移、预览过滤器、显示应力网络信息
- 一些稳定性修复（如 NBT 过长导致的崩溃）

## 版本

|   Minecraft   | Forge | Fabric/Quilt | NeoForge | Create: Cyber Goggles |           Create            |
|:-------------:|:-----:|:------------:|:--------:|:---------------------:|:---------------------------:|
| 1.21.8-26.1.2 |       |      ✅      |          |         3.0+          |      6.0+ (Create-Fly)      |
|    1.21.1     |       |              |    ✅    |         1.0+          |            6.0+             |
|    1.20.1     |  ✅   |      ✅      |    ✅    |         1.0+          | 1.x: 0.5+, 6.0+; 2.0+: 6.0+ |
| 1.18.2-1.19.2 |  ✅   |      ✅      |          |          1.x          |            0.5+             |

## 本地化

欢迎通过 [Crowdin](https://crowdin.com/project/create-cyber-goggles) 帮助将此模组翻译成更多语言！

## 鸣谢

本项目使用了部分源自以下模组的代码：

- [ShulkerBoxTooltip](https://github.com/MisterPeModder/ShulkerBoxTooltip)
- [Schematician](https://github.com/Alex-Guha/schematician)
- [O123456789](https://github.com/catboybinary/O123456789)
- [Create: Schematic Preview](https://github.com/titlo10/Create-Schematic-Preview)
- [Create: Blueprinted](https://github.com/salem-5/Create-Blueprinted)
