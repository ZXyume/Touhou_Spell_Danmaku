# 东方法术：弹幕（Touhou Spell: Danmaku）1.0.1

## 内容

### 万花币（法杖）
- 右键发射弹幕；Ctrl+右键打开弹幕配置面板；
- 三段攻击动画与音效（使用Better Combat的数据文件，未安装时退化为普通攻击）；
- 法力恢复+30%；
- 物品提示显示主炮 / 子机的弹种与伤害，以及Ctrl操作提示。

### 弹幕学派与法术
- 自定义学派 `touhou_spell_danmaku:danmaku`，带有属性「弹幕强度」；
- **火力全开**：增加子机数量与主炮伤害；
- **释放符卡**：配合符卡饰品槽使用。

### 装备与饰品
- **弹幕手册**：3个固定法术槽，不可扩容；
- **巫女装备**：提供弹幕强度、最大法力与法力恢复；
- **弹幕升级球**：`irons_spellbooks`升级球的一种（弹幕），可合成、作用于装备；
- **额外饰品槽**（Curios）。

## 运行依赖

| Mod | 版本 |
|---|---|
| Forge | 47.x（Minecraft1.20.1） |
| Iron's Spells 'n Spellbooks | 1.20.1-3.16.x |
| Youkais' Homecoming（妖怪们的归家） | ≥2.8.0 |
| Curios API | ≥5.14.0 |
| GeckoLib | ≥4.8.4 |
| Touhou Little Maid（车万女仆） | ≥1.5.0 |
| Better Combat（可选） | ≥1.9.0 |

## 构建

见仓库根目录 `build.ps1`（对已安装的 Forge 运行时使用`javac`+`jar`编译打包）。

## 许可

PolyForm Noncommercial 1.0.0，详见 `LICENSE`（以英文正文为准）。
