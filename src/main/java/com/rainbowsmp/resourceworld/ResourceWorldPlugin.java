package com.rainbowsmp.resourceworld;

import com.xyrisdev.library.AbstractPlugin;
import com.xyrisdev.library.lib.feature.FeatureFlags;
import com.xyrisdev.library.lib.feature.FeatureRegistry;
import org.jetbrains.annotations.NotNull;

public final class ResourceWorldPlugin extends AbstractPlugin {

	@Override
	protected void load() {
		ResourceWorld.load(this);
	}

	@Override
	protected void run() {
		ResourceWorld.INSTANCE.run();
	}

	@Override
	protected void shutdown() {
		ResourceWorld.shutdown();
	}

	@Override
	protected void feature(@NotNull FeatureRegistry registry) {
		registry.registrar()
				.disable(FeatureFlags.Conversation.PROCESS)
				.disable(FeatureFlags.CallBack.PROCESS)
				.disable(FeatureFlags.WorldGuard.REGION)
				.disable(FeatureFlags.Game.CRYSTAL)
				.disable(FeatureFlags.Game.ANCHOR);
	}
}