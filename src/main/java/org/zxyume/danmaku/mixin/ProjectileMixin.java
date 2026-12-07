package org.zxyume.danmaku.mixin;

import dev.xkmc.youkaishomecoming.content.entity.danmaku.IYHDanmaku;
import dev.xkmc.youkaishomecoming.content.entity.danmaku.YHBaseDanmakuEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.zxyume.danmaku.util.ImmunityRules;

@Mixin(
    value = {YHBaseDanmakuEntity.class},
    remap = false
)
public abstract class ProjectileMixin {
    @Inject(
        method = {"onHitEntity"},
        at = {@At("HEAD")},
        remap = false,
        require = 0
    )
    private void touhou_spell_danmaku$bypassInvulnerability(EntityHitResult entityHitResult, CallbackInfo callbackInfo) {
        ImmunityRules.bypassInvulnerability((IYHDanmaku)this, entityHitResult.getEntity());
    }
}
