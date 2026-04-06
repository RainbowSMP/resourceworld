package com.rainbowsmp.resourceworld.scheduler.object;

import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

public record TaskSchedule(
		@NotNull DayOfWeek day,
		@NotNull LocalTime time,
		@NotNull String zone
){

	public TaskSchedule {
		Objects.requireNonNull(day);
		Objects.requireNonNull(time);
		Objects.requireNonNull(zone);
	}
}