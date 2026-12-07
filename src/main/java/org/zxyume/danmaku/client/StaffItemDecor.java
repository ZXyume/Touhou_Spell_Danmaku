package org.zxyume.danmaku.client;

import dev.xkmc.youkaishomecoming.content.capability.GrazeHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;
import org.zxyume.danmaku.extra.item.KaleidoStaffItem;

/**
 * 弹幕战中被禁用时，万花币的物品格背景显示半透明红色（与 YHC 的
 * {@code DanmakuItemDeco} 完全一致的 0x7FFF0000）。
 */
public class StaffItemDecor implements IItemDecorator {
    private static final int FORBIDDEN_TINT = 0x7FFF0000;

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        if (!(stack.getItem() instanceof KaleidoStaffItem)) {
            return false;
        }

        Player player = Minecraft.getInstance().player;
        if (player == null || !GrazeHelper.forbidDanmaku(player)) {
            return false;
        }

        graphics.fill(xOffset, yOffset, xOffset + 16, yOffset + 16, FORBIDDEN_TINT);
        return true;
    }
}
