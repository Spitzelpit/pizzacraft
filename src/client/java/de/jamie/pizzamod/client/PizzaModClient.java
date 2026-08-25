package de.jamie.pizzamod.client;

import de.jamie.pizzamod.PizzaMod;
import de.jamie.pizzamod.block.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PizzaModClient implements ClientModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger(PizzaMod.MOD_ID);

	@Override
	public void onInitializeClient() {
		// Cross-Modelle (Pflanzen) brauchen Cutout, sonst werden transparente
		// Pixel schwarz gerendert ("Tic-Tac-Toe"-Effekt).
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TOMATO_CROP, RenderType.cutout());
	}
}
