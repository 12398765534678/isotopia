package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
	public static final ResourceKey<PlacedFeature> ORE_URANIUM = ResourceKey.create(Registries.PLACED_FEATURE, Isotopia.id("ore_uranium"));
	public static final ResourceKey<PlacedFeature> ORE_PLUTONIUM = ResourceKey.create(Registries.PLACED_FEATURE, Isotopia.id("ore_plutonium"));
	public static final ResourceKey<PlacedFeature> ORE_LEAD = ResourceKey.create(Registries.PLACED_FEATURE, Isotopia.id("ore_lead"));

	public static void init() {
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ORE_URANIUM);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ORE_PLUTONIUM);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ORE_LEAD);
	}

	private ModWorldgen() {}
}
