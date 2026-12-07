package org.zxyume.danmaku.network;

import org.zxyume.danmaku.DanmakuSpellMod;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import org.zxyume.danmaku.network.packet.OpenKaleidoPacket;


public class NetChannel {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(DanmakuSpellMod.MODID, "main"), () -> "1.0", s -> true, s -> true
    );

    public static void init() {
        int id = 0;
        CHANNEL.messageBuilder(OpenKaleidoPacket.class, ++id, NetworkDirection.PLAY_TO_SERVER)
            .encoder(OpenKaleidoPacket::encode)
            .decoder(OpenKaleidoPacket::decode)
            .consumerMainThread(OpenKaleidoPacket::handle)
            .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
