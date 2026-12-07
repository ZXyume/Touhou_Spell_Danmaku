package org.zxyume.danmaku.extra.item;

import org.zxyume.danmaku.DanmakuSpellMod;

import com.mojang.logging.LogUtils;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * 弹幕手册：开局带 1 个固有法术（火力全开）、无空槽位、无扩容途径。
 *
 * <p>固有法术写进 {@link ISpellContainer}；任一法术在注册表里缺失时不重建容器，
 * 避免把半成品容器写到物品上。
 */
public class GrimoireItem extends SpellBook implements UniqueItem {

    public static final int SPELL_SLOTS = 1;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation DANMAKU_POWER =
        new ResourceLocation(DanmakuSpellMod.MODID, "danmaku_spell_power");

    private static final List<Innate> INNATE = List.of(
        new Innate(new ResourceLocation(DanmakuSpellMod.MODID, "full_firepower"), 1)
    );

    public GrimoireItem(Properties properties) {
        super(SPELL_SLOTS, properties);
        this.withSpellbookAttributes(spellbookAttributes());
    }

    private static AttributeContainer[] spellbookAttributes() {
        List<AttributeContainer> attributes = new ArrayList<>(3);
        attributes.add(new AttributeContainer(() -> AttributeRegistry.MAX_MANA.get(), 30.0, Operation.ADDITION));
        attributes.add(new AttributeContainer(() -> AttributeRegistry.MANA_REGEN.get(), 0.75, Operation.MULTIPLY_BASE));

        Attribute danmakuPower = ForgeRegistries.ATTRIBUTES.getValue(DANMAKU_POWER);
        if (danmakuPower != null) {
            attributes.add(new AttributeContainer(() -> danmakuPower, 0.15, Operation.MULTIPLY_BASE));
        } else {
            LOGGER.warn("[danmaku] danmaku_spell_power is missing: the grimoire will not grant the danmaku power bonus");
        }

        return attributes.toArray(new AttributeContainer[0]);
    }

    @Override
    public void initializeSpellContainer(ItemStack stack) {
        if (stack == null) {
            return;
        }
        if (ISpellContainer.isSpellContainer(stack) && matchesInnate(stack)) {
            return;
        }
        rebuild(stack);
    }

    private static boolean rebuild(ItemStack stack) {
        List<AbstractSpell> spells = new ArrayList<>(INNATE.size());
        for (Innate innate : INNATE) {
            AbstractSpell spell = resolve(innate);
            if (spell == null) {
                return false;
            }
            spells.add(spell);
        }

        ISpellContainerMutable container = ISpellContainer.create(SPELL_SLOTS, true, true).mutableCopy();
        for (int i = 0; i < INNATE.size(); i++) {
            container.addSpell(spells.get(i), INNATE.get(i).level(), true);
        }
        ISpellContainer.set(stack, container.toImmutable());
        return true;
    }

    private static AbstractSpell resolve(Innate innate) {
        try {
            AbstractSpell spell = SpellRegistry.getSpell(innate.id());
            if (spell != null && innate.id().toString().equals(spell.getSpellId())) {
                return spell;
            }
        } catch (Throwable error) {
            LOGGER.debug("[danmaku] could not resolve innate spell {}", innate.id(), error);
        }
        return null;
    }

    private static boolean matchesInnate(ItemStack stack) {
        ISpellContainer container = ISpellContainer.get(stack);
        if (container == null || container.getMaxSpellCount() != SPELL_SLOTS) {
            return false;
        }

        for (int i = 0; i < INNATE.size(); i++) {
            SpellData data = container.getSpellAtIndex(i);
            if (data == null) {
                return false;
            }

            AbstractSpell spell = data.getSpell();
            Innate expected = INNATE.get(i);
            if (spell == null
                || !expected.id().toString().equals(spell.getSpellId())
                || data.getLevel() != expected.level()) {
                return false;
            }
        }
        return true;
    }

    private record Innate(ResourceLocation id, int level) {
    }
}
