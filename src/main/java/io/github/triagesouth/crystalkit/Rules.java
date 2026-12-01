package io.github.triagesouth.crystalkit;

import java.util.HashMap;
import java.util.Map;

/** the decisions behind the features, kept away from minecraft classes so they can be tested */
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

	/**
	 * Is a potion effect particle one of ours? They spawn inside your own hitbox and in first person
	 * they're right in front of the camera.
	 */
	public static boolean isOwnParticle(double px, double py, double pz, double x, double y, double z, double width, double height) {
		double dx = x - px, dz = z - pz;
		double r = width / 2 + 0.3;
		return dx * dx + dz * dz <= r * r && y >= py - 0.3 && y <= py + height + 0.3;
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
