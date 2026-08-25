package de.jamie.pizzamod.block;

import de.jamie.pizzamod.item.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Tomatenpflanze mit EIGENEM 4-Stadien-Property (age 0–3).
 * Wichtig: Vanillas CropBlock hat ein festes age-Property 0–7 – ohne eigenes
 * Property + createBlockStateDefinition-Override bleiben die Stufen 4–7
 * ohne Blockstate-Variante (fehlende Textur).
 */
public class TomatoCropBlock extends CropBlock {

    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);

    public TomatoCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.TOMATO;
    }
}
