package com.rainbowsmp.resourceworld.command.internal;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.rainbowsmp.resourceworld.command.ResourceWorldAdminCommand;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.paper.util.sender.PaperSimpleSenderMapper;
import org.incendo.cloud.paper.util.sender.Source;
import java.util.concurrent.ForkJoinPool;

@SuppressWarnings("unused")
public final class CommandManager {

    public static void of() {
        final ExecutionCoordinator<Source> coordinator = ExecutionCoordinator.<Source>builder()
										                .parsingExecutor(ForkJoinPool.commonPool())
										                .suggestionsExecutor(ForkJoinPool.commonPool())
										                .executionSchedulingExecutor(ForkJoinPool.commonPool())
										                .build();

        final PaperCommandManager<Source> manager = PaperCommandManager.builder(PaperSimpleSenderMapper.simpleSenderMapper())
									                .executionCoordinator(coordinator)
									                .buildOnEnable(ResourceWorld.INSTANCE.plugin());

        final AnnotationParser<Source> parser = new AnnotationParser<>(manager, Source.class);

        parser.parse(
                new ResourceWorldAdminCommand()
        );
    }
}