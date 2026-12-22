package dev.isotopia.mixin;

import dev.isotopia.radiation.SourceTracking;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
public abstract class BlockMixin implements SourceTracking.Block {
	@Unique
	private boolean isotopia$source;

	@Override
	public boolean isotopia$isSource() {
		return isotopia$source;
	}

	@Override
	public void isotopia$setSource(boolean value) {
		isotopia$source = value;
	}
}
