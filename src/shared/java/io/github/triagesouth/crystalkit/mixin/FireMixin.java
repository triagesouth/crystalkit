package io.github.triagesouth.crystalkit.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.triagesouth.crystalkit.CrystalKit;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// the fire overlay is renderFire up to 26.1 and submitFire after, the arguments change a few times too.
// the pose stack is always one of them, so @Local picks it up no matter where it is
@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
	@Inject(method = {"renderFire", "submitFire"}, at = @At("HEAD"), cancellable = true)
	private static void crystalkit$fireStart(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		if (CrystalKit.config.hideFire) {
			ci.cancel();
			return;
		}
		// pushed here and popped at RETURN so the offset doesn't leak into whatever renders next
		pose.pushPose();
		if (CrystalKit.config.lowFire) pose.translate(0f, -CrystalKit.config.fireOffset, 0f);
	}

	@Inject(method = {"renderFire", "submitFire"}, at = @At("RETURN"))
	private static void crystalkit$fireEnd(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		pose.popPose();
	}
}
