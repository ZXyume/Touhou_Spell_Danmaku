package org.zxyume.danmaku.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.zxyume.danmaku.capabilities.AmmoCores;
import org.zxyume.danmaku.capabilities.VolleyCore;

/**
 * 手持万花币 Ctrl+右键 打开：两个槽分别是主炮 / 子机，直接拖放即可装卸。
 *
 * <p>这里保存的是<b>手持的那枚币的真实 ItemStack</b>（不是拷贝）：
 * 每次槽位变动都立刻把 {@code DanmakuAmmo} 写回这枚币自己的 NBT，
 * 所以每枚万花币的装弹数据互相独立，关界面也不会丢。</p>
 */
public class KaleidoMenu extends AbstractContainerMenu {
    public static final int MAIN = 0;
    public static final int OPTION = 1;

    private final ItemStack coin;
    private final VolleyCore core;
    private final KaleidoAmmoContainer container;

    public KaleidoMenu(int id, Inventory inventory, ItemStack coin) {
        super(ModMenus.KALEIDO.get(), id);
        this.coin = coin == null ? ItemStack.EMPTY : coin;
        this.core = AmmoCores.read(this.coin);
        this.container = new KaleidoAmmoContainer(this.core, this::persist);
        this.addSlot(new KaleidoAmmoSlot(this.container, MAIN, 38, 34));
        this.addSlot(new KaleidoAmmoSlot(this.container, OPTION, 122, 34));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    private void persist() {
        if (!this.coin.isEmpty()) {
            AmmoCores.write(this.coin, this.core);
        }
    }

    public boolean stillValid(Player player) {
        return true;
    }

    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public void removed(Player player) {
        super.removed(player);
        this.persist();
    }

    public ItemStack coin() {
        return this.coin;
    }


    public static class KaleidoAmmoContainer implements Container {
        private final VolleyCore core;
        private final Runnable onChanged;
   
        public KaleidoAmmoContainer(VolleyCore core, Runnable onChanged) {
            this.core = core;
            this.onChanged = onChanged;
        }
   
        public int getContainerSize() {
            return 2;
        }
   
        public boolean isEmpty() {
            return this.core.getStackInSlot(0).isEmpty() && this.core.getStackInSlot(1).isEmpty();
        }
   
        public ItemStack getItem(int slot) {
            return this.core.getStackInSlot(slot);
        }
   
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = this.core.getStackInSlot(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack out = stack.split(amount);
            this.core.setStackInSlot(slot, stack);
            this.onChanged.run();
            return out;
        }
   
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = this.core.getStackInSlot(slot);
            this.core.setStackInSlot(slot, ItemStack.EMPTY);
            this.onChanged.run();
            return stack;
        }
   
        public void setItem(int slot, ItemStack stack) {
            this.core.setStackInSlot(slot, stack);
            this.onChanged.run();
        }
   
        public void setChanged() {
            this.onChanged.run();
        }
   
        public boolean stillValid(Player player) {
            return true;
        }
   
        public void clearContent() {
            this.core.setStackInSlot(0, ItemStack.EMPTY);
            this.core.setStackInSlot(1, ItemStack.EMPTY);
            this.onChanged.run();
        }
    }
}
