package org.zxyume.danmaku.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.zxyume.danmaku.DanmakuSpellMod;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.effect.FirepowerEffect;

/**
 * 状态效果注册的唯一入口。
 *
 * <p>只有一个效果：火力全开。
 */
public class EffectRegistry {
    public static final DeferredRegister<MobEffect> MOB_EFFECT_DEFERRED_REGISTER = DeferredRegister.create(Registries.MOB_EFFECT, DanmakuSpellMod.MODID);

    public static final RegistryObject<MobEffect> FULL_FIREPOWER = MOB_EFFECT_DEFERRED_REGISTER.register(
        "full_firepower", () -> CoreContent.MULTI_EFFECT = new FirepowerEffect()
    );

    public static void register(IEventBus eventBus) {
        MOB_EFFECT_DEFERRED_REGISTER.register(eventBus);
    }
}
