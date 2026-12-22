package dev.isotopia.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isotopia.radiation.SourceTracking;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements SourceTracking {
	@Shadow
	@Final
	private PalettedContainer<BlockState> states;

	@Unique
	private @Nullable ShortArrayList isotopia$sources;

	@Override
	public @Nullable ShortArrayList isotopia$sources() {
		return isotopia$sources;
	}

	/**
	 * Sıcak yol (oyundaki her blok değişimi): MixinExtras @ModifyReturnValue + @Local ile CallbackInfo
	 * nesnesi oluşmaz; çoğu çağrıda iş iki alan okuması ve bir karşılaştırmadan ibarettir.
	 */
	@ModifyReturnValue(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
		at = @At("RETURN"))
	private BlockState isotopia$track(BlockState previous,
			@Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y,
			@Local(argsOnly = true, ordinal = 2) int z, @Local(argsOnly = true) BlockState state) {
		boolean was = SourceTracking.isSource(previous);
		boolean now = SourceTracking.isSource(state);
		if (was == now) return previous;
		short packed = (short) ((y << 8) | (z << 4) | x);
		if (now) {
			if (isotopia$sources == null) isotopia$sources = new ShortArrayList(4);
			isotopia$sources.add(packed);
		} else if (isotopia$sources != null) {
			isotopia$sources.rem(packed);
			if (isotopia$sources.isEmpty()) isotopia$sources = null;
		}
		return previous;
	}

	/** Diskten/ağdan yüklemede bir kez: palet izin veriyorsa 4096 bloğu tara ve listeyi kur. */
	@Inject(method = "recalcBlockCounts", at = @At("TAIL"))
	private void isotopia$rebuild(CallbackInfo ci) {
		isotopia$sources = null;
		if (!states.maybeHas(SourceTracking::isSource)) return;
		for (int i = 0; i < 4096; i++) {
			int x = i & 15, z = (i >> 4) & 15, y = i >> 8;
			if (SourceTracking.isSource(states.get(x, y, z))) {
				if (isotopia$sources == null) isotopia$sources = new ShortArrayList(4);
				isotopia$sources.add((short) i);
			}
		}
	}

	/** copy() sayaçları kopyalar ama recalcBlockCounts çağırmaz: listeyi de kopyala. */
	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunkSection;)V", at = @At("RETURN"))
	private void isotopia$copy(LevelChunkSection source, CallbackInfo ci) {
		ShortArrayList src = ((SourceTracking) source).isotopia$sources();
		isotopia$sources = src == null ? null : new ShortArrayList(src);
	}
}
