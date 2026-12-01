package io.github.triagesouth.crystalkit.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.triagesouth.crystalkit.CrystalKit;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// the totem pop animation lives in ScreenEffectRenderer in this minecraft version
@Mixin(ScreenEffectRenderer.class)
public class TotemAnimationMixin {
	@Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
	private void crystalkit$hide(CallbackInfo ci) {
		if (CrystalKit.config.hideTotemAnimation) ci.cancel();
	}

	// vanilla scales the item once, we scale that call so spinning and moving stay the same
	@WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void crystalkit$smaller(PoseStack pose, float x, float y, float z, Operation<Void> original) {
		float s = CrystalKit.config.smallTotem ? CrystalKit.config.totemScale : 1f;
		original.call(pose, x * s, y * s, z * s);
	}
}
