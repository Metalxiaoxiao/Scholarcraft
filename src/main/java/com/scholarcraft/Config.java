package com.scholarcraft;

public class Config {
    String configFilePath = "config/scholarcraft.json";
    String AIbaseUrl = "https://api.openai.com/v1/chat/completions";
    String APIKey = "your-api-key-here";
    int maxRetries = 3;
    String model = "gpt-4";
    String systemMessage = "You are a helpful assistant.";
    String databasePath = "data/scholarcraft.db";
    String databaseType = "sqlite";
    String databaseUsername = "scholarcraft";
    String databasePassword = "defaultpassword";
}
