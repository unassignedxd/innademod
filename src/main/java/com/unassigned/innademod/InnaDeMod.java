package com.unassigned.innademod;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InnaDeMod implements ModInitializer {
	public static final String MOD_ID = "innademod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Identifier PLAYER_RESPAWN_ID = Identifier.fromNamespaceAndPath(MOD_ID, "entity.player.respawn");
	public static final SoundEvent PLAYER_RESPAWN = SoundEvent.createVariableRangeEvent(PLAYER_RESPAWN_ID);
	public static final Identifier CHUNK_LOADER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "chunk_loader");
	public static final Block CHUNK_LOADER = Registry.register(BuiltInRegistries.BLOCK, CHUNK_LOADER_ID,
			new ChunkLoaderBlock(BlockBehaviour.Properties.of().strength(5.0F, 1200.0F)));
	public static final Item CHUNK_LOADER_ITEM = Registry.register(BuiltInRegistries.ITEM, CHUNK_LOADER_ID,
			new BlockItem(CHUNK_LOADER, new Item.Properties()));
	public static final BlockEntityType<ChunkLoaderBlockEntity> CHUNK_LOADER_BLOCK_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(MOD_ID, "chunk_loader"),
			BlockEntityType.Builder.of(ChunkLoaderBlockEntity::new, CHUNK_LOADER).build(null));

	@Override
	public void onInitialize() {
		LOGGER.info("[InnaDeMod] Initializing InnaDeMod...");
		ModConfig.load();

		Registry.register(BuiltInRegistries.SOUND_EVENT, PLAYER_RESPAWN_ID, PLAYER_RESPAWN);
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> playRespawnSound(newPlayer));
	}

	private static void playRespawnSound(ServerPlayer player) {
		player.level().playSound(
					null,
					player.blockPosition(),
					PLAYER_RESPAWN,
					SoundSource.PLAYERS,
					1.0F,
					1.0F
		);
	}
}
