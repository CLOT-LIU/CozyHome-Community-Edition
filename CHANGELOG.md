# 更新日志

[English](CHANGELOG_EN.md)

## 1.0.0 — 2026-12-06

首个社区版发布。

### Additions

* 移植 Cozy Home（Fabric 1.21.1）的全部家具内容
  * 275 个方块、283 个物品、13 种方块实体类型
  * 313 个配方、274 个战利品表，均由 `runData` 生成并随构建入包
* 四种语言：简体中文、英文、西班牙文、俄文，各 371 个键，数量完全一致
* 染缸（`dye_vat`）
  * 支持装水与岩浆，五级液面高度
  * 抽水开关、水桶灌注与舀取
* 红树灯笼（`mangrove_lantern`）
  * 可悬挂、可点亮，资源沿用上游已有模型
* 云杉吊灯

### Changes

* 完成 Forge 1.20.1 的跨加载器移植
  * 脱离 Fabric 专用的 ScreenHandler、Inventory、BlockRenderLayerMap，改为 Forge 常规工程结构
* 产物命名统一为 `CozyHomeCE-<MC 版本>-<mod 版本>.jar`
* 补齐约 20 个缺失配方
* datagen 的 HashCache 索引不再打进发布 jar

### Fixes

* 修复烟囱放置后紫黑
* 修复大木桩无掉落
* 修复水槽与浴缸无法抽水

### Notes

* 需要 Minecraft 1.20.1、Forge 47.4.0+、Java 17
* 无强制前置模组
* 许可：GPL-3.0-only（代码）/ CC0-1.0（上游素材）
