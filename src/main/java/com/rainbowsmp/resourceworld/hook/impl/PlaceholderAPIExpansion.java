package com.rainbowsmp.resourceworld.hook.impl;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.rainbowsmp.resourceworld.hook.Hook;
import com.rainbowsmp.resourceworld.scheduler.internal.ExecutionResolver;
import com.rainbowsmp.resourceworld.scheduler.object.TaskSchedule;
import com.rainbowsmp.resourceworld.util.time.TimeFormatter;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalTime;


public final class PlaceholderAPIExpansion extends PlaceholderExpansion {

	public static @NotNull Hook hook() {
		return Hook.builder()
				.plugin("PlaceholderAPI")
				.onLoad(l -> new PlaceholderAPIExpansion().register())
				.success("Hooked into PlaceholderAPI")
				.failure("PlaceholderAPI not found")
				.build();
	}

	@Override
	public @NotNull String getIdentifier() {
		return "resourceworld";
	}

	@Override
	public @NotNull String getAuthor() {
		return String.join(", ", ResourceWorld.INSTANCE.plugin().getPluginMeta().getAuthors());
	}

	@Override
	public @NotNull String getVersion() {
		return ResourceWorld.INSTANCE.plugin().getPluginMeta().getVersion();
	}

	@Override
	public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
		if (params.equalsIgnoreCase("time")) {
			final String zone = ResourceWorld.INSTANCE.config().getString("reset.zone", "America/New_York");
			final String day = ResourceWorld.INSTANCE.config().getString("reset.schedule.day", "monday");
			final String time = ResourceWorld.INSTANCE.config().getString("reset.schedule.time", "17:30");

			final TaskSchedule schedule = new TaskSchedule(
					DayOfWeek.valueOf(day.toUpperCase()),
					LocalTime.parse(time),
					zone
			);

			final long delay = ExecutionResolver.delay(schedule);

			return TimeFormatter.format(delay);
		}

		return null;
	}
}