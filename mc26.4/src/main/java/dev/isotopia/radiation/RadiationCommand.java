package dev.isotopia.radiation;

import dev.isotopia.registry.ModAttachments;
import java.util.Collection;
import java.util.Locale;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * /isotopia dose <oyuncular> [set <Sv>]
 * /isotopia contamination [set <mSv/s> | clear]
 * /isotopia rate
 * <p>
 * 26.4: komut argümanları Minecraft'ın kendi tipleri olmalı (Brigadier'ın DoubleArgumentType'ı sunucuyu açılışta çökertir).
 */
public final class RadiationCommand {
	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, ctx, selection) -> dispatcher.register(
			Commands.literal("isotopia")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal("dose")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(c -> queryDose(c.getSource(), EntityArgument.getPlayers(c, "targets")))
						.then(Commands.literal("set")
							.then(Commands.argument("sievert", DoubleArgument.doubleArg(0.0, 100.0))
								.executes(c -> setDose(c.getSource(), EntityArgument.getPlayers(c, "targets"),
									DoubleArgument.getDouble(c, "sievert")))))))
				.then(Commands.literal("contamination")
					.executes(c -> queryContamination(c.getSource()))
					.then(Commands.literal("set")
						.then(Commands.argument("msv_per_s", FloatArgument.floatArg(0.0F, 1000.0F))
							.executes(c -> setContamination(c.getSource(), FloatArgument.getFloat(c, "msv_per_s")))))
					.then(Commands.literal("clear")
						.executes(c -> setContamination(c.getSource(), 0.0F))))
				.then(Commands.literal("rate")
					.executes(c -> {
						ServerPlayer p = c.getSource().getPlayerOrException();
						double rate = RadiationSources.totalRate(p.level(), p);
						c.getSource().sendSuccess(() -> Component.translatable("command.isotopia.rate", fmt(rate)), false);
						return 1;
					}))));
	}

	private static int queryDose(CommandSourceStack src, Collection<ServerPlayer> players) {
		for (ServerPlayer p : players) {
			RadiationState s = p.getAttachedOrCreate(ModAttachments.RADIATION);
			src.sendSuccess(() -> Component.translatable("command.isotopia.dose.get", p.getDisplayName(), fmt(s.dose()), fmt(s.rate())), false);
		}
		return players.size();
	}

	private static int setDose(CommandSourceStack src, Collection<ServerPlayer> players, double sv) {
		for (ServerPlayer p : players) {
			RadiationState s = p.getAttachedOrCreate(ModAttachments.RADIATION);
			p.setAttached(ModAttachments.RADIATION, new RadiationState(sv, s.rate()));
			RadiationTicker.update(p);
		}
		src.sendSuccess(() -> Component.translatable("command.isotopia.dose.set", players.size(), fmt(sv)), true);
		return players.size();
	}

	private static int queryContamination(CommandSourceStack src) {
		LevelChunk chunk = src.getLevel().getChunkAt(BlockPos.containing(src.getPosition()));
		float value = chunk.getAttachedOrElse(ModAttachments.CONTAMINATION, 0.0F);
		src.sendSuccess(() -> Component.translatable("command.isotopia.contamination.get", chunk.getPos().toString(), fmt(value)), false);
		return 1;
	}

	private static int setContamination(CommandSourceStack src, float value) {
		LevelChunk chunk = src.getLevel().getChunkAt(BlockPos.containing(src.getPosition()));
		if (value <= 0.0F) {
			chunk.removeAttached(ModAttachments.CONTAMINATION);
		} else {
			chunk.setAttached(ModAttachments.CONTAMINATION, value);
		}
		chunk.markUnsaved();
		src.sendSuccess(() -> Component.translatable("command.isotopia.contamination.set", chunk.getPos().toString(), fmt(value)), true);
		return 1;
	}

	public static String fmt(double v) {
		return String.format(Locale.ROOT, v < 0.01 && v > 0 ? "%.4f" : "%.3f", v);
	}

	private RadiationCommand() {}
}
