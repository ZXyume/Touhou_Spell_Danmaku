package org.zxyume.danmaku.spell;

import org.zxyume.danmaku.DanmakuSpellMod;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.zxyume.danmaku.extra.PowerMath;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.init.CoreRegistries;

/**
 * 火力全开。
 *
 * <p>每级：子机数量 +1、主炮伤害 +25%；子机数量封顶 7 之后，每级改为子机伤害 +15%。
 * 效果只有一级（amplifier 恒 0），具体等级在发射时从轮盘现读。
 */
@AutoSpellConfig
public class FirepowerAll extends AbstractSpell {
    private final ResourceLocation spellId = new ResourceLocation(DanmakuSpellMod.MODID, "full_firepower");
    private final DefaultConfig defaultConfig = new DefaultConfig()
        .setMinRarity(SpellRarity.LEGENDARY)
        .setSchoolResource(CoreRegistries.DANMAKU_RESOURCE)
        .setMaxLevel(1)
        .setCooldownSeconds(3.0)
        .build();

    public FirepowerAll() {
        this.manaCostPerLevel = 0;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 0;
        this.castTime = 0;
        this.baseManaCost = 25;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity entity) {
        int effective = Math.max(1, level);
        List<MutableComponent> info = new java.util.ArrayList<>(5);
        info.add(Component.translatable("ui.touhou_spell_danmaku.option_count", new Object[]{PowerMath.optionCount(effective)}));
        info.add(
            Component.translatable(
                "ui.touhou_spell_danmaku.main_cannon_damage", new Object[]{PowerMath.format(PowerMath.mainBonusPercent(effective, entity))}
            )
        );
        info.add(Component.translatable("ui.touhou_spell_danmaku.cost_mana"));
        return info;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return this.defaultConfig;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return this.spellId;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData magicData) {
        if (!level.isClientSide() && caster instanceof Player player) {
            if (player.hasEffect(CoreContent.MULTI_EFFECT)) {
                player.removeEffect(CoreContent.MULTI_EFFECT);
            } else {
                player.addEffect(new MobEffectInstance(CoreContent.MULTI_EFFECT, 30, 0, false, false, true));
            }
        }

        super.onCast(level, spellLevel, caster, source, magicData);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.SELF_CAST_ANIMATION;
    }

    @Override
    public boolean allowLooting() {
        return false;
    }

    @Override
    public boolean allowCrafting() {
        return false;
    }
}
