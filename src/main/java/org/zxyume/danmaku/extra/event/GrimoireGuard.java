package org.zxyume.danmaku.extra.event;

import org.zxyume.danmaku.DanmakuSpellMod;

import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.slf4j.Logger;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.item.GrimoireItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * 手册守卫：「火力全开」要求饰品栏里放着弹幕手册。
 *
 * <p>每个 tick 实时检查一次（服务端），一旦饰品栏里没有 {@link GrimoireItem}，
 * 立刻移除「火力全开」效果，避免卸下手册后效果仍然常驻。</p>
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.FORGE
)
public final class GrimoireGuard {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int LOG_LIMIT = 8;
    private static final Map<UUID, AtomicInteger> LOGGED = new ConcurrentHashMap<>();

    private GrimoireGuard() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide()) {
            return;
        }
        if (player.hasEffect(CoreContent.MULTI_EFFECT) && !hasGrimoire(player)) {
            player.removeEffect(CoreContent.MULTI_EFFECT);
            logOnce(player);
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerLoggedOutEvent event) {
        forgetPlayer(event.getEntity().getUUID());
    }

    public static void forgetPlayer(UUID id) {
        if (id != null) {
            LOGGED.remove(id);
        }
    }

    private static boolean hasGrimoire(Player player) {
        Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
        if (inventory.isEmpty()) {
            return false;
        }
        for (Map.Entry<String, ICurioStacksHandler> entry : inventory.get().getCurios().entrySet()) {
            ICurioStacksHandler handler = entry.getValue();
            int slots = handler.getStacks().getSlots();
            for (int i = 0; i < slots; i++) {
                if (handler.getStacks().getStackInSlot(i).getItem() instanceof GrimoireItem) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void logOnce(Player player) {
        AtomicInteger counter = LOGGED.computeIfAbsent(player.getUUID(), key -> new AtomicInteger());
        if (counter.incrementAndGet() <= LOG_LIMIT) {
            LOGGER.info("[danmaku] cleared firepower effect: no grimoire equipped");
        }
    }
}