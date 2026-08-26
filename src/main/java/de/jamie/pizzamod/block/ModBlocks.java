package de.jamie.pizzamod.block;

import de.jamie.pizzamod.PizzaMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {

    private ModBlocks() {
    }

    // --- M2: Tomaten-Crop ---
    public static final Block TOMATO_CROP = register("tomato_crop",
            new TomatoCropBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)));

    // --- M3: Mühlstein ---
    public static final Block MILLSTONE = register("millstone",
            new MillstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 7.0F)
                    .sound(SoundType.DEEPSLATE)));

    private static Block register(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, PizzaMod.id(name), block);
    }

    /**
     * M2: Tomate kompostierbar machen (Chance 0.3 = wie Karotten/Kartoffeln).
     * Vanillas COMPOSTABLES-Map ist private – Zugriff über den Accessor-Mixin.
     */
    @SuppressWarnings("UnstableApiUsage")
    public static void registerComposting() {
        de.jamie.pizzamod.mixin.ComposterBlockAccessor.pizzamod$getCompostables()
                .put(de.jamie.pizzamod.item.ModItems.TOMATO, 0.3F);
    }

    public static void init() {
        // Registrierung passiert in den static-Feldern; Aufruf stellt Reihenfolge sicher.
    }
}
