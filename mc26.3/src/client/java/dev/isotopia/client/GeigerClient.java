package dev.isotopia.client;

import dev.isotopia.Isotopia;
import dev.isotopia.radiation.RadiationState;
import dev.isotopia.radiation.RadiationTicker;
import dev.isotopia.registry.ModAttachments;
import dev.isotopia.registry.ModItems;
import dev.isotopia.registry.ModSounds;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

/**
 * Geiger sayacı: Poisson süreciyle tık sesi + sol üstte doz paneli.
 * Sunucu doz hızını oyuncu attachment'ı üzerinden senkronlar; burada sadece gösterilir.
 */
public final class GeigerClient {
	/** Arka plan sayımı (tık/s) — gerçek sayaçlar da hiç susmaz. */
	private static final double BACKGROUND_CPS = 0.35;
	/** 1 mSv/s başına tık/s. */
	private static final double CPS_PER_RATE = 55.0;
	private static final int MAX_CLICKS_PER_TICK = 4;

	private static final RandomSource RANDOM = RandomSource.create();
	/** Ekranda gösterilen yumuşatılmış hız (iğne ataleti). */
	private static double displayedRate;

	// HUD önbelleği: metinler kare başına (144+ fps) değil tick başına (20/s) bir kez üretilir.
	private static Component rateLine = Component.empty();
	private static Component doseLine = Component.empty();
	private static int rateColor = 0xFF6BE36B, doseColor = 0xFF6BE36B, doseBarPx;
	private static double cachedRate = -1, cachedDose = -1;
	private static final int PANEL_W = 132;

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(GeigerClient::tick);
		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Isotopia.id("geiger"), GeigerClient::render);
	}

	public static boolean holdingCounter(LocalPlayer player) {
		return player.getMainHandItem().is(ModItems.GEIGER_COUNTER) || player.getOffhandItem().is(ModItems.GEIGER_COUNTER);
	}

	private static RadiationState state(LocalPlayer player) {
		RadiationState s = player.getAttached(ModAttachments.RADIATION);
		return s == null ? RadiationState.ZERO : s;
	}

	private static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || mc.isPaused()) return;
		RadiationState s = state(player);
		double rate = s.rate();
		displayedRate += (rate - displayedRate) * 0.15;
		if (!holdingCounter(player)) return;
		updateHudCache(s.dose());

		double lambda = (BACKGROUND_CPS + rate * CPS_PER_RATE) / 20.0;
		int clicks = poisson(lambda);
		int played = Math.min(clicks, MAX_CLICKS_PER_TICK);
		// Doyma: çok yüksek hızda tıklar birbirine karışır, ses yükselir.
		float volume = clicks > MAX_CLICKS_PER_TICK ? 0.6F : 0.35F;
		for (int i = 0; i < played; i++) {
			float pitch = 0.9F + RANDOM.nextFloat() * 0.25F;
			mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.GEIGER_CLICK, pitch, volume));
		}
	}

	private static int poisson(double lambda) {
		if (lambda > 30) return (int) Math.max(0, Math.round(lambda + Math.sqrt(lambda) * RANDOM.nextGaussian()));
		double l = Math.exp(-lambda), p = 1.0;
		int k = 0;
		do {
			k++;
			p *= RANDOM.nextDouble();
		} while (p > l);
		return k - 1;
	}

	private static void updateHudCache(double dose) {
		// Gösterilen değer değişmediyse yeni String/Component üretme.
		double shownRate = Math.round(displayedRate * 1.0E5) / 1.0E5;
		if (shownRate != cachedRate) {
			cachedRate = shownRate;
			rateColor = rateColor(displayedRate);
			rateLine = Component.translatable("hud.isotopia.rate", formatRate(displayedRate));
		}
		double shownDose = Math.round(dose * 1000.0) / 1000.0;
		if (shownDose != cachedDose) {
			cachedDose = shownDose;
			doseColor = doseColor(dose);
			doseLine = Component.translatable("hud.isotopia.dose", String.format(Locale.ROOT, "%.3f", dose));
			doseBarPx = (int) ((PANEL_W - 6) * Math.min(1.0, dose / RadiationTicker.LETHAL));
		}
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || !holdingCounter(player)) return;

		Font font = mc.font;
		int x = 6, y = 6, w = PANEL_W, h = 40;
		g.fill(x - 3, y - 3, x + w, y + h, 0xA0101010);
		g.fill(x - 3, y - 3, x + w, y - 2, rateColor);
		g.text(font, rateLine, x, y + 1, rateColor, true);
		g.text(font, doseLine, x, y + 13, 0xFFE0E0E0, true);

		// Doz çubuğu: 0 → ölümcül eşik, eşik çentikleriyle
		int barY = y + 27, barW = w - 6;
		g.fill(x, barY, x + barW, barY + 5, 0xFF303030);
		g.fill(x, barY, x + doseBarPx, barY + 5, doseColor);
		for (double t : RadiationTicker.THRESHOLDS) {
			int tx = x + (int) (barW * (t / RadiationTicker.LETHAL));
			g.fill(tx, barY - 1, tx + 1, barY + 6, 0xFF000000);
		}
	}

	private static String formatRate(double rate) {
		if (rate < 0.001) return String.format(Locale.ROOT, "%.1f µSv/s", rate * 1000.0);
		if (rate < 1.0) return String.format(Locale.ROOT, "%.0f µSv/s", rate * 1000.0);
		return String.format(Locale.ROOT, "%.2f mSv/s", rate);
	}

	private static int rateColor(double rate) {
		if (rate < 0.02) return 0xFF6BE36B;
		if (rate < 0.3) return 0xFFE8E04A;
		if (rate < 2.0) return 0xFFF09A30;
		return 0xFFFF4040;
	}

	private static int doseColor(double dose) {
		if (dose < 1.0) return 0xFF6BE36B;
		if (dose < 3.0) return 0xFFE8E04A;
		if (dose < 4.5) return 0xFFF09A30;
		return 0xFFFF4040;
	}

	private GeigerClient() {}
}
