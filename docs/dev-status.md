# Pulp Expedition — 开发状态

**结论：工程已脚手架化，P0 战斗可玩；GitHub 仓库已创建并推送。**

## 代码位置

- 本地：`/agent/repos/pulp-expedition`
- GitHub：https://github.com/Superchang666/pulp-expedition
- 分支：`main`（与 `cursor/p0-combat-mvp-d286` 当前同提交）

## 已实现

- libGDX：`core`（共享逻辑）+ `lwjgl3`（Steam/桌面）+ `android`（手机，源码已就绪）
- 菜单 → 2v2 回合战：移动、射击、半/全掩体减伤、敌方 AI、胜负
- `./gradlew :lwjgl3:run` 启动桌面版
- 无 Android SDK 时自动不加载 android 模块，避免配置失败

## 平台策略

| 目标 | 状态 |
|------|------|
| Steam 桌面 | 主开发目标，JAR 可打 |
| Android | 模块已在，需本机 SDK 编 APK |
| iOS | 明确后期，暂不建模块 |

## 你需要做的

1. 本机 clone：`git clone https://github.com/Superchang666/pulp-expedition.git`
2. 本机若要编 Android：安装 SDK 34，在项目根写 `local.properties`（`sdk.dir=...`）。
3. Steam：可先注册开发者与占位 App，SDK 接入放在玩法稳定之后。
4. （可选）在 Cursor / GitHub App 设置里把本仓库加入 Cloud Agent 可访问列表，方便后续直接在仓上开 agent。

## 操作

- 桌面：点蓝方单位 → 点蓝格移动 / 点红亮敌人射击 → Space结束回合 / Esc 回菜单
- 详见仓库 `README.md` 与 `docs/pathway-libgdx-plan.md`
