package org.zxyume.danmaku.init;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.zxyume.danmaku.DanmakuSpellMod;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.spell.SpellCardCast;
import org.zxyume.danmaku.spell.FirepowerAll;

/**
 * 法术注册的唯一入口：{@code full_firepower / cast_spell_card} 通过 DeferredRegister 统一注册。
 *
 * <p>{@link CoreContent} 上的静态字段仍由注册 lambda 赋值，保持所有既有引用可用。
 */
public class SpellCatalog {
    private static final DeferredRegister<AbstractSpell> SPELLS = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, DanmakuSpellMod.MODID);

    public static final RegistryObject<AbstractSpell> TEARS_UP = SPELLS.register("full_firepower", FirepowerAll::new);

    public static final RegistryObject<AbstractSpell> CAST_SPELL_CARD = SPELLS.register(
        "cast_spell_card", () -> CoreContent.CAST_SPELL_CARD = new SpellCardCast()
    );

    public static void register(IEventBus eventBus) {
        SPELLS.register(eventBus);
    }
}
