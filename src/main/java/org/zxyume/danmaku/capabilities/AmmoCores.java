package org.zxyume.danmaku.capabilities;

import com.mojang.logging.LogUtils;
import dev.xkmc.youkaishomecoming.content.item.danmaku.DanmakuItem;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/**
 * 万花币的弹种存储（每枚币独立）。
 *
 * <p>弹种不再挂在玩家能力上，而是写进万花币自己的 NBT：
 * <pre>
 *   { "DanmakuAmmo": { ...ItemStackHandler 的 NBT... }, "KaleidoId": "&lt;uuid&gt;" }
 * </pre>
 * 因此 A 币装 a/b、B 币装 c/d、新合成的 C 币各自独立；新币出厂时两个槽都是空的。</p>
 *
 * <p>没有 {@code DanmakuAmmo} 标签时视为"出厂状态"：主炮 = 红色环玉、子机 = 空。
 * 这个默认值只在内存里生效，直到第一次装填/卸下把它写进 NBT —— 卸载掉默认弹种后不会自己长回来。</p>
 *
 * <p>{@code KaleidoId} 是这枚币的持久身份，用于把排队中的激光连发绑定到具体的币上；
 * 切换成另一枚币时身份不同，排程会被立刻清掉。</p>
 */
public final class AmmoCores {

    public static final String TAG_AMMO = "DanmakuAmmo";
    public static final String TAG_ID = "KaleidoId";

    private static final Logger LOGGER = LogUtils.getLogger();

    private AmmoCores() {
    }

    public static VolleyCore read(ItemStack coin) {
        VolleyCore core = new VolleyCore();
        if (coin == null || coin.isEmpty()) {
            return core;
        }

        CompoundTag tag = coin.getTagElement(TAG_AMMO);
        if (tag == null) {
            // 新合成 / 从未装填过的币：主炮与子机都为空
            return core;
        }

        try {
            core.deserializeNBT(tag);
        } catch (Throwable error) {
            LOGGER.debug("[danmaku] could not read the ammo of a kaleido coin, treating it as empty", error);
        }
        return core;
    }

    public static void write(ItemStack coin, VolleyCore core) {
        if (coin == null || coin.isEmpty() || core == null) {
            return;
        }
        coin.getOrCreateTag().put(TAG_AMMO, core.serializeNBT());
    }

    public static String idOf(ItemStack coin) {
        if (coin == null || coin.isEmpty()) {
            return "";
        }
        CompoundTag tag = coin.getOrCreateTag();
        String id = tag.getString(TAG_ID);
        if (id.isEmpty()) {
            id = UUID.randomUUID().toString();
            tag.putString(TAG_ID, id);
        }
        return id;
    }

}
