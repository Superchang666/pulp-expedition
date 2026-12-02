# Pathway 类游戏 × libGDX 技术方案

**结论：继续用 libGDX。**  
这类「2D 俯视 / 斜俯视 + 小队回合战 + 程序化远征图 + 事件选择」正好落在 libGDX 的强项里。原作 Pathway 用的是自制引擎 + 体素/像素混合光照，那是美术管线野心，不是玩法门槛。用 libGDX 做玩法等价的游戏完全可行；不必为了「像 Pathway」去换 Unity/Godot，除非团队更想要可视化编辑器而不是代码优先。

---

## 1. Pathway 玩法画像（技术含义）

| 维度 | 特征 | 对技术的含义 |
|------|------|----------------|
| 类型 | 战术 RPG / 策略冒险（偏 FTL×印第安纳琼斯×Jagged Alliance） | 系统多：远征、事件、战斗、养成、背包并行 |
| 镜头 | 斜俯视 2D，点选操作 | `OrthographicCamera` + 世界坐标点选即可；不必真 3D 相机 |
| 战斗 | 回合制小队；每角色约 2 行动点；掩体、站位、技能 | 自写回合状态机；网格寻路 + 视线/掩体查询 |
| 探索 | 车辆在程序化远征图上移动；燃油是硬约束 | 远征层用**节点图**（不是逐格大地图）更合适 |
| 队伍 | 少量可解锁专家，技能/弱点/个性影响战斗与事件检定 | 角色数据驱动（JSON）；战斗实体与 meta 存档分离 |
| 程序化 | 每次远征重生遭遇网；事件本身多为手写文案 | 图生成 + 事件池加权抽取；内容量决定工期 |
| 美术 | 16-bit 像素 + 动态光影（体素/深度图自制管线） | **MVP 用平面像素即可**；原作光照是多年自研，勿当首期目标 |
| 平台 | 本项目目标：Steam 桌面 + Android；iOS 后期 | libGDX：`lwjgl3` + `android`；iOS 另加模块 |

核心循环：组队 → 远征图耗油探索 → 节点触发事件/战斗 → 战利品带回 meta 进度 → 失败可再开（类 roguelite）。

---

## 2. libGDX 适不适合？（诚实评估）

### 适合（留）

- **2D 渲染与输入**：`SpriteBatch`、正交相机、鼠标/触控点选成熟。
- **战斗地图**：官方 Tiled 支持（`.tmx`），层、物件、自定义属性可标掩体/出生点。
- **寻路 / AI**：`gdx-ai` 有网格 A\*、FSM、行为树；回合 AI 够用。
- **UI**：`Scene2D` + `scene2d.ui` 能做菜单、血条、行动栏、事件对话框（样式要自己 Skin）。
- **跨平台**：同一套 `core`，Desktop 先跑通，再考虑移动端。
- **成本与掌控**：开源、无分成、Java/Kotlin 代码优先，战术逻辑完全自控。
- **社区先例**：不少 libGDX 回合/网格战术原型用 Ashley + Tiled + gdx-ai。

### 缺口（要自己补）

| 缺口 | 说明 | 应对 |
|------|------|------|
| 无关卡/对话可视化编辑器 | 内容迭代比 Godot 慢 | 远征用 JSON/图编辑小工具；战斗用 Tiled；事件用表格/JSON |
| 回合战、远征、事件无现成框架 | 引擎不管玩法 | 自写 `TurnManager`、节点图、事件脚本 |
| 存档 | 只有 Preferences / 自己序列化 | JSON/Kryo + 版本号字段 |
| Scene2D UI 偏「程序员 UI」 | 不如编辑器拖拽漂亮 | Skin Composer；或 ImGui 仅作调试 |
| 像素+动态阴影 | 原作级效果需自定义管线 | **首期不做**；后期再考虑简单法线/阴影贴图 |
| 生态相对 Godot 小 | 教程与资源少一些 | 依赖官方 wiki + gdx-ai + Ashley 文档 |

