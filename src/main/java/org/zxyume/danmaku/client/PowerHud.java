package org.zxyume.danmaku.client;

import org.zxyume.danmaku.capabilities.VolleyAmmo;

import org.zxyume.danmaku.DanmakuSpellMod;

import org.zxyume.danmaku.extra.TlmPoints;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import org.zxyume.danmaku.extra.PowerMath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.zxyume.danmaku.capabilities.VolleyCore;


/**
 * 手持万花币时在左上角显示 P 点（与 TLM 手执御币时的 HUD 完全同款）。
 *
 * <p>TLM 的 {@code ShowPowerEvent} 画法：P 点物品图标画在 {@code (5, 5)}，文本
 * {@code String.format("%s:%.2f", ChatFormatting.BOLD, power)} 画在 {@code (20, 10)}、颜色 {@code 0xFFFFFF}。
 * 这里照抄，只是把触发条件换成"主手或副手是万花币"。
 */
@EventBusSubscriber(
    modid = DanmakuSpellMod.MODID,
    value = {Dist.CLIENT},
    bus = EventBusSubscriber.Bus.FORGE
)
public final class PowerHud {
    private static final String MOD_ID = "touhou_little_maid";
    private static final int ICON_X = 5;
    private static final int ICON_Y = 5;
    private static final int TEXT_X = 20;
    private static final int TEXT_Y = 10;
    private static final int TEXT_COLOR = 0xFFFFFF;

    private PowerHud() {
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !holdingStaff(player)) {
            return;
        }

        if (!ModList.get().isLoaded(MOD_ID)) {
            return;
        }

        try {
            Hud.draw(event.getGuiGraphics(), Minecraft.getInstance().font, TlmPoints.points(player));
        } catch (Throwable throwable) {
            // TLM 缺席 / 能力未就绪：静默跳过，不影响界面
        }
    }

    private static boolean holdingStaff(LocalPlayer player) {
        return !VolleyAmmo.heldCoin(player).isEmpty();
    }

    private static final class Hud {
        private static ItemStack icon;

        private static void draw(GuiGraphics graphics, Font font, float power) {
            if (icon == null) {
                icon = com.github.tartaricacid.touhoulittlemaid.init.InitItems.POWER_POINT.get().getDefaultInstance();
            }

            if (icon != null && !icon.isEmpty()) {
                graphics.renderItem(icon, ICON_X, ICON_Y);
            }

            graphics.drawString(font, String.format("%s:%.2f", ChatFormatting.BOLD, power), TEXT_X, TEXT_Y, TEXT_COLOR);
            RenderSystem.enableBlend();
        }
    }
}
