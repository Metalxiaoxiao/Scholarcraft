package com.scholarcraft;

import java.util.Map;
import java.util.HashMap;

public class DynamicRegister {
    class DynamicItem {
        String name;
        String description;
        String namespace;
        String implementation;

        public DynamicItem(String name, String description, String namespace, String implementation) {
            this.name = name;
            this.description = description;
            this.namespace = namespace;
            this.implementation = implementation;
        }
    }
    Map<String, DynamicItem> dynamicItems = new HashMap<>();
    public void registerDynamicItem(String namespace, DynamicItem item) {
        dynamicItems.put(namespace, item);
    }
    
}
