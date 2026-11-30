package com.unassigned.innademod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Simple server-side, restart-to-apply configuration. */
public final class ModConfig {
	private static final Path CONFIG_PATH = Path.of("config", InnaDeMod.MOD_ID + ".properties");

	public static boolean chunkLoaderEnabled = true;
	public static boolean sharedCureDiscountEnabled = true;

	private ModConfig() {}

	public static void load() {
		Properties properties = new Properties();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			if (Files.notExists(CONFIG_PATH)) {
				properties.setProperty("chunkLoaderEnabled", Boolean.toString(chunkLoaderEnabled));
				properties.setProperty("sharedCureDiscountEnabled", Boolean.toString(sharedCureDiscountEnabled));
				try (var writer = Files.newBufferedWriter(CONFIG_PATH)) {
					properties.store(writer, "InnaDeMod server features (restart after changes)");
				}
			}
			try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
				properties.load(reader);
			}
			chunkLoaderEnabled = Boolean.parseBoolean(properties.getProperty("chunkLoaderEnabled", "true"));
			sharedCureDiscountEnabled = Boolean.parseBoolean(properties.getProperty("sharedCureDiscountEnabled", "true"));
		} catch (IOException exception) {
			InnaDeMod.LOGGER.error("Could not read or create {}. Using default feature settings.", CONFIG_PATH, exception);
		}
	}
}
