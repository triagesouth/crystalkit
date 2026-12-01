package io.github.triagesouth.crystalkit.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.triagesouth.crystalkit.CrystalKit;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
	// push/pop around it, the same pose stack gets used for the totem animation afterwards
	@Inject(method = "submitFire", at = @At("HEAD"))
	private static void crystalkit$lowFireStart(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.pushPose();
		if (CrystalKit.config.lowFire) pose.translate(0f, -CrystalKit.config.fireOffset, 0f);
	}

	@Inject(method = "submitFire", at = @At("RETURN"))
	private static void crystalkit$lowFireEnd(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.popPose();
	}

	// right after vanilla scales the item, so the spinning and moving stay the same, just smaller
	@Inject(method = "renderItemActivationAnimation",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0, shift = At.Shift.AFTER))
	private void crystalkit$smallTotem(PlayerRenderState state, PoseStack pose, float partial, SubmitNodeCollector collector, CallbackInfo ci) {
		if (!CrystalKit.config.smallTotem) return;
		float s = CrystalKit.config.totemScale;
		pose.scale(s, s, s);
	}
}