**判断：** 缺口都在「内容工具与玩法框架」，不是「引擎做不了」。团队接受 Java/Kotlin、愿意用 Tiled + 数据文件做内容 → **留在 libGDX**。

---

## 3. 和备选引擎的简短对比

只比真正会影响选择的两点：

| | libGDX | Godot 4 | Unity |
|--|--------|---------|-------|
| 契合度 | 2D 战术代码优先，很合适 | 2D/TileMap/导航编辑器强，迭代快 | 功能过剩；2D 战术也能做，偏重 |
| 学习/工具 | 代码多、编辑器弱 | 编辑器友好，GDScript 快 | C# + 庞大编辑器 |
| 授权/体积 | 自由、轻 | 自由 | 安装包与政策更重 |
| 何时换 | — | 团队更想「少写胶水、多在编辑器摆关」时再考虑 | 已有 Unity 资产/外包管线时才值得 |

**最终建议：留在 libGDX。**  
用户已倾向 libGDX，且目标玩法不强制依赖可视化关卡编辑器；换引擎的收益主要是工具链舒适度，不是能力上限。若日后内容量暴涨、缺编辑器拖垮产能，再评估迁到 Godot 的战斗/远征子系统，而不是现在换。

---

## 4. 推荐项目架构（libGDX）

### 4.1 Gradle 模块

```
pathway-like/
  core/          # 全部游戏逻辑与渲染（唯一写业务的地方）
  desktop/       # LwJGL3 启动器（日常开发）
  android/       # 可选，第二阶段
  assets/        # 或放在 core/assets：图集、tmx、音频、JSON
```

语言建议：**Kotlin**（数据类、空安全）或 Java 皆可；与 libGDX / Ashley 互操作无障碍。

### 4.2 Screen 结构

```
LoadingScreen
MainMenuScreen
BarracksScreen      # 组队、装备、解锁角色（meta）
ExpeditionScreen    # 远征节点图 + 燃油 + 车辆位置
EventScreen         # 选项事件（可做成 Expedition 上的模态层）
CombatScreen        # 战术战斗（独立世界）
AftermathScreen     # 结算、带回基地的战利品
```

`Game` 子类只做 `Screen` 切换与全局服务注入（`AssetManager`、`SaveService`、`Audio`）。

### 4.3 实体方案：战斗用 Ashley，外围用普通 OOP

| 方案 | 建议 |
|------|------|
| **Ashley（推荐战斗层）** | libGDX 官方维护的 ECS；单位、子弹、渲染系统清晰；有示例可抄 |
| Artemis-odb | 也强，但文档/示例与 libGDX 绑定略弱；无特殊需求不必选 |
| 纯 OOP | **MVP 前期可以**；单位一二十个时够用。一旦技能/状态/投射物变多，再迁 Ashley |

推荐折中：

- **Meta / 远征 / 事件**：普通类 + JSON 数据（`CharacterDef`、`WeaponDef`、`EventDef`、`ExpeditionGraph`）。
- **Combat**：Ashley `PooledEngine`：`Position`、`Stats`、`ActionPoints`、`Team`、`Renderable`、`CoverBonus` 等 Component；`MovementSystem`（只播动画）、`RenderSystem`；**回合逻辑放在独立的 `CombatController` / `TurnDirector`**，不要硬塞进每个 System 里抢更新顺序。

### 4.4 地图

**两层地图，不要混成一套 tile：**

1. **远征层**：无向/有向**节点图**（地点、距离/油耗、边权重）。程序化 = 生成节点 + 边 + 从事件池挂载内容。渲染可以是手绘背景 + 图标，不必 Tiled。
2. **战斗层**：Tiled 正交地图。图层约定示例：
   - `ground` / `deco`
   - `collision`（不可走）
   - `cover_half` / `cover_full`（自定义属性）
   - Objects：`spawn_player`、`spawn_enemy`、目标点

加载：`TmxMapLoader` + `OrthogonalTiledMapRenderer`；逻辑网格与渲染格子对齐（一格 = 一 tile）。

### 4.5 寻路

