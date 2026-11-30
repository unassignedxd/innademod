package com.unassigned.innademod;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InnaDeMod implements ModInitializer {
	public static final String MOD_ID = "innademod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Identifier PLAYER_RESPAWN_ID = Identifier.fromNamespaceAndPath(MOD_ID, "entity.player.respawn");
	public static final SoundEvent PLAYER_RESPAWN = SoundEvent.createVariableRangeEvent(PLAYER_RESPAWN_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[InnaDeMod] Initializing InnaDeMod...");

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
