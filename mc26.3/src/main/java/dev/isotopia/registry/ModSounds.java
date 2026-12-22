package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent GEIGER_CLICK = register("item.geiger_counter.click");
	public static final SoundEvent RTG_FUEL = register("block.rtg.fuel");

	private static SoundEvent register(String name) {
		var id = Isotopia.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {}

	private ModSounds() {}
}
