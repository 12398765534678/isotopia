package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import dev.isotopia.block.RtgBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<RtgBlockEntity> RTG = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE, Isotopia.id("rtg"),
		FabricBlockEntityTypeBuilder.create(RtgBlockEntity::new, ModBlocks.RTG).build());

	public static void init() {}

	private ModBlockEntities() {}
}
