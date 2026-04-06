package com.rainbowsmp.resourceworld;

import com.rainbowsmp.resourceworld.command.internal.CommandManager;
import com.rainbowsmp.resourceworld.hook.impl.PlaceholderAPIExpansion;
import com.rainbowsmp.resourceworld.listener.CommandListener;
import com.rainbowsmp.resourceworld.scheduler.TimedScheduler;
import com.rainbowsmp.resourceworld.scheduler.object.TaskSchedule;
import com.rainbowsmp.resourceworld.service.ResourceWorldService;
import com.rainbowsmp.resourceworld.service.WarningService;
import com.rainbowsmp.resourceworld.util.world.WorldSettings;
import com.rainbowsmp.resourceworld.util.world.WorldUtil;
import com.xyrisdev.library.config.CachableConfiguration;
import com.xyrisdev.library.lib.Library;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Accessors(fluent = true)
@Getter
public enum ResourceWorld {
	INSTANCE;

	private ResourceWorldPlugin plugin;
	private CachableConfiguration config;

	public static void load(@NotNull ResourceWorldPlugin plugin) {
		INSTANCE.plugin = plugin;
	}

	public void run() {
		if (this.plugin == null) {
			throw new IllegalStateException("ResourceWorldPlugin was not loaded. Call ResourceWorld.load(plugin) before run().");
		}

		Library.of(plugin, "resourceworld");

		this.config = CachableConfiguration.builder()
					 .file("config.yml")
					 .build();

		final String name = ResourceWorld.INSTANCE.config().get("world.name", "resource_world");
		final World world = Bukkit.getWorld(name);

		if (world == null) {
			final World created = WorldUtil.create(name);
			WorldSettings.apply(created);
		}

		final String zone = config.getString("reset.zone", "America/New_York");
		final String day = config.getString("reset.schedule.day", "monday");
		final String time = config.getString("reset.schedule.time", "17:30");

		final TaskSchedule schedule = new TaskSchedule(
				DayOfWeek.valueOf(day.toUpperCase()), LocalTime.parse(time), zone
		);

		@SuppressWarnings("resource")
		final TimedScheduler scheduler = new TimedScheduler();
		scheduler.start(schedule, ResourceWorldService::reset);

		final WarningService warnings = new WarningService(schedule);
		Bukkit.getScheduler().runTaskTimer(
				plugin,
				warnings::tick,
				20L,
				20L
		);

		CommandListener.of();
		CommandManager.of();
		PlaceholderAPIExpansion.hook().register();
	}

	public static void shutdown() {
		INSTANCE.plugin = null;
	}
}
