package com.rainbowsmp.resourceworld.util.thread;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public final class AsyncProcesser {
    public static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor(runnable ->
            new Thread(
                    runnable,
                    "resourceworld-processer")
    );
}