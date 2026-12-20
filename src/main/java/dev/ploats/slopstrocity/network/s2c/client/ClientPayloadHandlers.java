package dev.ploats.slopstrocity.network.s2c.client;

import dev.ploats.slopstrocity.SlopstrocityMod;
import dev.ploats.slopstrocity.api.vfx.ScreenShakeEffect;
import dev.ploats.slopstrocity.content.entity.base.WrappedAnimatable;
import dev.ploats.slopstrocity.network.s2c.AnimationPlayPayload;
import dev.ploats.slopstrocity.network.s2c.AnimationStopPayload;
import dev.ploats.slopstrocity.network.s2c.ScreenShakePayload;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ClientPayloadHandlers {

    private ClientPayloadHandlers() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static void handleAnimationPlay(AnimationPlayPayload payload) {
        Level curLevel = receivingLevel();
        Entity potentialOwner = curLevel.getEntity(payload.ownerEntityId());

        if (potentialOwner instanceof WrappedAnimatable wrappedAnimatable) {
            IntObjectImmutablePair<AnimationState> targetAnim = wrappedAnimatable.getCachedAnimationStates().get(payload.animationName());

            if (targetAnim != null && targetAnim.right() != null) wrappedAnimatable.playAnimation(payload.animationName(), payload.forcePose());
            else SlopstrocityMod.LOGGER.warn("Attempted to play unknown animation: {}", payload.animationName());
        } else SlopstrocityMod.LOGGER.warn("Attempted to play animation for unknown entity: {}", payload.ownerEntityId());
    }

    public static void handleAnimationStop(AnimationStopPayload payload) {
        Level curLevel = receivingLevel();
        Entity potentialOwner = curLevel.getEntity(payload.ownerEntityId());

        if (potentialOwner instanceof WrappedAnimatable wrappedAnimatable) {
            IntObjectImmutablePair<AnimationState> targetAnim = wrappedAnimatable.getCachedAnimationStates().get(payload.animationName());

            if (targetAnim != null && targetAnim.right() != null) wrappedAnimatable.stopAnimation(payload.animationName());
            else SlopstrocityMod.LOGGER.warn("Attempted to play unknown animation: {}", payload.animationName());
        } else SlopstrocityMod.LOGGER.warn("Attempted to play animation for unknown entity: {}", payload.ownerEntityId());
    }

    public static void handleScreenShake(ScreenShakePayload payload) {
        new ScreenShakeEffect(payload.originPos(), payload.range(), payload.magnitude(), payload.duration(), payload.fadeOut()).enqueue(receivingLevel());
    }

    private static Level receivingLevel() {
        return Minecraft.getInstance().player.level();
    }
}
