package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;

public final class ModComponents {
	/** RTG item'ı kırıldığında içindeki yakıtı (tick) taşır. */
	public static final DataComponentType<Integer> RTG_FUEL = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
		Isotopia.id("rtg_fuel"),
		DataComponentType.<Integer>builder().persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static void init() {}

	private ModComponents() {}
}
