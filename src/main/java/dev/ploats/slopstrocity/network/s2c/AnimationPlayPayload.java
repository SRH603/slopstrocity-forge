package dev.ploats.slopstrocity.network.s2c;

import dev.ploats.slopstrocity.network.SlopstrocityNetwork;
import dev.ploats.slopstrocity.network.s2c.client.ClientPayloadHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AnimationPlayPayload(int ownerEntityId, String animationName, boolean forcePose) {
    public static final String FAILURE_TRANSLATION_KEY = "slopstrocity.networking.animation_play_payload.failed";

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(ownerEntityId);
        buf.writeUtf(animationName);
        buf.writeBoolean(forcePose);
    }

    public static AnimationPlayPayload decode(FriendlyByteBuf buf) {
        return new AnimationPlayPayload(buf.readInt(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(AnimationPlayPayload payload, Supplier<NetworkEvent.Context> context) {
        SlopstrocityNetwork.handleOnMainThread(context, FAILURE_TRANSLATION_KEY,
                () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPayloadHandlers.handleAnimationPlay(payload)));
    }
}
