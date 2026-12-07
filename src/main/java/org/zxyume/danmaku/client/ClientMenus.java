package org.zxyume.danmaku.client;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.zxyume.danmaku.menu.ModMenus;

@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = Bus.MOD
)
public final class ClientMenus {
    private ClientMenus() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.KALEIDO.get(), KaleidoScreen::new));
    }
}
