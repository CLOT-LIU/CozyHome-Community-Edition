# 构建说明（NeoForge 1.21.1）

## 环境要求

| 项 | 值 | 说明 |
|---|---|---|
| Java | **JDK 21** | 必须；默认 `java` 为其它版本时需显式设置 `JAVA_HOME` |
| Gradle | 8.14.4 | 已随 wrapper 提供，无需单独安装 |
| Minecraft | 1.21.1 | 见 `gradle.properties` |
| NeoForge | 21.1.249 | 见 `gradle.properties` |
| 构建插件 | ModDevGradle 2.0.146 | 见 `build.gradle` |
| Mappings | Parchment 2024.11.17-1.21.1 | 见 `gradle.properties` |

## 命令行构建

```bash
# Linux / macOS
./gradlew build

# Windows
gradlew.bat build
```

产物：`build/libs/CozyHomeCE-1.21.1-1.0.0.jar`（jar 基名由 `mod_archive_name` 控制，mod id 仍为 `cozyhome`）

首次构建需要联网下载 NeoForge / Minecraft 依赖；之后依赖缓存在
`~/.gradle/caches/`，`build/moddev/artifacts/` 下有已生成的合并 jar。

## 常用任务

| 命令 | 作用 |
|---|---|
| `./gradlew runClient` | 启动开发客户端 |
| `./gradlew runServer` | 启动开发专用服务端（`--nogui`） |
| `./gradlew runData` | 运行数据生成，输出到 `src/generated/resources/` |
| `./gradlew clean` | 清理构建产物 |
| `./gradlew --refresh-dependencies build` | 依赖异常时强制刷新 |

> `src/generated/resources` 已纳入版本库，日常开发无需重跑 `runData`；
> 只有改动数据生成代码后才需要执行并提交生成结果。
> 1.21 的输出目录为 `recipe` / `loot_table` / `advancement`（单数形式）。

## IntelliJ IDEA

1. `File → Open` 选择仓库根目录（以 Gradle 项目导入）
2. `Project Structure` 中把 SDK 设为 JDK 21，Language level 设为 21
3. ModDevGradle 会自动生成 `runClient` / `runServer` / `runData` 运行配置

## 工程约定

- `gradle.properties` 中的 `mod_id`、`mod_version`、`mod_license`、`mod_credits` 等
  会被 `src/main/templates/META-INF/neoforge.mods.toml` 的占位符替换，
  改元数据只需改 `gradle.properties`。
- 手写资源放在 `src/main/resources`，数据生成产物放在 `src/generated/resources`，
  两者都会打进 jar。
- 访问转换文件为 `src/main/resources/META-INF/accesstransformer.cfg`，会随 jar 一起打包。
- 代理等网络设置建议写在用户级 `~/.gradle/gradle.properties`，不要提交到仓库。

## 常见问题

1. **`Unsupported class file major version`** —— `JAVA_HOME` 未指向 JDK 21。
2. **依赖下载卡住** —— 检查网络或配置代理；已缓存过依赖时可用 `--offline`。
3. **找不到资源 / 注册名不一致** —— 确认 mod id 统一为 `cozyhome`，与主类
   `CozyHomeMod.MOD_ID` 一致。
4. **`Unable to make field ... accessible` 或 AT 未生效** —— 确认
   `accesstransformer.cfg` 中的目标名与 1.21.1 映射一致（例如 `setFlammable`）。
