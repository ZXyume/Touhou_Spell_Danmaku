package org.zxyume.danmaku.util;

import com.mojang.logging.LogUtils;
import dev.xkmc.youkaishomecoming.init.registrate.YHDanmaku.Bullet;
import dev.xkmc.youkaishomecoming.init.registrate.YHDanmaku.Laser;
import java.util.EnumMap;
import java.util.Map;
import org.slf4j.Logger;

/**
 * 弹种数值（P4 数据驱动）：速度倍率与长激光法力都来自 {@link TuningTable}。
 *
 * <p>保留 {@link #fromBullet} / {@link #fromLaser} 的旧调用形态；未知弹种回退到默认倍率。
 */
public final class AmmoStats {
    public static final double LASER_MANA_COST = TuningTable.laserManaCost();

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AmmoStats DEFAULT = new AmmoStats(TuningTable.speedMod("DEFAULT"));
    private static final Map<Bullet, AmmoStats> BULLETS = new EnumMap<>(Bullet.class);
    private static final Map<Laser, AmmoStats> LASERS = new EnumMap<>(Laser.class);

    public final float speedMod;

    private AmmoStats(float speedMod) {
        this.speedMod = speedMod;
    }

    public static AmmoStats fromBullet(Bullet bullet) {
        return BULLETS.computeIfAbsent(bullet, key -> resolve(key.name()));
    }

    public static AmmoStats fromLaser(Laser laser) {
        return LASERS.computeIfAbsent(laser, key -> resolve(key.name()));
    }

    private static AmmoStats resolve(String name) {
        float mod = TuningTable.speedMod(name);
        if (mod == TuningTable.speedMod("DEFAULT") && !"CIRCLE".equals(name) && !"BALL".equals(name)
            && !"MENTOS".equals(name) && !"BUBBLE".equals(name) && !"LASER".equals(name) && !"PENCIL".equals(name)) {
            LOGGER.debug("[danmaku] unknown ammo {}, falling back to default speed", name);
        }
        return new AmmoStats(mod);
    }
}
