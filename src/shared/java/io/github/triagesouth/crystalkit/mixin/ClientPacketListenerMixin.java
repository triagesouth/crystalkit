package io.github.triagesouth.crystalkit.mixin;

import io.github.triagesouth.crystalkit.CrystalKit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	// entity event ids from vanilla: 3 = death animation, 35 = totem of undying used
	private static final byte DEATH = 3;
	private static final byte TOTEM = 35;

	// TAIL only runs on the main thread, the network thread bails out earlier and hands the packet over
	@Inject(method = "handleEntityEvent", at = @At("TAIL"))
	private void crystalkit$pops(ClientboundEntityEventPacket packet, CallbackInfo ci) {
		if (!CrystalKit.config.popCounter) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Entity e = packet.getEntity(mc.level);
		if (!(e instanceof Player p)) return;
		if (p == mc.player && !CrystalKit.config.countOwnPops) return;
		String name = p.getName().getString();
		if (packet.getEventId() == TOTEM) {
			CrystalKit.tell(CrystalKit.POPS.pop(name));
		} else if (packet.getEventId() == DEATH) {
			String line = CrystalKit.POPS.died(name);
			if (line != null) CrystalKit.tell(line);
		}
	}
}
