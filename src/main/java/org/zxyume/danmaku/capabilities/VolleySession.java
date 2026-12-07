package org.zxyume.danmaku.capabilities;

import java.util.ArrayList;
import java.util.List;

/**
 * 单个玩家的齐射状态机（P5）：IDLE → VOLLEY（有待发射）→ RECOVER（收尾，短暂）→ IDLE。
 *
 * <p>只描述状态与待发射集合；是否允许开火、扣蓝、冷却仍由 {@link VolleyRules} 与服务端逻辑决定，
 * 因此状态机本身不改变任何战斗数值。
 */
public final class VolleySession {

    public enum Phase {
        IDLE,
        VOLLEY,
        RECOVER
    }

    private static final long RECOVER_TICKS = 10L;

    private final List<VolleyQueue.PendingShot> pending = new ArrayList<>();
    private Phase phase = Phase.IDLE;
    private long phaseStart;
    private long recoverTicks = RECOVER_TICKS;

    public Phase phase() {
        return this.phase;
    }

    public boolean isEmpty() {
        return this.pending.isEmpty();
    }

    public int size() {
        return this.pending.size();
    }

    public void add(VolleyQueue.PendingShot shot) {
        this.pending.add(shot);
        this.phase = Phase.VOLLEY;
    }

    /**
     * 取出到期条目；队列清空后进入 RECOVER，并记录起始 tick。
     */
    public List<VolleyQueue.PendingShot> takeDue(long now) {
        this.advance(now);
        if (this.pending.isEmpty()) {
            return List.of();
        }

        List<VolleyQueue.PendingShot> due = new ArrayList<>(this.pending.size());
        for (int i = 0; i < this.pending.size(); ) {
            VolleyQueue.PendingShot shot = this.pending.get(i);
            if (shot.due() <= now) {
                due.add(shot);
                this.pending.remove(i);
            } else {
                i++;
            }
        }

        if (this.pending.isEmpty() && this.phase == Phase.VOLLEY) {
            this.phase = Phase.RECOVER;
            this.phaseStart = now;
            this.recoverTicks = RECOVER_TICKS;
        }
        return due;
    }

    public void advance(long now) {
        if (this.phase == Phase.RECOVER && now - this.phaseStart >= this.recoverTicks) {
            this.phase = Phase.IDLE;
        }
    }
}
