package dev.ploats.slopstrocity.network.s2c;

import dev.ploats.slopstrocity.network.SlopstrocityNetwork;
import dev.ploats.slopstrocity.network.s2c.client.ClientPayloadHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AnimationStopPayload(int ownerEntityId, String animationName) {
    public static final String FAILURE_TRANSLATION_KEY = "slopstrocity.networking.animation_stop_payload.failed";

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(ownerEntityId);
        buf.writeUtf(animationName);
    }

    public static AnimationStopPayload decode(FriendlyByteBuf buf) {
        return new AnimationStopPayload(buf.readInt(), buf.readUtf());
    }

    public static void handle(AnimationStopPayload payload, Supplier<NetworkEvent.Context> context) {
        SlopstrocityNetwork.handleOnMainThread(context, FAILURE_TRANSLATION_KEY,
                () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPayloadHandlers.handleAnimationStop(payload)));
    }
}
