package io.github.triagesouth.crystalkit.test;

import io.github.triagesouth.crystalkit.Config;
import io.github.triagesouth.crystalkit.CrystalKit;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Starts the real game, makes a world and checks the features that need minecraft to be running.
 * The optimizer checks run twice, with the feature on and off, so it's clear the mod is what makes the difference.
 */
public class CrystalKitClientTest implements FabricClientGameTest {
	private static final BlockPos ANCHOR = new BlockPos(2, 100, 3);

	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			TestServerContext server = sp.getServer();
			ctx.waitFor(mc -> mc.player != null && mc.level != null);
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamemode creative @a");
			arena(server);
			ctx.waitTicks(60);

			for (boolean on : new boolean[] { true, false }) crystal(ctx, server, on);
			for (boolean on : new boolean[] { true, false }) anchor(ctx, server, on);
			anchorWithGlowstoneCharges(ctx, server);
			pop(ctx, server);
			hud(ctx, server);
			fire(ctx, server);
			System.out.println("CRYSTALKIT GAMETEST PASSED");
		}
	}

	private static void arena(TestServerContext server) {
		server.runCommand("fill -8 99 -8 8 99 8 stone");
		server.runCommand("fill -8 100 -8 8 106 8 air");
		server.runCommand("kill @e[type=!player]");
		server.runCommand("tp @a 0.5 100 0.5 0 15");
	}

	private static void check(boolean ok, String what) {
		if (!ok) throw new AssertionError(what);
		System.out.println("crystalkit gametest ok: " + what);
	}

	private static List<EndCrystal> crystals(Minecraft mc) {
		return mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(-8, 95, -8, 8, 110, 8));
	}

	private static void crystal(ClientGameTestContext ctx, TestServerContext server, boolean on) {
		CrystalKit.config.crystalOptimizer = on;
		server.runCommand("summon end_crystal 0.5 100 3.5");
		ctx.waitFor(mc -> crystals(mc).size() == 1);
		boolean goneRightAway = ctx.computeOnClient(mc -> {
			EndCrystal c = crystals(mc).get(0);
			mc.gameMode.attack(mc.player, c);
			return c.isRemoved();
		});
		check(goneRightAway == on, "crystal " + (on ? "is gone right after the hit" : "waits for the server without the optimizer"));
		ctx.waitFor(mc -> crystals(mc).isEmpty());
		arena(server);
		ctx.waitTicks(10);
	}

	private static BlockState click(ClientGameTestContext ctx) {
		return ctx.computeOnClient(mc -> {
			BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(ANCHOR), Direction.UP, ANCHOR, false);
			mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
			return mc.level.getBlockState(ANCHOR);
		});
	}

	private static void anchor(ClientGameTestContext ctx, TestServerContext server, boolean on) {
		CrystalKit.config.anchorOptimizer = on;
		server.runCommand("clear @a");
		server.runCommand("setblock 2 100 3 respawn_anchor[charges=2]");
		ctx.waitFor(mc -> mc.level.getBlockState(ANCHOR).is(Blocks.RESPAWN_ANCHOR));
		boolean goneRightAway = click(ctx).isAir();
		check(goneRightAway == on, "anchor " + (on ? "is gone right after the click" : "waits for the server without the optimizer"));
		ctx.waitFor(mc -> !mc.level.getBlockState(ANCHOR).is(Blocks.RESPAWN_ANCHOR));
		arena(server);
		ctx.waitTicks(10);
	}

	private static void anchorWithGlowstoneCharges(ClientGameTestContext ctx, TestServerContext server) {
		CrystalKit.config.anchorOptimizer = true;
		server.runCommand("item replace entity @a weapon.mainhand with glowstone 16");
		server.runCommand("setblock 2 100 3 respawn_anchor[charges=1]");
		ctx.waitFor(mc -> mc.level.getBlockState(ANCHOR).is(Blocks.RESPAWN_ANCHOR));
		check(click(ctx).is(Blocks.RESPAWN_ANCHOR), "glowstone charges the anchor instead of removing it");
		ctx.waitFor(mc -> {
			BlockState s = mc.level.getBlockState(ANCHOR);
			return s.is(Blocks.RESPAWN_ANCHOR) && s.getValue(RespawnAnchorBlock.CHARGE) == 2;
		});
		server.runCommand("clear @a");
		arena(server);
	}

	private static void pop(ClientGameTestContext ctx, TestServerContext server) {
		String name = ctx.computeOnClient(mc -> mc.player.getName().getString());
		CrystalKit.POPS.reset();
		server.runCommand("gamemode survival @a");
		server.runCommand("effect clear @a");
		server.runCommand("item replace entity @a weapon.offhand with totem_of_undying");
		ctx.waitTicks(10);
		server.runCommand("damage @p 1000 minecraft:generic");
		ctx.waitFor(mc -> CrystalKit.POPS.count(name) == 1, 100);
		check(true, "totem pop counted");
		ctx.waitTicks(6);
		ctx.takeScreenshot("crystalkit-totem-pop");
		ctx.waitTicks(60);
	}

	private static void hud(ClientGameTestContext ctx, TestServerContext server) {
		server.runCommand("effect give @a instant_health 1 10 true");
		server.runCommand("clear @a");
		server.runCommand("give @a totem_of_undying 2");
		server.runCommand("give @a end_crystal 64");
		server.runCommand("give @a end_crystal 20");
		server.runCommand("give @a respawn_anchor 16");
		server.runCommand("give @a glowstone 64");
		server.runCommand("give @a obsidian 64");
		server.runCommand("give @a enchanted_golden_apple 8");
		server.runCommand("give @a ender_pearl 16");
		ctx.waitTicks(20);
		ctx.takeScreenshot("crystalkit-counters");
	}

	private static void fire(ClientGameTestContext ctx, TestServerContext server) {
		Config c = CrystalKit.config;
		server.runCommand("effect give @a fire_resistance 120 0 true");
		server.runCommand("setblock 0 100 0 fire");
		ctx.waitFor(mc -> mc.player.isOnFire(), 100);
		c.lowFire = true;
		ctx.waitTicks(5);
		ctx.takeScreenshot("crystalkit-fire-low");
		c.lowFire = false;
		ctx.waitTicks(5);
		ctx.takeScreenshot("crystalkit-fire-vanilla");
		c.lowFire = true;
	}
}
