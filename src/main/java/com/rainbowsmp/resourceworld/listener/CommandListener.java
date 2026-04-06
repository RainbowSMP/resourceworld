package com.rainbowsmp.resourceworld.listener;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.xyrisdev.library.event.builder.EventBuilder;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;

public final class CommandListener {

    public static void of() {
        EventBuilder.event(PlayerCommandPreprocessEvent.class)
                .execute(event -> {
	                final String name = ResourceWorld.INSTANCE.config().get("world.name", "resource_world");

	                if (!name.equals(event.getPlayer().getWorld().getName())) {
						return;
					}

	                final String raw = event.getMessage().substring(1);
	                final String base = raw.split(" ")[0].toLowerCase();

	                final String command = base.contains(":")
							                ? base.split(":")[1]
							                : base;

                    final String mode = ResourceWorld.INSTANCE.config()
			                            .getString("commands.mode", "blacklist")
			                            .toLowerCase();

                    final List<String> list = ResourceWorld.INSTANCE.config().getStringList("commands.list");
                    final boolean contains = list.stream().anyMatch(cmd -> cmd.equalsIgnoreCase(command));
					final boolean allowed = ("whitelist".equals(mode) && contains) || ("blacklist".equals(mode) && !contains);

	                if (!allowed) {
		                event.setCancelled(true);
	                }
                })
                .register();
    }
}