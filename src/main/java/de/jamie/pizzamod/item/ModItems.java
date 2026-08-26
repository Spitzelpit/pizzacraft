package de.jamie.pizzamod.item;

import de.jamie.pizzamod.PizzaMod;
import de.jamie.pizzamod.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class ModItems {

    private ModItems() {
    }

    // --- Grund-Items (M1) ---
    public static final Item TOMATO = register("tomato", TomatoSeedItem::new,
            simple().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.3F).build()));
    public static final Item FLOUR = register("flour", simple());
    public static final Item DOUGH = register("dough", simple());
    public static final Item TOMATO_SAUCE = register("tomato_sauce", simple());
    public static final Item CHEESE = register("cheese", simple()
            .food(new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).build()));

    // --- Belag-Zutaten (für M4/M6) ---
    public static final Item SALAMI_SLICE = register("salami_slice", simple()
            .food(new FoodProperties.Builder().nutrition(1).saturationMod(0.2F).build()));
    public static final Item MUSHROOM_SLICE = register("mushroom_slice", simple()
            .food(new FoodProperties.Builder().nutrition(1).saturationMod(0.2F).build()));

    // --- Rohe Pizza (wird in M7 im Ofen gebacken) ---
    public static final Item RAW_PIZZA = register("raw_pizza", simple());

    // --- M3: Mühlstein (BlockItem) ---
    public static final Item MILLSTONE = Registry.register(BuiltInRegistries.ITEM,
            PizzaMod.id("millstone"), new BlockItem(ModBlocks.MILLSTONE, new Item.Properties()));

    // --- Eigene Creative-Tab ---
    public static final CreativeModeTab PIZZA_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(TOMATO))
            .title(Component.translatable("itemGroup.pizzamod.pizza"))
            .displayItems((params, output) -> {
                output.accept(TOMATO);
                output.accept(FLOUR);
                output.accept(DOUGH);
                output.accept(TOMATO_SAUCE);
                output.accept(CHEESE);
                output.accept(SALAMI_SLICE);
                output.accept(MUSHROOM_SLICE);
                output.accept(RAW_PIZZA);
                output.accept(ModBlocks.MILLSTONE);
            })
            .build();

    private static Item.Properties simple() {
        return new Item.Properties();
    }

    private static Item register(String name, Item.Properties properties) {
        return Registry.register(BuiltInRegistries.ITEM, PizzaMod.id(name), new Item(properties));
    }

    private static Item register(String name, java.util.function.Function<Item.Properties, Item> factory,
                                 Item.Properties properties) {
        return Registry.register(BuiltInRegistries.ITEM, PizzaMod.id(name), factory.apply(properties));
    }

    /**
     * Tomate ist essbar UND pflanzbar: Rechtsklick auf Ackerboden pflanzt
     * die Tomatenpflanze (wie Kartoffeln/Möhren).
     */
    public static class TomatoSeedItem extends BlockItem {
        public TomatoSeedItem(Item.Properties properties) {
            super(ModBlocks.TOMATO_CROP, properties);
        }

        @Override
        public Block getBlock() {
            return ModBlocks.TOMATO_CROP;
        }
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PizzaMod.id("pizza"), PIZZA_TAB);
    }
}
