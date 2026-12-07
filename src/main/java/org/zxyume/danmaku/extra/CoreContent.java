package org.zxyume.danmaku.extra;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.zxyume.danmaku.DanmakuSpellMod;

/**
 * 弹幕内容的共享常量与"当前实例"引用。
 *
 * <p>注册工作全部在 {@code init} 包（{@link org.zxyume.danmaku.init.ItemRegistry}、
 * {@code SpellCatalog}、{@code EffectRegistry}），这里只保留：
 * <ul>
 *   <li>弹幕学派 id（多个法术/属性引用它）；</li>
 *   <li>注册 lambda 回填的静态实例（{@link #MULTI_EFFECT} 等），供运行期逻辑直接取用；</li>
 *   <li>创造标签内容（{@link #onBuildCreativeTab}）。</li>
 * </ul>
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    bus = Bus.MOD
)
public final class CoreContent {
    public static final ResourceLocation DANMAKU_SCHOOL = DanmakuSpellMod.id("danmaku");
    private static final ResourceKey<CreativeModeTab> EQUIPMENT_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, DanmakuSpellMod.id("spellbook_equipment"));

    public static Item DANMAKU_ORB;
    public static Item DANMAKU_GRIMOIRE;
    public static MobEffect MULTI_EFFECT;
    public static AbstractSpell CAST_SPELL_CARD;

    private CoreContent() {
    }

    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(EQUIPMENT_TAB)) {
            if (DANMAKU_ORB != null) {
                event.accept(() -> DANMAKU_ORB);
            }

            if (DANMAKU_GRIMOIRE != null) {
                event.accept(() -> DANMAKU_GRIMOIRE);
            }
        }
    }
}
