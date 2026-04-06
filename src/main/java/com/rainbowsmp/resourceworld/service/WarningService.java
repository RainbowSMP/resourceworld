package com.rainbowsmp.resourceworld.service;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.rainbowsmp.resourceworld.scheduler.internal.ExecutionResolver;
import com.rainbowsmp.resourceworld.scheduler.object.TaskSchedule;
import com.rainbowsmp.resourceworld.util.thread.AsyncProcesser;
import com.xyrisdev.library.message.XMessageBuilder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WarningService {

	private final TaskSchedule schedule;
	private final List<Integer> thresholds;
	private final Set<Integer> fired;
	private final int max;

	public WarningService(@NotNull TaskSchedule schedule) {
		this.schedule = schedule;
		this.thresholds = ResourceWorld.INSTANCE.config().getIntegerList("warnings.threshold");
		this.fired = new HashSet<>();
		this.max = thresholds.stream().max(Integer::compare).orElse(0);
	}

	public void tick() {
		if (!ResourceWorld.INSTANCE.config().getBoolean("warnings.enabled", true)) {
			return;
		}

		final long remaining = ExecutionResolver.delay(schedule);

		if (remaining > max) {
			fired.clear();
			return;
		}

		for (int threshold : thresholds) {
			if (remaining > threshold) {
				continue;
			}

			if (!fired.add(threshold)) {
				continue;
			}

			broadcast(threshold);
		}
	}

	private void broadcast(int seconds) {
		final String name = ResourceWorld.INSTANCE.config().get("world.name", "resource_world");
		final World world = Bukkit.getWorld(name);

		if (world == null) {
			return;
		}

		AsyncProcesser.WORKER.execute(() -> {
			for (Player player : world.getPlayers()) {
				XMessageBuilder.of(player, ResourceWorld.INSTANCE.config())
						.id("warning")
						.placeholders("seconds", String.valueOf(seconds))
						.send();
			}
		});
	}
}