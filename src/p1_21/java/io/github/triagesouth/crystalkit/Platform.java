package io.github.triagesouth.crystalkit;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** minecraft 1.21 to 1.21.5 */
public final class Platform {
	private Platform() {}

	static void hud(Consumer<Draw> drawer) {
		HudRenderCallback.EVENT.register((g, delta) -> drawer.accept(draw(g)));
	}

	private static Draw draw(GuiGraphics g) {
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
				g.renderItem(stack, x, y);
			}

			@Override
			public void text(String text, int x, int y, int argb) {
				g.drawString(Minecraft.getInstance().font, text, x, y, argb, true);
			}
		};
	}

	static void say(Component text, boolean actionBar) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		mc.player.displayClientMessage(text, actionBar);
	}

	/** respawn anchors set your spawn here instead of blowing up */
	public static boolean anchorsWork(Level level, BlockPos pos) {
		return level.dimensionType().respawnAnchorWorks();
	}
}
