package io.github.triagesouth.crystalkit;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class CrystalKit implements ClientModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("crystalkit");
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crystalkit.json");

	public static Config config = new Config();
	public static final PopCounter POPS = new PopCounter();
	public static final Rules.Budget PARTICLES = new Rules.Budget();
	private static final ItemStack TOTEM = new ItemStack(Items.TOTEM_OF_UNDYING);

	@Override
	public void onInitializeClient() {
		try {
			config = Config.load(FILE);
		} catch (Exception e) {
			LOG.error("can't load {}, using defaults: {}", FILE, e.getMessage());
		}

		ClientTickEvents.END_CLIENT_TICK.register(mc -> PARTICLES.tick());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> POPS.reset());

		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
			Identifier.fromNamespaceAndPath("crystalkit", "totems"), (g, delta) -> drawTotems(g));

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> dispatcher.register(
			ClientCommands.literal("crystalkit")
				.executes(ctx -> list(ctx.getSource()))
				.then(ClientCommands.argument("feature", StringArgumentType.word())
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

	private static void drawTotems(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		Player p = mc.player;
		if (!config.totemHud || p == null || p.isSpectator()) return;
		int count = 0;
		Inventory inv = p.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(Items.TOTEM_OF_UNDYING)) count += s.getCount();
		}
		if (count == 0) return;
		// right of the hotbar, where the offhand slot would be on the other side
		int x = g.guiWidth() / 2 + 98;
		int y = g.guiHeight() - 20;
		g.item(TOTEM, x, y);
		g.text(mc.font, Integer.toString(count), x + 18, y + 5, count <= 2 ? 0xFFFF5555 : 0xFFFFFFFF, true);
	}

	/** chat line for pops and deaths, only you see it */
	public static void tell(String text) {
		Player p = Minecraft.getInstance().player;
		if (p != null) p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
	}
}
