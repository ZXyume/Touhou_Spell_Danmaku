package org.zxyume.danmaku.extra.item;

import org.zxyume.danmaku.DanmakuSpellMod;

import io.redspace.ironsspellbooks.item.UpgradeOrbItem;
import io.redspace.ironsspellbooks.item.armor.UpgradeOrbType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class WheelOrbItem extends UpgradeOrbItem {
    public WheelOrbItem(Properties properties, ResourceKey<UpgradeOrbType> resourceKey) {
        super(properties, resourceKey);
    }

    @Override
    public String getCreatorModId(ItemStack stack) {
        return DanmakuSpellMod.MODID;
    }
}
