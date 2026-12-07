package org.zxyume.danmaku.extra.client;

import org.zxyume.danmaku.DanmakuSpellMod;

import io.redspace.ironsspellbooks.render.SpellBookCurioRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.zxyume.danmaku.extra.CoreContent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = Bus.MOD
)
public final class CuriosBootstrap {
    private CuriosBootstrap() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent fMLClientSetupEvent) {
        if (CoreContent.DANMAKU_GRIMOIRE != null) {
            CuriosRendererRegistry.register(CoreContent.DANMAKU_GRIMOIRE, SpellBookCurioRenderer::new);
        }
    }
}