- 战斗：`gdx-ai` 的 `IndexedAStarPathFinder` + 自建 `IndexedGraph`（四向或八向）。
- 代价：地形移动力、占用格（友军/敌军挡路规则按设计）。
- 攻击范围 / 掩体：格子上的查询表 + 简单视线（Bresenham），不必上完整导航网格。
- 远征：图上最短路（油耗）用普通 Dijkstra/A\* 即可。

### 4.6 战斗循环（状态机）

```
CombatStart
  → SelectUnit (我方有 AP 的单位)
  → ChooseAction (移动 | 射击 | 技能 | 待命)
  → PreviewPathOrTarget
  → ResolveAction (扣 AP、伤害、击杀、触发状态)
  → CheckEnd (胜/负/继续)
  → 若我方 AP 耗尽 → EnemyTurn (AI 对每个敌单位跑同一套动作接口)
  → RoundEnd → 下一回合
```

要点：

- 玩家与 AI **共用** `Action` 接口（`MoveAction`、`ShootAction`…），只是输入源不同。
- 表现与规则分离：规则瞬间结算，动画队列播放；便于测无战斗。
- 先做「移动 + 基础射击 + 半掩体减伤」，技能树后置。

### 4.7 资源管线

| 资源 | 工具 / 格式 |
|------|-------------|
| 精灵 | Aseprite/自由工具 → libGDX **TexturePacker** 图集 |
| 战斗地图 | **Tiled** → `.tmx` + tileset |
| 字体 | `gdx-freetype` 或预烘焙 BitmapFont |
| 角色/武器/事件 | JSON（或 CSV 导出 JSON） |
| 音频 | OGG；`AssetManager` 统一加载 |
| 存档 | `Gdx.files.local` + JSON；字段带 `saveVersion` |

`AssetManager` 按 Screen 分组加载/卸载，避免战斗与菜单常驻所有贴图。

### 4.8 核心包划分（`core` 内）

```
com.example.game
  app/           # Game、Screen 基类、DI 式服务
  meta/          # 解锁、仓库、金币、run 统计
  expedition/    # 图生成、燃油、节点状态
  event/         # 事件定义、选项、检定
  combat/
    model/       # 纯规则（可单测）
    ashley/      # Components / Systems
    ai/
    map/
  ui/            # Scene2D 控件与 Skin
  save/
  assets/
```

战斗 `model` 尽量不依赖 GDX 类型，方便单测命中率、掩体、AP。

---

## 5. 最小可玩切片（MVP）与分阶段路线

### MVP（第一个可玩版本）——只证明「战斗手感」

目标：打开游戏 → 选 2 名固定角色 → 进入一张手摆战斗图 → 击败 2 个敌人 → 胜利/失败画面。

必做：

1. Desktop 工程可运行；`CombatScreen` + 正交相机点选格子。
2. Tiled 一图：出生点、障碍、半掩体。
3. 回合：每单位 2 AP；移动（A\*）与射击（距离 + 掩体减伤）。
4. 敌方 AI：靠近或射击最近目标（极简）。
5. 胜负判定 + 返回菜单。

刻意不做：程序化远征、事件文案、体素光照、养成树、多战役、移动端、复杂动画。

### 阶段路线

| 阶段 | 交付 | 说明 |
|------|------|------|
| **P0 MVP** | 可玩战斗切片 | 见上 |
| **P1 远征骨架** | 节点图 + 燃油 + 进战斗/回营 | 3～5 节点手写图即可 |
| **P2 事件** | 选项事件 5～10 条 + 简单检定 | JSON 驱动；UI 对话框 |
| **P3 Meta** | 战利品带回、2～3 把武器、角色解锁雏形 | 存档读写 |
| **P4 程序化** | 远征图生成 + 事件池加权 | 先保证可调参，再追「像 Pathway」 |
| **P5 手感与量** | 更多兵种/技能、AI、平衡、音效 | 内容为主 |
| **P6 抛光** | Skin、教程、设置、成就；评估移动端 | 光照特效仅在有余力时做简化版 |

---

## 6. 主要风险

