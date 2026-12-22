package dev.isotopia.radiation;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import org.jspecify.annotations.Nullable;

/**
 * Chunk section başına radyoaktif blok listesi (vanilla'nın tickingBlockCount'u gibi, ama konum listesi).
 * Mixin ile {@code LevelChunkSection}'a eklenir; blok değiştikçe O(1) güncellenir.
 * Paket konum: {@code (y << 8) | (z << 4) | x}.
 */
public interface SourceTracking {
	/** Kaynak yoksa null (bellek: kaynaksız section'lar hiçbir şey taşımaz). */
	@Nullable ShortArrayList isotopia$sources();

	/** Blok başına bayrak: setBlockState sıcak yolunda hash araması yerine tek alan okuması. */
	interface Block {
		boolean isotopia$isSource();

		void isotopia$setSource(boolean value);
	}

	static boolean isSource(net.minecraft.world.level.block.state.BlockState state) {
		return ((Block) state.getBlock()).isotopia$isSource();
	}
}
