package com.scholarcraft.ai;

import java.util.*;
import com.google.gson.Gson;

public class ChatRequest {
    private final String model;
    private final List<Message> messages;
    private final boolean stream;

    public ChatRequest(String model, List<Message> messages, boolean stream) {
        this.model = model;
        this.messages = List.copyOf(messages);
        this.stream = stream;
    }

    public String getModel() {
        return this.model;
    }

    public List<Message> getMessages() {
        return this.messages;
    }

    public boolean isStream() {
        return this.stream;
    }
}
