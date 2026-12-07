package org.zxyume.danmaku.client;

import org.zxyume.danmaku.capabilities.VolleyAmmo;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.zxyume.danmaku.capabilities.AmmoCores;
import org.zxyume.danmaku.capabilities.VolleyCore;

/**
 * 万花币的物品提示：只保留两行——“主炮：<弹种>”与“子机：<弹种>”。
 *
 * <p>弹种读的是<b>这枚币自己</b>的 NBT（{@link AmmoCores#read}），所以每枚万花币显示各自的装填情况。</p>
 */
public final class TooltipBuilder {
    private TooltipBuilder() {
    }

    public static void append(ItemStack stack, List<Component> tooltip) {
        VolleyCore core = AmmoCores.read(stack);

        tooltip.add(
            Component.translatable("ui.touhou_spell_danmaku.main_cannon")
                .append(": ")
                .append(itemName(core.getStackInSlot(VolleyAmmo.MAIN_SLOT)))
                .withStyle(ChatFormatting.YELLOW)
        );
        tooltip.add(
            Component.translatable("ui.touhou_spell_danmaku.option")
                .append(": ")
                .append(itemName(core.getStackInSlot(VolleyAmmo.OPTION_SLOT)))
                .withStyle(ChatFormatting.LIGHT_PURPLE)
        );
    }

    private static MutableComponent itemName(ItemStack stack) {
        return stack.isEmpty()
            ? Component.translatable("ui.touhou_spell_danmaku.empty").withStyle(ChatFormatting.DARK_GRAY)
            : stack.getHoverName().copy();
    }
}
