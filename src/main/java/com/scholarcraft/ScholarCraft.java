package com.scholarcraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.scholarcraft.DynamicRegister.DynamicItem;
import com.scholarcraft.ai.AIClient;

public class ScholarCraft implements ModInitializer {
	public static final String MOD_ID = "scholarcraft";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Config config = new Config();
	public static DynamicRegister dynamicRegister = new DynamicRegister();
	public static DataBase database = null;
	public static Item dynamicItem;
	public static AIClient aiClient;

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		/*
		 * 加载配置文件
		 */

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
					if (temp_config == null || temp_config.configFilePath == null
							|| temp_config.configFilePath.equals("")) {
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

		/*
		 * 初始化AI接口
		 */

		initializeAI();

		/*
		 * 初始化数据库
		 */
		try {
			database = new DataBase("jdbc:sqlite:" + config.databasePath, config.databaseUsername,
					config.databasePassword);
		} catch (Exception e) {
			LOGGER.error("Failed to load SQLite database: " + e.getMessage());
		}

		/*
		 * 注册静态ID
		 * 注意：这里注册的ID在游戏启动时就已经固定了，不能动态修改
		 */
		dynamicItem = ModItemIds.register(ModItemIds.create("dynamic_item"), DynamicItem::new, new Item.Properties());

		/*
		 * 查数据库，开始注册动态ID
		 */
		try {
			List<DynamicRegister.DynamicDefinition> definitions = database.getAllDefinitions();
			if (definitions != null) {
				for (DynamicRegister.DynamicDefinition definition : definitions) {
					dynamicRegister.registerDynamicItem(definition);
				}
			}
		} catch (Exception e) {
			LOGGER.error("Failed to load dynamic items from database: " + e.getMessage());
		}

		// 注册一个未知物品

		dynamicRegister.registerDynamicItem(new DynamicRegister.DynamicDefinition("dynamic_id_unknown", "Unknown Item",
				"An unknown item", "dynamic_item", "unknown_behavior", ""));
		DynamicRegister.dynamicBehaviors.put("unknown_behavior", (player, stack, definition) -> {
			player.sendSystemMessage(Component.literal("You have used an unknown item: " + definition.name));
		});

		dynamicRegister.registerDynamicItem(new DynamicRegister.DynamicDefinition("dynamic_id_tnt", "TNT",
				"A block of explosive TNT", "dynamic_item", "boom", ""));
		DynamicRegister.dynamicBehaviors.put("boom", (player, stack, definition) -> {
			player.level().explode(player, player.getX(), player.getY(), player.getZ(), 4.0F, true, Level.ExplosionInteraction.TNT);
			player.sendSystemMessage(Component.literal("You have used TNT: " + definition.name));
		});

		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> {
					dispatcher.register(Commands.literal("getDynamicItem")
							.then(Commands.argument("dynamic_id", StringArgumentType.word())
									.executes(context -> {
										String dynamicId = StringArgumentType.getString(context, "dynamic_id");
										context.getSource().getPlayer().getInventory()
												.add(DynamicRegister.createDynamicStack(dynamicId));
										context.getSource().sendSuccess(
												() -> Component.literal("You entered: " + dynamicId), false);
										return Command.SINGLE_SUCCESS;
									})));
				});

		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> {
					dispatcher.register(Commands.literal("aiChat")
							.then(Commands.argument("prompt", StringArgumentType.greedyString())
									.executes(context -> {
										String prompt = StringArgumentType.getString(context, "prompt");
										if (aiClient == null) return 0;
										aiClient.chatAsync(prompt).thenAccept(result -> {
											context.getSource().getServer().execute(() -> {
												context.getSource().getPlayer()
														.sendSystemMessage(Component.literal(result));
											});
										})
										.exceptionally(error -> {
											context.getSource().getServer().execute(() -> {
												context.getSource().getPlayer().sendSystemMessage(Component.literal("AI 请求失败"));
											});
											return null;
										});
										return Command.SINGLE_SUCCESS;
									})));
				});
		/*
		 * 每游戏刻执行回调
		 */

		ServerTickEvents.START_SERVER_TICK.register((server) -> {
			dynamicRegister.dynamicItems.forEach((namespace, item) -> {
				try {

				} catch (Exception e) {
					LOGGER.error("Failed to register dynamic item: " + e.getMessage());
				}
			});
		});

		LOGGER.info("ScholarCraft has been initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void initializeAI() {
		if (config.APIKey == null || config.APIKey.isBlank() || config.APIKey.equals("your-api-key-here")
				|| config.AIbaseUrl == null || config.AIbaseUrl.isBlank() ||
				config.model == null || config.model.isBlank() || config.systemMessage == null
				|| config.systemMessage.isBlank()) {
			LOGGER.warn("AI configuration is invalid");
			return;
		}

		aiClient = new AIClient(config.AIbaseUrl, config.APIKey, config.model, config.systemMessage);

		LOGGER.info("AIClient initialized successfully");
	}
}
