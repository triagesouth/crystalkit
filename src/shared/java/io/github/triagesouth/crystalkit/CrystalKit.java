package io.github.triagesouth.crystalkit;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CrystalKit implements ClientModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("crystalkit");
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crystalkit.json");

	public static Config config = new Config();
	public static final PopCounter POPS = new PopCounter();
	public static final Rules.Budget PARTICLES = new Rules.Budget();

	@Override
	public void onInitializeClient() {
		try {
			config = Config.load(FILE);
		} catch (Exception e) {
			LOG.error("can't load {}, using defaults: {}", FILE, e.getMessage());
		}

		ClientTickEvents.END_CLIENT_TICK.register(mc -> PARTICLES.tick());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> POPS.reset());
		Platform.hud(CrystalKit::drawCounters);

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> dispatcher.register(
			LiteralArgumentBuilder.<FabricClientCommandSource>literal("crystalkit")
				.executes(ctx -> list(ctx.getSource()))
				.then(RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("feature", StringArgumentType.word())
					.suggests((ctx, b) -> {
						Config.features().forEach(b::suggest);
						return b.buildFuture();
					})
					.executes(ctx -> toggle(ctx.getSource(), StringArgumentType.getString(ctx, "feature"))))));
	}

	private static int list(FabricClientCommandSource src) {
		src.sendFeedback(Component.literal("crystalkit features, /crystalkit <name> switches one:"));
		for (String f : Config.features()) {
			boolean on = config.get(f);
			src.sendFeedback(Component.literal("  " + f + " ")
				.append(Component.literal(on ? "on" : "off").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED)));
		}
		return 1;
	}

	private static int toggle(FabricClientCommandSource src, String feature) {
		if (!Config.features().contains(feature)) {
			src.sendError(Component.literal("no feature called " + feature + ", see /crystalkit"));
			return 0;
		}
		boolean on = config.toggle(feature);
		try {
			config.save(FILE);
		} catch (Exception e) {
			LOG.error("couldn't save config: {}", e.toString());
		}
		src.sendFeedback(Component.literal(feature + " is now " + (on ? "on" : "off")));
		return 1;
	}

	/** item counters right of the hotbar */
	static void drawCounters(Draw d) {
		Minecraft mc = Minecraft.getInstance();
		Player p = mc.player;
		if (!config.itemCounters || p == null || p.isSpectator() || config.counterItems.isEmpty()) return;

		List<Map.Entry<String, Integer>> stacks = new ArrayList<>();
		Map<String, ItemStack> icons = new HashMap<>();
		Inventory inv = p.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.isEmpty()) continue;
			String id = String.valueOf(BuiltInRegistries.ITEM.getKey(s.getItem()));
			stacks.add(Map.entry(id, s.getCount()));
			icons.putIfAbsent(id, s.copyWithCount(1));
		}

		int left = d.width() / 2 + 98;
		int x = left;
		int y = d.height() - 20;
		for (Rules.Counter c : Rules.counters(config.counterItems, stacks, config.counterWarnAt)) {
			String n = Integer.toString(c.count());
			int w = 22 + n.length() * 6;
			// small windows don't have room for all of them in one row, so start a new row above
			if (x + w > d.width() - 2 && x > left) {
				x = left;
				y -= 18;
			}
			d.item(icons.get(c.item()), x, y);
			d.text(n, x + 17, y + 5, c.low() ? 0xFFFF5555 : 0xFFFFFFFF);
			x += w;
		}
	}

	/** pop messages, in chat or above the hotbar */
	public static void tell(String text) {
		Platform.say(Component.literal(text).withStyle(ChatFormatting.GOLD), config.popsInActionBar);
	}
}
