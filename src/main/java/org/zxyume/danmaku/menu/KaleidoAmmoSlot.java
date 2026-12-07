package org.zxyume.danmaku.menu;

import org.zxyume.danmaku.capabilities.VolleyAmmo;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.zxyume.danmaku.capabilities.VolleyCore;

/**
 * 万花币的主炮 / 子机槽位：只接受弹幕类物品（{@code DanmakuItem} / {@code LaserItem}），
 * 其它物品（包括万花币本身、工具、杂项）一律放不进去，且每槽只放 1 个。
 */
public class KaleidoAmmoSlot extends Slot {
    public KaleidoAmmoSlot(Container container, int index, int x, int y) {
        super(container, index, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return VolleyAmmo.isAmmo(stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}