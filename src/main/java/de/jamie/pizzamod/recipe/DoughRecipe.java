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

/**
 * Shapeless-Rezept, das bei Wasserflaschen die leere Flasche zurückgibt.
 */
public class DoughRecipe extends ShapelessRecipe {

    public DoughRecipe(ResourceLocation id, String group, CraftingBookCategory category,
                       ItemStack result, NonNullList<Ingredient> ingredients) {
        super(id, group, category, result, ingredients);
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
