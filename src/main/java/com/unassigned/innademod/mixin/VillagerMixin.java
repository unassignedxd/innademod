package com.unassigned.innademod.mixin;

import com.unassigned.innademod.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(Villager.class)
public abstract class VillagerMixin {
	@Shadow @Final private GossipContainer gossips;

	@Inject(method = "getPlayerReputation", at = @At("RETURN"), cancellable = true)
	private void innademod$shareCureDiscounts(UUID player, CallbackInfoReturnable<Integer> callback) {
		if (!ModConfig.sharedCureDiscountEnabled) return;
		Villager villager = (Villager) (Object) this;
		if (!(villager.level() instanceof ServerLevel level)) return;

		var players = level.getServer().getPlayerList().getPlayers();
		boolean cured = players.stream().anyMatch(serverPlayer ->
				this.gossips.getReputation(serverPlayer.getUUID(), type -> type == GossipType.MAJOR_POSITIVE) > 0);
		if (!cured) return;

		int sharedReputation = players.stream()
				.mapToInt(serverPlayer -> this.gossips.getReputation(serverPlayer.getUUID(), type -> true))
				.max()
				.orElse(callback.getReturnValue());
		callback.setReturnValue(Math.max(callback.getReturnValue(), sharedReputation));
	}
}
