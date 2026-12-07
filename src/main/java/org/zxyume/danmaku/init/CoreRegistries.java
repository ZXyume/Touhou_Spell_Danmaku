package org.zxyume.danmaku.init;

import dev.xkmc.youkaishomecoming.init.registrate.YHDanmaku;
import dev.xkmc.youkaishomecoming.init.registrate.YHItems;
import dev.xkmc.youkaishomecoming.init.registrate.YHSounds;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.zxyume.danmaku.DanmakuSpellMod;
import org.zxyume.danmaku.util.TagCatalog;

/**
 *
 * <p>两者都只在 mod 总线初始化时注册一次，合并后少一个类与一次注册调用。
 */
public final class CoreRegistries {
    private static final DeferredRegister<SchoolType> SCHOOLS =
        DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, DanmakuSpellMod.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DanmakuSpellMod.MODID);

    public static final ResourceLocation DANMAKU_RESOURCE = DanmakuSpellMod.id("danmaku");

    public static final RegistryObject<SchoolType> DANMAKU = SCHOOLS.register(
        DANMAKU_RESOURCE.getPath(),
        () -> new SchoolType(
            DANMAKU_RESOURCE,
            TagCatalog.FUSION_FOCUS,
            Component.translatable("school.touhou_spell_danmaku.danmaku").withStyle(ChatFormatting.GOLD),
            LazyOptional.of(StatRegistry.D_SPELL_POWER::get),
            null,
            LazyOptional.of(YHSounds.GRAZE::get),
            null
        )
    );

    public static final RegistryObject<CreativeModeTab> EQUIPMENT_TAB = TABS.register(
        "spellbook_equipment",
        () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.touhou_spell_danmaku.equipment_tab"))
                .icon(() -> new ItemStack((ItemLike)YHItems.CIRNO_WINGS.get()))
                .displayItems((enabledFeatures, entries) -> {
                    entries.accept((ItemLike)ItemRegistry.MAID_CHESTPLATE.get());
                    entries.accept((ItemLike)ItemRegistry.MAID_LEGGINGS.get());
                    entries.accept((ItemLike)ItemRegistry.MAID_BOOTS.get());
                    entries.accept((ItemLike)ItemRegistry.KALEIDO_COIN.get());
                })
                .withTabsBefore(new ResourceKey[]{YHDanmaku.TAB.getKey()})
                .build()
    );

    private CoreRegistries() {
    }

    public static void register(IEventBus eventBus) {
        SCHOOLS.register(eventBus);
        TABS.register(eventBus);
    }
}
