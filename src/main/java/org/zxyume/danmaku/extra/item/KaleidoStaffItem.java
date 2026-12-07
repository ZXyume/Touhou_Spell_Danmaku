package org.zxyume.danmaku.extra.item;

import com.mojang.logging.LogUtils;
import dev.xkmc.youkaishomecoming.content.capability.GrazeHelper;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import io.redspace.ironsspellbooks.item.weapons.StaffTier;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.zxyume.danmaku.capabilities.AmmoCores;
import org.zxyume.danmaku.capabilities.VolleyCore;
import org.zxyume.danmaku.client.TooltipBuilder;

/**
 * 万花币——弹幕的发射装置。
 *
 * <p>右键打出一轮齐射（主炮 + 子机）；装填/卸下弹幕靠"手持弹幕右键万花币格子"的交互，
 * 由 {@code AmmoLoader} 与 {@code AmmoActionPacket} 处理，物品本身不打开任何界面。
 *
 * <p>规则：
 * <ul>
 *   <li>冷却走原版物品冷却（以 Item 为键，所有万花币共享）；</li>
 *   <li>弹幕战禁用（{@link GrazeHelper#forbidDanmaku}）期间完全静默；</li>
 *   <li>属性保留：法力恢复 +30%（近战 5 伤害 / 2 攻速由 {@link StaffTier} 提供）。</li>
 * </ul>
 */
public class KaleidoStaffItem extends StaffItem {

    public static final double MANA_REGEN = 0.30;

    public static final float ATTACK_DAMAGE = 4.0F;

    public static final float ATTACK_SPEED = -2.0F;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RARITY_NAME = "KALEIDO_COIN";
    private static Rarity kaleidoRarity;

    /**
     * 万花币专用稀有度（品红色名称）；创建失败时退回 {@link Rarity#RARE}。
     */
    public static Rarity kaleidoRarity() {
        if (kaleidoRarity != null) {
            return kaleidoRarity;
        }

        try {
            kaleidoRarity = Rarity.create(RARITY_NAME, ChatFormatting.LIGHT_PURPLE);
        } catch (Throwable error) {
            LOGGER.debug("[danmaku] could not create the KALEIDO_COIN rarity, falling back to RARE", error);
            kaleidoRarity = Rarity.RARE;
        }
        return kaleidoRarity;
    }

    public KaleidoStaffItem(Properties properties) {
        super(properties, new StaffTier(
            ATTACK_DAMAGE,
            ATTACK_SPEED,
            new AttributeContainer(() -> AttributeRegistry.MANA_REGEN.get(), MANA_REGEN, Operation.MULTIPLY_BASE)
        ));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        LOGGER.info("[danmaku] coin use side={} hand={}", level.isClientSide(), hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer caster)) {
            return InteractionResultHolder.fail(stack);
        }

        // 禁射期间与 YHC 的弹幕/激光/符卡一致：不发提示
        if (GrazeHelper.forbidDanmaku(player)) {
            return InteractionResultHolder.fail(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.success(stack);
        }

        // 弹种是每枚币独立的：直接读这枚币自己的 NBT
        int cooldown = AmmoCores.read(stack).fireVolley(caster, MagicData.getPlayerMagicData(player), stack);
        if (cooldown <= 0) {
            return InteractionResultHolder.pass(stack);
        }

        player.getCooldowns().addCooldown(this, cooldown);
        return InteractionResultHolder.success(stack);
    }

    /**
     * 服务端在背包里每 tick 都保证这枚币有持久身份（{@code KaleidoId}）。
     *
     * <p>装卸时客户端无法安全地改 NBT（改了服务端也收不到），所以身份必须在服务端先补齐：
     * 这样客户端发过去的 {@code coinId} 永远非空，服务端靠它在背包/双手里精确定位这枚币，
     * 不再依赖“服务端以为的光标/手持/槽位”。</p>
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide() && entity instanceof net.minecraft.world.entity.player.Player) {
            AmmoCores.idOf(stack);
        }
    }
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        // 弹种、伤害与装填状态来自客户端能力，拼装逻辑放在客户端工具类
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TooltipBuilder.append(stack, tooltip));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
