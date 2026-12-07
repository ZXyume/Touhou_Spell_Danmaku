package org.zxyume.danmaku.capabilities;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 */
public final class VolleyScheduler {

    private VolleyScheduler() {
    }

    /**
     * 排入主炮 / 子机的额外发射。
     *
     * @param mainLaser   本轮主炮是否按"长激光"结算
     * @param optionLaser 本轮子机是否按"长激光"结算
     */
    public static void scheduleExtras(
        ServerPlayer player, VolleyPlanner.Plan plan, boolean mainLaser, boolean optionLaser, String coinId
    ) {
        UUID id = player.getUUID();
        // 上一轮是另一枚币打的：它的连发先作废
        if (!VolleyQueue.coinMatches(id, coinId)) {
            VolleyQueue.clear(id);
        }
        VolleyQueue.setCoin(id, coinId);
        long now = player.level().getGameTime();
        ItemStack main = plan.mainAmmo();
        ItemStack option = plan.optionAmmo();

        for (int offset : VolleyCore.extraMainTicks(mainLaser, optionLaser)) {
            if (!main.isEmpty()) {
                VolleyQueue.enqueue(id, new VolleyQueue.PendingShot(
                    now + (long)offset, false, main.copy(), 1, plan.mainMul(), plan.powered()));
            }
        }

        for (int offset : VolleyCore.extraOptionTicks(mainLaser, optionLaser)) {
            if (!option.isEmpty() && plan.optionCount() > 0) {
                VolleyQueue.enqueue(id, new VolleyQueue.PendingShot(
                    now + (long)offset, true, option.copy(), plan.optionCount(), plan.optionMul(), plan.powered()));
            }
        }
    }
}
