package dev.ploats.slopstrocity.events.common;

import dev.ploats.slopstrocity.SlopstrocityMod;
import dev.ploats.slopstrocity.content.entity.misc.SlopstrocityGoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SlopstrocityMod.MOD_ID)
public class SlopstrocityCommonMiscEvents {

    @SubscribeEvent
    public static void onLivingTickEvent(LivingEvent.LivingTickEvent event) {
        Entity targetEntity = event.getEntity();

        if (targetEntity instanceof LivingEntity targetLivingEntity) {
            Level curLevel = targetLivingEntity.level();

            if (!curLevel.isClientSide() && targetLivingEntity.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) && curLevel.getEntities(targetLivingEntity, targetLivingEntity.getBoundingBox()).stream().map(Entity::getClass).noneMatch(SlopstrocityGoop.class::isInstance)) {
                AttributeInstance movementSpeedAttrInst = targetLivingEntity.getAttributes().getInstance(Attributes.MOVEMENT_SPEED);
                boolean goopedSinceLastTick = SlopstrocityGoop.consumeGoopContact(targetLivingEntity);

                if (!goopedSinceLastTick && movementSpeedAttrInst.hasModifier(SlopstrocityGoop.GOOP_MOVEMENT_SLOWDOWN)) movementSpeedAttrInst.removeModifier(SlopstrocityGoop.GOOP_MOVEMENT_SLOWDOWN.getId());
            }
        }
    }
}
