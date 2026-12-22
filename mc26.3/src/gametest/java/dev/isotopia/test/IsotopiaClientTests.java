package dev.isotopia.test;

import dev.isotopia.client.HandbookScreen;
import dev.isotopia.client.IsotopiaClient;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;

/** Gerçek istemcide (Xvfb + Mesa) ekran görüntüleri: HUD, el kitabı, bloklar, zırh. */
public class IsotopiaClientTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			var server = world.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set noon");
			server.runCommand("gamemode survival @a");
			ctx.waitTicks(20);
			BlockPos p = ctx.computeOnClient(mc -> mc.player.blockPosition());
			int x = p.getX(), y = p.getY(), z = p.getZ();

			// 1) Geiger HUD: yakında uranyum bloğu, dozu 2.3 Sv
			server.runCommand(String.format("tp @a %d %d %d -90 10", x, y, z));
			server.runCommand(String.format("setblock %d %d %d isotopia:uranium_block", x + 3, y, z));
			server.runCommand("item replace entity @a weapon.mainhand with isotopia:geiger_counter");
			server.runCommand("isotopia dose @a set 2.3");
			ctx.waitTicks(80);
			ctx.takeScreenshot("isotopia_hud");

			// 2) El kitabı (Türkçe): U tuşuyla aç (kısayolun kendisi de test edilir)
			ctx.runOnClient(mc -> {
				mc.options.languageCode = "tr_tr";
				mc.getLanguageManager().setSelected("tr_tr");
			});
			// İstemci sadece waitTick sırasında ilerler: join() kilitlenir, tamamlanmayı tick'leyerek bekle.
			var reload = ctx.computeOnClient(mc -> mc.reloadResourcePacks());
			ctx.waitFor(mc -> reload.isDone(), 2400);
			ctx.waitFor(mc -> mc.gui.overlay() == null, 2400); // yükleme ekranı kapansın
			ctx.waitTicks(5);
			ctx.getInput().pressKey(IsotopiaClient.HANDBOOK_KEY);
			ctx.waitForScreen(HandbookScreen.class);
			int[] chapters = {0, 1, 2, 9};
			String[] names = {"status", "roadmap", "ores", "rtg"};
			for (int i = 0; i < chapters.length; i++) {
				int c = chapters[i];
				ctx.runOnClient(mc -> ((HandbookScreen) mc.gui.screen()).selectChapter(c));
				ctx.waitTicks(12);
				ctx.takeScreenshot("isotopia_handbook_" + names[i]);
			}
			ctx.setScreen(() -> null);
			server.runCommand(String.format("setblock %d %d %d air", x + 3, y, z));
			server.runCommand("isotopia dose @a set 0");

			// 3) Bloklar sırada: cevherler, depolama blokları, aktif RTG + bitişik fırın
			String[] blocks = {"uranium_ore", "deepslate_uranium_ore", "deepslate_plutonium_ore", "lead_ore", "deepslate_lead_ore",
				"uranium_block", "plutonium_block", "lead_block", "rtg"};
			int bz = z - blocks.length;
			for (int i = 0; i < blocks.length; i++) {
				server.runCommand(String.format("setblock %d %d %d isotopia:%s", x + 4, y + 1, bz + i * 2, blocks[i]));
			}
			server.runCommand(String.format("setblock %d %d %d minecraft:furnace[facing=west]", x + 4, y + 2, bz + 16));
			server.runCommand("gamemode creative @a");
			server.runCommand(String.format("tp @a %d %d %d -90 8", x - 3, y + 1, z - 1));
			ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(8));
			server.runCommand("item replace entity @a hotbar.8 with isotopia:uranium_ingot");
			ctx.waitTicks(10);
			// RTG'yi plütonyumla besle
			server.runCommand(String.format("data merge block %d %d %d {fuel:72000}", x + 4, y + 1, bz + 16));
			ctx.waitTicks(40);
			ctx.takeScreenshot("isotopia_blocks");

			// 4) Kurşun zırh, üçüncü şahıs önden
			server.runCommand("item replace entity @a armor.head with isotopia:lead_helmet");
			server.runCommand("item replace entity @a armor.chest with isotopia:lead_chestplate");
			server.runCommand("item replace entity @a armor.legs with isotopia:lead_leggings");
			server.runCommand("item replace entity @a armor.feet with isotopia:lead_boots");
			server.runCommand("item replace entity @a weapon.mainhand with isotopia:geiger_counter");
			server.runCommand(String.format("tp @a %d %d %d 90 15", x, y, z));
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			ctx.waitTicks(20);
			ctx.takeScreenshot("isotopia_armor");
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		}
	}
}
