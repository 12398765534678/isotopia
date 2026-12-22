package dev.isotopia;

import dev.isotopia.radiation.RadiationCommand;
import dev.isotopia.radiation.RadiationSources;
import dev.isotopia.radiation.RadiationTicker;
import dev.isotopia.registry.ModAttachments;
import dev.isotopia.registry.ModBlockEntities;
import dev.isotopia.registry.ModBlocks;
import dev.isotopia.registry.ModComponents;
import dev.isotopia.registry.ModCreativeTab;
import dev.isotopia.registry.ModItems;
import dev.isotopia.registry.ModSounds;
import dev.isotopia.registry.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Isotopia implements ModInitializer {
	public static final String MOD_ID = "isotopia";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModSounds.init();
		ModComponents.init();
		ModBlocks.init();
		ModItems.init();
		ModBlockEntities.init();
		ModAttachments.init();
		ModCreativeTab.init();
		ModWorldgen.init();
		RadiationSources.init();
		RadiationTicker.init();
		RadiationCommand.init();
		LOGGER.info("Isotopia: radyasyon sistemi aktif.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
