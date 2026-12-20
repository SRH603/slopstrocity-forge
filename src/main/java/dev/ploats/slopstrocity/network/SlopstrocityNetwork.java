package dev.ploats.slopstrocity.network;

import dev.ploats.slopstrocity.SlopstrocityMod;
import dev.ploats.slopstrocity.network.s2c.AnimationPlayPayload;
import dev.ploats.slopstrocity.network.s2c.AnimationStopPayload;
import dev.ploats.slopstrocity.network.s2c.ScreenShakePayload;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class SlopstrocityNetwork {
    public static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            SlopstrocityMod.prefix("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static final int ANIMATION_PLAY_ID = 0;
    private static final int ANIMATION_STOP_ID = 1;
    private static final int SCREEN_SHAKE_ID = 2;

    private SlopstrocityNetwork() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static void register() {
        CHANNEL.registerMessage(ANIMATION_PLAY_ID, AnimationPlayPayload.class, AnimationPlayPayload::encode, AnimationPlayPayload::decode, AnimationPlayPayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(ANIMATION_STOP_ID, AnimationStopPayload.class, AnimationStopPayload::encode, AnimationStopPayload::decode, AnimationStopPayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(SCREEN_SHAKE_ID, ScreenShakePayload.class, ScreenShakePayload::encode, ScreenShakePayload::decode, ScreenShakePayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), message);
    }

    public static void sendToAllPlayers(Object message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }

    public static void handleOnMainThread(Supplier<NetworkEvent.Context> contextSupplier, String failureTranslationKey, Runnable work) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(work).exceptionally(e -> {
            SlopstrocityMod.LOGGER.error("Slopstrocity payload handler failed ({})", failureTranslationKey, e);

            Connection connection = context.getNetworkManager();

            if (connection != null) connection.disconnect(Component.translatable(failureTranslationKey, e.getMessage()));

            return null;
        });
        context.setPacketHandled(true);
    }
}
