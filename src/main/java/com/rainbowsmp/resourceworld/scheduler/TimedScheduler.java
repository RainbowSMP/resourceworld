package com.rainbowsmp.resourceworld.scheduler;

import com.rainbowsmp.resourceworld.scheduler.internal.ExecutionResolver;
import com.rainbowsmp.resourceworld.scheduler.object.TaskSchedule;
import com.rainbowsmp.resourceworld.scheduler.task.TimedTask;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;

public final class TimedScheduler implements AutoCloseable {

	private final ScheduledExecutorService executor;

	public TimedScheduler() {
		this(executor());
	}

	@Contract(" -> new")
	private static @NotNull ScheduledExecutorService executor() {
		return Executors.newSingleThreadScheduledExecutor(r -> {
			final Thread thread = new Thread(r, "resourceworld-scheduler");
			thread.setDaemon(true);
			return thread;
		});
	}

	public TimedScheduler(@NotNull ScheduledExecutorService executor) {
		this.executor = executor;
	}

	public void start(@NotNull TaskSchedule schedule, @NotNull TimedTask task) {
		dispatch(schedule, task);
	}

	private volatile long lastExecution = 0;

	private void dispatch(TaskSchedule schedule, TimedTask task) {
		final long delay = Math.max(1, ExecutionResolver.delay(schedule));

		executor.schedule(() -> {
			final long now = System.currentTimeMillis();

			if (now - lastExecution < 10_000) {
				dispatch(schedule, task);
				return;
			}

			lastExecution = now;

			try {
				task.run();
			} finally {
				dispatch(schedule, task);
			}
		}, delay, TimeUnit.SECONDS);
	}

	@Override
	public void close() {
		executor.shutdownNow();
	}
}