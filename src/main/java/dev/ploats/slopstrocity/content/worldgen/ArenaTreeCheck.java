package dev.ploats.slopstrocity.content.worldgen;

import dev.ploats.slopstrocity.SlopstrocityMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class ArenaTreeCheck {
    public static final ResourceKey<Structure> ARENA = ResourceKey.create(Registries.STRUCTURE, SlopstrocityMod.prefix("slopping_arena"));

    private ArenaTreeCheck() {}

    public static boolean mayBeInArena(WorldGenLevel level, BlockPos origin) {
        ChunkAccess chunk = level.getChunk(SectionPos.blockToSectionCoord(origin.getX()), SectionPos.blockToSectionCoord(origin.getZ()),
                ChunkStatus.STRUCTURE_REFERENCES, false);

        if (chunk == null) return true;

        Structure arena = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ARENA);

        return arena != null && !chunk.getReferencesForStructure(arena).isEmpty();
    }
}
