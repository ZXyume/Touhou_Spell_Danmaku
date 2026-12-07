package org.zxyume.danmaku.extra.event;

import org.zxyume.danmaku.DanmakuSpellMod;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.extra.CoreContent;

import dev.xkmc.youkaishomecoming.content.item.danmaku.ISpellItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.util.ScrollLookup;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.FORGE
)
public final class CardEvents {
    private CardEvents() {
    }

    /**
     * Spell cards belong to the "spell_card" curio slot only. Curios' generic "curio" slot has no
     * validators, so it happily accepts any item - including spell cards. Curios reads the result of
     * {@link CurioEquipEvent} in {@code DynamicStackHandler#isItemValid}, so denying the event keeps
     * cards out of every other slot (GUI click, shift-click auto-equip and hopper inserts all go
     * through the same check) while {@code spell_card} itself keeps working through its
     * {@code curios:spell_card} item tag.
     */
    @SubscribeEvent
    public static void onCurioEquip(CurioEquipEvent curioEquipEvent) {
        ItemStack stack = curioEquipEvent.getStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof ISpellItem)) {
            return;
        }

        SlotContext slotContext = curioEquipEvent.getSlotContext();
        if (slotContext != null && !ScrollLookup.SLOT.equals(slotContext.identifier())) {
            curioEquipEvent.setResult(Event.Result.DENY);
        }
    }


    /**
     * Single source of truth for the spell card mana cost: used both by
     * {@code SpellCardCast#baseManaCost} (the "can I cast it" check) and by the manual
     * deduction in its {@code onCast} (the vanilla cost is zeroed out below so the mana packet
     * can be synced after the card was actually released).
     */
    public static final int SPELL_CARD_MANA_COST = 150;

    @SubscribeEvent
    public static void onSpellOnCast(SpellOnCastEvent spellOnCastEvent) {
        AbstractSpell spell = CoreContent.CAST_SPELL_CARD;
        if (spell != null && spell.getSpellId().equals(spellOnCastEvent.getSpellId())) {
            spellOnCastEvent.setManaCost(0);
        }
    }


    @SubscribeEvent
    public static void onPreCast(SpellPreCastEvent spellPreCastEvent) {
        if (spellPreCastEvent.getCastSource() == CastSource.SCROLL) {
            if (spellPreCastEvent.getSchoolType() != null && CoreContent.DANMAKU_SCHOOL.equals(spellPreCastEvent.getSchoolType().getId())) {
                spellPreCastEvent.setCanceled(true);
                if (spellPreCastEvent.getEntity() instanceof ServerPlayer player) {
                    AbstractSpell spell = SpellRegistry.getSpell(spellPreCastEvent.getSpellId());
                    MutableComponent message = spell != null ? spell.getDisplayName(player) : Component.literal(spellPreCastEvent.getSpellId());
                    player.displayClientMessage(Component.translatable("ui.irons_spellbooks.cast_error_scroll", new Object[]{message}).withStyle(ChatFormatting.RED), true);
                }
            }
        }
    }
}
