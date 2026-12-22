package dev.isotopia.test;

import dev.isotopia.radiation.RadiationSources;
import dev.isotopia.registry.ModBlocks;
import java.util.Locale;
import java.util.Random;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Oyuncu başına saniyelik radyasyon hesabının maliyeti (µs). */
public class RadiationBenchmark {
	private static final int WARMUP = 200, RUNS = 1000;

	@GameTest(maxTicks = 400)
	public void benchmark(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		BlockPos c = h.absolutePos(new BlockPos(1, 1, 1)).above(120);
		fill(level, c, Blocks.STONE.defaultBlockState(), 0, new Random(1));
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.teleportTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5);
		p.getInventory().clearContent();
		double stoneUs = time(level, p);
		double stoneUsHot = time(level, p, 20000, 20000);

		fill(level, c, Blocks.STONE.defaultBlockState(), 40, new Random(2));
		double mineUs = time(level, p);
		double mineUsHot = time(level, p, 20000, 20000);
		double rate = RadiationSources.fromBlocks(level, p);

		level.getServer().sendSystemMessage(Component.literal(String.format(Locale.ROOT,
			"[isotopia-bench] short warmup -> stone: %.1f us | mine: %.1f us ;; steady-state -> stone: %.2f us | mine: %.2f us (rate=%.5f)",
			stoneUs, mineUs, stoneUsHot, mineUsHot, rate)));
		h.succeed();
	}

	/** 21³ taş küp, ortasında 1x2 hava cebi, rastgele uranyum cevheri. */
	private static void fill(ServerLevel level, BlockPos c, BlockState stone, int ores, Random r) {
		for (int x = -10; x <= 10; x++)
			for (int y = -10; y <= 10; y++)
				for (int z = -10; z <= 10; z++)
					level.setBlock(c.offset(x, y, z), stone, 2 | 16);
		for (int i = 0; i < ores; i++) {
			BlockPos o = c.offset(r.nextInt(17) - 8, r.nextInt(17) - 8, r.nextInt(17) - 8);
			level.setBlock(o, ModBlocks.URANIUM_ORE.defaultBlockState(), 2 | 16);
		}
		level.setBlock(c, Blocks.AIR.defaultBlockState(), 2 | 16);
		level.setBlock(c.above(), Blocks.AIR.defaultBlockState(), 2 | 16);
	}

	private static double time(ServerLevel level, ServerPlayer p) {
		return time(level, p, WARMUP, RUNS);
	}

	private static double time(ServerLevel level, ServerPlayer p, int warmup, int runs) {
		double sink = 0;
		for (int i = 0; i < warmup; i++) sink += RadiationSources.totalRate(level, p);
		long t0 = System.nanoTime();
		for (int i = 0; i < runs; i++) sink += RadiationSources.totalRate(level, p);
		long t1 = System.nanoTime();
		if (sink == -1) System.out.println(sink);
		return (t1 - t0) / 1000.0 / runs;
	}

	/** Sıcak yol: mixin'li LevelChunkSection.setBlockState maliyeti (radyoaktif olmayan bloklar, ns/çağrı). */
	@GameTest(maxTicks = 400)
	public void setBlockStateHotPath(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		BlockPos far = h.absolutePos(BlockPos.ZERO).offset(2048, 0, 2048);
		var section = level.getChunkAt(far).getSection(level.getSectionIndex(80));
		BlockState a = Blocks.STONE.defaultBlockState(), b = Blocks.DIRT.defaultBlockState();
		BlockState ore = ModBlocks.URANIUM_ORE.defaultBlockState();
		int n = 4_000_000;
		double bestPlain = Double.MAX_VALUE, bestSrc = Double.MAX_VALUE;
		for (int round = 0; round < 7; round++) {
			long t0 = System.nanoTime();
			for (int i = 0; i < n; i++) section.setBlockState(i & 15, (i >> 4) & 15, (i >> 8) & 15, (i & 1) == 0 ? a : b, false);
			long t1 = System.nanoTime();
			for (int i = 0; i < 200_000; i++) section.setBlockState(i & 15, (i >> 4) & 15, (i >> 8) & 15, (i & 1) == 0 ? ore : a, false);
			long t2 = System.nanoTime();
			bestPlain = Math.min(bestPlain, (t1 - t0) / (double) n);
			bestSrc = Math.min(bestSrc, (t2 - t1) / 200_000.0);
		}
		for (int i = 0; i < 4096; i++) section.setBlockState(i & 15, (i >> 8) & 15, (i >> 4) & 15, Blocks.AIR.defaultBlockState(), false);
		level.getServer().sendSystemMessage(Component.literal(String.format(Locale.ROOT,
			"[isotopia-bench] setBlockState: plain %.2f ns/call | source add/remove %.2f ns/call",
			bestPlain, bestSrc)));
		h.succeed();
	}
}
