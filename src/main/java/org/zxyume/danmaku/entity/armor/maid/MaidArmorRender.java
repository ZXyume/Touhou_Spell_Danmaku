package org.zxyume.danmaku.entity.armor.maid;

import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import org.zxyume.danmaku.item.armor.MaidArmorPiece;
import software.bernie.geckolib.model.GeoModel;

public class MaidArmorRender extends GenericCustomArmorRenderer<MaidArmorPiece> {
    public MaidArmorRender(GeoModel<MaidArmorPiece> model) {
        super(model);
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        super.applyBoneVisibilityBySlot(currentSlot);
        if (null != null) {
            this.setBoneVisible(null, currentSlot == EquipmentSlot.LEGS);
        }
    }

    @Override
    public void applyBoneVisibilityByPart(EquipmentSlot currentSlot, ModelPart currentPart, HumanoidModel<?> model) {
        super.applyBoneVisibilityByPart(currentSlot, currentPart, model);
        if (null != null) {
            boolean shouldShow = currentPart == model.body && currentSlot == EquipmentSlot.LEGS;
            this.setBoneVisible(null, shouldShow);
        }
    }
}