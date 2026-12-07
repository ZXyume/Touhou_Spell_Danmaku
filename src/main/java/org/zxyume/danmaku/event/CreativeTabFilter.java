package org.zxyume.danmaku.event;

import org.zxyume.danmaku.DanmakuSpellMod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

/**
 * 从 ISS 的「法术卷轴」创造标签里剔除弹幕法术的卷轴。
 *
 * <p>ISS 会给每个 enabled 法术生成一条卷轴条目（{@code ISpellContainer.createScrollContainer}），
 * 不看 {@code allowCrafting()}；本模组的法术在卷轴撰写台上已经不可撰写，
 * 这里把创造模式里的条目也一并去掉，避免出现“弹幕法术卷轴”。
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.MOD
)
public final class CreativeTabFilter {
    private static final ResourceLocation ISS_SCROLL_TAB = new ResourceLocation("irons_spellbooks", "spellbook_scrolls");
    private static final String OWN_NAMESPACE = "touhou_spell_danmaku:";

    private CreativeTabFilter() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        if (!ISS_SCROLL_TAB.equals(event.getTabKey().location())) {
            return;
        }

        List<ItemStack> unwanted = new ArrayList<>();
        for (Map.Entry<ItemStack, ?> entry : event.getEntries()) {
            if (isOwnScroll(entry.getKey())) {
                unwanted.add(entry.getKey());
            }
        }
        for (ItemStack stack : unwanted) {
            event.getEntries().remove(stack);
        }
    }

    private static boolean isOwnScroll(ItemStack stack) {
        if (stack.getTag() == null) {
            return false;
        }
        return stack.getTag().toString().contains(OWN_NAMESPACE);
    }
}
