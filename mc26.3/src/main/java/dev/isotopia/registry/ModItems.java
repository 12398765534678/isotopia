package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import dev.isotopia.item.GeigerCounterItem;
import dev.isotopia.item.HandbookItem;
import dev.isotopia.item.PrussianBlueItem;
import dev.isotopia.item.RadioactiveItem;
import dev.isotopia.item.RtgBlockItem;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;

public final class ModItems {
	public static final TagKey<Item> REPAIRS_LEAD_ARMOR = TagKey.create(Registries.ITEM, Isotopia.id("repairs_lead_armor"));
	public static final ResourceKey<EquipmentAsset> LEAD_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Isotopia.id("lead"));

	// Kurşun yumuşak bir metal: demirden biraz zayıf zırh (toplam 12, demir 15), ama ağır (geri tepme direnci)
	// ve radyasyonu keser (koruma RadiationSources.armorTransmission'da).
	public static final ArmorMaterial LEAD_MATERIAL = new ArmorMaterial(
		15,
		Map.of(ArmorType.BOOTS, 1, ArmorType.LEGGINGS, 4, ArmorType.CHESTPLATE, 5, ArmorType.HELMET, 2, ArmorType.BODY, 4),
		6, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.1F, REPAIRS_LEAD_ARMOR, LEAD_ASSET);

	// Blok item'ları
	public static final Item URANIUM_ORE = block(ModBlocks.URANIUM_ORE, new Item.Properties());
	public static final Item DEEPSLATE_URANIUM_ORE = block(ModBlocks.DEEPSLATE_URANIUM_ORE, new Item.Properties());
	public static final Item URANIUM_BLOCK = block(ModBlocks.URANIUM_BLOCK, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item DEEPSLATE_PLUTONIUM_ORE = block(ModBlocks.DEEPSLATE_PLUTONIUM_ORE, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item PLUTONIUM_BLOCK = block(ModBlocks.PLUTONIUM_BLOCK, new Item.Properties().rarity(Rarity.EPIC));
	public static final Item LEAD_ORE = block(ModBlocks.LEAD_ORE, new Item.Properties());
	public static final Item DEEPSLATE_LEAD_ORE = block(ModBlocks.DEEPSLATE_LEAD_ORE, new Item.Properties());
	public static final Item LEAD_BLOCK = block(ModBlocks.LEAD_BLOCK, new Item.Properties());
	public static final Item RTG = register("rtg", p -> new RtgBlockItem(ModBlocks.RTG, p),
		new Item.Properties().rarity(Rarity.RARE).useBlockDescriptionPrefix());

	// Malzemeler
	public static final Item RAW_URANIUM = register("raw_uranium", RadioactiveItem::new, new Item.Properties());
	public static final Item URANIUM_INGOT = register("uranium_ingot", RadioactiveItem::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item RAW_PLUTONIUM = register("raw_plutonium", RadioactiveItem::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item PLUTONIUM_INGOT = register("plutonium_ingot", RadioactiveItem::new, new Item.Properties().rarity(Rarity.RARE));
	public static final Item RAW_LEAD = register("raw_lead", Item::new, new Item.Properties());
	public static final Item LEAD_INGOT = register("lead_ingot", Item::new, new Item.Properties());

	// Aletler
	public static final Item HANDBOOK = register("handbook", HandbookItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item GEIGER_COUNTER = register("geiger_counter", GeigerCounterItem::new, new Item.Properties().stacksTo(1));
	public static final Item PRUSSIAN_BLUE = register("prussian_blue", PrussianBlueItem::new, new Item.Properties().stacksTo(16));

	// Kurşun zırh
	public static final Item LEAD_HELMET = register("lead_helmet", Item::new, new Item.Properties().humanoidArmor(LEAD_MATERIAL, ArmorType.HELMET));
	public static final Item LEAD_CHESTPLATE = register("lead_chestplate", Item::new, new Item.Properties().humanoidArmor(LEAD_MATERIAL, ArmorType.CHESTPLATE));
	public static final Item LEAD_LEGGINGS = register("lead_leggings", Item::new, new Item.Properties().humanoidArmor(LEAD_MATERIAL, ArmorType.LEGGINGS));
	public static final Item LEAD_BOOTS = register("lead_boots", Item::new, new Item.Properties().humanoidArmor(LEAD_MATERIAL, ArmorType.BOOTS));

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Isotopia.id(name));
		Item item = factory.apply(props.setId(key));
		// Vanilla Items.registerItem gibi: blok -> item eşlemesi (asItem, pick-block) için şart.
		if (item instanceof BlockItem blockItem) blockItem.registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static Item block(Block block, Item.Properties props) {
		return register(BuiltInRegistries.BLOCK.getKey(block).getPath(), p -> new BlockItem(block, p), props.useBlockDescriptionPrefix());
	}

	public static void init() {}

	private ModItems() {}
}
