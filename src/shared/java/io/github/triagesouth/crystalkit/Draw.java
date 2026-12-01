package io.github.triagesouth.crystalkit;

import net.minecraft.world.item.ItemStack;

/** the bit of hud drawing crystalkit needs. every minecraft version gets its own small Platform that fills this in */
public interface Draw {
	int width();

	int height();

	void item(ItemStack stack, int x, int y);

	void text(String text, int x, int y, int argb);
}
