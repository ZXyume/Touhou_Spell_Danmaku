package org.zxyume.danmaku.extra;

import com.github.tartaricacid.touhoulittlemaid.capability.PowerCapability;
import com.github.tartaricacid.touhoulittlemaid.capability.PowerCapabilityProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;

/**
 * 车万女仆（{@code touhou_little_maid}）P 点读取与消耗。
 *
 * <p>TLM 把 P 点放在 Forge 能力 {@code POWER_CAP}（0 ~ {@link #MAX_POINTS}，服务端权威）。
 * 未安装 TLM 或能力缺失时一律按 0 处理：先用 {@link ModList#isLoaded(String)} 守卫，
 * 真正接触 TLM 类型的代码集中在 {@link Points} 内，外部只兜 {@link Throwable}。</p>
 */
public final class TlmPoints {
    public static final float MAX_POINTS = 5.0F;

    private static final String MOD_ID = "touhou_little_maid";

    private TlmPoints() {
    }

    public static float points(LivingEntity entity) {
        if (entity == null || !ModList.get().isLoaded(MOD_ID)) {
            return 0.0F;
        }
        try {
            return Points.clamp(Points.read(entity));
        } catch (Throwable error) {
            return 0.0F;
        }
    }

    public static double ratio(LivingEntity entity) {
        return (double)points(entity) / (double)MAX_POINTS;
    }

    public static float consume(LivingEntity entity, double rate, int times) {
        if (entity == null || times <= 0 || rate <= 0.0 || !ModList.get().isLoaded(MOD_ID)) {
            return points(entity);
        }
        try {
            return Points.consumeFraction(entity, rate, times);
        } catch (Throwable error) {
            return 0.0F;
        }
    }

    public static float consumeFlat(LivingEntity entity, double amount) {
        if (entity == null || amount <= 0.0 || !ModList.get().isLoaded(MOD_ID)) {
            return points(entity);
        }
        try {
            return Points.consumeAmount(entity, amount);
        } catch (Throwable error) {
            return 0.0F;
        }
    }

    private static final class Points {
        private static LazyOptional<PowerCapability> power(LivingEntity entity) {
            return entity.getCapability(PowerCapabilityProvider.POWER_CAP);
        }

        private static float read(LivingEntity entity) {
            return power(entity).map(PowerCapability::get).orElse(0.0F);
        }

        private static float consumeFraction(LivingEntity entity, double rate, int times) {
            double keep = Math.pow(1.0 - Math.min(1.0, rate), times);
            return apply(entity, current -> (float)((double)current * keep));
        }

        private static float consumeAmount(LivingEntity entity, double amount) {
            return apply(entity, current -> (float)((double)current - amount));
        }

        private static float apply(LivingEntity entity, java.util.function.DoubleUnaryOperator next) {
            return power(entity)
                .map(capability -> {
                    float updated = clamp(next.applyAsDouble(capability.get()));
                    capability.set(updated);
                    capability.markDirty();
                    return updated;
                })
                .orElse(0.0F);
        }

        private static float clamp(double value) {
            return (float)Math.max(0.0, Math.min((double)MAX_POINTS, value));
        }
    }
}