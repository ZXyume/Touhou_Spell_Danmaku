package org.zxyume.danmaku.capabilities;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.ItemStack;

/**
 * 玩家维度的待发射表。
 *
 * <p>排程同时记住"这轮连发是哪枚万花币打出来的"（{@link #setCoin}）：
 * 换到另一枚币时身份不匹配，{@link #coinMatches} 返回 false，
 * 调用方会立刻清空剩下的子机 / 主炮连发。</p>
 */
public final class VolleyQueue {

    public record PendingShot(long due, boolean option, ItemStack ammo, int count, float damageMul, boolean powered) {
    }

    private static final Map<UUID, VolleySession> SESSIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> COINS = new ConcurrentHashMap<>();

    private VolleyQueue() {
    }

    public static void enqueue(UUID id, PendingShot shot) {
        if (id == null) {
            return;
        }
        SESSIONS.computeIfAbsent(id, key -> new VolleySession()).add(shot);
    }

    public static void setCoin(UUID id, String coinId) {
        if (id == null) {
            return;
        }
        if (coinId == null || coinId.isEmpty()) {
            COINS.remove(id);
        } else {
            COINS.put(id, coinId);
        }
    }

    public static boolean coinMatches(UUID id, String coinId) {
        if (id == null) {
            return false;
        }
        String recorded = COINS.get(id);
        return recorded == null || recorded.equals(coinId == null ? "" : coinId);
    }

    public static boolean has(UUID id) {
        VolleySession session = id == null ? null : SESSIONS.get(id);
        return session != null && !session.isEmpty();
    }

    public static void clear(UUID id) {
        if (id != null) {
            SESSIONS.remove(id);
            COINS.remove(id);
        }
    }

    public static List<PendingShot> takeDue(UUID id, long now) {
        VolleySession session = id == null ? null : SESSIONS.get(id);
        if (session == null) {
            return List.of();
        }

        List<PendingShot> due = session.takeDue(now);
        if (session.isEmpty() && session.phase() == VolleySession.Phase.IDLE) {
            SESSIONS.remove(id, session);
        }
        return due;
    }

    public static VolleySession.Phase phase(UUID id) {
        VolleySession session = id == null ? null : SESSIONS.get(id);
        return session == null ? VolleySession.Phase.IDLE : session.phase();
    }
}
