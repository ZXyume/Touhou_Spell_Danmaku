package org.zxyume.danmaku.capabilities;

import org.zxyume.danmaku.extra.TlmPoints;

import dev.xkmc.l2library.util.raytrace.RayTraceUtil;
import dev.xkmc.youkaishomecoming.content.capability.GrazeHelper;
import dev.xkmc.youkaishomecoming.content.entity.danmaku.ItemDanmakuEntity;
import dev.xkmc.youkaishomecoming.content.entity.danmaku.ItemLaserEntity;
import dev.xkmc.youkaishomecoming.content.item.danmaku.DanmakuItem;
import dev.xkmc.youkaishomecoming.init.registrate.YHDanmaku.Laser;
import dev.xkmc.youkaishomecoming.content.item.danmaku.LaserItem;
import dev.xkmc.youkaishomecoming.content.spell.item.SpellContainer;
import dev.xkmc.youkaishomecoming.init.data.YHModConfig;
import dev.xkmc.youkaishomecoming.init.registrate.YHEntities;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.PowerMath;

import org.zxyume.danmaku.extra.item.KaleidoStaffItem;
import org.zxyume.danmaku.init.StatRegistry;
import org.zxyume.danmaku.util.AmmoStats;
import org.zxyume.danmaku.util.TuningTable;
import org.zxyume.danmaku.util.OptionGeometry;

/**
 * 弹种存储（0 = 主炮、1 = 子机）与齐射发射管线。
 *
 * <p>一次右键：主炮 1 发 + 子机 N 枚同刻发射（N = {@code 1 + 火力全开等级}，无上限）。
 * 扣蓝顺序为主炮 → 子机；子机法力不够发满时只发 1 枚，仍不够则跳过子机。
 * 0 tick 一发未出则不进冷却、不排程。
 *
 * <p>冷却与额外发射取决于槽位是 A（非激光 / 短激光 / 空）还是 B（长激光）：
 * <table>
 *   <tr><th>主炮</th><th>子机</th><th>冷却</th><th>额外发射</th></tr>
 *   <tr><td>A</td><td>A</td><td>20t</td><td>无</td></tr>
 *   <tr><td>A</td><td>B</td><td>40t</td><td>主炮 @20t</td></tr>
 *   <tr><td>B</td><td>A</td><td>80t</td><td>子机 @20/40/60t</td></tr>
 *   <tr><td>B</td><td>B</td><td>80t</td><td>子机 @40t</td></tr>
 * </table>
 *
 * <p>弹种、倍率、火力提升状态在 0 tick 全部快照；法力只在每次发射真正触发时结算。
 */
public class VolleyCore extends ItemStackHandler {

    public static final int MAIN_SLOT = 0;
    public static final int OPTION_SLOT = 1;

    private static final double POWER_COST_PER_MANA = 0.003;

    private static final double OPTION_FIRE_COST_FACTOR = 0.5;

    private static final double MANA_EPSILON = 1.0E-4;

    public VolleyCore() {
        super(2);
    }

