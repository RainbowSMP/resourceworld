package com.rainbowsmp.resourceworld.command;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.rainbowsmp.resourceworld.service.ResourceWorldService;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.paper.util.sender.Source;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unused")
public final class ResourceWorldAdminCommand {

	private static final String PREFIX = "<gradient:#b87333:#d08a4b:#e0a96d:#c47a3c>Resource World <gray>▶ ";

	@Command("resourceworldadmin reset")
	public void reset(@NotNull Source sender) {
		ResourceWorldService.reset();
		sender.source().sendRichMessage(PREFIX + "<white>The resource world has been successfully reset!");
	}

	@Command("resourceworldadmin reload")
	public void reload(@NotNull Source sender) {
		ResourceWorld.INSTANCE.config().reload();
		sender.source().sendRichMessage(PREFIX + "<white>Configuration reloaded!");
	}
}