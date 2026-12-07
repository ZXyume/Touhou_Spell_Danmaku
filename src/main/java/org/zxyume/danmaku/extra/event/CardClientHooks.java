package org.zxyume.danmaku.extra.event;

import org.zxyume.danmaku.DanmakuSpellMod;

import dev.xkmc.l2library.util.raytrace.EntityTarget;
import dev.xkmc.l2library.util.raytrace.RayTraceUtil;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.extra.util.ScrollLookup;

@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = Bus.FORGE
)
public final class CardClientHooks {
    private static Item lastItem = null;
    private static int lastCount = -1;
    private static final EntityTarget CARD_TARGET = new EntityTarget(3.0, Math.toRadians(5.0), 10) {
        @Override
        public void tickRender() {
        }
    };

    private CardClientHooks() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent clientTickEvent) {
        if (clientTickEvent.phase == Phase.END) {
            LocalPlayer localPlayer = Minecraft.getInstance().player;
            if (localPlayer == null) {
                lastItem = null;
                lastCount = -1;
                if (CARD_TARGET.target != null) {
                    CARD_TARGET.updateTarget(null);
                }
            } else {
                ItemStack stack = ScrollLookup.getCard(localPlayer);
                Item item = stack.isEmpty() ? null : stack.getItem();
                int amount = stack.isEmpty() ? 0 : stack.getCount();
                if (item != lastItem || amount != lastCount) {
                    lastItem = item;
                    lastCount = amount;
                    ClientMagicData.updateSpellSelectionManager();
                }

                updateOutlineTarget(localPlayer);
            }
        }
    }

    private static void updateOutlineTarget(LocalPlayer player) {
        if (isCastSpellCardSelected() && ScrollLookup.hasCard(player)) {
            Entity entity = CARD_TARGET.target;
            if (entity != null && (entity.isRemoved() || entity.level() != player.level())) {
                clearTarget();
            }

            EntityHitResult entityHitResult = RayTraceUtil.rayTraceEntity(player, 64.0, valueInner -> valueInner instanceof LivingEntity && valueInner != player && !valueInner.isSpectator());
            CARD_TARGET.updateTarget(entityHitResult == null ? null : entityHitResult.getEntity());
        } else {
            clearTarget();
        }
    }

    private static void clearTarget() {
        if (CARD_TARGET.target != null) {
            CARD_TARGET.updateTarget(null);
        }
    }

    private static boolean isCastSpellCardSelected() {
        SpellSelectionManager spellSelectionManager = ClientMagicData.getSpellSelectionManager();
        if (spellSelectionManager == null) {
            return false;
        } else {
            SpellData spellData = spellSelectionManager.getSelectedSpellData();
            if (spellData == null) {
                return false;
            } else {
                AbstractSpell spell = spellData.getSpell();
                return spell != null && "touhou_spell_danmaku:cast_spell_card".equals(spell.getSpellId());
            }
        }
    }
}
