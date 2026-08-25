package de.jamie.pizzamod.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

/**
 * Shapeless-Rezept, das nur mit WASSERflaschen passt und beim Craften
 * die leere Flasche zurückgibt. (Vanilla 1.20.1 hat keine NBT-Zutaten,
 * deshalb prüfen wir das NBT hier selbst.)
 */
public class DoughRecipe extends ShapelessRecipe {

    public DoughRecipe(ResourceLocation id, String group, CraftingBookCategory category,
                       ItemStack result, NonNullList<Ingredient> ingredients) {
        super(id, group, category, result, ingredients);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (!super.matches(container, level)) {
            return false;
        }
        // Genau eine Flasche, und sie muss eine Wasserflasche sein
        boolean foundWaterBottle = false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.getItem() instanceof PotionItem) {
                if (PotionUtils.getPotion(stack) != Potions.WATER || foundWaterBottle) {
                    return false;
                }
                foundWaterBottle = true;
            }
        }
        return foundWaterBottle;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remainders = super.getRemainingItems(container);
        for (int i = 0; i < remainders.size(); i++) {
            ItemStack ingredient = container.getItem(i);
            if (remainders.get(i).isEmpty()
                    && ingredient.getItem() instanceof PotionItem
                    && PotionUtils.getPotion(ingredient) == Potions.WATER) {
                remainders.set(i, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return remainders;
    }
}
