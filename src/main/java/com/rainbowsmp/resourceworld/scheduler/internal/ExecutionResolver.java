package com.rainbowsmp.resourceworld.scheduler.internal;

import com.rainbowsmp.resourceworld.scheduler.object.TaskSchedule;
import org.jetbrains.annotations.NotNull;

import java.time.*;
import java.time.temporal.TemporalAdjusters;

public final class ExecutionResolver {

	public static long delay(@NotNull TaskSchedule schedule) {
		final ZoneId zone = ZoneId.of(schedule.zone());
		final ZonedDateTime now = ZonedDateTime.now(zone);

		ZonedDateTime next = now
							.with(schedule.time())
							.with(TemporalAdjusters.nextOrSame(schedule.day()));

		if (!next.isAfter(now)) {
			next = next.plusWeeks(1);
		}

		return Math.max(1, Duration.between(now, next).getSeconds());
	}
}