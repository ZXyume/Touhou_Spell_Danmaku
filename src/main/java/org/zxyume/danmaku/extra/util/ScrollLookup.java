package org.zxyume.danmaku.extra.util;

import com.mojang.logging.LogUtils;
import dev.xkmc.l2library.util.raytrace.RayTraceUtil.ServerTarget;
import dev.xkmc.l2library.util.raytrace.RayTraceUtil;
import dev.xkmc.youkaishomecoming.content.item.danmaku.ISpellItem;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager.SelectionOption;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.zxyume.danmaku.extra.CardLoadout;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * 符卡与轮盘的统一查询入口。
 *
 * <p>原 {@code CardStacks}（符卡读取/释放/冷却）与 {@code ScrollScanner}（轮盘/背包/饰品扫描）
 * 合并到这一个类：外层方法处理符卡本身，嵌套的 {@link Wheel} 负责扫描法术轮盘。</p>
 */
public final class ScrollLookup {
    public static final String SLOT = "spell_card";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double TARGET_RANGE = 64.0;
    private static final int FALLBACK_COOLDOWN = 200;
    private static final Map<Class<?>, Boolean> NEEDS_TARGET = new ConcurrentHashMap<>();

    private ScrollLookup() {
    }

    public static ItemStack getCard(Player player) {
        Optional<ICurioStacksHandler> handler = CuriosApi.getCuriosInventory(player)
            .map(inventory -> inventory.getCurios().get(SLOT));

        return handler.map(slot -> slot.getStacks().getStackInSlot(0)).orElse(ItemStack.EMPTY);
    }

    public static boolean hasCard(Player player) {
        if (player == null) {
            return false;
        }
        ItemStack card = getCard(player);
        return !card.isEmpty() && card.getItem() instanceof ISpellItem;
    }

    public static boolean isOnCooldown(Player player, Item item) {
        return player.getCooldowns().isOnCooldown(item);
    }

    public static void addCooldown(Player player, Item item, double factor) {
        int base = baseCooldown(item);
        int ticks = Math.max(1, (int)Math.round((double)base * factor));
        player.getCooldowns().addCooldown(item, ticks);
    }

    private static int baseCooldown(Item item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        return id == null ? FALLBACK_COOLDOWN : CardLoadout.cooldownFor(id.toString());
    }

    /**
     * 释放玩家符卡槽中的符卡。
     *
     * @return true 表示成功释放并进入冷却
     */
    public static boolean release(ServerPlayer player) {
        ItemStack card = getCard(player);
        if (card.isEmpty()) {
            return fail(player, "no_card");
        }

        Item item = card.getItem();
        if (!(item instanceof ISpellItem spellCard)) {
            return fail(player, "not_spell_card");
        }
        if (isOnCooldown(player, item)) {
            return fail(player, "cooldown");
        }

        boolean needsTarget = requiresTarget(item);
        UUID playerId = player.getUUID();
        if (needsTarget) {
            aimAt(player, playerId);
        }

        boolean cast;
        try {
            cast = spellCard.castSpell(card, player, false, false);
        } catch (Throwable error) {
            LOGGER.debug("[danmaku] spell card cast failed", error);
            cast = false;
        } finally {
            if (needsTarget) {
                RayTraceUtil.TARGET_MAP.remove(playerId);
            }
        }

        if (!cast) {
            return fail(player, "failed");
        }
        addCooldown(player, item, 1.0);
        return true;
    }

    private static boolean fail(ServerPlayer player, String message) {
        player.displayClientMessage(Component.translatable("message.touhou_spell_danmaku." + message), true);
        return false;
    }

    private static void aimAt(ServerPlayer player, UUID playerId) {
        RayTraceUtil.TARGET_MAP.remove(playerId);
        EntityHitResult hit = RayTraceUtil.rayTraceEntity(
            player, TARGET_RANGE, entity -> isTargetable(entity, player)
        );
        if (hit != null) {
            RayTraceUtil.TARGET_MAP.put(playerId, new ServerTarget(hit.getEntity().getUUID()));
        }
    }

    private static boolean isTargetable(Entity entity, ServerPlayer caster) {
        return entity instanceof LivingEntity && entity != caster;
    }

    public static boolean requiresTarget(ItemStack stack) {
        return !stack.isEmpty() && requiresTarget(stack.getItem());
    }

    private static boolean requiresTarget(Item item) {
        return NEEDS_TARGET.computeIfAbsent(item.getClass(), ScrollLookup::readNeedsTarget);
    }

