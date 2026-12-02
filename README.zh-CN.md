# 纸浆远征（Pulp Expedition）

[English README](README.md)

开源的 Pathway 风格 2D 小队战术 / 远征游戏，欢迎一起完善。

| | |
|--|--|
| 引擎 | [libGDX](https://libgdx.com/)（Java 17） |
| 目标平台 | Steam / 桌面优先，其次 Android，iOS 后期 |
| 许可证 | [MIT](LICENSE) |
| 语言 | 游戏内支持 **中文 / English**（主菜单可切换） |

## 截图

见 [README.md](README.md#screenshots--截图) 与 [`docs/screenshots/`](docs/screenshots/)。

## 运行（桌面）

```bash
git clone https://github.com/Superchang666/pulp-expedition.git
cd pulp-expedition
./gradlew :lwjgl3:run
```

主菜单可点 **中文 / English** 切换界面语言；选择会记住。

**当前可玩：** 进入营地 → 出发 → 随机路线耗油前进 → 事件 / 战斗 → 撤离才存钱。失败则行囊作废。营地可买医疗包、招募奥托。  
和 Pathway 的差距见 [`docs/vs-pathway.md`](docs/vs-pathway.md)。

## 多语言说明

- 文案：`assets/i18n/messages.properties`（英文）、`messages_zh_CN.properties`（简体中文）
- 字体：`assets/fonts/WenQuanYiMicroHei.ttf`（FreeType，中英混排）
- 新增语言：复制 properties，在 `GameLanguages` 增加枚举，并在主菜单加按钮即可

## 贡献

请阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 与路线图 [docs/pathway-libgdx-plan.md](docs/pathway-libgdx-plan.md)。
