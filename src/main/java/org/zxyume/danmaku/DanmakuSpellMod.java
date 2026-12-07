package org.zxyume.danmaku;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.zxyume.danmaku.init.StatRegistry;
import org.zxyume.danmaku.init.EffectRegistry;
import org.zxyume.danmaku.init.ItemRegistry;
import org.zxyume.danmaku.init.CoreRegistries;
import org.zxyume.danmaku.init.SpellCatalog;
import org.zxyume.danmaku.network.NetChannel;

@Mod(DanmakuSpellMod.MODID)
public class DanmakuSpellMod {
    public static final String MODID = "touhou_spell_danmaku";
    private static final Logger LOGGER = LogUtils.getLogger();

    public DanmakuSpellMod() {
        org.zxyume.danmaku.menu.ModMenus.MENUS.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        SpellCatalog.register(modEventBus);
        StatRegistry.register(modEventBus);
        CoreRegistries.register(modEventBus);
        ItemRegistry.register(modEventBus);
        EffectRegistry.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> NetChannel.init());
    }

    public static ResourceLocation id(@NotNull String path) {
        return new ResourceLocation(DanmakuSpellMod.MODID, path);
    }

    public static ResourceLocation loc(String id) {
        return new ResourceLocation(DanmakuSpellMod.MODID, id);
    }
}
