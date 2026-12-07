package org.zxyume.danmaku.init;

import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.zxyume.danmaku.DanmakuSpellMod;
import org.zxyume.danmaku.compat.DurabilityRules;
import org.zxyume.danmaku.extra.CoreContent;
import org.zxyume.danmaku.extra.item.GrimoireItem;
import org.zxyume.danmaku.extra.item.WheelOrbItem;
import org.zxyume.danmaku.extra.item.KaleidoStaffItem;
import org.zxyume.danmaku.item.armor.MaidArmorPiece;

/**
 * 物品注册的唯一入口：{@code danmaku_upgrade_orb} / {@code danmaku_grimoire} 与其它物品
 * 统一在这里注册，避免漏模型 / 漏创造标签。
 *
 * <p>{@link CoreContent#DANMAKU_ORB} / {@link CoreContent#DANMAKU_GRIMOIRE} 这两个静态字段
 * 仍在注册 lambda 里赋值，保持既有引用（创造标签、客户端渲染器注册）不变。
 */
public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DanmakuSpellMod.MODID);

    public static final RegistryObject<Item> MAID_CHESTPLATE = ITEMS.register(
        "maid_jacket", () -> new MaidArmorPiece(Type.CHESTPLATE, DurabilityRules.armor(ItemPropertiesHelper.equipment().rarity(Rarity.EPIC)))
    );
    public static final RegistryObject<Item> MAID_LEGGINGS = ITEMS.register(
        "maid_skirt", () -> new MaidArmorPiece(Type.LEGGINGS, DurabilityRules.armor(ItemPropertiesHelper.equipment().rarity(Rarity.EPIC)))
    );
    public static final RegistryObject<Item> MAID_BOOTS = ITEMS.register(
        "maid_shoes", () -> new MaidArmorPiece(Type.BOOTS, DurabilityRules.armor(ItemPropertiesHelper.equipment().rarity(Rarity.EPIC)))
    );

    public static final RegistryObject<Item> KALEIDO_COIN = ITEMS.register(
        "kaleido_coin",
        () -> new KaleidoStaffItem(ItemPropertiesHelper.equipment(1).rarity(KaleidoStaffItem.kaleidoRarity()).fireResistant())
    );

    public static final RegistryObject<Item> DANMAKU_ORB = ITEMS.register(
        "danmaku_upgrade_orb",
        () -> CoreContent.DANMAKU_ORB = new WheelOrbItem(
            ItemPropertiesHelper.material().rarity(Rarity.UNCOMMON),
            ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, DanmakuSpellMod.id("danmaku"))
        )
    );

    public static final RegistryObject<Item> DANMAKU_GRIMOIRE = ITEMS.register(
        "danmaku_grimoire",
        () -> CoreContent.DANMAKU_GRIMOIRE = new GrimoireItem(
            ItemPropertiesHelper.equipment(1).rarity(Rarity.RARE).fireResistant()
        )
    );

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
