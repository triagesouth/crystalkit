package io.github.triagesouth.crystalkit;

import java.util.HashMap;
import java.util.Map;

/** counts totem pops per player until they die or you leave the server */
public final class PopCounter {
	private final Map<String, Integer> pops = new HashMap<>();

	/** @return the chat line for this pop */
	public String pop(String name) {
		int n = pops.merge(name, 1, Integer::sum);
		return name + " popped " + (n == 1 ? "a totem" : n + " totems");
	}

	/** @return the chat line, or null if they never popped (nobody cares then) */
	public String died(String name) {
		Integer n = pops.remove(name);
		if (n == null) return null;
		return name + " died after popping " + (n == 1 ? "1 totem" : n + " totems");
	}

	public int count(String name) {
		return pops.getOrDefault(name, 0);
	}

	public void reset() {
		pops.clear();
	}
}