    /**
     * 读取 YHC 符卡的私有 {@code requireTarget} 字段；读不到时按"需要目标"处理。
     */
    private static boolean readNeedsTarget(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField("requireTarget");
                field.setAccessible(true);
                return field.getBoolean(null);
            } catch (NoSuchFieldException notDeclaredHere) {
                continue;
            } catch (Throwable error) {
                LOGGER.debug("[danmaku] could not read requireTarget from {}", type.getName(), error);
                return true;
            }
        }

        LOGGER.debug("[danmaku] {} has no requireTarget field, assuming it needs a target", type.getName());
        return true;
    }

    public static final class Wheel {
        private Wheel() {
        }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CACHE_TICKS = 10;
    private static final String MAINHAND = "mainhand";
    private static final String OFFHAND = "offhand";
    private static final EquipmentSlot[] EQUIP_SLOTS = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD,
        EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Map<UUID, Snapshot> CACHE = new ConcurrentHashMap<>();

    /**
     * 一次扫描的结果。
     *
     * @param ids      轮盘里可达的法术 id
     * @param levels   每个法术的基础等级
     * @param until    缓存到期 tick
     * @param reliable 扫描是否可信（false = 来源不可用或出过异常）
     */
    public record Snapshot(Set<String> ids, Map<ResourceLocation, Integer> levels, long until, boolean reliable) {
    }

    public static Set<String> spellIds(Player player) {
        return snapshot(player).ids();
    }

    public static Map<ResourceLocation, Integer> baseLevels(Player player) {
        return snapshot(player).levels();
    }

    public static int baseLevel(Player player, ResourceLocation spellId) {
        Integer level = baseLevels(player).get(spellId);
        return level == null ? -1 : level;
    }

    public static void forgetPlayer(UUID id) {
        if (id != null) {
            CACHE.remove(id);
        }
    }

    public static Snapshot snapshot(Player player) {
        UUID id = player.getUUID();
        long now = (long)player.tickCount;

        Snapshot cached = CACHE.get(id);
        if (cached != null && now < cached.until()) {
            return cached;
        }

        Scan scan = new Scan();
        scanCurios(player, scan);
        for (EquipmentSlot slot : EQUIP_SLOTS) {
            scanStack(player.getItemBySlot(slot), slotName(slot), scan);
        }
        scanSelectionManager(player, scan);

        Snapshot fresh = new Snapshot(Set.copyOf(scan.ids), Map.copyOf(scan.levels), now + CACHE_TICKS, scan.reliable);
        CACHE.put(id, fresh);
        return fresh;
    }

    private static String slotName(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> MAINHAND;
            case OFFHAND -> OFFHAND;
            default -> slot.getName();
        };
    }

    private static void scanCurios(Player player, Scan scan) {
        try {
            Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
            if (inventory.isEmpty()) {
                // 能力尚未挂上（登录/传送瞬间）：本次结论不可信
                scan.unreliable();
                return;
            }

            for (Map.Entry<String, ICurioStacksHandler> entry : inventory.get().getCurios().entrySet()) {
                ICurioStacksHandler handler = entry.getValue();
                if (handler == null) {
                    continue;
                }
                int slots = handler.getStacks().getSlots();
                for (int i = 0; i < slots; i++) {
                    scanStack(handler.getStacks().getStackInSlot(i), entry.getKey(), scan);
                }
            }
        } catch (Throwable error) {
            scan.unreliable();
            LOGGER.debug("[danmaku] curio scan failed", error);
        }
    }

    private static void scanSelectionManager(Player player, Scan scan) {
        try {
            for (SelectionOption option : new SpellSelectionManager(player).getAllSpells()) {
                SpellData data = option.spellData;
                if (data != null && data.getSpell() != null) {
                    scan.ids.add(data.getSpell().getSpellId());
                }
            }
        } catch (Throwable error) {
            scan.unreliable();
            LOGGER.debug("[danmaku] SpellSelectionManager scan failed", error);
        }
    }

    private static void scanStack(ItemStack stack, String slot, Scan scan) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        try {
            if (!ISpellContainer.isSpellContainer(stack)) {
                return;
            }

            ISpellContainer container = ISpellContainer.get(stack);
            if (container == null || !container.isSpellWheel()) {
                return;
            }
            if (container.mustEquip() && (MAINHAND.equals(slot) || OFFHAND.equals(slot))) {
                return;
            }

            for (SpellSlot spellSlot : container.getActiveSpells()) {
                SpellData data = spellSlot == null ? null : spellSlot.spellData();
                if (data == null || data.getSpell() == null) {
                    continue;
                }

                scan.ids.add(data.getSpell().getSpellId());
                scan.mergeLevel(data.getSpell().getSpellResource(), data.getLevel());
            }
        } catch (Throwable error) {
            scan.unreliable();
            LOGGER.debug("[danmaku] spell container scan failed", error);
        }
    }

    private static final class Scan {
        private final Set<String> ids = new HashSet<>();
        private final Map<ResourceLocation, Integer> levels = new HashMap<>();
        private boolean reliable = true;

        private void unreliable() {
            this.reliable = false;
        }

        private void mergeLevel(ResourceLocation spellId, int level) {
            Integer current = this.levels.get(spellId);
            if (current == null || level > current) {
                this.levels.put(spellId, level);
            }
        }
    }
    }
}