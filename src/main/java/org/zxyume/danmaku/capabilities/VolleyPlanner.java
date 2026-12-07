package org.zxyume.danmaku.capabilities;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.PowerMath;
import org.zxyume.danmaku.extra.StackLevels;
import org.zxyume.danmaku.init.SpellCatalog;
import org.zxyume.danmaku.init.StatRegistry;

/**
 */
public final class VolleyPlanner {

    public record Plan(
        ItemStack mainAmmo,
        ItemStack optionAmmo,
        float mainMul,
        float optionMul,
        int optionCount,
        boolean powered,
        boolean mainLaser,
        boolean optionLaser,
        double mainCost,
        double optionCost
    ) {
    }

    private VolleyPlanner() {
    }

    public static Plan plan(Player player, ItemStack main, ItemStack option, double optionCostFactor) {
        boolean powered = player.hasEffect(CoreContent.MULTI_EFFECT);
        // 效果激活时等级至少按 1 级算：法术本体 minLevel 就是 1，界面提示也按 1 级显示；
        // 若这里允许 0 级，会出现“提示 +30% 主炮 / 2 子机，实际 1.0 倍 / 1 子机”的不一致。
        int level = powered ? Math.max(1, StackLevels.activeLevel(player, SpellCatalog.TEARS_UP.get())) : 0;
        int powerAmp = powered ? (int)Math.floor(PowerMath.percentForLevel(level, player)) : 0;
        int extraOptions = Math.max(0, (int)Math.round(player.getAttributeValue((Attribute)StatRegistry.D_OPTION.get())) - 1);

        float mainMul = (float)(1.0 + (double)powerAmp / 100.0);
        float optionMul = (float)(0.5 * (1.0 + (double)powerAmp / 100.0));
        int optionCount = option.isEmpty() ? 0 : PowerMath.optionCount(level, extraOptions);

        return new Plan(
            main,
            option,
            mainMul,
            optionMul,
            optionCount,
            powered,
            VolleyCore.isLongLaser(main),
            VolleyCore.isLongLaser(option),
            VolleyCore.bulletCost(main, 1.0),
            VolleyCore.bulletCost(option, 1.0) * optionCostFactor
        );
    }
}
