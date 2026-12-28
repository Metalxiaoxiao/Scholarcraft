package com.scholarcraft.ai;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.scholarcraft.http.HttpService;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class AIClient {
    private final HttpService httpService;
    private final Gson gson;
    private final String apiUri;
    private final String apiKey;
    private final String model;
    private final String systemMessage;

    /*
     * @param apiUri API 完整请求地址，例如 https://api.deepseek.com/chat/completions
     * 
     * @param apiKey API 访问密钥
     * 
     * @param model 模型名称，例如 deepseek-flash
     * 
     * @param systemMessage 系统提示词，用于指定 AI 的角色和行为
     */

    public AIClient(String apiUri, String apiKey, String model, String systemMessage) {
        this.apiUri = apiUri;
        this.apiKey = apiKey;
        this.model = model;
        this.systemMessage = systemMessage;
        this.httpService = new HttpService();
        this.gson = new Gson();
    }

    public CompletableFuture<String> chatAsync(String prompt) {
        List<Message> messages = new ArrayList<>();
        messages.add(new Message("system", this.systemMessage));
        messages.add(new Message("user", prompt));

        String body = gson.toJson(new ChatRequest(this.model, messages, false));

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + this.apiKey);

        return httpService.postAsync(this.apiUri, body, headers)
                .thenApply(response -> {
                    int statusCode = response.statusCode();
                    if (statusCode != 200) {
                        throw new CompletionException(new IOException("请求失败,HTTP状态码:" + statusCode));
                    }

                    ChatResponse chatResponse = gson.fromJson(response.body(), ChatResponse.class);

                    String content = chatResponse.getChoices().get(0).getMessage().getContent();

                    return content;
                });
    }
}
