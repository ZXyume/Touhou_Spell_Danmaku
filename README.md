# touhou_spell_danmaku (Gradle / Forge MDK)

[TS] 东方法术：弹幕 — Minecraft 1.20.1 / Forge 47.4.28 / Java 17。

源码使用**官方映射**（Mojang official），构建时由 ForgeGradle 自动重混淆为生产环境（SRG）jar。

## 构建

```bash
# Windows
gradlew.bat build
# Linux/macOS
./gradlew build
```

产物：`build/libs/touhou_spell_danmaku-1.0.0.jar`（已reobf，可直接放入`mods`）。

首次构建需要联网下载Forge/MCP映射；之后可用`--offline`。
Gradle版本由wrapper固定（8.8），无需本机安装Gradle。

## 依赖

编译依赖放在 `libs/`（生产jar，构建时经`fg.deobf`重映射）：

| 文件 | 用途 |
|---|---|
| `irons_spellbooks-1.20.1-3.16.3.jar` | 提供法术框架 |
| `youkaishomecoming-2.8.0-cardpower.jar` | 提供弹幕实体（整合包魔改版） |
| `curios-forge-5.14.1+1.20.1.jar` | 提供饰品栏 |
| `geckolib-forge-1.20.1-4.8.4.jar` | 渲染巫女套模型 |
| `touhoulittlemaid-1.5.3-forge+mc1.20.1.jar` | 提供P 点 |
| `bettercombat-forge-1.9.0+1.20.1.jar` | 仅联动 |
| `l2library` / `l2serial` / `l2damagetracker` / `l2harvester` / `l2modularblock` / `Registrate` / `mixinextras` / `TerraBlender` | YHC内置的jarjar嵌套库 |

## 运行

```bash
gradlew.bat runClient
```

需要`libs/`里的依赖齐全，否则`runClient`启动会缺模组。

## 许可

PolyForm Noncommercial 1.0.0，见`LICENSE`。
## 法术

| 法术 | id | 说明 |
|---|---|---|
| 火力全开 | `full_firepower` | 唯一增益法术：切换状态，子机数量/主炮伤害按轮盘等级；对应状态效果图标不变 |
| 释放符卡 | `cast_spell_card` | 释放符卡槽中的符卡 |