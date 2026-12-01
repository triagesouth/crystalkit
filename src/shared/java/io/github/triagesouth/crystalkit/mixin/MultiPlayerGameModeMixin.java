package io.github.triagesouth.crystalkit.mixin;

import io.github.triagesouth.crystalkit.CrystalKit;
import io.github.triagesouth.crystalkit.Platform;
import io.github.triagesouth.crystalkit.Rules;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Unique
	private BlockPos crystalkit$anchor;

	// the attack packet is already sent here. normally the crystal stays until the server says it's gone,
	// which is one round trip of ping. removing it now lets you place the next one right away
	@Inject(method = "attack", at = @At("TAIL"))
	private void crystalkit$breakCrystal(Player player, Entity target, CallbackInfo ci) {
		if (!CrystalKit.config.crystalOptimizer) return;
		if (Rules.breakCrystalNow(target instanceof EndCrystal, player.isSpectator(), target.isInvulnerable(),
			player.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
			target.discard();
		}
	}

	// decide before the click is handled, the anchor state can't be trusted afterwards
	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void crystalkit$anchorBefore(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		crystalkit$anchor = null;
		if (!CrystalKit.config.anchorOptimizer || player.isSpectator()) return;
		Level level = player.level();
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(Blocks.RESPAWN_ANCHOR)) return;

		ItemStack held = player.getItemInHand(hand);
		boolean anyItem = !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
		Rules.AnchorClick click = new Rules.AnchorClick(
			state.getValue(RespawnAnchorBlock.CHARGE),
			hand == InteractionHand.MAIN_HAND,
			held.is(Items.GLOWSTONE),
			player.getOffhandItem().is(Items.GLOWSTONE),
			player.isSecondaryUseActive() && anyItem,
			Platform.anchorsWork(level, pos));
		if (Rules.anchorExplodes(click)) crystalkit$anchor = pos;
	}

	// the server blows it up, we just don't wait for it to tell us
	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void crystalkit$anchorAfter(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		BlockPos pos = crystalkit$anchor;
		crystalkit$anchor = null;
		if (pos != null && cir.getReturnValue().consumesAction()) {
			player.level().removeBlock(pos, false);
		}
	}
}
