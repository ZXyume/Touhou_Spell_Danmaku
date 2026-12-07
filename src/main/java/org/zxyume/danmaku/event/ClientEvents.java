package org.zxyume.danmaku.event;

import org.zxyume.danmaku.DanmakuSpellMod;

import dev.xkmc.youkaishomecoming.content.item.danmaku.DanmakuItem;
import dev.xkmc.youkaishomecoming.content.item.danmaku.LaserItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.capabilities.VolleyCore;
import org.zxyume.danmaku.util.AmmoStats;

/**
 * 弹种物品提示：只显示弹速与耗蓝。
 *
 * <p>耗蓝统一为"弹种自身伤害值"（长激光固定 40）。
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = Bus.FORGE
)
public class ClientEvents {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof DanmakuItem danmakuItem) {
            List<Component> tooltip = event.getToolTip();
            AmmoStats cat = AmmoStats.fromBullet(danmakuItem.type);
            tooltip.add(Component.translatable("ui.touhou_spell_danmaku.speed_mod").append(": " + String.format("%.1fx", cat.speedMod)).withStyle(ChatFormatting.BLUE));
            tooltip.add(manaLine(VolleyCore.bulletCost(stack, 1.0)));
        }

        if (stack.getItem() instanceof LaserItem laserItem) {
            List<Component> tooltip = event.getToolTip();
            AmmoStats cat = AmmoStats.fromLaser(laserItem.type);
            tooltip.add(Component.translatable("ui.touhou_spell_danmaku.speed_mod").append(": " + String.format("%.1fx", cat.speedMod)).withStyle(ChatFormatting.BLUE));
            tooltip.add(manaLine(VolleyCore.bulletCost(stack, 1.0)));
        }
    }

    private static Component manaLine(double cost) {
        return Component.translatable("ui.touhou_spell_danmaku.mana_cost")
            .append(": ")
            .append(org.zxyume.danmaku.extra.PowerMath.format(cost))
            .withStyle(ChatFormatting.BLUE);
    }
}
