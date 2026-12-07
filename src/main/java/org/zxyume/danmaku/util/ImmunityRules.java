package org.zxyume.danmaku.util;

import dev.xkmc.youkaishomecoming.content.entity.danmaku.IYHDanmaku;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.entity.PartEntity;

public final class ImmunityRules {
    private ImmunityRules() {
    }

    /**
     * Player-owned danmaku ignores the target's danmaku invulnerability window.
     *
     * <p>Youkai's Homecoming implements its own repeat-hit guard inside
     * {@code IYHDanmaku#hurtTarget}: when the target is still inside a hurt window
     * ({@code LivingEntity#hurtTime} &gt; 0, SRG {@code hurtTime}) and the last damage came from
     * another {@code IYHDanmaku}, the hit is dropped. Clearing {@code hurtTime} before the hit is
     * therefore what lets a rapid-fire barrage land every bullet.</p>
     *
     * <p>{@code Entity#invulnerableTime} ({@code invulnerableTime}) does not need clearing here: danmaku
     * damage is registered in {@code minecraft:bypasses_cooldown} by the YHC datapack.</p>
     */
    public static void bypassInvulnerability(IYHDanmaku iYHDanmaku, Entity entity) {
        Entity entity2 = iYHDanmaku.self().getOwner();
        if (entity2 instanceof Player) {
            while (entity instanceof PartEntity) {
                entity = ((PartEntity)entity).getParent();
            }

            if (entity instanceof LivingEntity entity3) {
                entity3.hurtTime = 0;
            }
        }
    }
}
