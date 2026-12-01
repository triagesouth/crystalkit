package io.github.triagesouth.crystalkit.mixin;

import io.github.triagesouth.crystalkit.Config;
import io.github.triagesouth.crystalkit.CrystalKit;
import io.github.triagesouth.crystalkit.Rules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
	private void crystalkit$filter(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
		Config c = CrystalKit.config;

		// a crystal fight can spawn hundreds of explosion particles a second, that's where the fps go
		if (c.explosionLimiter) {
			String id = String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType()));
			if (!CrystalKit.PARTICLES.allow(id, c.particleBudget)) {
				cir.setReturnValue(null);
				return;
			}
		}

		if (c.hideOwnEffects && options.getType() == ParticleTypes.ENTITY_EFFECT) {
			Minecraft mc = Minecraft.getInstance();
			Player p = mc.player;
			if (p != null && mc.options.getCameraType().isFirstPerson()
				&& Rules.isOwnParticle(p.getX(), p.getY(), p.getZ(), x, y, z, p.getBbWidth(), p.getBbHeight())) {
				cir.setReturnValue(null);
			}
		}
	}
}
