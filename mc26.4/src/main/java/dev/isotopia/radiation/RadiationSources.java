package dev.isotopia.radiation;

import dev.isotopia.Isotopia;
import dev.isotopia.block.RtgBlock;
import dev.isotopia.registry.ModAttachments;
import dev.isotopia.registry.ModBlocks;
import dev.isotopia.registry.ModComponents;
import dev.isotopia.registry.ModItems;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Radyasyon kaynakları ve zırhlama modeli.
 * <p>
 * Birimler: kaynak şiddeti = 1 blok mesafede mSv/s. Mesafe ile ters-kare kanunu uygulanır,
 * kaynak ile oyuncu arasındaki bloklar DDA voxel yürütmesiyle sayılır ve her biri ışını zayıflatır.
 * <p>
 * Performans: her chunk section kendi radyoaktif blok listesini tutar (SourceTracking mixin'i).
 * Tarama 17³ blok okumak yerine yalnızca gerçek kaynakları gezer; kaynaksız section'lar null
 * liste ile anında atlanır. Işın yürütmede bloklar Level yerine önbelleklenmiş chunk'tan okunur.
 */
public final class RadiationSources {
	public static final int SCAN_RADIUS = 8;
	/** Bu katkının (mSv/s) altındaki kaynaklar için ışın yürütülmez. */
	private static final double MIN_CONTRIBUTION = 1.0E-6;
	/** Kurşun kadar olmasa da yoğun bloklar (obsidyen, demir bloğu...). */
	public static final TagKey<Block> HEAVY_SHIELDING = TagKey.create(Registries.BLOCK, Isotopia.id("heavy_shielding"));

	private static final Reference2FloatOpenHashMap<Block> BLOCKS = new Reference2FloatOpenHashMap<>();
	private static final Reference2FloatOpenHashMap<Item> ITEMS = new Reference2FloatOpenHashMap<>();
	private static final float RTG_ACTIVE = 1.2F; // kurşun gövde çoğunu tutar ama tamamını değil
	/** Yakıtlı RTG item'ı: kurşun gövde çoğunu tutar. */
	private static final float RTG_ITEM_FUELED = 0.15F;

	static {
		BLOCKS.defaultReturnValue(0.0F);
		BLOCKS.put(ModBlocks.URANIUM_ORE, 0.35F);
		BLOCKS.put(ModBlocks.DEEPSLATE_URANIUM_ORE, 0.35F);
		BLOCKS.put(ModBlocks.URANIUM_BLOCK, 5.0F);
		BLOCKS.put(ModBlocks.DEEPSLATE_PLUTONIUM_ORE, 0.9F);
		BLOCKS.put(ModBlocks.PLUTONIUM_BLOCK, 12.0F);
		BLOCKS.put(ModBlocks.RTG, RTG_ACTIVE);

		ITEMS.defaultReturnValue(0.0F);
		ITEMS.put(ModItems.URANIUM_ORE, 0.02F);
		ITEMS.put(ModItems.DEEPSLATE_URANIUM_ORE, 0.02F);
		ITEMS.put(ModItems.RAW_URANIUM, 0.03F);
		ITEMS.put(ModItems.URANIUM_INGOT, 0.05F);
		ITEMS.put(ModItems.URANIUM_BLOCK, 0.45F);
		ITEMS.put(ModItems.DEEPSLATE_PLUTONIUM_ORE, 0.05F);
		ITEMS.put(ModItems.RAW_PLUTONIUM, 0.08F);
		ITEMS.put(ModItems.PLUTONIUM_INGOT, 0.12F);
		ITEMS.put(ModItems.PLUTONIUM_BLOCK, 1.1F);
	}

	/** Mod başlatılırken: kaynak bloklarını işaretle (section izleme bu bayrağı okur). */
	public static void init() {
		for (Block block : BLOCKS.keySet()) ((SourceTracking.Block) block).isotopia$setSource(true);
	}

	/** Bloğun 1 m'deki doz hızı (mSv/s), radyoaktif değilse 0. */
	public static float blockStrength(BlockState state) {
		float s = BLOCKS.getFloat(state.getBlock());
		if (s != 0.0F && state.getBlock() == ModBlocks.RTG && !state.getValue(RtgBlock.ACTIVE)) return 0.0F;
		return s;
	}

	public static float itemStrength(ItemStack stack) {
		if (stack.isEmpty()) return 0.0F;
		float per = ITEMS.getFloat(stack.getItem());
		if (per == 0.0F && stack.getItem() == ModItems.RTG && stack.getOrDefault(ModComponents.RTG_FUEL, 0) > 0) per = RTG_ITEM_FUELED;
		return per * stack.getCount();
	}

	/** Çevredeki radyoaktif blokların oyuncunun gövdesindeki toplam doz hızı. */
	public static double fromBlocks(ServerLevel level, ServerPlayer player) {
		Vec3 target = player.position().add(0.0, player.getBbHeight() * 0.6, 0.0);
		int cx = Mth.floor(target.x), cy = Mth.floor(target.y), cz = Mth.floor(target.z);
		int r = SCAN_RADIUS;
		int minX = cx - r, maxX = cx + r, minZ = cz - r, maxZ = cz + r;
		int minY = Math.max(cy - r, level.getMinY()), maxY = Math.min(cy + r, level.getMaxY());
		if (minY > maxY) return 0.0;
		double maxD2 = (r + 0.5) * (r + 0.5);

		BlockPos feet = player.blockPosition();
		BlockCache cache = null;
		double total = 0.0;

		for (int scx = SectionPos.blockToSectionCoord(minX); scx <= SectionPos.blockToSectionCoord(maxX); scx++) {
			for (int scz = SectionPos.blockToSectionCoord(minZ); scz <= SectionPos.blockToSectionCoord(maxZ); scz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(scx, scz);
				if (chunk == null) continue;
				LevelChunkSection[] sections = chunk.getSections();
				for (int scy = SectionPos.blockToSectionCoord(minY); scy <= SectionPos.blockToSectionCoord(maxY); scy++) {
					int idx = level.getSectionIndexFromSectionY(scy);
					if (idx < 0 || idx >= sections.length) continue;
					// Section başına izlenen kaynak listesi (bkz. LevelChunkSectionMixin):
					// kaynaksız section'lar null => sıfır maliyet; kaynaklı olanlarda sadece kaynaklar gezilir.
					ShortArrayList list = ((SourceTracking) sections[idx]).isotopia$sources();
					if (list == null) continue;
					LevelChunkSection section = sections[idx];
					int bx = scx << 4, by = scy << 4, bz = scz << 4;
					short[] packed = list.elements();
					for (int i = 0, n = list.size(); i < n; i++) {
						int p = packed[i];
						int wx = bx + (p & 15), wz = bz + ((p >> 4) & 15), wy = by + ((p >> 8) & 15);
						if (wx < minX || wx > maxX || wy < minY || wy > maxY || wz < minZ || wz > maxZ) continue;

						float strength = blockStrength(section.getBlockState(p & 15, (p >> 8) & 15, (p >> 4) & 15));
						if (strength <= 0.0F) continue;
						double dx = wx + 0.5 - target.x, dy = wy + 0.5 - target.y, dz = wz + 0.5 - target.z;
						double d2 = dx * dx + dy * dy + dz * dz;
						if (d2 > maxD2) continue;
						double unshielded = strength / Math.max(d2, 1.0);
						if (unshielded < MIN_CONTRIBUTION) continue;
						if (cache == null) cache = new BlockCache(level);
						total += unshielded * attenuation(cache, wx, wy, wz, target, feet);
					}
				}
			}
		}
		return total;
	}

	/** Testler ve dış çağıranlar için. */
	public static double attenuation(ServerLevel level, BlockPos source, Vec3 to, ServerPlayer player) {
		return attenuation(new BlockCache(level), source.getX(), source.getY(), source.getZ(), to, player.blockPosition());
	}

	/**
	 * Kaynak voxel'inden hedefe Amanatides-Woo DDA: aradaki her voxel tam bir kez ziyaret edilir.
	 * Kurşun ~%96, ağır bloklar ~%80, tam opak bloklar ~%45, su ~%30 keser.
	 */
	private static double attenuation(BlockCache cache, int sx, int sy, int sz, Vec3 to, BlockPos feet) {
		double ox = sx + 0.5, oy = sy + 0.5, oz = sz + 0.5;
		double dx = to.x - ox, dy = to.y - oy, dz = to.z - oz;
		int ex = Mth.floor(to.x), ey = Mth.floor(to.y), ez = Mth.floor(to.z);
		int fx = feet.getX(), fy = feet.getY(), fz = feet.getZ();

		int x = sx, y = sy, z = sz;
		int stepX = dx > 0 ? 1 : -1, stepY = dy > 0 ? 1 : -1, stepZ = dz > 0 ? 1 : -1;
		double tDeltaX = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dx);
		double tDeltaY = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dy);
		double tDeltaZ = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dz);
		// Merkezden başlandığı için ilk sınıra uzaklık yarım hücre.
		double tMaxX = tDeltaX * 0.5, tMaxY = tDeltaY * 0.5, tMaxZ = tDeltaZ * 0.5;

		double factor = 1.0;
		for (int guard = 0; guard < 64; guard++) {
			// Bir sonraki hücre sınırı t>1 ise ışın hedef noktaya bu hücrede ulaşıyor: bitti.
			if (tMaxX < tMaxY && tMaxX < tMaxZ) {
				if (tMaxX > 1.0) break;
				x += stepX;
				tMaxX += tDeltaX;
			} else if (tMaxY < tMaxZ) {
				if (tMaxY > 1.0) break;
				y += stepY;
				tMaxY += tDeltaY;
			} else {
				if (tMaxZ > 1.0) break;
				z += stepZ;
				tMaxZ += tDeltaZ;
			}
			if (x == ex && y == ey && z == ez) break;
			if (x == fx && z == fz && (y == fy || y == fy + 1)) continue; // oyuncunun kendi hücreleri

			BlockState state = cache.get(x, y, z);
			if (state.isAir()) continue;
			if (state.getBlock() == ModBlocks.LEAD_BLOCK) {
				factor *= 0.04;
			} else if (state.is(HEAVY_SHIELDING)) {
				factor *= 0.2;
			} else if (state.canOcclude()) {
				factor *= 0.55;
			} else if (state.getFluidState().is(FluidTags.WATER)) {
				factor *= 0.7;
			}
			if (factor < 1.0E-4) return 0.0;
		}
		return factor;
	}

	/** Envanterde taşınan radyoaktif malzemeler. */
	public static double fromInventory(ServerPlayer player) {
		Inventory inv = player.getInventory();
		double total = 0.0;
		for (int i = 0, n = inv.getContainerSize(); i < n; i++) {
			ItemStack stack = inv.getItem(i);
			if (!stack.isEmpty()) total += itemStrength(stack);
		}
		return total;
	}

	public static double fromContamination(ServerLevel level, ServerPlayer player) {
		BlockPos pos = player.blockPosition();
		LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
		return chunk == null ? 0.0 : chunk.getAttachedOrElse(ModAttachments.CONTAMINATION, 0.0F);
	}

	/** Kurşun zırhın geçirdiği oran: tam set %15 geçirir. */
	public static double armorTransmission(ServerPlayer player) {
		double blocked = 0.0;
		if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LEAD_HELMET)) blocked += 0.15;
		if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LEAD_CHESTPLATE)) blocked += 0.35;
		if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LEAD_LEGGINGS)) blocked += 0.25;
		if (player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LEAD_BOOTS)) blocked += 0.10;
		return 1.0 - blocked;
	}

	/** Oyuncunun anlık toplam doz hızı, mSv/s. */
	public static double totalRate(ServerLevel level, ServerPlayer player) {
		double raw = fromBlocks(level, player) + fromInventory(player) + fromContamination(level, player);
		return raw * armorTransmission(player);
	}

	/** Tek çağrı boyunca son chunk'ı önbellekler; ışınlar genelde aynı chunk içinde kalır. */
	private static final class BlockCache {
		private static final BlockState AIR = Blocks.AIR.defaultBlockState();
		private final ServerLevel level;
		private long lastKey = Long.MIN_VALUE;
		private @Nullable LevelChunkSection[] sections;

		BlockCache(ServerLevel level) {
			this.level = level;
		}

		BlockState get(int x, int y, int z) {
			int cx = x >> 4, cz = z >> 4;
			long key = ((long) cx << 32) | (cz & 0xFFFFFFFFL);
			if (key != lastKey) {
				lastKey = key;
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				sections = chunk == null ? null : chunk.getSections();
			}
			if (sections == null) return AIR;
			int idx = level.getSectionIndex(y);
			if (idx < 0 || idx >= sections.length) return AIR;
			LevelChunkSection s = sections[idx];
			return s.hasOnlyAir() ? AIR : s.getBlockState(x & 15, y & 15, z & 15);
		}
	}

	private RadiationSources() {}
}
