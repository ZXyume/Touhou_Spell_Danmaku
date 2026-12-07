package org.zxyume.danmaku.setup;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.client.StaffItemDecor;
import org.zxyume.danmaku.init.ItemRegistry;

@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.MOD,
    value = {Dist.CLIENT}
)
public class ClientBootstrap {
    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        event.register(ItemRegistry.KALEIDO_COIN.get(), new StaffItemDecor());
    }
}
