package org.zxyume.danmaku.extra;

import org.zxyume.danmaku.extra.util.ScrollLookup;

import com.mojang.logging.LogUtils;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

/**
 * 把"轮盘里的法术等级"换算成火力全开的有效等级。
 *
 * <p>等级来源统一走 {@link ScrollLookup.Wheel}（单一扫描实现 + 10 tick 缓存），有效等级走
 * {@code AbstractSpell#getLevelFor}（含亲和戒指与 {@code ModifySpellLevelEvent}），
 * 之后再交给 {@link PowerMath#percentForLevel} 之类的"有效等级"口径换算，
 * 因此亲和加成只会被计算一次。
 */
public final class StackLevels {
    private static final Logger LOGGER = LogUtils.getLogger();

    private StackLevels() {
    }

    public static int baseLevel(Player player, AbstractSpell spell) {
        if (player == null || spell == null) {
            return -1;
        }

        return ScrollLookup.Wheel.baseLevel(player, spell.getSpellResource());
    }

    public static int activeLevel(Player player, AbstractSpell spell) {
        if (player == null || spell == null) {
            return 0;
        }

        return baseLevel(player, spell) < 0 ? 0 : effectiveLevel(player, spell);
    }

    public static int effectiveLevel(Player player, AbstractSpell spell) {
        if (spell == null) {
            return 1;
        }

        int base = baseLevel(player, spell);
        if (base < 0) {
            base = spell.getMinLevel();
        }

        try {
            return spell.getLevelFor(base, player);
        } catch (Throwable throwable) {
            LOGGER.debug("[danmaku] getLevelFor failed for {}, using the base level", spell.getSpellResource(), throwable);
            return base;
        }
    }

}
