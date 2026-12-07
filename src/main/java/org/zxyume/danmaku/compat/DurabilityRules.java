package org.zxyume.danmaku.compat;

import net.minecraft.world.item.Item.Properties;

public final class DurabilityRules {
    private DurabilityRules() {
    }

    public static Properties armor(Properties properties) {
        return properties.durability(225);
    }

    public static Properties axe(Properties properties) {
        return properties.durability(750);
    }
}
