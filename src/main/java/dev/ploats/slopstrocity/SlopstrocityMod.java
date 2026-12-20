package dev.ploats.slopstrocity;

import com.mojang.logging.LogUtils;
import dev.ploats.slopstrocity.content.registry.SlopstrocityEntityTypes;
import dev.ploats.slopstrocity.content.registry.SlopstrocitySoundEvents;
import dev.ploats.slopstrocity.content.registry.SlopstrocityStructureProcessorsTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.util.Locale;

@Mod(SlopstrocityMod.MOD_ID)
public class SlopstrocityMod { // The entity class' name would've been the exact same, and I CBA to keep looking at fully-qualified imports for any class that uses them both
    public static final String MOD_ID = "slopstrocity";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SlopstrocityMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        SlopstrocityEntityTypes.ENTITY_TYPES.register(modEventBus);
        SlopstrocitySoundEvents.SOUND_EVENTS.register(modEventBus);
        SlopstrocityStructureProcessorsTypes.STRUCTURE_PROCESSOR_TYPES.register(modEventBus);
    }

    public static ResourceLocation prefix(String path) {
        return new ResourceLocation(MOD_ID, path.toLowerCase(Locale.ROOT));
    }
}
