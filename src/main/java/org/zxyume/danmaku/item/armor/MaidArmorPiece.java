package org.zxyume.danmaku.item.armor;

import org.zxyume.danmaku.DanmakuSpellMod;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.armor.ImbuableChestplateArmorItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.zxyume.danmaku.entity.armor.maid.MaidArmorGeo;
import org.zxyume.danmaku.entity.armor.maid.MaidArmorRender;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class MaidArmorPiece extends ImbuableChestplateArmorItem implements UniqueItem {
    private static final ResourceLocation RELEASE_CARD = new ResourceLocation(DanmakuSpellMod.MODID, "cast_spell_card");
    private static final int SPELL_LEVEL = 1;
    private static final String SEED_FLAG = "touhou_spell_danmaku:maid_card_spell";

    public MaidArmorPiece(Type type, Properties properties) {
        super(ArmorTier.MAID, type, properties, new AttributeContainer[0]);
    }

    @Override
    public void initializeSpellContainer(ItemStack stack) {
        super.initializeSpellContainer(stack);
        if (stack != null && this.getType() == Type.CHESTPLATE) {
            if (ISpellContainer.isSpellContainer(stack)) {
                ISpellContainer container = ISpellContainer.get(stack);
                SpellData spellData = container.getSpellAtIndex(0);
                AbstractSpell spell = spellData == null ? null : spellData.getSpell();
                if (spell != null && spell != SpellRegistry.none()) {
                    if (RELEASE_CARD.toString().equals(spell.getSpellId()) && !spellData.isLocked()) {
                        ISpellContainerMutable iSpellContainerMutable = container.mutableCopy();
                        iSpellContainerMutable.removeSpellAtIndex(0);
                        iSpellContainerMutable.addSpellAtIndex(spell, spellData.getLevel(), 0, true);
                        ISpellContainer.set(stack, iSpellContainerMutable.toImmutable());
                    }

                    // set() 可能重建 tag，所以在它之后再取一次
                    stack.getOrCreateTag().putBoolean(SEED_FLAG, true);
                } else {
                    AbstractSpell spell2;
                    try {
                        spell2 = SpellRegistry.getSpell(RELEASE_CARD);
                    } catch (Throwable throwable) {
                        return;
                    }

                    if (spell2 != null && RELEASE_CARD.toString().equals(spell2.getSpellId())) {
                        ISpellContainerMutable iSpellContainerMutable2 = container.mutableCopy();
                        if (!container.isEmpty()) {
                            iSpellContainerMutable2.removeSpellAtIndex(0);
                        }

                        iSpellContainerMutable2.addSpell(spell2, SPELL_LEVEL, true);
                        ISpellContainer.set(stack, iSpellContainerMutable2.toImmutable());
                        stack.getOrCreateTag().putBoolean(SEED_FLAG, true);
                    }
                }
            }
        }
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return this.canBeDepleted();
    }

    @OnlyIn(Dist.CLIENT)
    public GeoArmorRenderer<?> supplyRenderer() {
        return new MaidArmorRender(new MaidArmorGeo());
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return this.getMaxStackSize(stack) == 1;
    }
}
