package org.zxyume.danmaku.extra.event;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.extra.CoreContent;

/**
 * 火力全开的时长续期：效果只保留一级（amplifier 恒 0），每 20 tick 续到 60 tick，
 * 等级在发射时从轮盘现读。
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.FORGE
)
public final class EffectRefresh {

    private static final int CHECK_INTERVAL = 20;
    private static final int DURATION = 60;

    private EffectRefresh() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != Phase.END) {
            return;
        }

        Player player = event.player;
        if (player.level().isClientSide() || player.tickCount % CHECK_INTERVAL != 0) {
            return;
        }

        refresh(player, CoreContent.MULTI_EFFECT);
    }

    private static void refresh(Player player, MobEffect effect) {
        if (effect != null && player.hasEffect(effect)) {
            player.addEffect(new MobEffectInstance(effect, DURATION, 0, false, false, true));
        }
    }
}
