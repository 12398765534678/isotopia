package dev.isotopia.test;

import dev.isotopia.block.RtgBlock;
import dev.isotopia.block.RtgBlockEntity;
import dev.isotopia.radiation.RadiationSources;
import dev.isotopia.radiation.RadiationState;
import dev.isotopia.radiation.RadiationTicker;
import dev.isotopia.registry.ModAttachments;
import dev.isotopia.registry.ModBlocks;
import dev.isotopia.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class RadiationGameTests {
	private static ServerPlayer playerAt(GameTestHelper h, BlockPos rel) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		Vec3 v = Vec3.atBottomCenterOf(h.absolutePos(rel));
		p.teleportTo(v.x, v.y, v.z);
		p.getInventory().clearContent();
		return p;
	}

	private static void check(GameTestHelper h, boolean ok, String msg) {
		if (!ok) h.fail(msg);
	}

	/** Mesafe iki katına çıkınca doz hızı ~1/4'e düşmeli. */
	@GameTest(maxTicks = 40)
	public void inverseSquare(GameTestHelper h) {
		h.setBlock(new BlockPos(1, 2, 1), ModBlocks.URANIUM_BLOCK);
		ServerPlayer near = playerAt(h, new BlockPos(1, 1, 3));
		ServerPlayer far = playerAt(h, new BlockPos(1, 1, 5));
		double rNear = RadiationSources.fromBlocks(h.getLevel(), near);
		double rFar = RadiationSources.fromBlocks(h.getLevel(), far);
		h.getLevel().getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal(
			"[isotopia-test] near=" + rNear + " far=" + rFar));
		check(h, rNear > 0.5, "near rate too low: " + rNear);
		double ratio = rNear / rFar;
		check(h, ratio > 2.5 && ratio < 6.0, "inverse-square ratio off: " + ratio);
		h.succeed();
	}

	/** Araya konan kurşun blok ışının %90+'ını kesmeli; taş daha az kesmeli. */
	@GameTest(maxTicks = 40)
	public void leadShielding(GameTestHelper h) {
		h.setBlock(new BlockPos(1, 2, 1), ModBlocks.URANIUM_BLOCK);
		ServerPlayer p = playerAt(h, new BlockPos(1, 1, 4));
		double open = RadiationSources.fromBlocks(h.getLevel(), p);
		h.setBlock(new BlockPos(1, 2, 2), Blocks.STONE);
		double stone = RadiationSources.fromBlocks(h.getLevel(), p);
		h.setBlock(new BlockPos(1, 2, 2), ModBlocks.LEAD_BLOCK);
		double lead = RadiationSources.fromBlocks(h.getLevel(), p);
		h.getLevel().getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal(
			"[isotopia-test] open=" + open + " stone=" + stone + " lead=" + lead));
		check(h, stone < open * 0.7 && stone > open * 0.3, "stone attenuation off: " + stone / open);
		check(h, lead < open * 0.1, "lead attenuation too weak: " + lead / open);
		h.succeed();
	}

	/** Tam kurşun zırh envanterdeki uranyumun %85'ini kesmeli. */
	@GameTest(maxTicks = 40)
	public void leadArmorAndInventory(GameTestHelper h) {
		ServerPlayer p = playerAt(h, new BlockPos(1, 1, 1));
		p.getInventory().add(new ItemStack(ModItems.URANIUM_INGOT, 64));
		double bare = RadiationSources.totalRate(h.getLevel(), p);
		check(h, Math.abs(bare - 64 * 0.05) < 1e-3, "inventory rate wrong: " + bare);
		p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.LEAD_HELMET));
		p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.LEAD_CHESTPLATE));
		p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.LEAD_LEGGINGS));
		p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.LEAD_BOOTS));
		double armored = RadiationSources.totalRate(h.getLevel(), p);
		check(h, Math.abs(armored - bare * 0.15) < 1e-3, "armor transmission wrong: " + armored / bare);

		RadiationTicker.update(p);
		RadiationState s = p.getAttached(ModAttachments.RADIATION);
		check(h, s != null && Math.abs(s.rate() - armored) < 1e-6, "attachment rate not stored");
		h.succeed();
	}

	/** RTG yakıt alınca aktif olmalı ve bitişik fırını yakıtsız yakmalı. */
	@GameTest(maxTicks = 60)
	public void rtgHeatsFurnace(GameTestHelper h) {
		BlockPos rtgPos = new BlockPos(1, 1, 1);
		BlockPos furnacePos = new BlockPos(2, 1, 1);
		h.setBlock(rtgPos, ModBlocks.RTG);
		h.setBlock(furnacePos, Blocks.FURNACE);
		RtgBlockEntity rtg = (RtgBlockEntity) h.getBlockEntity(rtgPos, RtgBlockEntity.class);
		check(h, rtg.tryInsertFuel(new ItemStack(ModItems.URANIUM_INGOT, 1)), "fuel insert failed");
		check(h, !rtg.tryInsertFuel(new ItemStack(ModItems.RAW_URANIUM, 1)), "raw uranium must not be accepted");
		h.succeedWhen(() -> {
			h.assertBlockProperty(rtgPos, RtgBlock.ACTIVE, true);
			h.assertBlockProperty(furnacePos, AbstractFurnaceBlock.LIT, true);
			check(h, RadiationSources.blockStrength(h.getBlockState(rtgPos)) > 0, "active RTG must emit");
		});
	}

	/** Chunk kirliliği doğrudan doz hızına eklenmeli. */
	@GameTest(maxTicks = 40)
	public void chunkContamination(GameTestHelper h) {
		ServerPlayer p = playerAt(h, new BlockPos(1, 1, 1));
		var chunk = h.getLevel().getChunkAt(p.blockPosition());
		chunk.setAttached(ModAttachments.CONTAMINATION, 2.5F);
		double rate = RadiationSources.totalRate(h.getLevel(), p);
		chunk.removeAttached(ModAttachments.CONTAMINATION);
		check(h, Math.abs(rate - 2.5) < 0.05, "contamination not applied: " + rate);
		h.succeed();
	}

	/** Section kaynak listesi: koyma/kaldırma/yeniden sayımda doğru kalmalı. */
	@GameTest(maxTicks = 40)
	public void sectionSourceTracking(GameTestHelper h) {
		BlockPos rel = new BlockPos(1, 1, 1);
		BlockPos abs = h.absolutePos(rel);
		var level = h.getLevel();
		var section = level.getChunkAt(abs).getSection(level.getSectionIndex(abs.getY()));
		var tracking = (dev.isotopia.radiation.SourceTracking) section;
		int before = tracking.isotopia$sources() == null ? 0 : tracking.isotopia$sources().size();

		h.setBlock(rel, ModBlocks.URANIUM_ORE);
		h.setBlock(rel.east(), ModBlocks.RTG);
		check(h, tracking.isotopia$sources() != null && tracking.isotopia$sources().size() == before + 2, "add not tracked");
		h.setBlock(rel.east(), Blocks.STONE);
		check(h, tracking.isotopia$sources().size() == before + 1, "remove not tracked");
		section.recalcBlockCounts();
		check(h, tracking.isotopia$sources().size() == before + 1, "recalc mismatch");
		var copy = (dev.isotopia.radiation.SourceTracking) section.copy();
		check(h, copy.isotopia$sources() != null && copy.isotopia$sources().size() == before + 1, "copy mismatch");
		h.setBlock(rel, Blocks.AIR);
		int after = tracking.isotopia$sources() == null ? 0 : tracking.isotopia$sources().size();
		check(h, after == before, "final remove not tracked");
		h.succeed();
	}

	/** Plütonyum külçesi RTG'ye 3 gün yakıt verir. */
	@GameTest(maxTicks = 40)
	public void rtgPlutoniumFuel(GameTestHelper h) {
		BlockPos rtgPos = new BlockPos(1, 1, 1);
		h.setBlock(rtgPos, ModBlocks.RTG);
		RtgBlockEntity rtg = (RtgBlockEntity) h.getBlockEntity(rtgPos, RtgBlockEntity.class);
		check(h, rtg.tryInsertFuel(new ItemStack(ModItems.PLUTONIUM_INGOT)), "plutonium rejected");
		check(h, rtg.fuel() == RtgBlockEntity.PLUTONIUM_FUEL, "wrong plutonium fuel: " + rtg.fuel());
		check(h, rtg.tryInsertFuel(new ItemStack(ModItems.PLUTONIUM_INGOT)), "2nd plutonium rejected");
		check(h, !rtg.tryInsertFuel(new ItemStack(ModItems.PLUTONIUM_INGOT)), "capacity not enforced (9 days > 8)");
		check(h, rtg.tryInsertFuel(new ItemStack(ModItems.URANIUM_INGOT)), "uranium should fit up to 7 days");
		h.succeed();
	}

	/** Kırılan RTG'nin yakıtı item bileşenine geçer, yeniden koyunca geri gelir. */
	@GameTest(maxTicks = 40)
	public void rtgKeepsFuelInItem(GameTestHelper h) {
		BlockPos a = new BlockPos(1, 1, 1), b = new BlockPos(3, 1, 1);
		h.setBlock(a, ModBlocks.RTG);
		RtgBlockEntity rtg = (RtgBlockEntity) h.getBlockEntity(a, RtgBlockEntity.class);
		rtg.tryInsertFuel(new ItemStack(ModItems.PLUTONIUM_INGOT));
		Integer stored = rtg.collectComponents().get(dev.isotopia.registry.ModComponents.RTG_FUEL);
		check(h, stored != null && stored == RtgBlockEntity.PLUTONIUM_FUEL, "fuel not exported: " + stored);

		ItemStack item = new ItemStack(ModItems.RTG);
		item.applyComponents(rtg.collectComponents());
		check(h, RadiationSources.itemStrength(item) > 0, "fueled RTG item should be radioactive");
		h.setBlock(b, ModBlocks.RTG);
		RtgBlockEntity placed = (RtgBlockEntity) h.getBlockEntity(b, RtgBlockEntity.class);
		placed.applyComponentsFromItemStack(item);
		check(h, placed.fuel() == RtgBlockEntity.PLUTONIUM_FUEL, "fuel not restored: " + placed.fuel());
		check(h, RadiationSources.itemStrength(new ItemStack(ModItems.RTG)) == 0, "empty RTG item must not emit");
		h.succeed();
	}

	/**
	 * Gerçek maden üretimi: uzak bir chunk'ı taş/kayrakla doldur, placed feature'ları gerçek yerleştirme
	 * kurallarıyla (count, in_square, height_range, biome filtresi) 32 chunk eşdeğeri çalıştır, cevherleri say.
	 * Biome filtresi geçiyorsa BiomeModifications da biyoma uygulanmış demektir.
	 */
	@GameTest(maxTicks = 100)
	public void oreGeneration(GameTestHelper h) {
		var level = h.getLevel();
		BlockPos base = h.absolutePos(BlockPos.ZERO);
		int cx = (base.getX() >> 4) + 64, cz = (base.getZ() >> 4) + 64; // testlerden uzak
		int x0 = cx << 4, z0 = cz << 4;
		int minY = level.getMinY();
		var stone = Blocks.STONE.defaultBlockState();
		var deep = Blocks.DEEPSLATE.defaultBlockState();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int y = minY; y <= 70; y++)
			for (int x = 0; x < 16; x++)
				for (int z = 0; z < 16; z++)
					level.setBlock(m.set(x0 + x, y, z0 + z), y < 0 ? deep : stone, 2 | 16);

		var placed = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE);
		var gen = level.getChunkSource().getGenerator();
		var random = net.minecraft.util.RandomSource.create(1945);
		BlockPos origin = new BlockPos(x0, 0, z0);

		// 1) BiomeModifications: biyomun üretim ayarlarında feature'larımız olmalı.
		var biome = level.getBiome(origin).value();
		var keys = new java.util.ArrayList<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature>>();
		keys.add(dev.isotopia.registry.ModWorldgen.ORE_URANIUM);
		keys.add(dev.isotopia.registry.ModWorldgen.ORE_PLUTONIUM);
		keys.add(dev.isotopia.registry.ModWorldgen.ORE_LEAD);
		var features = new java.util.ArrayList<net.minecraft.world.level.levelgen.placement.PlacedFeature>();
		for (var key : keys) {
			var feature = placed.getValue(key);
			check(h, feature != null, "placed feature missing: " + key);
			check(h, biome.getGenerationSettings().hasFeature(feature), "biome modification not applied: " + key);
			// 2) Biyom filtresi sadece chunk üretiminde çalışır; geri kalan kuralları aynen uygula.
			features.add(new net.minecraft.world.level.levelgen.placement.PlacedFeature(feature.feature(),
				feature.placement().stream().filter(pm -> !(pm instanceof net.minecraft.world.level.levelgen.placement.BiomeFilter)).toList()));
		}
		for (int i = 0; i < 32; i++) {
			for (var f : features) f.place(level, gen, random, origin);
		}

		int u = 0, du = 0, pu = 0, lead = 0, puAboveLimit = 0;
		int[] hist = new int[10];
		for (int y = minY; y <= 70; y++)
			for (int x = 0; x < 16; x++)
				for (int z = 0; z < 16; z++) {
					var st = level.getBlockState(m.set(x0 + x, y, z0 + z));
					if (st.is(ModBlocks.URANIUM_ORE) || st.is(ModBlocks.DEEPSLATE_URANIUM_ORE)) hist[Math.min(9, Math.max(0, (y - minY) / 16))]++;
					if (st.is(ModBlocks.URANIUM_ORE)) u++;
					else if (st.is(ModBlocks.DEEPSLATE_URANIUM_ORE)) du++;
					else if (st.is(ModBlocks.DEEPSLATE_PLUTONIUM_ORE)) { pu++; if (y > -24 + 3) puAboveLimit++; }
					else if (st.is(ModBlocks.LEAD_ORE) || st.is(ModBlocks.DEEPSLATE_LEAD_ORE)) lead++;
				}
		level.getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal(String.format(
			"[isotopia-test] 32 chunks -> uranium %d (+%d deepslate), plutonium %d, lead %d | minY=%d uraniumByY16=%s",
			u, du, pu, lead, minY, java.util.Arrays.toString(hist))));
		check(h, u + du > 20, "too little uranium: " + (u + du));
		check(h, pu > 3, "too little plutonium: " + pu);
		check(h, du > u, "uranium should peak in deepslate (around Y -20): stone=" + u + " deepslate=" + du);
		check(h, pu < u + du, "plutonium should be rarer than uranium");
		check(h, puAboveLimit == 0, "plutonium generated above Y -21");
		check(h, lead > u + du, "lead should be more common than uranium");
		h.succeed();
	}

	/** Düşük maruziyette (onarım eşiğinin hemen üstü) bir saatlik birikim kaybolmamalı. */
	@GameTest(maxTicks = 20)
	public void doseAccumulationIsPrecise(GameTestHelper h) {
		double dose = 0, rate = 0.0213; // mSv/s
		for (int s = 0; s < 3600; s++) dose = RadiationTicker.nextDose(dose, rate);
		double expected = rate * 3600 / 1000.0;
		check(h, Math.abs(dose - expected) / expected < 1.0E-4, "dose drift: " + dose + " vs " + expected);
		// Onarım: düşük hızda doz sıfıra iner, negatife düşmez.
		double d = 0.001;
		for (int s = 0; s < 100; s++) d = RadiationTicker.nextDose(d, 0.0);
		check(h, d == 0.0, "repair must stop at 0: " + d);
		h.succeed();
	}

	/** RTG chunk yüklü değilken geçen süre kadar bozunur; ilk tick'te (bilinmeyen geçmiş) hiçbir şey düşmez. */
	@GameTest(maxTicks = 20)
	public void rtgDecaysWhileUnloaded(GameTestHelper h) {
		BlockPos pos = new BlockPos(1, 1, 1);
		h.setBlock(pos, ModBlocks.RTG);
		RtgBlockEntity rtg = (RtgBlockEntity) h.getBlockEntity(pos, RtgBlockEntity.class);
		rtg.tryInsertFuel(new ItemStack(ModItems.URANIUM_INGOT));
		int start = rtg.fuel();
		rtg.catchUpDecay(1_000_000L);
		rtg.catchUpDecay(1_000_001L); // normal ardışık tick: ek düşüş yok
		check(h, rtg.fuel() == start, "consecutive ticks must not decay extra: " + rtg.fuel());
		rtg.catchUpDecay(1_005_001L); // 5000 tick yüklü değildi
		check(h, rtg.fuel() == start - 4999, "unloaded decay wrong: " + rtg.fuel());
		rtg.catchUpDecay(1_005_001L + 10L * RtgBlockEntity.MAX_FUEL);
		check(h, rtg.fuel() == 0, "fuel must floor at 0: " + rtg.fuel());
		h.succeed();
	}

	/** Denge: kurşun zırh demirden zayıf (radyasyon koruması ayrı); el kitabı da bunu söylüyor. */
	@GameTest(maxTicks = 20)
	public void leadArmorIsWeakerThanIron(GameTestHelper h) {
		int lead = ModItems.LEAD_MATERIAL.defense().entrySet().stream()
			.filter(e -> e.getKey() != net.minecraft.world.item.equipment.ArmorType.BODY).mapToInt(java.util.Map.Entry::getValue).sum();
		int iron = net.minecraft.world.item.equipment.ArmorMaterials.IRON.defense().entrySet().stream()
			.filter(e -> e.getKey() != net.minecraft.world.item.equipment.ArmorType.BODY).mapToInt(java.util.Map.Entry::getValue).sum();
		check(h, lead < iron, "lead " + lead + " must be < iron " + iron);
		check(h, ModItems.LEAD_MATERIAL.toughness() <= net.minecraft.world.item.equipment.ArmorMaterials.IRON.toughness(), "lead toughness");
		h.succeed();
	}
}
