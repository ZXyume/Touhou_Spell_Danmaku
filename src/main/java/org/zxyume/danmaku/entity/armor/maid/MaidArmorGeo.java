package org.zxyume.danmaku.entity.armor.maid;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.resources.ResourceLocation;
import org.zxyume.danmaku.item.armor.MaidArmorPiece;
import software.bernie.geckolib.model.GeoModel;

/**
 * 巫女套 / Shrine Maiden Suit armour model (the set used to be the maid outfit).
 *
 * <p>The geometry in {@code geo/shrine_maiden.geo.json} is rebuilt from
 * {@code hakurei_reimu.bbmodel}: its Blockbench groups {@code Chestplate / Leggings / Boots} were
 * mapped onto the armour bones Iron's Spellbooks' {@code GenericCustomArmorRenderer} expects
 * ({@code armorBody}, {@code armorRightArm}, {@code armorLeftArm}, {@code armorLeggingTorsoLayer},
 * {@code armorRightBoot}, {@code armorLeftBoot}), so the sleeves, skirt and boots follow the vanilla
 * body parts.</p>
 *
 * <p>Item ids, armour values, spell-slot behaviour and recipes are unchanged - only the model, the
 * texture and the display names differ from the old maid set.</p>
 */
public class MaidArmorGeo extends GeoModel<MaidArmorPiece> {
    @Override
    public ResourceLocation getModelResource(MaidArmorPiece object) {
        return new ResourceLocation(DanmakuSpellMod.MODID, "geo/shrine_maiden.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MaidArmorPiece object) {
        return new ResourceLocation(DanmakuSpellMod.MODID, "textures/models/armor/shrine_maiden.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MaidArmorPiece animatable) {
        return new ResourceLocation("irons_spellbooks", "animations/wizard_armor_animation.json");
    }
}