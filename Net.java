package com.example.bossrush;

import com.example.bossrush.client.ClientCombat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class Net {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BossRush.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public enum Phase { INTRO, GAME, FINISH, BREAK, END }

    /** Сервер -> клиент */
    public record State(Phase phase, int mobId, boolean boss, int game, int round, int total, int lives, int style) {
        void write(FriendlyByteBuf b) {
            b.writeEnum(phase); b.writeVarInt(mobId); b.writeBoolean(boss); b.writeVarInt(game);
            b.writeVarInt(round); b.writeVarInt(total); b.writeVarInt(lives); b.writeVarInt(style);
        }
        static State read(FriendlyByteBuf b) {
            return new State(b.readEnum(Phase.class), b.readVarInt(), b.readBoolean(), b.readVarInt(),
                    b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt());
        }
    }

    /** Клиент -> сервер */
    public record Result(boolean win, boolean surrender) {
        void write(FriendlyByteBuf b) { b.writeBoolean(win); b.writeBoolean(surrender); }
        static Result read(FriendlyByteBuf b) { return new Result(b.readBoolean(), b.readBoolean()); }
    }

    public static void register() {
        CHANNEL.registerMessage(0, State.class, State::write, State::read, Net::onState);
        CHANNEL.registerMessage(1, Result.class, Result::write, Result::read, Net::onResult);
    }

    private static void onState(State msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientCombat.handle(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void onResult(Result msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) CombatManager.result(player, msg);
        });
        ctx.get().setPacketHandled(true);
    }

    public static void send(ServerPlayer player, State msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void send(Result msg) { CHANNEL.sendToServer(msg); }
}
