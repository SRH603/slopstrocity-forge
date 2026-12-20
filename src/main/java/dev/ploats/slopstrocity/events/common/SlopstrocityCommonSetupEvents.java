package dev.ploats.slopstrocity.events.common;

import dev.ploats.slopstrocity.SlopstrocityMod;
import dev.ploats.slopstrocity.content.entity.boss.Slopstrocity;
import dev.ploats.slopstrocity.content.registry.SlopstrocityEntityTypes;
import dev.ploats.slopstrocity.network.SlopstrocityNetwork;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = SlopstrocityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SlopstrocityCommonSetupEvents {

    @SubscribeEvent
    public static void onCommonSetupEvent(FMLCommonSetupEvent event) {
        event.enqueueWork(SlopstrocityNetwork::register);
    }

    @SubscribeEvent
    public static void onEntityAttributesCreationEvent(EntityAttributeCreationEvent event) {
        event.put(SlopstrocityEntityTypes.SLOPSTROCITY.get(), Slopstrocity.createAttributes().build());
    }
}
