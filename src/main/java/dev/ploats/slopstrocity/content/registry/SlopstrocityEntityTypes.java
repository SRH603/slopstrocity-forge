package dev.ploats.slopstrocity.content.registry;

import dev.ploats.slopstrocity.SlopstrocityMod;
import dev.ploats.slopstrocity.content.entity.boss.Slopstrocity;
import dev.ploats.slopstrocity.content.entity.misc.SlopstrocityGoop;
import dev.ploats.slopstrocity.content.entity.projectile.SlopstrocitySpit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SlopstrocityEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SlopstrocityMod.MOD_ID);

    public static final RegistryObject<EntityType<Slopstrocity>> SLOPSTROCITY = ENTITY_TYPES.register(
            "slopstrocity",
            () -> EntityType.Builder.of(Slopstrocity::new, MobCategory.MONSTER)
                    .clientTrackingRange(10)
                    .sized(6.7F, 6.7F)
                    .build(SlopstrocityMod.prefix("slopstrocity").toString())
    );

    public static final RegistryObject<EntityType<SlopstrocitySpit>> SLOPSTROCITY_SPIT = ENTITY_TYPES.register(
            "slopstrocity_spit",
            () -> EntityType.Builder.<SlopstrocitySpit>of(SlopstrocitySpit::new, MobCategory.MISC)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .sized(1.0F, 1.75F)
                    .build(SlopstrocityMod.prefix("slopstrocity_spit").toString())
    );

    public static final RegistryObject<EntityType<SlopstrocityGoop>> SLOPSTROCITY_GOOP = ENTITY_TYPES.register(
            "slopstrocity_goop",
            () -> EntityType.Builder.of(SlopstrocityGoop::new, MobCategory.MISC)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .sized(4.75F, 0.01F)
                    .build(SlopstrocityMod.prefix("slopstrocity_goop").toString())
    );
}
