package org.zxyume.danmaku.client;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.zxyume.danmaku.menu.KaleidoMenu;

/**
 * 万花币装卸界面。
 *
 * <p>背景是 {@code danmaku_ammo.png} 的左上 176×166；界面顶部不显示任何标题/文字
 * （{@link #renderLabels} 留空），只有阴阳玉与左右两个弹幕槽。</p>
 */
public class KaleidoScreen extends AbstractContainerScreen<KaleidoMenu> {
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation(DanmakuSpellMod.MODID, "textures/gui/kaleido_panel.png");

    public KaleidoScreen(KaleidoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }
}