package com.rainbowsmp.resourceworld.loader;

import com.google.gson.Gson;
import com.rainbowsmp.resourceworld.loader.internal.PluginLibraries;
import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.jetbrains.annotations.NotNull;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class PaperLibraryLoader implements PluginLoader {

	private static final String LIBRARIES_RESOURCE = "/paper-libraries.json";
	private static final Gson GSON = new Gson();

	@Override
	public void classloader(@NotNull PluginClasspathBuilder builder) {
		final MavenLibraryResolver mvnResolver = new MavenLibraryResolver();
		final PluginLibraries libs = load();

		libs.asDependencies().forEach(mvnResolver::addDependency);
		libs.asRepositories().forEach(mvnResolver::addRepository);

		builder.addLibrary(mvnResolver);
	}

	private PluginLibraries load() {
		final InputStream insteam = Objects.requireNonNull(
				getClass().getResourceAsStream(LIBRARIES_RESOURCE),
				LIBRARIES_RESOURCE + " not found on classpath"
		);

		try (insteam) {
			return GSON.fromJson(
					new InputStreamReader(insteam, StandardCharsets.UTF_8),
					PluginLibraries.class
			);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to load Paper libraries", e);
		}
	}
}