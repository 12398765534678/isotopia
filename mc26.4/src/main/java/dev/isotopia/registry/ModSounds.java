package dev.isotopia.registry;

import dev.isotopia.Isotopia;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	/** 26.4: istemci sesleri (SimpleSoundInstance) Holder ister. */
	public static final Holder<SoundEvent> GEIGER_CLICK = registerHolder("item.geiger_counter.click");
	public static final SoundEvent RTG_FUEL = register("block.rtg.fuel");

	private static SoundEvent register(String name) {
		var id = Isotopia.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	private static Holder<SoundEvent> registerHolder(String name) {
		var id = Isotopia.id(name);
		return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {}

	private ModSounds() {}
}
