package com.scholarcraft;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

public class ScholarCraft implements ModInitializer {
	public static final String MOD_ID = "scholarcraft";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Config config = new Config();

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		File configFile = new File("config/scholarcraft.json");
		try {
			if (!configFile.exists()) {
				try {
					configFile.getParentFile().mkdirs();
					configFile.createNewFile();
					throw new IllegalStateException("config format is invalid");
				} catch (IOException e) {
					LOGGER.error("Failed to create config file: " + e.getMessage());
				}
			} else {
				try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
					LOGGER.info("Config file found at: " + configFile.getAbsolutePath());
					Gson gson = new Gson();
					Config temp_config = gson.fromJson(reader, Config.class);
					if (temp_config == null || temp_config.configFilePath.equals("") || temp_config.configFilePath == null) {
						throw new IllegalStateException("config format is invalid");
					}
					config = temp_config;
				} catch (IOException e) {
					LOGGER.error("Failed to read config file: " + e.getMessage());
				}
			}
		} catch (IllegalStateException e) {
			try {
				BufferedWriter writer = new BufferedWriter(new FileWriter(configFile));
				Gson gson = new Gson();
				writer.write(gson.toJson(config));
				writer.close();
				LOGGER.info("Created new config file at: " + configFile.getAbsolutePath());
			} catch (IOException ex) {
				LOGGER.error("Failed to write config file: " + ex.getMessage());
			}
		}

		LOGGER.info("ScholarCraft has been initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
