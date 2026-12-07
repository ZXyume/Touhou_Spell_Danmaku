package org.zxyume.danmaku.capabilities;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.Level;
import org.zxyume.danmaku.init.StatRegistry;
import net.minecraft.world.entity.player.Player;
import org.zxyume.danmaku.extra.PowerMath;
import org.zxyume.danmaku.extra.TlmPoints;

/**
 * 发射相关的纯工具：伤害换算、开火音效、P 点消耗。
 *
 * <p>原先散落在 {@link VolleyCore} 里，抽出来之后 {@code VolleyCore} 只保留
 * 数据（弹种槽位）与对外门面，发射流程更易读。</p>
 */
public final class VolleyFiring {

    private VolleyFiring() {
    }

    public static float danmakuDamage(Player player, float baseDamage, float damageMul) {
        return (float)((double)(baseDamage * damageMul) * PowerMath.multiplier(player))
            + (float)player.getAttributeValue((Attribute)StatRegistry.D_POWER.get());
    }

    public static void playFireSound(ServerPlayer player) {
        Level level = player.level();
        level.playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.SNOWBALL_THROW,
            SoundSource.PLAYERS,
            0.5F,
            1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
        );
    }

    public static void consumePower(ServerPlayer player, boolean powered, double baseDamage, float damageMul) {
        if (!powered || baseDamage <= 0.0 || damageMul <= 1.0F) {
            return;
        }
        // 只结算主炮：额外伤害 = 基础伤害 × (倍率 − 1)
        double extraDamage = baseDamage * ((double)damageMul - 1.0);
        if (extraDamage > 0.0) {
            // 每次触发按“额外伤害 × 0.01”扣 P 点
            TlmPoints.consumeFlat(player, extraDamage * 0.01);
        }
    }
}