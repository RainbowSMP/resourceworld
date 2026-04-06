package com.rainbowsmp.resourceworld.util.time;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public final class TimeFormatter {

    public static @NotNull String format(long seconds) {
        final long days = seconds / 86400;
        seconds %= 86400;

	    final long hours = seconds / 3600;
        seconds %= 3600;

	    final long minutes = seconds / 60;
	    final long secs = seconds % 60;

	    final StringBuilder builder = new StringBuilder();

        if (days > 0) {
			builder.append(days).append("d ");
        }

        if (hours > 0) {
			builder.append(hours).append("h ");
        }

        if (minutes > 0) {
			builder.append(minutes).append("m ");
        }

        if (secs > 0 || builder.isEmpty()) {
			builder.append(secs).append("s");
        }

        return builder.toString().trim();
    }
}