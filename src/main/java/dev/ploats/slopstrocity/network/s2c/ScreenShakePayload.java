package dev.ploats.slopstrocity.network.s2c;

import dev.ploats.slopstrocity.network.SlopstrocityNetwork;
import dev.ploats.slopstrocity.network.s2c.client.ClientPayloadHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ScreenShakePayload(BlockPos originPos, double range, float magnitude, float duration, float fadeOut) {
    public static final String FAILURE_TRANSLATION_KEY = "slopstrocity.networking.screen_shake_payload.failed";

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(originPos);
        buf.writeDouble(range);
        buf.writeFloat(magnitude);
        buf.writeFloat(duration);
        buf.writeFloat(fadeOut);
    }

    public static ScreenShakePayload decode(FriendlyByteBuf buf) {
        return new ScreenShakePayload(buf.readBlockPos(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(ScreenShakePayload payload, Supplier<NetworkEvent.Context> context) {
        SlopstrocityNetwork.handleOnMainThread(context, FAILURE_TRANSLATION_KEY,
                () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPayloadHandlers.handleScreenShake(payload)));
    }
}
