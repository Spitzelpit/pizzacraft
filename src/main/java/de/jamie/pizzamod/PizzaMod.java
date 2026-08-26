package de.jamie.pizzamod;

import de.jamie.pizzamod.block.ModBlocks;
import de.jamie.pizzamod.item.ModItems;
import de.jamie.pizzamod.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PizzaMod implements ModInitializer {
	public static final String MOD_ID = "pizzamod";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.init();
		ModBlocks.init();
		de.jamie.pizzamod.block.entity.ModBlockEntities.init();
		ModRecipes.init();
		// M2: Tomaten sind kompostierbar (30 %, wie Karotten-/Kartoffel-Zuchtprodukte)
		ModBlocks.registerComposting();
		LOGGER.info("PizzaCraft geladen! Mangia! 🍕");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
