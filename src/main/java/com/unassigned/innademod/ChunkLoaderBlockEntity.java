package com.unassigned.innademod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class ChunkLoaderBlockEntity extends BlockEntity {
	private static final Map<ServerLevel, Set<BlockPos>> ACTIVE_LOADERS = new WeakHashMap<>();
	private Boolean appliedEnabledState;

	public ChunkLoaderBlockEntity(BlockPos pos, BlockState state) {
		super(InnaDeMod.CHUNK_LOADER_BLOCK_ENTITY, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, ChunkLoaderBlockEntity blockEntity) {
		if (!(level instanceof ServerLevel serverLevel)) return;
		boolean enabled = ModConfig.chunkLoaderEnabled;
		if (blockEntity.appliedEnabledState == null || blockEntity.appliedEnabledState != enabled) {
			setChunksForced(serverLevel, pos, enabled);
			blockEntity.appliedEnabledState = enabled;
		}
	}

	public static void setChunksForced(ServerLevel level, BlockPos pos, boolean forced) {
		Set<BlockPos> activeLoaders = ACTIVE_LOADERS.computeIfAbsent(level, ignored -> new HashSet<>());
		if (forced) activeLoaders.add(pos.immutable());
		else activeLoaders.remove(pos);

		int centerX = pos.getX() >> 4;
		int centerZ = pos.getZ() >> 4;
		for (int x = centerX - 1; x <= centerX + 1; x++) {
			for (int z = centerZ - 1; z <= centerZ + 1; z++) {
				int chunkX = x;
				int chunkZ = z;
				boolean shouldBeForced = activeLoaders.stream().anyMatch(loader ->
						Math.abs((loader.getX() >> 4) - chunkX) <= 1 && Math.abs((loader.getZ() >> 4) - chunkZ) <= 1);
				level.setChunkForced(x, z, shouldBeForced);
			}
		}
		if (activeLoaders.isEmpty()) ACTIVE_LOADERS.remove(level);
	}
}
