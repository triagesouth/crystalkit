package io.github.triagesouth.crystalkit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CrystalKitTest {
	@Test
	void crystalBreaksOnlyWhenTheHitDoesDamage() {
		assertTrue(Rules.breakCrystalNow(true, false, false, 7.0), "sword");
		assertTrue(Rules.breakCrystalNow(true, false, false, 1.0), "fist");
		assertFalse(Rules.breakCrystalNow(true, false, false, -3.0), "fist with weakness");
		assertFalse(Rules.breakCrystalNow(true, false, false, 0.0));
		assertFalse(Rules.breakCrystalNow(false, false, false, 7.0), "not a crystal");
		assertFalse(Rules.breakCrystalNow(true, true, false, 7.0), "spectator");
		assertFalse(Rules.breakCrystalNow(true, false, true, 7.0), "invulnerable crystal, like on the end pillars");
	}

	static Rules.AnchorClick click(int charge, boolean mainHand, boolean glow, boolean offGlow, boolean sneak, boolean works) {
		return new Rules.AnchorClick(charge, mainHand, glow, offGlow, sneak, works);
	}

	@Test
	void anchorExplodesWithAnythingButGlowstone() {
		assertTrue(Rules.anchorExplodes(click(1, true, false, false, false, false)), "sword in hand, overworld");
		assertTrue(Rules.anchorExplodes(click(4, true, false, false, false, false)));
		assertTrue(Rules.anchorExplodes(click(4, true, true, false, false, false)), "full anchor, glowstone can't charge it anymore");
	}

	@Test
	void anchorThatDoesNotExplode() {
		assertFalse(Rules.anchorExplodes(click(0, true, false, false, false, false)), "empty");
		assertFalse(Rules.anchorExplodes(click(2, true, true, false, false, false)), "charging it");
		assertFalse(Rules.anchorExplodes(click(2, true, false, true, false, false)), "glowstone in offhand charges it");
		assertFalse(Rules.anchorExplodes(click(2, false, true, false, false, false)), "offhand click with glowstone charges");
		assertFalse(Rules.anchorExplodes(click(2, true, false, false, true, false)), "sneaking places the item");
		assertFalse(Rules.anchorExplodes(click(2, true, false, false, false, true)), "in the nether it sets your spawn");
	}

	@Test
	void ownParticlesAreInsideTheHitbox() {
		// player at 0,64,0, 0.6 wide and 1.8 tall
		assertTrue(Rules.isOwnParticle(0, 64, 0, 0.2, 65, -0.2, 0.6, 1.8));
		assertTrue(Rules.isOwnParticle(0, 64, 0, 0, 65.9, 0, 0.6, 1.8));
		assertFalse(Rules.isOwnParticle(0, 64, 0, 1.5, 65, 0, 0.6, 1.8), "someone next to you");
		assertFalse(Rules.isOwnParticle(0, 64, 0, 0, 67, 0, 0.6, 1.8), "above your head");
	}

	@Test
	void particleBudgetPerTick() {
		Rules.Budget b = new Rules.Budget();
		Map<String, Integer> budget = Map.of("minecraft:explosion", 3);
		for (int i = 0; i < 3; i++) assertTrue(b.allow("minecraft:explosion", budget));
		assertFalse(b.allow("minecraft:explosion", budget));
		assertTrue(b.allow("minecraft:flame", budget), "types without a budget are never limited");
		b.tick();
		assertTrue(b.allow("minecraft:explosion", budget));
	}

	@Test
	void counters() {
		List<Map.Entry<String, Integer>> inv = List.of(
			Map.entry("minecraft:end_crystal", 64),
			Map.entry("minecraft:totem_of_undying", 1),
			Map.entry("minecraft:end_crystal", 20),
			Map.entry("minecraft:totem_of_undying", 1),
			Map.entry("minecraft:dirt", 12));
		List<Rules.Counter> c = Rules.counters(List.of("minecraft:totem_of_undying", "minecraft:end_crystal", "minecraft:obsidian"), inv, 2);
		assertEquals(List.of(
			new Rules.Counter("minecraft:totem_of_undying", 2, true),
			new Rules.Counter("minecraft:end_crystal", 84, false)), c, "config order, nothing for items you don't have");
	}

	@Test
	void popCounter() {
		PopCounter p = new PopCounter();
		assertEquals("Steve popped a totem", p.pop("Steve"));
		assertEquals("Steve popped 2 totems", p.pop("Steve"));
		assertEquals("Alex popped a totem", p.pop("Alex"));
		assertEquals("Steve died after popping 2 totems", p.died("Steve"));
		assertEquals(0, p.count("Steve"));
		assertNull(p.died("Steve"), "no pops, no message");
		assertEquals("Alex died after popping 1 totem", p.died("Alex"));
		p.pop("Bob");
		p.reset();
		assertEquals(0, p.count("Bob"));
	}

	@Test
	void featuresAreTheBooleans() {
		assertEquals(List.of("crystalOptimizer", "anchorOptimizer", "popCounter", "countOwnPops", "popsInActionBar", "itemCounters",
			"lowFire", "hideFire", "smallTotem", "hideTotemAnimation", "explosionLimiter", "hideOwnEffects"), Config.features());
	}

	@Test
	void toggle() {
		Config c = new Config();
		assertFalse(c.toggle("lowFire"));
		assertFalse(c.get("lowFire"));
		assertTrue(c.toggle("lowFire"));
		assertThrows(IllegalArgumentException.class, () -> c.toggle("fireOffset"), "numbers are not features");
		assertThrows(IllegalArgumentException.class, () -> c.toggle("fly"));
	}

	@Test
	void configFile(@TempDir Path dir) throws IOException {
		Path file = dir.resolve("config/crystalkit.json");
		Config c = Config.load(file);
		assertTrue(Files.readString(file).contains("\"minecraft:explosion\": 12"));

		c.toggle("popCounter");
		c.save(file);
		assertFalse(Config.load(file).popCounter);

		Files.writeString(file, "{ \"fireOffset\": 5, \"totemScale\": 0, \"particleBudget\": { \"minecraft:poof\": -1 }, \"counterItems\": [\"ender_pearl\", \"\"] }");
		Config fixed = Config.load(file);
		assertEquals(0.6f, fixed.fireOffset);
		assertEquals(0.1f, fixed.totemScale);
		assertTrue(fixed.particleBudget.isEmpty());
		assertEquals(List.of("minecraft:ender_pearl"), fixed.counterItems);
		assertTrue(fixed.crystalOptimizer, "missing fields keep their default");

		Files.writeString(file, "{ nope");
		assertThrows(IOException.class, () -> Config.load(file));
	}
}
