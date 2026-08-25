package de.jamie.pizzamod.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import de.jamie.pizzamod.PizzaMod;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class ModRecipes {

    private ModRecipes() {
    }

    public static final RecipeSerializer<DoughRecipe> DOUGH = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            PizzaMod.id("dough"),
            new RecipeSerializer<>() {
                @Override
                public DoughRecipe fromJson(ResourceLocation id, JsonObject json) {
                    String group = GsonHelper.getAsString(json, "group", "");
                    CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                            GsonHelper.getAsString(json, "category", null), CraftingBookCategory.MISC);
                    NonNullList<Ingredient> ingredients = itemsFromJson(
                            GsonHelper.getAsJsonArray(json, "ingredients"));
                    if (ingredients.isEmpty()) {
                        throw new JsonParseException("Keine Zutaten für Teig-Rezept!");
                    }
                    if (ingredients.size() > 3 * 3) {
                        throw new JsonParseException("Zu viele Zutaten für Shapeless-Rezept!");
                    }
                    JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
                    ItemStack result = ShapedRecipe.itemStackFromJson(resultJson);
                    return new DoughRecipe(id, group, category, result, ingredients);
                }

                @Override
                public DoughRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
                    String group = buf.readUtf();
                    CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
                    int count = buf.readVarInt();
                    NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);
                    ingredients.replaceAll(ignored -> Ingredient.fromNetwork(buf));
                    ItemStack result = buf.readItem();
                    return new DoughRecipe(id, group, category, result, ingredients);
                }

                @Override
                public void toNetwork(FriendlyByteBuf buf, DoughRecipe recipe) {
                    buf.writeUtf(recipe.getGroup());
                    buf.writeEnum(recipe.category());
                    buf.writeVarInt(recipe.getIngredients().size());
                    for (Ingredient ingredient : recipe.getIngredients()) {
                        ingredient.toNetwork(buf);
                    }
                    buf.writeItem(recipe.getResultItem(null));
                }
            });

    private static NonNullList<Ingredient> itemsFromJson(JsonArray array) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (int i = 0; i < array.size(); i++) {
            list.add(Ingredient.fromJson(array.get(i)));
        }
        return list;
    }

    public static void init() {
        // statische Initialisierung
    }
}
