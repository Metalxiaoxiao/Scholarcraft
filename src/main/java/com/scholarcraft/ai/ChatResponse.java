package com.scholarcraft.ai;

import java.util.*;

public class ChatResponse {
    public static class Choice {
        private Message message;

        public Message getMessage(){
            return this.message;
        }
    }

    private List<Choice> choices;
    public List<Choice> getChoices() {
        return choices;
    }


}
