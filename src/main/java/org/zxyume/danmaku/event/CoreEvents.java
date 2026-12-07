package org.zxyume.danmaku.event;

import org.zxyume.danmaku.capabilities.VolleyAmmo;

import org.zxyume.danmaku.DanmakuSpellMod;

import com.mojang.logging.LogUtils;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.zxyume.danmaku.capabilities.AmmoCores;
import org.zxyume.danmaku.capabilities.VolleyCore;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.util.ScrollLookup;
import org.zxyume.danmaku.extra.event.GrimoireGuard;
import org.zxyume.danmaku.network.NetChannel;

/**
 * 弹种能力挂载、同步与齐射队列推进。
 *
 * <p>没有单独的"开火中"能力：是否在开火由"是否手持万花币"决定（客户端判定），
 * 服务端只在存在排队射击时推进队列。
 */
@EventBusSubscriber(modid = DanmakuSpellMod.MODID)
public class CoreEvents {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation CAP_ID =
        new ResourceLocation(DanmakuSpellMod.MODID, "danmaku_ammo");
    private static final int RESET_LOG_LIMIT = 40;
    private static final AtomicInteger RESET_LOGGED = new AtomicInteger();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (!event.side.isServer() || event.phase != Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!VolleyCore.hasPending(player.getUUID())) {
            return;
        }

        ItemStack coin = VolleyAmmo.heldCoin(player);
        if (coin.isEmpty()) {
            VolleyCore.clearQueue(player.getUUID());
            return;
        }

        MagicData magicData = MagicData.getPlayerMagicData(player);
        if (magicData == null) {
            return;
        }

        AmmoCores.read(coin).tickQueue(player, magicData, coin);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        resetVolley(player, "dimension change");
        if (player instanceof ServerPlayer serverPlayer) {
            resyncDanmakuEffects(serverPlayer);
        }

    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getEntity();
        resetVolley(player, "respawn");

    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerLoggedOutEvent event) {
        resetVolley(event.getEntity(), "logout");
    }

    /**
     * 跨维度后客户端玩家实体会重建，效果列表可能丢失；
     * 把服务器上仍存在的弹幕效果重新下发一次，避免 HUD 与效果状态错位。
     */
    private static void resyncDanmakuEffects(ServerPlayer player) {
        for (MobEffect effect : new MobEffect[]{CoreContent.MULTI_EFFECT}) {
            if (effect == null) {
                continue;
            }

            MobEffectInstance instance = player.getEffect(effect);
            if (instance != null) {
                PacketDistributor.PLAYER.with(() -> player)
                    .send(new ClientboundUpdateMobEffectPacket(player.getId(), instance));
            }
        }
    }

    /**
     * 切维度 / 重生 / 登出：清掉排队射击与按 UUID 缓存的扫描结果。
     *
     * <p>已预付的法力不退（预付制）。
     */
    private static void resetVolley(Player player, String reason) {
        if (player == null || player.level().isClientSide()) {
            return;
        }

        boolean hadPending = VolleyCore.hasPending(player.getUUID());
        VolleyCore.clearQueue(player.getUUID());
        GrimoireGuard.forgetPlayer(player.getUUID());
        ScrollLookup.Wheel.forgetPlayer(player.getUUID());

        if (hadPending && RESET_LOGGED.incrementAndGet() <= RESET_LOG_LIMIT) {
            LOGGER.debug("[danmaku] pending volley cleared on {}", reason);
        }
    }
}
