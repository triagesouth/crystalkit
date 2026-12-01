package io.github.triagesouth.crystalkit.mixin;

import io.github.triagesouth.crystalkit.CrystalKit;
import io.github.triagesouth.crystalkit.Rules;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	// the attack packet is already sent at this point. normally the crystal stays until the server says it's gone,
	// which is one round trip of ping. removing it here lets you place the next one right away
	@Inject(method = "attack", at = @At("TAIL"))
	private void crystalkit$breakNow(Player player, Entity target, CallbackInfo ci) {
		if (!CrystalKit.config.crystalOptimizer) return;
		boolean crystal = target instanceof EndCrystal;
		if (Rules.breakCrystalNow(crystal, player.isSpectator(), target.isInvulnerable(), player.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
			target.discard();
		}
	}
}
