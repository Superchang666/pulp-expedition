# Pulp Expedition

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![libGDX](https://img.shields.io/badge/engine-libGDX-red.svg)](https://libgdx.com/)

**Open-source** Pathway-inspired 2D tactics / expedition game.  
开源的 Pathway 风格 2D 小队战术 / 远征游戏，欢迎一起完善。

[简体中文说明](README.zh-CN.md)

| | |
|--|--|
| Engine | [libGDX](https://libgdx.com/) (Java 17) |
| Targets | Steam / Desktop first, Android next, iOS later |
| License | [MIT](LICENSE) |
| Languages | **English / 简体中文** in-game (toggle on main menu) |
| Status | Playable early build — camp, random route, fights, extract |

Inspired by [Pathway](https://store.steampowered.com/app/546430/Pathway/) (Robotality). This is an independent fan-inspired project, not affiliated with Robotality or Chucklefish.

## Screenshots / 截图

Early P0 prototype (placeholder shapes — real pixel art welcome):

| Menu | Combat |
|------|--------|
| ![Main menu](docs/screenshots/01-menu.png) | ![Combat skirmish](docs/screenshots/02-combat.png) |

| Expedition map | Camp |
|----------------|------|
| ![Desert expedition nodes](docs/screenshots/04-expedition.png) | ![Camp](docs/screenshots/05-camp.png) |

![Move range highlight](docs/screenshots/03-move-range.png)

More shots live in [`docs/screenshots/`](docs/screenshots/).

Honest gap vs Pathway: [`docs/vs-pathway.md`](docs/vs-pathway.md).

## Play (desktop)

```bash
git clone https://github.com/Superchang666/pulp-expedition.git
cd pulp-expedition
./gradlew :lwjgl3:run
```

**Loop:** Enter Camp → Depart → spend fuel on a random desert route → events / fights → Extract to bank gold. Fail or quit and the pouch is lost. Buy medkits (12g) and recruit Otto (36g) between runs. Wounds carry for the whole run; red fights must be won (Esc retreats, click the node to retry).

**Combat:** select blue unit → tile to move / enemy to shoot → `Space` end turn · `E` end unit · `Esc` retreat

**Language:** on the main menu, click **English** or **中文**. Choice is saved.

![Chinese menu](docs/screenshots/menu-zh.png)

### Add another language

1. Copy `assets/i18n/messages.properties` → `messages_<locale>.properties`
2. Add an entry in `GameLanguages`
3. Add a menu button (see `MenuScreen`)

## Contributing / 参与贡献

We want this to be a community project. Help with code, design, art, balance, docs, or translations.

社区协作欢迎：代码、玩法、美术、数值、文档、翻译都可以。

1. Read **[CONTRIBUTING.md](CONTRIBUTING.md)**
2. Check the roadmap: **[docs/pathway-libgdx-plan.md](docs/pathway-libgdx-plan.md)**
3. Open an [Issue](https://github.com/Superchang666/pulp-expedition/issues) or PR

Good first areas: combat HUD, Tiled maps, expedition node graph, event JSON, Android polish.

## Platforms

| Target | Module | Status |
|--------|--------|--------|
| Steam / Desktop | `lwjgl3` | Active |
| Android | `android` | Scaffolded (needs Android SDK) |
| iOS | — | Later |

## Project layout

```
core/      shared game logic
lwjgl3/   desktop / Steam launcher
android/  Android launcher
assets/   shared assets
docs/     design notes & roadmap
```

## License

- Game code & original assets in this repo: **MIT** (`LICENSE`)
- libGDX and other dependencies keep their own licenses (Apache 2.0 for libGDX)
- Pathway is a trademark of its respective owners; we do not claim ownership of their IP

## Community

- Issues: bugs & ideas
- PRs: focused changes against `main`
- Be kind — see [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