1. **范围膨胀**：复刻 Pathway 的光照/体素管线会吞掉整条工期。玩法先行，美术用干净像素。
2. **内容产能**：400+ 手写事件是原作量级；自己做要从「几十条高质量」长起来，并尽早定 JSON 格式。
3. **战斗手感**：掩体、命中、AI 需要反复打磨；把规则做成可单测 + 调试叠加层（显示移动范围/命中率）。
4. **UI 耗时**：Scene2D 能用但费打磨；尽早定一套 Skin，避免每屏一风格。
5. **架构摇摆**：MVP 可用 OOP；一旦上技能 Buff，尽快定 Ashley，避免大重构。
6. **存档损坏**：从第一天加 `saveVersion` 与迁移函数。

---

## 7. 目标平台：Steam + Android（iOS 后期）

已按此目标开工，工程名暂定 **Pulp Expedition**（`/agent/repos/pulp-expedition`）。

| 平台 | 做法 | 注意 |
|------|------|------|
| **Steam（Win/Linux/macOS）** | `lwjgl3` 模块；`./gradlew :lwjgl3:jar` 出可运行 JAR；正式上架再用 Construo/jpackage 打原生包，并接 Steamworks（成就/云存档，可用 steamworks4j） | 需 Steamworks SDK、AppID；上架材料（胶囊图、年龄分级、隐私政策）与代码并行准备 |
| **Android** | `android` 模块已进仓；有 `ANDROID_HOME` 或 `local.properties` 时 Gradle 才 include | 默认横屏；触控与鼠标共用点选；后续加触控按钮放大热区 |
| **iOS（后期）** | 暂不建模块；稳定后再用 Liftoff 加 iOS（RoboVM） | 需 macOS + Apple 开发者账号；Java 版本约束更紧 |

输入约定：战斗 UI 按「鼠标点选 = 触控点选」设计，避免键鼠独占操作（Space/E 可保留为桌面快捷键，手机用屏幕按钮补齐）。

---

## 8. 开发进度（已开始）

**已完成：**

1. libGDX 多模块工程：`core` + `lwjgl3` + `android`（Java 17，gdx 1.13.1）
2. P0 战斗切片可玩：12×8 网格、掩体、2v2、移动/射击、简易敌方 AI、胜负
3. **可玩远征**：营地（存钱、医疗包、招募）→ 随机分支路线 + 燃油 → 8 个事件 / 分级战斗 → 撤离才存钱；伤势跨战斗保留
4. 游戏内 English / 简体中文；`:core:playableLoopTest` 检查路线一定能走到撤离
5. 诚实对照表：`docs/vs-pathway.md`（明确不是完整 Pathway 复刻）

**本地运行：**

```bash
cd /agent/repos/pulp-expedition
./gradlew :lwjgl3:run
```

**仓库：** https://github.com/Superchang666/pulp-expedition （已推送 `main`）

**下一步：**

1. 事件 JSON 化 + 更多事件 / 简易检定
2. 营地编队与简单装备
3. 程序化远征图生成
4. Tiled 战斗图 + 基础像素美术；Scene2D HUD
5. Steam AppID / Android 本机 SDK

---

## 9. 建议的下一步（可执行）

1. ~~用 libGDX 建 `core` + `desktop`~~（已完成，模块名 `lwjgl3`）
2. ~~做 P0 战斗切片~~（已完成可玩版；美术/Tiled 仍可迭代）
3. ~~接远征节点图 + 燃油 + 事件 + 营地养成~~（随机小路线已可玩通关）
4. 并行起草三份数据 schema：`characters.json`、`weapons.json`、`events.json`
5. 原作级动态光影列为「明确非目标」，写进团队共识，防止偷范围
6. Steam：注册 AppID、准备商店页；Android：本机装 SDK 后 `assembleDebug`

---

## 参考

- Pathway（Steam / Robotality）：战术 RPG，回合小队，程序化远征，像素/体素混合自制引擎。
- libGDX Wiki：Tile maps、Scene2d、AssetManager、gdx-ai。
- Ashley：https://github.com/libgdx/ashley  
- 本方案立场：引擎选型服务「先做出可玩的 Pathway 式循环」，不是服务「像素完美阴影」。