    @Override
    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        return isAmmo(stack);
    }

    public static boolean isAmmo(ItemStack stack) {
        return VolleyAmmo.isAmmo(stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    // ------------------------------------------------------------------ 齐射

    /**
     * 触发一次齐射。
     *
     * @return 冷却 tick；{@code 0} 表示一发未出（不进入冷却）
     */
    public int fireVolley(ServerPlayer player, MagicData magicData, ItemStack coin) {
        ItemStack main = this.getStackInSlot(MAIN_SLOT);
        ItemStack option = this.getStackInSlot(OPTION_SLOT);
        if (main.isEmpty() && option.isEmpty()) {
            return 0;
        }
        if (magicData == null || GrazeHelper.forbidDanmaku(player)) {
            return 0;
        }

        VolleyPlanner.Plan plan = VolleyPlanner.plan(player, main, option, OPTION_FIRE_COST_FACTOR);
        double mana = magicData.getMana();

        boolean mainFired = fireMainNow(player, magicData, plan, mana);
        if (mainFired) {
            mana -= plan.mainCost();
        }

        int optionFired = fireOptionsNow(player, magicData, plan, mana);
        if (!mainFired && optionFired <= 0) {
            return 0;
        }

        // 激光槽位这一轮实际 0 发（法力不足被跳过）→ 本次按 A 处理
        boolean mainLaser = plan.mainLaser() && mainFired;
        boolean optionLaser = plan.optionLaser() && optionFired > 0;

        int cooldown = cooldownFor(mainLaser, optionLaser);
        VolleyFiring.playFireSound(player);
        VolleyScheduler.scheduleExtras(player, plan, mainLaser, optionLaser, AmmoCores.idOf(coin));
        return cooldown;
    }

    private boolean fireMainNow(ServerPlayer player, MagicData magicData, VolleyPlanner.Plan plan, double mana) {
        if (plan.mainAmmo().isEmpty() || mana + MANA_EPSILON < plan.mainCost()) {
            return false;
        }

        magicData.addMana((float)(-plan.mainCost()));
        shootMain(player, plan.mainAmmo(), plan.mainMul());
        VolleyFiring.consumePower(player, plan.powered(), baseDamageOf(plan.mainAmmo()), plan.mainMul());
        return true;
    }

    private int fireOptionsNow(ServerPlayer player, MagicData magicData, VolleyPlanner.Plan plan, double mana) {
        ItemStack option = plan.optionAmmo();
        int count = plan.optionCount();
        if (option.isEmpty() || count <= 0) {
            return 0;
        }

        double totalCost = plan.optionCost() * (double)count;
        if (mana + MANA_EPSILON >= totalCost) {
            magicData.addMana((float)(-totalCost));
            shootOptions(player, option, plan.optionMul(), count);
            return count;
        }

        if (mana + MANA_EPSILON >= plan.optionCost()) {
            magicData.addMana((float)(-plan.optionCost()));
            shootOptions(player, option, plan.optionMul(), 1);
            return 1;
        }

        return 0;
    }

    /**
     * 推进排队射击（由 {@code CoreEvents} 每 tick 调用）。
     *
     * <p>每条排程在触发当刻结算法力；死亡 / 禁射 / 万花币离手时清空剩余排程。
     */
        public void tickQueue(ServerPlayer player, MagicData magicData, ItemStack coin) {
        VolleyTicker.tickQueue(this, player, magicData, coin);
    }

    void fireScheduled(ServerPlayer player, MagicData magicData, VolleyQueue.PendingShot shot) {
        double cost = VolleyCore.bulletCost(shot.ammo(), 1.0) * (shot.option() ? OPTION_FIRE_COST_FACTOR : 1.0);
        double mana = magicData.getMana();

        if (shot.option()) {
            fireQueuedOptions(player, magicData, shot, cost, mana);
            return;
        }

        if (mana + MANA_EPSILON >= cost) {
            magicData.addMana((float)(-cost));
            shootMain(player, shot.ammo(), shot.damageMul());
            VolleyFiring.playFireSound(player);
            VolleyFiring.consumePower(player, shot.powered(), baseDamageOf(shot.ammo()), shot.damageMul());
        }
    }

    void fireQueuedOptions(ServerPlayer player, MagicData magicData, VolleyQueue.PendingShot shot, double cost, double mana) {
        int count = shot.count();
        if (count > 0 && mana + MANA_EPSILON >= cost * (double)count) {
            magicData.addMana((float)(-cost * (double)count));
            shootOptions(player, shot.ammo(), shot.damageMul(), count);
            VolleyFiring.playFireSound(player);
            return;
        }

        if (mana + MANA_EPSILON >= cost) {
            magicData.addMana((float)(-cost));
            shootOptions(player, shot.ammo(), shot.damageMul(), 1);
            VolleyFiring.playFireSound(player);
        }
    }

    public static ItemStack heldCoin(Player player) {
        return VolleyAmmo.heldCoin(player);
    }

    public static void clearQueue(UUID id) {
        VolleyQueue.clear(id);
    }

    public static boolean hasPending(UUID id) {
        return VolleyQueue.has(id);
    }

    // ------------------------------------------------------------------ 规则委托

    public static int cooldownFor(boolean mainLaser, boolean optionLaser) {
        return TuningTable.cooldown(mainLaser, optionLaser);
    }

    public static int[] extraMainTicks(boolean mainLaser, boolean optionLaser) {
        return TuningTable.extraMain(mainLaser, optionLaser);
    }

    public static int[] extraOptionTicks(boolean mainLaser, boolean optionLaser) {
        return TuningTable.extraOption(mainLaser, optionLaser);
    }

    public static double powerScale(int powerAmp) {
        return 1.0 + (double)Math.max(0, powerAmp) / 100.0;
    }

    public static boolean isLongLaser(ItemStack stack) {
        return stack.getItem() instanceof LaserItem item && item.type != Laser.PENCIL;
    }

    public static double bulletCost(ItemStack stack, double multiplier) {
        Item item = stack.getItem();
        double base;
        if (item instanceof LaserItem laser) {
            base = laser.type == Laser.PENCIL ? (double)laser.type.damage() * 2.0 : AmmoStats.LASER_MANA_COST;
        } else if (item instanceof DanmakuItem danmaku) {
            base = (double)danmaku.type.damage() * 2.0;
        } else {
            return 0.0;
        }
        return base * multiplier;
    }

    /**
     * 火力提升生效时扣 P 点：本次实际消耗法力 × 0.003。
     *
     * @param powered   0 tick 快照的火力提升状态
     * @param manaSpent 这一发（或这一批子机）真正扣掉的法力
     */
   

   

    // ------------------------------------------------------------------ 生成弹幕

    void shootMain(ServerPlayer player, ItemStack stack, float damageMul) {
        if (stack.isEmpty()) {
            return;
        }

        Vec3 eye = player.getEyePosition();
        if (stack.getItem() instanceof DanmakuItem danmaku) {
            spawnProjectile(player, stack, danmaku, eye, damageMul);
        } else if (stack.getItem() instanceof LaserItem laser) {
            spawnLaser(player, stack, laser, eye, damageMul);
        }
    }

    void shootOptions(ServerPlayer player, ItemStack stack, float damageMul, int count) {
        if (stack.isEmpty() || count <= 0) {
            return;
        }

        int total = Math.max(1, count);
        for (int index = 0; index < total; index++) {
            Vec3 pos = OptionGeometry.getOptionPos(player, index, total, player.tickCount, 1.0F);
            if (stack.getItem() instanceof DanmakuItem danmaku) {
                spawnProjectile(player, stack, danmaku, pos, damageMul);
            } else if (stack.getItem() instanceof LaserItem laser) {
                spawnLaser(player, stack, laser, pos, damageMul);
            }
        }
    }

   

    private void spawnProjectile(ServerPlayer player, ItemStack stack, DanmakuItem item, Vec3 pos, float damageMul) {
        Level level = player.level();
        ItemDanmakuEntity danmaku = new ItemDanmakuEntity((EntityType)YHEntities.ITEM_DANMAKU.get(), player, level);
        danmaku.setItem(stack.copy());
        danmaku.setPos(pos.x, pos.y, pos.z);

        float damage = VolleyFiring.danmakuDamage(player, (float)item.type.damage(), damageMul);
        float speed = 1.5F * AmmoStats.fromBullet(item.type).speedMod;
        danmaku.setup(
            damage, 40, false, item.type.bypass(),
            RayTraceUtil.getRayTerm(Vec3.ZERO, player.getXRot(), player.getYRot(), (double)speed)
        );

        level.addFreshEntity(danmaku);
        SpellContainer.track(player, danmaku);
    }

    private void spawnLaser(ServerPlayer player, ItemStack stack, LaserItem item, Vec3 pos, float damageMul) {
        Level level = player.level();
        ItemLaserEntity laser = new ItemLaserEntity((EntityType)YHEntities.ITEM_LASER.get(), player, level);
        laser.setItem(stack.copy());
        laser.setPos(pos.x, pos.y, pos.z);

        float damage = VolleyFiring.danmakuDamage(player, (float)item.type.damage(), damageMul);
        int duration = YHModConfig.COMMON.playerLaserDuration.get();
        float speedMod = AmmoStats.fromLaser(item.type).speedMod;

        if (item.type.setupLength()) {
            int delay = 4;
            float velocity = 2.0F * speedMod;
            float travel = velocity * (float)delay;
            float visualLength = item.type.visualLength();
            float lengthRatio = travel / visualLength;
            float initialVelocity = (visualLength - 1.0F) / 2.0F * velocity;

            laser.setup(damage, duration, lengthRatio, false, player.getYRot(), player.getXRot());
            laser.setupLength = true;
            laser.setupTime(1, delay, duration, 1);
            laser.setDelayedMover(initialVelocity, velocity, 1, delay);
        } else {
            laser.setup(damage, duration, 40.0F, false, player.getYRot(), player.getXRot());
        }

        level.addFreshEntity(laser);
        SpellContainer.track(player, laser);
    }

    private static double baseDamageOf(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof DanmakuItem danmaku) {
            return (double)danmaku.type.damage();
        }
        if (item instanceof LaserItem laser) {
            return (double)laser.type.damage();
        }
        return 0.0;
    }
}
