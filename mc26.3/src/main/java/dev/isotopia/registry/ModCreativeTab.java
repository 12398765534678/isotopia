package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {
	public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Isotopia.id("main"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.isotopia"))
			.icon(() -> new ItemStack(ModItems.GEIGER_COUNTER))
			.displayItems((params, out) -> {
				out.accept(ModItems.HANDBOOK);
				out.accept(ModItems.GEIGER_COUNTER);
				out.accept(ModItems.PRUSSIAN_BLUE);
				out.accept(ModItems.URANIUM_ORE);
				out.accept(ModItems.DEEPSLATE_URANIUM_ORE);
				out.accept(ModItems.RAW_URANIUM);
				out.accept(ModItems.URANIUM_INGOT);
				out.accept(ModItems.URANIUM_BLOCK);
				out.accept(ModItems.DEEPSLATE_PLUTONIUM_ORE);
				out.accept(ModItems.RAW_PLUTONIUM);
				out.accept(ModItems.PLUTONIUM_INGOT);
				out.accept(ModItems.PLUTONIUM_BLOCK);
				out.accept(ModItems.LEAD_ORE);
				out.accept(ModItems.DEEPSLATE_LEAD_ORE);
				out.accept(ModItems.RAW_LEAD);
				out.accept(ModItems.LEAD_INGOT);
				out.accept(ModItems.LEAD_BLOCK);
				out.accept(ModItems.LEAD_HELMET);
				out.accept(ModItems.LEAD_CHESTPLATE);
				out.accept(ModItems.LEAD_LEGGINGS);
				out.accept(ModItems.LEAD_BOOTS);
				out.accept(ModItems.RTG);
			})
			.build());

	public static void init() {}

	private ModCreativeTab() {}
}
