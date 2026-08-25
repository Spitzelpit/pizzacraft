package de.jamie.pizzamod.client;

import net.fabricmc.api.ClientModInitializer;

public class PizzaModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PizzaMod.LOGGER.info("PizzaCraft Client initialisiert");
	}
}
