package com.scholarcraft;

import java.util.Map;
import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.HashMap;

public class DynamicRegister {
    public static class DynamicItem extends Item {
        public DynamicItem(Properties properties) {
            super(properties);
        }

        private CompoundTag getCustomTag(ItemStack stack) {
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            return data == null ? new CompoundTag() : data.copyTag();
        }

        public Component getName(ItemStack stack) {
            CompoundTag tag = getCustomTag(stack);
            Optional<String> name = tag.getString("display_name");

            return name.isPresent()
                    ? Component.literal(name.get())
                    :Component.literal("Dynamic Item") ;
        }

        @Override
        public InteractionResult use(
                Level level,
                Player player,
                InteractionHand hand) {

            ItemStack stack = player.getItemInHand(hand);
            CompoundTag tag = getCustomTag(stack);

            Optional<String> id = tag.getString("dynamic_id");
            DynamicDefinition definition = DynamicRegister.getDefinition(id.orElse("dynamic_id_unknown"));

            if (!level.isClientSide() && definition != null) {
                DynamicBehavior behavior = DynamicRegister.dynamicBehaviors.get(definition.implementation);
                if (behavior != null) {
                    behavior.execute((ServerPlayer) player, stack, definition);
                }
            }

            return InteractionResult.SUCCESS;
        }
    }

    @FunctionalInterface
    public interface DynamicBehavior {
        void execute(
                ServerPlayer player,
                ItemStack stack,
                DynamicDefinition definition);
    }

    public static Map<String, DynamicBehavior> dynamicBehaviors = new HashMap<>();

    public static class DynamicDefinition {
        String dynamic_id;
        String name;
        String description;
        String namespace;
        String implementation;
        String texture;

        public DynamicDefinition(String dynamic_id, String name, String description,
                                 String namespace, String implementation, String texture) {
            this.dynamic_id = dynamic_id;
            this.name = name;
            this.description = description;
            this.namespace = namespace;
            this.implementation = implementation;
            this.texture = texture;
        }

        public String getTexture() {
            return texture;
        }
    }

    Map<String, DynamicDefinition> dynamicItems = new HashMap<>();

    public void registerDynamicItem(DynamicDefinition item) {
        dynamicItems.put(item.dynamic_id, item);
    }

    public static ItemStack createDynamicStack(String dynamic_id) {
        ItemStack stack = new ItemStack(ScholarCraft.dynamicItem);

        CustomData.update(
                DataComponents.CUSTOM_DATA,
                stack,
                tag -> {tag.putString("dynamic_id", dynamic_id);
                    DynamicDefinition definition = ScholarCraft.dynamicRegister.dynamicItems.get(dynamic_id);
                    if (definition != null) {
                        tag.putString("display_name", definition.name);
                        tag.putString("description", definition.description);
                        tag.putString("namespace", definition.namespace);
                        tag.putString("implementation", definition.implementation);
                        tag.putString("texture", definition.texture);
                    }
                });

        return stack;
    }

    public static DynamicDefinition getDefinition(String dynamic_id) {
        return ScholarCraft.dynamicRegister.dynamicItems.get(dynamic_id);
    }

}
