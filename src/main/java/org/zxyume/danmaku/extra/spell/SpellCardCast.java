package org.zxyume.danmaku.extra.spell;

import org.zxyume.danmaku.DanmakuSpellMod;

import dev.xkmc.youkaishomecoming.content.capability.GrazeHelper;
import dev.xkmc.youkaishomecoming.content.item.danmaku.ISpellItem;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastResult;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import io.redspace.ironsspellbooks.setup.PacketDistributor;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.event.CardEvents;
import org.zxyume.danmaku.extra.util.ScrollLookup;

/**
 * 使用符卡：把符卡饰品槽里的符卡释放出来。
 *
 * <p>瞬时施法、单级、传奇稀有度；释放成功且消耗法力时扣法力并同步。
 * 妖怪们的归家"弹幕战被禁用"期间与万花币一样被禁用。
 */
public class SpellCardCast extends AbstractSpell {

    private static final ResourceLocation SPELL_ID =
        new ResourceLocation(DanmakuSpellMod.MODID, "cast_spell_card");

    private final DefaultConfig defaultConfig = new DefaultConfig()
        .setMinRarity(SpellRarity.LEGENDARY)
        .setSchoolResource(CoreContent.DANMAKU_SCHOOL)
        .setMaxLevel(1)
        .setCooldownSeconds(0.0)
        .build();

    public SpellCardCast() {
        this.baseManaCost = CardEvents.SPELL_CARD_MANA_COST;
        this.manaCostPerLevel = 0;
        this.baseSpellPower = 0;
        this.spellPowerPerLevel = 0;
        this.castTime = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return SPELL_ID;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return this.defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public SchoolType getSchoolType() {
        SchoolType school = SchoolRegistry.getSchool(CoreContent.DANMAKU_SCHOOL);
        return school != null ? school : SchoolRegistry.ENDER.get();
    }

    @Override
    public boolean requiresLearning() {
        return false;
    }

    @Override
    public boolean allowCrafting() {
        return false;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int amount, LivingEntity entity) {
        return List.of(
            Component.translatable("spell.touhou_spell_danmaku.cast_spell_card.info"),
            Component.translatable("spell.touhou_spell_danmaku.cast_spell_card.info2")
        );
    }

    @Override
    public CastResult canBeCastedBy(int amount, CastSource castSource, MagicData magicData, Player player) {
        CastResult base = super.canBeCastedBy(amount, castSource, magicData, player);
        if (!base.isSuccess()) {
            return base;
        }

        ItemStack card = ScrollLookup.getCard(player);
        if (card.isEmpty()) {
            return fail("message.touhou_spell_danmaku.no_card");
        }

        Item item = card.getItem();
        if (!(item instanceof ISpellItem)) {
            return fail("message.touhou_spell_danmaku.not_spell_card");
        }

        return ScrollLookup.isOnCooldown(player, item) ? fail("message.touhou_spell_danmaku.cooldown") : base;
    }

    private static CastResult fail(String translationKey) {
        return new CastResult(
            CastResult.Type.FAILURE,
            Component.translatable(translationKey).withStyle(ChatFormatting.RED)
        );
    }

    @Override
    public void onCast(Level level, int amount, LivingEntity entity, CastSource castSource, MagicData magicData) {
        if (!(entity instanceof ServerPlayer caster)) {
            super.onCast(level, amount, entity, castSource, magicData);
            return;
        }

        // 弹幕战禁用期间：符卡与万花币一起被禁用
        if (GrazeHelper.forbidDanmaku(caster)) {
            return;
        }

        boolean released = ScrollLookup.release(caster);
        if (released && castSource.consumesMana() && !caster.isCreative()) {
            magicData.setMana(Math.max(0.0F, magicData.getMana() - (float)CardEvents.SPELL_CARD_MANA_COST));
            PacketDistributor.sendToPlayer(caster, new SyncManaPacket(magicData));
        }

        super.onCast(level, amount, entity, castSource, magicData);
    }
}
