# 贡献指南

感谢你愿意为 Cozy Home: Community Edition 出一份力。

## 环境要求

| 项目 | 版本 |
|---|---|
| JDK | 21 |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.0+（编译于 21.1.249） |
| Gradle | 使用仓库自带的 `gradlew` 即可 |

## 本地构建

```bash
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

产物位于 `build/libs/`，文件名形如 `CozyHomeCE-1.21.1-1.0.0.jar`。

首次构建需要联网下载 NeoForge 与依赖，之后可离线构建（`gradlew build --offline`）。若构建卡在依赖下载，请检查网络或代理设置。

修改了注册内容、配方、战利品表或标签时，还需重新生成数据：

```bash
gradlew runData
```

生成结果写入 `src/generated/resources/`，会随构建一起入包，请一并提交。

## 提交前请自测

1. 执行 `gradlew build`，确认输出 `BUILD SUCCESSFUL`
2. 进游戏验证改动是否生效（`gradlew runClient`）
3. 新增方块/物品时，确认 blockstate、模型、贴图、语言文件、战利品表、配方齐全

## 代码约定

- 语言：Java 17，缩进 4 空格
- 注释使用中文
- 新增物品/方块请沿用现有命名风格：`snake_case` 注册 id，`SCREAMING_SNAKE_CASE` 常量
- 不要修改已有的注册 id（会导致玩家存档中的方块与物品失效）
- `neoforge.mods.toml` 与 `pack.mcmeta` 只允许 ASCII 字符（构建时按平台编码读取，中文会变成乱码）
- datagen 产物请通过 `runData` 生成，不要手工修改 `src/generated/resources/`

## 分支与发布

| 分支 | 加载器 | Minecraft |
|---|---|---|
| `1.20.1` | Forge | 1.20.1 |
| `1.21.1` | NeoForge | 1.21.1 |

- 分支按 Minecraft 版本命名，PR 请提交到对应版本分支，不要跨版本混改。
- 资源（模型、贴图、语言）在 `1.20.1` 分支维护，同步到 `1.21.1` 用 `tools/sync-assets.ps1`。
- 发布 tag 格式为 `v<MC版本>-<mod版本>`，例如 `v1.20.1-1.0.0`、`v1.21.1-1.0.0`；推送 tag 会自动构建校验并创建 Release（不附带 jar）。
- Release 标题直接使用 tag 名，加载器与 MC 版本写在正文首行，数据取自 `gradle.properties` 的 `mod_loader` / `minecraft_version`。
- tag 里已含 MC 版本，两个分支不会因同名冲突；同一分支再发版时递增 mod 版本即可。
- CI 在 `1.20.1` / `1.21.1` 分支的 push 与 PR 上执行编译验证，不上传 jar 产物。

## 提交 Pull Request

1. Fork 本仓库并从 `main` 拉出特性分支
2. 一个 PR 只做一件事，避免混入无关改动
3. PR 描述中说明：改了什么、为什么改、如何验证
4. 等待 CI 通过后再请求合并

## 报告问题

请使用 [Issue 模板](.github/ISSUE_TEMPLATE/bug_report.yml)，并附上：

- 游戏版本、Forge 版本、本模组版本
- 完整崩溃日志或 `latest.log`
- 复现步骤

## 许可

提交的代码将以 [GPL-3.0-only](LICENSE) 协议发布；沿用自上游的素材为 CC0-1.0。
