package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import dev.isotopia.block.RtgBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	// Uranyum: demir aleti gerektirir, kazarken hafif ışık yayar (uraninit floresansı).
	public static final Block URANIUM_ORE = register("uranium_ore",
		p -> new DropExperienceBlock(UniformInt.of(1, 3), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(3.0F, 3.0F).lightLevel(s -> 3));
	public static final Block DEEPSLATE_URANIUM_ORE = register("deepslate_uranium_ore",
		p -> new DropExperienceBlock(UniformInt.of(1, 3), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(4.5F, 3.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> 3));
	public static final Block URANIUM_BLOCK = register("uranium_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(BlockSoundSets.METAL).lightLevel(s -> 6));

	// Plütonyum: sadece derin kayrakta, elmas kazma ister, bozunma ısısıyla kızıl parlar.
	public static final Block DEEPSLATE_PLUTONIUM_ORE = register("deepslate_plutonium_ore",
		p -> new DropExperienceBlock(UniformInt.of(3, 7), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(5.5F, 3.0F).sound(BlockSoundSets.DEEPSLATE).lightLevel(s -> 5));
	public static final Block PLUTONIUM_BLOCK = register("plutonium_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(6.0F, 6.0F).sound(BlockSoundSets.METAL).lightLevel(s -> 10));

	public static final Block LEAD_ORE = register("lead_ore",
		p -> new DropExperienceBlock(UniformInt.of(0, 1), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(3.0F, 3.0F));
	public static final Block DEEPSLATE_LEAD_ORE = register("deepslate_lead_ore",
		p -> new DropExperienceBlock(UniformInt.of(0, 1), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(4.5F, 3.0F).sound(BlockSoundSets.DEEPSLATE));
	public static final Block LEAD_BLOCK = register("lead_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(5.0F, 9.0F).sound(BlockSoundSets.METAL));

	public static final Block RTG = register("rtg", RtgBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(5.0F, 12.0F).sound(BlockSoundSets.METAL)
			.lightLevel(s -> s.getValue(RtgBlock.ACTIVE) ? 9 : 0));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Isotopia.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	public static void init() {}

	private ModBlocks() {}
}
