package de.jamie.pizzamod.block.entity;

import de.jamie.pizzamod.PizzaMod;
import de.jamie.pizzamod.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    private ModBlockEntities() {
    }

    // --- M3: Mühlstein ---
    public static final BlockEntityType<MillstoneBlockEntity> MILLSTONE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, PizzaMod.id("millstone"),
                    BlockEntityType.Builder.of(MillstoneBlockEntity::new, ModBlocks.MILLSTONE).build(null));

    public static void init() {
        // Registrierung passiert in den static-Feldern; Aufruf stellt Reihenfolge sicher.
    }
}
