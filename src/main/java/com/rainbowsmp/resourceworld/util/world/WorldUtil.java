package com.rainbowsmp.resourceworld.util.world;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

@UtilityClass
public final class WorldUtil {

    public static World create(@NotNull String name) {
        final World world = Bukkit.getWorld(name);

        if (world != null) {
            return world;
        }

        return new WorldCreator(name).createWorld();
    }

    public static World reset(@NotNull String name) {
        unload(name);
        deleteWrldF(name);
        return create(name);
    }

    public static void unload(@NotNull String name) {
        final World world = Bukkit.getWorld(name);

        if (world == null) {
            return;
        }

        Bukkit.unloadWorld(world, false);
    }

    private static void deleteWrldF(String name) {
       final File folder = new File(Bukkit.getWorldContainer(), name);

        if (!folder.exists()) {
            return;
        }

        try {
	        //noinspection resource,ResultOfMethodCallIgnored
	        Files.walk(folder.toPath())
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (IOException ex) {
            throw new RuntimeException("failed to delete world folder: " + name, ex);
        }
    }
}