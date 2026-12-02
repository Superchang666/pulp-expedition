# Contributing / 贡献指南

Thanks for helping improve **Pulp Expedition**. PRs and issues are welcome.

感谢参与完善本项目。欢迎提 Issue 和 Pull Request。

## Quick start / 本地跑起来

```bash
git clone https://github.com/Superchang666/pulp-expedition.git
cd pulp-expedition
./gradlew :lwjgl3:run
```

Needs JDK 17+.

## Good first contributions / 适合先做的事

- Combat HUD / touch-friendly buttons（战斗 HUD、触控按钮）
- Replace procedural shapes with sprites / Tiled maps（贴图与 Tiled 地图）
- Balance numbers, more enemy AI behaviors（数值与 AI）
- Expedition map graph + event JSON（远征节点图与事件数据）
- Docs, translations, bug reports（文档、翻译、缺陷反馈）
- New UI language packs under `assets/i18n/`（新增语言包）
- New UI language packs (`assets/i18n/`)

See `docs/pathway-libgdx-plan.md` for the roadmap.

## Workflow / 流程

1. Fork the repo（或直接在分支上推送，若你有写权限）
2. Create a branch: `git checkout -b feature/your-topic`
3. Keep changes focused — one concern per PR
4. Run at least: `./gradlew :core:compileJava :lwjgl3:compileJava`
5. Open a PR against `main` with a short description of *what* and *why*

## Code notes / 代码约定

- Shared game logic lives in `core/` (desktop + Android)
- Prefer plain Java in `core` for now; keep combat rules testable without OpenGL when possible
- Do not commit `local.properties`, secrets, or large binary dumps
- Pixel art / dynamic lighting like the original Pathway is **out of scope** for early PRs — playable systems first

## License / 许可

By contributing, you agree your contributions are licensed under the MIT License (`LICENSE`).
