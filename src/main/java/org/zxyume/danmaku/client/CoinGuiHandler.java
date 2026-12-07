package org.zxyume.danmaku.client;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.extra.item.KaleidoStaffItem;
import org.zxyume.danmaku.network.NetChannel;
import org.zxyume.danmaku.network.packet.OpenKaleidoPacket;

/**
 * Ctrl + 右键：打开手里那枚万花币的装卸界面，并且**不发射弹幕**。
 *
 * <p>在 {@link InputEvent.InteractionKeyMappingTriggered} 阶段取消“使用物品”这个动作，
 * 原版就不会发送 {@code ServerboundUseItemPacket}，服务端也就不会执行齐射；
 * 随后只发一个“打开界面”的包。</p>
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = Bus.FORGE
)
public final class CoinGuiHandler {
    private CoinGuiHandler() {
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || !Screen.hasControlDown()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int hand = 0;
        ItemStack main = player.getMainHandItem();
        if (!(main.getItem() instanceof KaleidoStaffItem)) {
            if (!(player.getOffhandItem().getItem() instanceof KaleidoStaffItem)) {
                return;
            }
            hand = 1;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        NetChannel.sendToServer(new OpenKaleidoPacket(hand));
    }
}