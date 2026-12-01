# 构建说明（Forge 1.20.1）

## 环境要求

| 项 | 值 | 说明 |
|---|---|---|
| Java | **JDK 17** | 必须；默认 `java` 为 8 时需显式设置 `JAVA_HOME` |
| Gradle | 8.8 | 已随 wrapper 提供，无需单独安装 |
| Minecraft | 1.20.1 | 见 `gradle.properties` |
| Forge | 47.4.0 | 见 `gradle.properties` |
| Mappings | Parchment 2023.09.03-1.20.1 | 见 `gradle.properties` |

## 命令行构建

```bash
# Linux / macOS
./gradlew build

# Windows
gradlew.bat build
```

产物：`build/libs/CozyHomeCE-<version>.jar`（jar 基名由 `mod_archive_name` 控制，mod id 仍为 `cozyhome`）

首次构建需要联网下载 Forge/Minecraft 依赖；之后依赖缓存在
`~/.gradle/caches/forge_gradle/`，可离线构建。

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

## IntelliJ IDEA

1. `File → Open` 选择仓库根目录（以 Gradle 项目导入）
2. `Project Structure` 中把 SDK 设为 JDK 17，Language level 设为 17
3. ForgeGradle 会自动生成 `runClient` / `runServer` / `runData` 运行配置

## 工程约定

- `gradle.properties` 中的 `mod_id`、`mod_version`、`mod_license`、`mod_credits` 等
  会被 `src/main/resources/META-INF/mods.toml` 和 `pack.mcmeta` 的占位符替换，
  改元数据只需改 `gradle.properties`。
- 手写资源放在 `src/main/resources`，数据生成产物放在 `src/generated/resources`，
  两者都会打进 jar。
- `build.gradle` 中配置了阿里云 Maven 镜像以加速国内下载；在海外网络下可自行移除。
- 访问转换文件为 `src/main/resources/META-INF/accesstransformer.cfg`，会随 jar 一起打包。

## 常见问题

1. **`Unsupported class file major version`** —— `JAVA_HOME` 未指向 JDK 17。
2. **依赖下载卡住** —— 检查网络或换用镜像；已缓存过依赖时可用 `--offline`。
3. **找不到资源 / 注册名不一致** —— 确认 mod id 统一为 `cozyhome`，与主类
   `CozyHomeMod.MOD_ID` 一致。
