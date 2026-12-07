package org.zxyume.danmaku.menu;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, DanmakuSpellMod.MODID);

    public static final RegistryObject<MenuType<KaleidoMenu>> KALEIDO = MENUS.register(
        "kaleido",
        () -> IForgeMenuType.create((id, inventory, buffer) -> {
            int hand = buffer.readVarInt();
            return new KaleidoMenu(id, inventory, inventory.player.getItemInHand(
                hand == 1 ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND));
        })
    );

    private ModMenus() {
    }
}