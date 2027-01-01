<div align="center">

<img src="assets/icon.png" width="96" height="96" alt="WTHIT 图标" />

# WTHIT for Mindustry

**这到底是什么？** —— 指向哪里，就告诉你那是什么。

把 Minecraft 模组 [WTHIT](https://github.com/badasintended/wthit) 移植到
[Mindustry（像素工厂）](https://mindustrygame.github.io/) v160.5：看向（或点按）任意建筑、单位、矿物，
立即弹出高亮信息框。

[![Release](https://img.shields.io/badge/release-v1.0.0-2ea44f)](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)
[![Game](https://img.shields.io/badge/Mindustry-v160.5%2B-4a7dff)](https://github.com/Anuken/Mindustry/releases)
[![Platform](https://img.shields.io/badge/%E7%94%B5%E8%84%91%20%2B%20%E6%89%8B%E6%9C%BA-ff9f1a)](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)
[![License](https://img.shields.io/badge/license-CC%20BY--NC--SA%204.0-lightgrey)](LICENSE)
[![Languages](https://img.shields.io/badge/i18n-EN%20%7C%20%E7%AE%80%E4%B8%AD%20%7C%20%E7%B9%A1%E4%B8%AD-blue)](README.md)

[English](README.md) | **简体中文**

> **下载：** 可安装的 JAR 只在 **[Releases 发布页](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)** ——
> 本仓库只包含源代码、文档、截图和演示视频。

</div>

---

## 🎬 演示

▶️ **[观看完整演示视频（2:10）](docs/WTHIT-demo.mp4)** —— 在 Mindustry v160.5 中实机录制。

![WTHIT 标题卡](docs/images/hero-title.jpg)

| 单位工厂 —— 生产、电力与存量 | 矿物 —— 可否手挖、硬度与最低钻头 |
| :---: | :---: |
| ![单位工厂信息框](docs/images/screenshot-factory.jpg) | ![矿物信息框](docs/images/screenshot-ore.jpg) |

| 机械钻头 —— 实时速率与效率，信息框已拖到右侧 | 设置 —— 拖动定位 + 实时预览 |
| :---: | :---: |
| ![钻头信息框](docs/images/screenshot-drill.jpg) | ![设置拖动位置](docs/images/screenshot-settings.jpg) |

---

## ✨ 功能

- **指向即知** —— 电脑鼠标悬停 / 手机点按、按住或屏幕中心，查看任意建筑、单位、矿物与地板。
- **一个 JAR 通用** —— 桌面 + Android 通用包（内含 `classes.dex`）。
- **三语支持** —— 英文、简体中文、繁体中文，游戏内可切换。
- **4 套主题** —— WTHIT 原版（`#100010` / `#5000FF → #28007F` / `#A0A0A0`）、深色、Mindustry 风，另支持自定义 HEX 颜色。
- **全面可调** —— 缩放、透明度、拖动定位、高亮与射程圈、10 个信息模块、调试模式（可复制调试报告）。
- **纯客户端** —— `hidden: true`，服务器无需安装，联机安全。

## ⬇️ 下载与安装

1. 从 [Releases 发布页](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0) 下载 **`WTHIT-Mindustry-1.0.0.jar`**。
2. 游戏内：**模组 → 导入模组 → 导入文件** → 选择 JAR → 重启游戏。
   *（也可直接把 JAR 放进数据目录的 `mods/` 文件夹。）*
3. **Android 手机端**步骤相同。iOS 版游戏不支持 Java 模组，无法使用。

- 需要游戏版本 **160.5 或更高**（`minGameVersion: 160.5`）。
- 纯客户端界面模组，联机时服务器无需安装。

## 🎮 操作

| 操作 | 电脑 | 手机 |
| --- | --- | --- |
| 查看目标 | 鼠标指向 | 点按目标（可改为屏幕中心 / 按住） |
| 详细信息 | 按住 `I` | 点按信息框 |
| 开关显示 | `O` | 设置中关闭 |

按键可在 **设置 → 控制** 中修改。

## ⚙️ 设置与调试

**设置 → WTHIT 信息显示**：实时预览、4 套主题（含自定义 HEX）、缩放、透明度、拖动定位、
取样方式、高亮与射程圈、10 个信息模块开关、调试模式（类型 / ID / 坐标 / 构建耗时）、复制调试报告、恢复默认。

## 📋 显示内容

- **通用** —— 生命值、护甲、超速、停用状态、建造进度与造价
- **生产** —— 进度、实时 / 理论产出、配方（缺料标红）、工作效率、热量、堆芯过热
- **物品与液体** —— 存量、容量、载荷
- **电力** —— 耗电 / 发电 / 电网收支 / 储电 / 节点连接数
- **炮塔与防御** —— 弹药、弹仓、射程圈、秒伤、射速、护盾、修复与超速投影
- **运输** —— 传送带速率与货物、分类器 / 装卸器筛选、桥与质量驱动器连接
- **逻辑** —— 处理器、内存、信息板内容
- **单位** —— 生命、护盾、指令、携带物、状态效果；单位工厂与重构厂状态
- **地形** —— 矿物：可否手动开采 ✔/✘、硬度、最低钻头；地板属性

敌方目标默认只显示基础信息（PvP 中请保持关闭）。

## 🔌 给其他模组作者

使用公开 API 注册自己的信息提供器：

```java
wthit.api.WthitApi.register(MyBuild.class, "general",
    (tip, build, accessor) -> tip.text("充能", build.charge + "%"));
```

示例见 `src/wthit/api/`（`WthitApi`、`Tooltip`、`TooltipProvider`、`Accessor`）
与 `src/wthit/plugins/` 中的内置提供器。

## 🛠️ 从源码构建

需要 JDK 17、v160.5 的 `Mindustry.jar`、Android build-tools 的 `d8.jar` 和任一 `android.jar`：

```bash
MINDUSTRY_JAR=Mindustry.jar D8_JAR=d8.jar ANDROID_JAR=android.jar ./build.sh
# -> dist/WTHIT-Mindustry-1.0.0.jar
```

`tools/` 下是演示视频的录制脚本（仅 Linux，不包含在发布 JAR 中）。
语言包可用 `python3 gen_bundles.py` 重新生成。

## 📁 项目结构

```
src/wthit/            Java 源码（入口、HUD、设置、插件、API）
assets/               mod.hjson、icon.png、bundles/（英 / 简中 / 繁中）
tools/                演示录制脚本（director 模组 + record.sh）
docs/                 演示视频 + README 截图
build.sh              桌面 + Android 通用 JAR 构建脚本
gen_bundles.py        语言包生成器（三语单一数据源）
```

> 编译好的 JAR **永远不会**提交到本仓库 —— 只作为二进制资产发布在
> [Releases 发布页](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)。

## 🧪 测试范围

- 已在官方桌面版 v160.5（Linux，软件渲染）中实际运行并录制。
- 手机端触屏逻辑是在桌面版上模拟验证的；JAR 内含 `classes.dex`，**尚未在实体 Android 设备上测试**。
- 未做联机对战测试。

## 📜 许可与署名

原作 WTHIT 由 deirn / badasintended 及贡献者创作（HWYLA、WAILA 的分支），
采用 [CC BY-NC-SA 4.0](LICENSE)：需署名、禁止商用、相同方式共享。
本移植版沿用同一许可（见 `LICENSE`）。非官方移植，与原作者及 Anuken 无关。

---

<div align="center">

为 Mindustry 社区而作 · [English README](README.md)

</div>
