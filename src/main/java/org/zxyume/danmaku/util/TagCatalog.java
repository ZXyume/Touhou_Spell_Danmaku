package org.zxyume.danmaku.util;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.zxyume.danmaku.DanmakuSpellMod;

/**
 * 本模组用到的标签。
 *
 * <p>{@link #FUSION_FOCUS} 仍然被
 * {@code CoreRegistries} 用作弹幕学派的"专注物品"标签（历史命名保持兼容）。
 */
public final class TagCatalog {
    public static final TagKey<Item> FUSION_FOCUS = ItemTags.create(DanmakuSpellMod.id("gunmu_focus"));

    private TagCatalog() {
    }
}
