<div align="center">

<img src="assets/icon.png" width="96" height="96" alt="WTHIT icon" />

# WTHIT for Mindustry

**What The Hell Is That?** — point at anything, and it tells you what it is.

A faithful port of the Minecraft mod [WTHIT](https://github.com/badasintended/wthit) to
[Mindustry](https://mindustrygame.github.io/) v160.5: aim at (or tap) any block, unit or ore
and a highlighted tooltip pops up with everything you need to know.

[![Release](https://img.shields.io/badge/release-v1.0.0-2ea44f)](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)
[![Game](https://img.shields.io/badge/Mindustry-v160.5%2B-4a7dff)](https://github.com/Anuken/Mindustry/releases)
[![Platform](https://img.shields.io/badge/Desktop%20%2B%20Android-ff9f1a)](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)
[![License](https://img.shields.io/badge/license-CC%20BY--NC--SA%204.0-lightgrey)](LICENSE)
[![Languages](https://img.shields.io/badge/i18n-EN%20%7C%20%E7%AE%80%E4%B8%AD%20%7C%20%E7%B9%A1%E4%B8%AD-blue)](README.zh-CN.md)

**English** | [简体中文](README.zh-CN.md)

> **Download:** the installable JAR lives in **[Releases](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0)** —
> this repository contains source code, docs, screenshots and the demo video only.

</div>

---

## 🎬 Demo

▶️ **[Watch the full demo video (2:10)](docs/WTHIT-demo.mp4)** — recorded in-game on Mindustry v160.5.

![WTHIT title card](docs/images/hero-title.jpg)

| Unit factory — production, power & storage | Ore — harvestable? hardness & minimum drill |
| :---: | :---: |
| ![Unit factory tooltip](docs/images/screenshot-factory.jpg) | ![Ore tooltip](docs/images/screenshot-ore.jpg) |

| Drill — live rate & efficiency, tooltip dragged to the right | Settings — drag-to-position with live preview |
| :---: | :---: |
| ![Drill tooltip](docs/images/screenshot-drill.jpg) | ![Settings drag position](docs/images/screenshot-settings.jpg) |

---

## ✨ Features

- **Point & know** — hover (desktop) or tap / hold / screen-center (mobile) any block, unit, ore or floor.
- **One JAR for everything** — desktop + Android universal build (`classes.dex` included).
- **Trilingual** — English, Simplified Chinese and Traditional Chinese, switchable in-game.
- **4 themes** — WTHIT Vanilla (the original `#100010` / `#5000FF → #28007F` / `#A0A0A0`), Dark, Mindustry, plus fully custom HEX colors.
- **Fully tunable** — scale, opacity, drag-to-position, highlight & range circles, 10 info modules, debug mode with copyable report.
- **Client-only** — `hidden: true`, servers never need to install it. Safe in multiplayer.

## ⬇️ Download & Install

1. Grab **`WTHIT-Mindustry-1.0.0.jar`** from [Releases](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0).
2. In-game: **Mods → Import Mod → Import File** → pick the JAR → restart the game.
   *(Or drop the JAR into the `mods/` folder of your data directory.)*
3. Same steps on **Android**. iOS does not support Java mods and cannot run it.

- Requires Mindustry **160.5 or newer** (`minGameVersion: 160.5`).
- Pure client-side UI mod — no server install needed.

## 🎮 Controls

| Action | Desktop | Mobile |
| --- | --- | --- |
| Inspect target | Mouse hover | Tap (or screen-center / hold, configurable) |
| Details | Hold `I` | Tap the tooltip |
| Toggle overlay | `O` | Settings → disable |

Keys can be remapped under **Settings → Controls**.

## ⚙️ Settings & Debugging

**Settings → WTHIT Info Display** offers a live preview, 4 themes (with custom HEX),
scale, opacity, drag positioning, targeting mode, highlight & range rings, 10 info-module
switches, debug mode (type / ID / coordinates / build time), copy-debug-report and reset-to-default.

## 📋 What It Shows

- **General** — health, armor, overdrive, disabled state, build progress & cost
- **Production** — progress, live / theoretical output, recipes (missing inputs in red), efficiency, heat, core overheat
- **Items & liquids** — storage, capacity, payloads
- **Power** — consumption, generation, grid balance, storage, node links
- **Combat** — ammo, magazine, range ring, DPS, fire rate, shields, repair & overdrive projectors
- **Logistics** — belt throughput & cargo, sorter / unloader filters, bridges & mass drivers
- **Logic** — processors, memory, message boards
- **Units** — health, shields, commands, cargo, status effects; factories & reconstructor state
- **Terrain** — ores: manually harvestable ✔/✘, hardness, minimum drill; floor attributes

Enemy targets show only basic info by default (keep it off in PvP).

## 🔌 For Mod Authors

Register your own info providers with the public API:

```java
wthit.api.WthitApi.register(MyBuild.class, "general",
    (tip, build, accessor) -> tip.text("Charge", build.charge + "%"));
```

See `src/wthit/api/` (`WthitApi`, `Tooltip`, `TooltipProvider`, `Accessor`) and the built-in
providers in `src/wthit/plugins/` for examples.

## 🛠️ Build From Source

Requires JDK 17, a v160.5 `Mindustry.jar`, Android build-tools `d8.jar` and any `android.jar`:

```bash
MINDUSTRY_JAR=Mindustry.jar D8_JAR=d8.jar ANDROID_JAR=android.jar ./build.sh
# -> dist/WTHIT-Mindustry-1.0.0.jar
```

`tools/` holds the demo-video recording scripts (Linux only; not shipped in the release JAR).
Regenerate the language bundles with `python3 gen_bundles.py`.

## 📁 Project Layout

```
src/wthit/            Java sources (mod entry, HUD, settings, plugins, API)
assets/               mod.hjson, icon.png, bundles/ (EN / zh-CN / zh-TW)
tools/                demo recording scripts (director mod + record.sh)
docs/                 demo video + README screenshots
build.sh              desktop + Android universal JAR build
gen_bundles.py        bundle generator (single source for all 3 languages)
```

> The compiled JAR is **never** committed to this repository — it is published as a
> binary asset on [Releases](https://github.com/sayed1145/wthit-mindustry/releases/tag/v1.0.0) only.

## 🧪 Testing Scope

- Verified running on official desktop v160.5 (Linux, software rendering) and recorded in-game.
- Mobile touch logic was validated by simulation on desktop; the JAR ships `classes.dex`
  but has **not yet been tested on a physical Android device**.
- Multiplayer / PvP has not been tested.

## 📜 License & Attribution

Original WTHIT by deirn / badasintended and contributors (a HWYLA / WAILA descendant),
licensed under [CC BY-NC-SA 4.0](LICENSE): attribution required, non-commercial,
share-alike. This port keeps the same license — see `LICENSE`. Unofficial port, not
affiliated with the original authors or with Anuken.

---

<div align="center">

Made with ❤️ for the Mindustry community · [简体中文说明](README.zh-CN.md)

</div>
