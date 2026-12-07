package org.zxyume.danmaku.network.packet;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.zxyume.danmaku.menu.KaleidoMenu;

public record OpenKaleidoPacket(int hand) {
    public static void encode(OpenKaleidoPacket msg, FriendlyByteBuf buffer) {
        buffer.writeVarInt(msg.hand());
    }

    public static OpenKaleidoPacket decode(FriendlyByteBuf buffer) {
        return new OpenKaleidoPacket(buffer.readVarInt());
    }

    public static void handle(OpenKaleidoPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            int hand = msg.hand();
            InteractionHand interactionHand = hand == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack held = player.getItemInHand(interactionHand);
            if (held.isEmpty()) {
                return;
            }
            net.minecraftforge.network.NetworkHooks.openScreen(
                player,
                new SimpleMenuProvider(
                    (id, inventory, p) -> new KaleidoMenu(id, inventory, p.getItemInHand(interactionHand)),
                    Component.translatable("gui.touhou_spell_danmaku.kaleido")),
                buffer -> buffer.writeVarInt(hand)
            );
        });
        context.setPacketHandled(true);
    }
}