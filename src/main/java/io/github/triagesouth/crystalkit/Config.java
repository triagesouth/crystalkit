package io.github.triagesouth.crystalkit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** config/crystalkit.json. every boolean in here is a feature that /crystalkit can switch */
public final class Config {
	public boolean crystalOptimizer = true;
	public boolean popCounter = true;
	public boolean totemHud = true;
	public boolean lowFire = true;
	public boolean smallTotem = true;
	public boolean explosionLimiter = true;
	public boolean hideOwnEffects = true;

	/** how far the fire overlay moves down, 0 is vanilla */
	public float fireOffset = 0.3f;
	/** size of the totem pop animation, 1 is vanilla */
	public float totemScale = 0.5f;
	/** max particles of each type per tick when explosionLimiter is on */
	public Map<String, Integer> particleBudget = new LinkedHashMap<>(Map.of(
		"minecraft:explosion", 12,
		"minecraft:explosion_emitter", 2,
		"minecraft:poof", 24,
		"minecraft:smoke", 24
	));

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static Config load(Path file) throws IOException {
		if (!Files.exists(file)) {
			Config c = new Config();
			c.save(file);
			return c;
		}
		Config c;
		try {
			c = GSON.fromJson(Files.readString(file), Config.class);
		} catch (JsonParseException e) {
			Throwable cause = e.getCause() != null ? e.getCause() : e;
			throw new IOException(file.getFileName() + " is not valid json: " + cause.getMessage());
		}
		if (c == null) c = new Config();
		c.fix();
		return c;
	}

	public void save(Path file) throws IOException {
		Files.createDirectories(file.toAbsolutePath().getParent());
		Files.writeString(file, GSON.toJson(this) + "\n");
	}

	void fix() {
		fireOffset = Math.clamp(fireOffset, 0f, 0.6f);
		totemScale = Math.clamp(totemScale, 0.1f, 1f);
		if (particleBudget == null) particleBudget = new LinkedHashMap<>();
		particleBudget.values().removeIf(v -> v == null || v < 0);
	}

	/** names of all on/off features, in the order they're declared */
	public static List<String> features() {
		List<String> out = new ArrayList<>();
		for (Field f : Config.class.getFields()) {
			if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())) out.add(f.getName());
		}
		return out;
	}

	public boolean get(String feature) {
		try {
			return Config.class.getField(feature).getBoolean(this);
		} catch (ReflectiveOperationException e) {
			throw new IllegalArgumentException("no feature called " + feature);
		}
	}

	/** flips a feature and returns the new value */
	public boolean toggle(String feature) {
		if (!features().contains(feature)) throw new IllegalArgumentException("no feature called " + feature);
		try {
			Field f = Config.class.getField(feature);
			boolean now = !f.getBoolean(this);
			f.setBoolean(this, now);
			return now;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
