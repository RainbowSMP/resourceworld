package com.rainbowsmp.resourceworld.service;

import com.rainbowsmp.resourceworld.ResourceWorld;
import com.rainbowsmp.resourceworld.util.thread.AsyncProcesser;
import com.rainbowsmp.resourceworld.util.world.WorldSettings;
import com.rainbowsmp.resourceworld.util.world.WorldUtil;
import com.xyrisdev.library.message.XMessageBuilder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;

public final class ResourceWorldService {

	public static void reset() {
		Bukkit.getScheduler().runTask(ResourceWorld.INSTANCE.plugin(), () -> {
			final String name = ResourceWorld.INSTANCE.config().get("world.name", "resource_world");
			final World world = Bukkit.getWorld(name);

			final List<String> actions = ResourceWorld.INSTANCE.config().getStringList("reset.console_actions");

			if (world != null && !actions.isEmpty()) {
				world.getPlayers().stream()
						.map(Player::getName)
						.forEach(playerName ->
								actions.forEach(action ->
										Bukkit.dispatchCommand(
												Bukkit.getConsoleSender(), action.replace("<player>", playerName)
										)
								)
						);
			}

			Bukkit.getScheduler().runTaskLater(ResourceWorld.INSTANCE.plugin(), () -> {
				final World resettedWorld = WorldUtil.reset(name);
				WorldSettings.apply(resettedWorld);
			}, 2L);

			AsyncProcesser.WORKER.execute(() -> {
				for (Player player : Bukkit.getOnlinePlayers()) {
					XMessageBuilder.of(player, ResourceWorld.INSTANCE.config())
							.id("world_reset_broadcast")
							.send();
				}
			});

			ResourceWorld.INSTANCE.plugin().logger().info(
					"<gradient:#b87333:#d08a4b:#e0a96d:#c47a3c>Resource World <gray>▶ <white>The resource world has been successfully reset!"
			);
		});
	}
}