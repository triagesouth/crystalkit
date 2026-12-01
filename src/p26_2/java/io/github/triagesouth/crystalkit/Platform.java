package io.github.triagesouth.crystalkit;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** minecraft 26.2 and newer */
public final class Platform {
	private Platform() {}

	static void hud(Consumer<Draw> drawer) {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
			Identifier.fromNamespaceAndPath("crystalkit", "counters"), (g, delta) -> drawer.accept(draw(g)));
	}

	private static Draw draw(GuiGraphicsExtractor g) {
		return new Draw() {
			@Override
			public int width() {
				return g.guiWidth();
			}

			@Override
			public int height() {
				return g.guiHeight();
			}

			@Override
			public void item(ItemStack stack, int x, int y) {
				g.item(stack, x, y);
			}

			@Override
			public void text(String text, int x, int y, int argb) {
				g.text(Minecraft.getInstance().font, text, x, y, argb, true);
			}
		};
	}

	static void say(Component text, boolean actionBar) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		if (actionBar) mc.gui.hud.setOverlayMessage(text, false);
		else mc.player.sendSystemMessage(text);
	}

	/** respawn anchors set your spawn here instead of blowing up */
	public static boolean anchorsWork(Level level, BlockPos pos) {
		return level.environmentAttributes().getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, pos);
	}
}
