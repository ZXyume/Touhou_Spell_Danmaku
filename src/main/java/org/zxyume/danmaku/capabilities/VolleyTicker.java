package org.zxyume.danmaku.capabilities;

import dev.xkmc.youkaishomecoming.content.capability.GrazeHelper;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 排队射击的推进（激光多段、子机延迟）。
 *
 * <p>实现从 {@link VolleyCore} 迁出：这里只负责“到点就发”，数据仍放在传入的
 * {@link VolleyCore} 上，不会出现两份状态。</p>
 */
public final class VolleyTicker {
    private VolleyTicker() {
    }

public static void tickQueue(VolleyCore core, ServerPlayer player, MagicData magicData, ItemStack coin) {
        UUID id = player.getUUID();
        if (!VolleyQueue.has(id)) {
            return;
        }

        // 换了一枚万花币（或币被收起）：剩下的连发立刻作废
        if (coin == null || coin.isEmpty() || !VolleyQueue.coinMatches(id, AmmoCores.idOf(coin))) {
            VolleyQueue.clear(id);
            return;
        }

        if (!player.isAlive() || GrazeHelper.forbidDanmaku(player) || VolleyAmmo.heldCoin(player).isEmpty()) {
            VolleyQueue.clear(id);
            return;
        }

        long now = player.level().getGameTime();
        for (VolleyQueue.PendingShot shot : VolleyQueue.takeDue(id, now)) {
            core.fireScheduled(player, magicData, shot);
        }
    }
}