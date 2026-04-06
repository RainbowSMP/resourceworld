package com.rainbowsmp.resourceworld.util.world;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.xyrisdev.library.config.CachableConfiguration;
import lombok.experimental.UtilityClass;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public final class WorldSettings {

	@SuppressWarnings("unchecked")
	public static void apply(@NotNull World world) {
		final CachableConfiguration config = ResourceWorld.INSTANCE.config();
		final String path = "world.settings";

		final String difficulty = config.getString(path + ".difficulty", "hard");
		world.setDifficulty(Difficulty.valueOf(difficulty.toUpperCase()));

		final int view = config.getInt(path + ".distance.view", 6);
		world.setViewDistance(view);

		final int simulation = config.getInt(path + ".distance.simulation", 1);
		world.setSimulationDistance(simulation);

		final boolean monsters = config.getBoolean(path + ".spawn_flags.monsters", true);
		final boolean animals = config.getBoolean(path + ".spawn_flags.animals", true);

		world.setSpawnFlags(monsters, animals);

		if (config.getBoolean(path + ".border.enabled", true)) {
			final WorldBorder border = world.getWorldBorder();

			final double x = safeNum(config, path + ".border.center.x", 0D);
			final double z = safeNum(config, path + ".border.center.z", 0D);
			final double size = safeNum(config, path + ".border.size", 5000D);

			border.setCenter(x, z);
			border.setSize(size);
		}

		final ConfigurationSection rules = config.getSection(path + ".rules");

		if (rules == null) {
			return;
		}

		for (String name : rules.getKeys(false)) {
			final String normalized = normalize(name);
			final GameRule<?> rule = Registry.GAME_RULE.get(NamespacedKey.minecraft(normalized));

			if (rule == null) {
				continue;
			}

			final Object value = rules.get(name);

			try {

				if (rule.getType() == Boolean.class) {
					world.setGameRule((GameRule<Boolean>) rule, Boolean.parseBoolean(String.valueOf(value)));
				}

				else if (rule.getType() == Integer.class) {
					world.setGameRule((GameRule<Integer>) rule, Integer.parseInt(String.valueOf(value)));
				}

			} catch (Exception ignored) {}
		}
	}

	private static @NotNull String normalize(@NotNull String input) {
		return input
				.trim()
				.replace(" ", "_")
				.replace("-", "_")
				.replace(".", "_")
				.toLowerCase();
	}

	private static double safeNum(@NotNull CachableConfiguration config, @NotNull String path, double def) {
		final Object value = config.get(path);

		if (value instanceof Number number) {
			return number.doubleValue();
		}

		return def;
	}
}