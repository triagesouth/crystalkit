package io.github.triagesouth.crystalkit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** the decisions behind the features, kept away from minecraft classes so they can be tested on every version */
public final class Rules {
	private Rules() {}

	/**
	 * Can we remove a crystal on our side right after hitting it, without waiting for the server?
	 * Any damage breaks a crystal, so it comes down to whether the hit does damage at all. With weakness
	 * and an empty hand the attack damage is 0 or less and the server won't break it, so we don't either.
	 */
	public static boolean breakCrystalNow(boolean isCrystal, boolean spectator, boolean invulnerable, double attackDamage) {
		return isCrystal && !spectator && !invulnerable && attackDamage > 0;
	}

	/** what the client knows when you right click a respawn anchor */
	public record AnchorClick(
		int charge,
		boolean mainHand,
		boolean holdingGlowstone,
		boolean offhandGlowstone,
		boolean sneakingWithItem,
		boolean anchorsWorkHere
	) {}

	/**
	 * Will this click blow the anchor up? Same order as vanilla:
	 * sneaking with an item places the item instead, glowstone charges a not full anchor
	 * (from the offhand too, vanilla skips the main hand then), an empty anchor does nothing,
	 * and in dimensions where anchors don't work a charged one explodes.
	 */
	public static boolean anchorExplodes(AnchorClick c) {
		if (c.sneakingWithItem()) return false;
		boolean canCharge = c.charge() < 4;
		if (c.holdingGlowstone() && canCharge) return false;
		if (c.mainHand() && c.offhandGlowstone() && canCharge) return false;
		return c.charge() > 0 && !c.anchorsWorkHere();
	}

	/**
	 * Is a potion effect particle one of ours? They spawn inside your own hitbox and in first person
	 * they're right in front of the camera.
	 */
	public static boolean isOwnParticle(double px, double py, double pz, double x, double y, double z, double width, double height) {
		double dx = x - px, dz = z - pz;
		double r = width / 2 + 0.3;
		return dx * dx + dz * dz <= r * r && y >= py - 0.3 && y <= py + height + 0.3;
	}

	/** one counter next to the hotbar */
	public record Counter(String item, int count, boolean low) {}

	/**
	 * Adds up the inventory for the items in the config.
	 * @param stacks item id and stack size for every slot that isn't empty
	 */
	public static List<Counter> counters(List<String> wanted, List<Map.Entry<String, Integer>> stacks, int warnAt) {
		Map<String, Integer> sums = new LinkedHashMap<>();
		for (String w : wanted) sums.put(w, 0);
		for (Map.Entry<String, Integer> s : stacks) sums.computeIfPresent(s.getKey(), (k, v) -> v + s.getValue());
		List<Counter> out = new ArrayList<>();
		sums.forEach((item, n) -> {
			if (n > 0) out.add(new Counter(item, n, n <= warnAt));
		});
		return out;
	}

	/** limits how many particles of a type can spawn per tick, the rest is skipped */
	public static final class Budget {
		private final Map<String, int[]> used = new HashMap<>();

		public boolean allow(String type, Map<String, Integer> budget) {
			Integer max = budget.get(type);
			if (max == null) return true;
			int[] n = used.computeIfAbsent(type, k -> new int[1]);
			if (n[0] >= max) return false;
			n[0]++;
			return true;
		}

		public void tick() {
			used.clear();
		}
	}
}
