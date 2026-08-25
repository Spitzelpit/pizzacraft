package de.jamie.pizzamod.block;

import de.jamie.pizzamod.item.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/**
 * Tomatenpflanze mit 4 Wachstumsstadien (age 0–3).
 * Droppt im ausgereiften Zustand mehrere Tomaten, sonst eine Tomate
 * (als "Samen") – siehe Loot-Table tomato_crop.json.
 */
public class TomatoCropBlock extends CropBlock {

    public TomatoCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.TOMATO;
    }
}
