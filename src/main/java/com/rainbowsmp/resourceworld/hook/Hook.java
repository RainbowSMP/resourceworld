package com.rainbowsmp.resourceworld.hook;

import com.rainbowsmp.resourceworld.ResourceWorld;
import lombok.Builder;
import lombok.experimental.Accessors;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@Builder
@Accessors(fluent = true)
public final class Hook {

	@NotNull
	private final String plugin;

	@NotNull
	private final Consumer<Plugin> onLoad;

	@Nullable
	private final Runnable onFail;

	@Nullable
	private final String success;

	@Nullable
	private final String failure;

	public void register() {
		final Plugin target = Bukkit.getPluginManager().getPlugin(plugin);

		if (target != null && target.isEnabled()) {

			if (success != null) {
				ResourceWorld.INSTANCE.plugin().logger().info(success);
			}

			onLoad.accept(target);
			return;
		}

		if (failure != null) {
			ResourceWorld.INSTANCE.plugin().logger().info(failure);
		}

		if (onFail != null) {
			onFail.run();
		}
	}
}