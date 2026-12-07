package org.zxyume.danmaku.item.armor;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.armor.IronsExtendedArmorMaterial;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.zxyume.danmaku.init.StatRegistry;

public enum ArmorTier implements IronsExtendedArmorMaterial {
    MAID(
        "maid",
        325,
        makeArmorMap(3, 7, 6, 3),
        35,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        1.0F,
        0.0F,
        () -> Ingredient.of(new ItemLike[]{Items.EMERALD}),
        Map.of(
            (Attribute)AttributeRegistry.MAX_MANA.get(),
            new AttributeModifier("Max Mana", 90.0, Operation.ADDITION),
            (Attribute)StatRegistry.D_SPELL_POWER.get(),
            new AttributeModifier("Danmaku Spell", 0.15, Operation.MULTIPLY_BASE)
        )
    );

    private static final int[] HEALTH_PER_SLOT = new int[]{13, 15, 16, 11};
    private static final EnumMap<Type, Integer> HEALTH_FUNCTION_FOR_TYPE = (EnumMap<Type, Integer>)Util.make(new EnumMap(Type.class), durabilityMap -> {
        durabilityMap.put(Type.BOOTS, 13);
        durabilityMap.put(Type.LEGGINGS, 15);
        durabilityMap.put(Type.CHESTPLATE, 16);
        durabilityMap.put(Type.HELMET, 11);
    });
    private final String name;
    private final int durabilityMultiplier;
    private final EnumMap<Type, Integer> protectionFunctionForType;
    private final int enchantmentValue;
    private final SoundEvent sound;
    private final float toughness;
    private final float knockbackResistance;
    private final LazyLoadedValue<Ingredient> repairIngredient;
    private final Map<Attribute, AttributeModifier> additionalAttributes;

    private ArmorTier(
        String text,
        int amount,
        EnumMap<Type, Integer> enumMap,
        int amount2,
        SoundEvent soundEvent,
        float scale,
        float scale2,
        Supplier<Ingredient> supplier,
        Map<Attribute, AttributeModifier> map
    ) {
        this.name = text;
        this.durabilityMultiplier = amount;
        this.protectionFunctionForType = enumMap;
        this.enchantmentValue = amount2;
        this.sound = soundEvent;
        this.toughness = scale;
        this.knockbackResistance = scale2;
        this.repairIngredient = new LazyLoadedValue(supplier);
        this.additionalAttributes = map;
    }

    public static EnumMap<Type, Integer> makeArmorMap(int amount, int amount2, int amount3, int amount4) {
        return (EnumMap<Type, Integer>)Util.make(new EnumMap(Type.class), durabilityMap2 -> {
            durabilityMap2.put(Type.BOOTS, amount4);
            durabilityMap2.put(Type.LEGGINGS, amount3);
            durabilityMap2.put(Type.CHESTPLATE, amount2);
            durabilityMap2.put(Type.HELMET, amount);
        });
    }

    public static EnumMap<Type, Integer> schoolArmorMap() {
        return makeArmorMap(3, 8, 6, 3);
    }

    public int getDurabilityForSlot(EquipmentSlot equipmentSlot) {
        return HEALTH_PER_SLOT[equipmentSlot.getIndex()] * this.durabilityMultiplier;
    }

    @Override
    public int getDurabilityForType(Type type) {
        return HEALTH_FUNCTION_FOR_TYPE.get(type) * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(Type type) {
        return this.protectionFunctionForType.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.sound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return (Ingredient)this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public Map<Attribute, AttributeModifier> getAdditionalAttributes() {
        return this.additionalAttributes;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
