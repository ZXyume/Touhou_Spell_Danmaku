package org.zxyume.danmaku.extra;

import org.zxyume.danmaku.DanmakuSpellMod;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import com.github.tartaricacid.touhoulittlemaid.capability.PowerCapability;
import com.github.tartaricacid.touhoulittlemaid.capability.PowerCapabilityProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 弹幕的数值换算（单一来源）。
 *
 * <p>"火力全开"是一条法术（id 为 {@code full_firepower}）：
 *
 * <ul>
 *   <li>{@link #optionCount(int, int)}：子机数量 = {@code 1 + 有效等级 + 加值}（无上限，只保底 1）；</li>
 *   <li>{@link #mainDamageMultiplier(int)}：主炮伤害 1 级 +30%，之后每级 +15%；</li>
 *   <li>{@link #percentForLevel(int, LivingEntity)}：火力增伤百分比（(10 + 5×(L−1)) × P 点 × (弹幕强度 + 法术强度 − 1)）。</li>
 * </ul>
 */
public final class PowerMath {
    private static final ResourceLocation DANMAKU_POWER = new ResourceLocation(DanmakuSpellMod.MODID, "danmaku_spell_power");
    private static final ResourceLocation SPELL_POWER = new ResourceLocation("irons_spellbooks", "spell_power");

    public static final double MAIN_DAMAGE_FIRST_LEVEL = 0.50;
    public static final double MAIN_DAMAGE_PER_LEVEL = 0.25;

    private PowerMath() {
    }

    private static double attribute(LivingEntity entity, ResourceLocation id, double fallback) {
        Attribute attribute = (Attribute)ForgeRegistries.ATTRIBUTES.getValue(id);
        if (attribute == null) {
            return fallback;
        }

        double value = entity.getAttributeValue(attribute);
        return value > 0.0 ? value : fallback;
    }

    /**
     * 我方伤害乘区：**只含 ISS 法术强度**（缺省 1.0）。
     *
     * <p>弹幕强度（{@code touhou_spell_danmaku:danmaku_spell_power}）不由我方乘进来 ——
     * {@code youkaishomecoming} 的 {@code YHAttackListener#onHurt} 已经会按
     * {@code CardPowerCompat}（硬编码读同一个属性）对弹幕伤害乘一次
     * {@code (1 + power/400) × 弹幕强度}，我方再乘就是强度平方（曾导致单发 17.6 → 58 伤）。
     *
     * @see #danmakuStrength(LivingEntity)
     */
    public static double multiplier(LivingEntity entity) {
        return entity == null ? 1.0 : attribute(entity, SPELL_POWER, 1.0);
    }

    public static double danmakuStrength(LivingEntity entity) {
        return entity == null ? 1.0 : attribute(entity, DANMAKU_POWER, 1.0);
    }

    /**
     * 火力提升的增伤百分比（按 P 点数缩放）。
     *
     * <p>1 级 = {@code 10 × P}%，之后每级 +{@code 5 × P}%；P 点上限 5（满 P：50/75/100/125/150…），
     * P = 0 时没有任何效果。结果仍乘「弹幕强度 × 法术强度」，与既有口径一致。
     */
    public static double percentForLevel(int effectiveLevel, LivingEntity entity) {
        // 等级基准增伤：1 级 50%，之后每级 +25%
        double levelBonusPercent = (MAIN_DAMAGE_FIRST_LEVEL + MAIN_DAMAGE_PER_LEVEL * (double)(Math.max(1, effectiveLevel) - 1)) * 100.0;
        // P 点线性缩放：满 P（5）为全额，P=2.5 时只剩一半
        double pointScale = (double)TlmPoints.points(entity) / (double)TlmPoints.MAX_POINTS;
        // 强度：每多 100% 弹幕强度或法术强度各加 100% 增幅（两者相加）
        double strength = danmakuStrength(entity) + multiplier(entity) - 1.0;
        return levelBonusPercent * pointScale * strength;
    }

    public static int optionCount(int level) {
        return optionCount(level, 0);
    }

    public static int optionCount(int level, int extra) {
        return Math.max(1, 1 + Math.max(0, level) + Math.max(0, extra));
    }

    public static double mainDamageMultiplier(int level) {
        int effective = Math.max(0, level);
        return effective <= 0
            ? 1.0
            : 1.0 + MAIN_DAMAGE_FIRST_LEVEL + MAIN_DAMAGE_PER_LEVEL * (double)(effective - 1);
    }


    /**
     * 主炮的**实际**增伤百分比（含 P 点与两项强度），供界面文字直接显示。
     *
     * <p>= {@link #mainDamageMultiplier(int)} × (1 + {@link #percentForLevel(int, LivingEntity)} / 100) − 1。</p>
     */
    public static double mainBonusPercent(int effectiveLevel, LivingEntity entity) {
        return percentForLevel(effectiveLevel, entity);
    }
    public static String format(double value) {
        return Math.abs(value - Math.rint(value)) < 0.05 ? Long.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
    }

}
