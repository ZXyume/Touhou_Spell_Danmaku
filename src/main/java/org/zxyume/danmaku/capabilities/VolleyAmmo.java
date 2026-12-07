package org.zxyume.danmaku.capabilities;

import dev.xkmc.youkaishomecoming.content.item.danmaku.DanmakuItem;
import dev.xkmc.youkaishomecoming.content.item.danmaku.LaserItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.zxyume.danmaku.extra.item.KaleidoStaffItem;

/**
 * 万花币的“弹幕/持币”判定（无状态纯函数）。
 *
 * <p>原先散落在 {@link VolleyCore} 里，单独抽出来后 {@code VolleyCore} 只负责发射与队列。</p>
 */
public final class VolleyAmmo {
    public static final int MAIN_SLOT = 0;
    public static final int OPTION_SLOT = 1;

    private VolleyAmmo() {
    }

    public static boolean isAmmo(ItemStack stack) {
        return stack != null && !stack.isEmpty()
            && (stack.getItem() instanceof DanmakuItem || stack.getItem() instanceof LaserItem);
    }

    public static ItemStack heldCoin(Player player) {
        if (player == null) {
            return ItemStack.EMPTY;
        }
        if (isCoin(player.getMainHandItem())) {
            return player.getMainHandItem();
        }
        if (isCoin(player.getOffhandItem())) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    private static boolean isCoin(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof KaleidoStaffItem;
    }
}