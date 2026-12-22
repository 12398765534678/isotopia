package dev.isotopia.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isotopia.radiation.RadiationState;
import dev.isotopia.radiation.RadiationTicker;
import dev.isotopia.registry.ModAttachments;
import dev.isotopia.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * Isotopia El Kitabı: solda bölümler, sağda kaydırılabilir metin.
 * Metinler dil dosyasından gelir (guide.isotopia.&lt;bölüm&gt;.body); satır biçimleri:
 * "# " başlık, "• " madde, iki boşlukla başlayan gri not, boş satır paragraf arası. "Durumun" bölümü canlıdır.
 */
public class HandbookScreen extends Screen {
	private record Chapter(String key, ItemStack icon) {
		Chapter(String key, ItemLike icon) {
			this(key, new ItemStack(icon));
		}
	}

	private record Line(FormattedCharSequence text, int x, int color) {}

	private static final List<Chapter> CHAPTERS = List.of(
		new Chapter("status", ModItems.GEIGER_COUNTER),
		new Chapter("roadmap", ModItems.HANDBOOK),
		new Chapter("ores", ModItems.URANIUM_ORE),
		new Chapter("plutonium", ModItems.PLUTONIUM_INGOT),
		new Chapter("physics", ModItems.URANIUM_BLOCK),
		new Chapter("dose", ModItems.RAW_URANIUM),
		new Chapter("geiger", ModItems.GEIGER_COUNTER),
		new Chapter("protection", ModItems.LEAD_CHESTPLATE),
		new Chapter("medicine", ModItems.PRUSSIAN_BLUE),
		new Chapter("rtg", ModItems.RTG),
		new Chapter("recipes", Items.CRAFTING_TABLE),
		new Chapter("commands", Items.COMMAND_BLOCK),
		new Chapter("tips", ModItems.LEAD_INGOT));

	private static final int BG = 0xF0141821, SIDEBAR_BG = 0xF00C0F15, BORDER = 0xFF2E3442;
	private static final int ACCENT = 0xFFF2C41A, TEXT = 0xFFDADDE3, HEADING = 0xFFF2C41A, MUTED = 0xFF8D93A0;
	private static final int SIDEBAR_W = 118, LINE_H = 11, HEADER_H = 30;

	/** Son açılan bölüm hatırlanır. */
	private static int lastChapter = 1;

	private int left, top, panelW, panelH, rowH;
	private int selected = lastChapter;
	private final List<Line> lines = new ArrayList<>();
	private double scroll;
	private int contentHeight;
	private int ticks;
	/** Kare başına yeniden kırpılmasın diye init'te hazırlanan metinler. */
	private final List<String> sidebarNames = new ArrayList<>();
	private String footer = "";

	public HandbookScreen() {
		super(Component.translatable("guide.isotopia.title"));
	}

	@Override
	protected void init() {
		panelW = Math.min(420, width - 16);
		panelH = Math.min(250, height - 16);
		left = (width - panelW) / 2;
		top = (height - panelH) / 2;
		rowH = Math.max(10, Math.min(17, (panelH - HEADER_H - 6) / CHAPTERS.size()));
		sidebarNames.clear();
		int nameW = SIDEBAR_W - (rowH >= 16 ? 24 : 8) - 4;
		for (Chapter c : CHAPTERS) {
			sidebarNames.add(font.plainSubstrByWidth(Component.translatable("guide.isotopia." + c.key + ".title").getString(), nameW));
		}
		footer = font.plainSubstrByWidth(Component.translatable("guide.isotopia.footer").getString(), textW());
		layout();
	}

	private int textX() {
		return left + SIDEBAR_W + 10;
	}

	private int textW() {
		return panelW - SIDEBAR_W - 26;
	}

	private int textTop() {
		return top + HEADER_H + 4;
	}

	private int textBottom() {
		return top + panelH - 20;
	}

	// ------------------------------------------------------------------ içerik düzeni

	private void layout() {
		lines.clear();
		String body = selected == 0 ? statusText() : Component.translatable("guide.isotopia." + CHAPTERS.get(selected).key + ".body").getString();
		for (String raw : body.split("\n", -1)) {
			if (raw.isBlank()) {
				lines.add(new Line(FormattedCharSequence.EMPTY, 0, TEXT));
			} else if (raw.startsWith("# ")) {
				if (!lines.isEmpty()) lines.add(new Line(FormattedCharSequence.EMPTY, 0, TEXT));
				wrap("§l" + raw.substring(2), 0, HEADING);
			} else if (raw.startsWith("• ")) {
				wrap(raw, 6, TEXT);
			} else if (raw.startsWith("  ")) {
				wrap(raw.strip(), 14, MUTED);
			} else {
				wrap(raw, 0, TEXT);
			}
		}
		contentHeight = lines.size() * LINE_H;
		clampScroll();
	}

	private void wrap(String text, int indent, int color) {
		List<FormattedCharSequence> parts = font.split(Component.literal(text), textW() - indent);
		for (int i = 0; i < parts.size(); i++) {
			// Madde işaretinin devam satırları metinle hizalanır.
			int x = indent + (i > 0 && text.startsWith("• ") ? 8 : 0);
			lines.add(new Line(parts.get(i), x, color));
		}
	}

	private void clampScroll() {
		int max = Math.max(0, contentHeight - (textBottom() - textTop()));
		scroll = Math.clamp(scroll, 0, max);
	}

	/** Canlı durum bölümü: senkronlanan doz/hıza göre kişisel teşhis ve öneri. */
	private String statusText() {
		LocalPlayer player = minecraft == null ? null : minecraft.player;
		RadiationState s = player == null ? null : player.getAttached(ModAttachments.RADIATION);
		if (s == null) s = RadiationState.ZERO;
		double dose = s.dose(), rate = s.rate();

		int stage = 0;
		for (double t : RadiationTicker.THRESHOLDS) if (dose >= t) stage++;

		StringBuilder b = new StringBuilder();
		b.append(t("guide.isotopia.status.h_now")).append('\n');
		b.append("• ").append(t("guide.isotopia.status.rate", fmt(rate * 1000.0, 1) + " µSv/s")).append('\n');
		b.append("• ").append(t("guide.isotopia.status.dose", fmt(dose, 3))).append('\n');
		b.append("• ").append(t("guide.isotopia.status.armor", leadPieces(player))).append('\n');
		b.append('\n');
		b.append(t("guide.isotopia.status.h_stage")).append('\n');
		b.append(t("guide.isotopia.stage." + stage)).append('\n');
		b.append('\n');
		b.append(t("guide.isotopia.status.h_forecast")).append('\n');
		if (rate >= RadiationTicker.REPAIR_THRESHOLD) {
			double next = stage < RadiationTicker.THRESHOLDS.length ? RadiationTicker.THRESHOLDS[stage] : -1;
			if (next > 0) {
				double seconds = (next - dose) / (rate / 1000.0);
				b.append("• ").append(t("guide.isotopia.status.next", fmt(next, 1), duration(seconds))).append('\n');
			}
			double lethal = (RadiationTicker.LETHAL - dose) / (rate / 1000.0);
			if (dose < RadiationTicker.LETHAL) b.append("• ").append(t("guide.isotopia.status.lethal", duration(lethal))).append('\n');
		} else if (dose > 0.0) {
			double seconds = dose / RadiationTicker.REPAIR_PER_SECOND;
			b.append("• ").append(t("guide.isotopia.status.recover", duration(seconds))).append('\n');
		} else {
			b.append("• ").append(t("guide.isotopia.status.clean")).append('\n');
		}
		b.append('\n');
		b.append(t("guide.isotopia.status.h_advice")).append('\n');
		String advice = rate >= 2.0 ? "danger" : rate >= 0.3 ? "high" : rate >= RadiationTicker.REPAIR_THRESHOLD ? "elevated" : "safe";
		b.append(t("guide.isotopia.advice." + advice)).append('\n');
		if (stage >= 2) b.append(t("guide.isotopia.advice.medicine")).append('\n');
		if (leadPieces(player) < 4 && rate >= RadiationTicker.REPAIR_THRESHOLD) b.append(t("guide.isotopia.advice.armor")).append('\n');
		return b.toString();
	}

	private static int leadPieces(LocalPlayer player) {
		if (player == null) return 0;
		int n = 0;
		Item[] set = {ModItems.LEAD_HELMET, ModItems.LEAD_CHESTPLATE, ModItems.LEAD_LEGGINGS, ModItems.LEAD_BOOTS};
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) if (player.getItemBySlot(slots[i]).is(set[i])) n++;
		return n;
	}

	private static String t(String key, Object... args) {
		return Component.translatable(key, args).getString();
	}

	private static String fmt(double v, int digits) {
		return String.format(Locale.ROOT, "%." + digits + "f", v);
	}

	private static String duration(double seconds) {
		if (seconds < 60) return t("guide.isotopia.time.s", (int) Math.ceil(seconds));
		if (seconds < 3600) return t("guide.isotopia.time.m", (int) (seconds / 60), (int) (seconds % 60));
		return t("guide.isotopia.time.h", (int) (seconds / 3600), (int) (seconds % 3600 / 60));
	}

	@Override
	public void tick() {
		// Durum bölümü yarım saniyede bir tazelenir (kaydırma konumu korunur).
		if (selected == 0 && ++ticks % 10 == 0) layout();
	}

	// ------------------------------------------------------------------ çizim

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		int mouseX = g.mouseX(), mouseY = g.mouseY(); // 26.4: fare konumu çizim bağlamından gelir
		Font font = this.font;
		int right = left + panelW, bottom = top + panelH;

		g.fill(left - 1, top - 1, right + 1, bottom + 1, BORDER);
		g.fill(left, top, right, bottom, BG);
		g.fill(left, top, left + SIDEBAR_W, bottom, SIDEBAR_BG);
		g.fill(left, top, right, top + 2, ACCENT);

		// Kenar çubuğu: bölümler
		g.text(font, title, left + 8, top + 9, ACCENT, true);
		int y0 = top + HEADER_H - 4;
		for (int i = 0; i < CHAPTERS.size(); i++) {
			int y = y0 + i * rowH;
			boolean hover = mouseX >= left && mouseX < left + SIDEBAR_W && mouseY >= y && mouseY < y + rowH;
			if (i == selected) {
				g.fill(left, y, left + SIDEBAR_W, y + rowH, 0x40F2C41A);
				g.fill(left, y, left + 2, y + rowH, ACCENT);
			} else if (hover) {
				g.fill(left, y, left + SIDEBAR_W, y + rowH, 0x20FFFFFF);
			}
			if (rowH >= 16) g.item(CHAPTERS.get(i).icon, left + 5, y);
			int tx = rowH >= 16 ? left + 24 : left + 8;
			g.text(font, sidebarNames.get(i), tx, y + (rowH - 8) / 2, i == selected ? 0xFFFFFFFF : TEXT, false);
		}

		// Başlık
		Chapter ch = CHAPTERS.get(selected);
		g.item(ch.icon, textX(), top + 8);
		g.text(font, Component.translatable("guide.isotopia." + ch.key + ".title"), textX() + 22, top + 12, 0xFFFFFFFF, true);
		g.fill(textX(), top + HEADER_H, right - 12, top + HEADER_H + 1, BORDER);

		// Metin (kırpma alanı içinde)
		int tTop = textTop(), tBot = textBottom();
		g.enableScissor(textX() - 2, tTop, right - 10, tBot);
		int first = Math.max(0, (int) (scroll / LINE_H));
		for (int i = first; i < lines.size(); i++) {
			int y = tTop + i * LINE_H - (int) scroll;
			if (y > tBot) break;
			Line line = lines.get(i);
			g.text(font, line.text, textX() + line.x, y, line.color, false);
		}
		g.disableScissor();

		// Kaydırma çubuğu
		int viewH = tBot - tTop;
		if (contentHeight > viewH) {
			int trackX = right - 7;
			g.fill(trackX, tTop, trackX + 3, tBot, 0x40FFFFFF);
			int thumbH = Math.max(12, viewH * viewH / contentHeight);
			int thumbY = tTop + (int) ((viewH - thumbH) * (scroll / (contentHeight - viewH)));
			g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, ACCENT);
		}

		g.fill(textX(), bottom - 16, right - 12, bottom - 15, BORDER);
		g.text(font, footer, textX(), bottom - 11, MUTED, false);
	}

	// ------------------------------------------------------------------ girdi

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x(), my = event.y();
		int y0 = top + HEADER_H - 4;
		if (mx >= left && mx < left + SIDEBAR_W && my >= y0 && my < y0 + CHAPTERS.size() * rowH) {
			select((int) ((my - y0) / rowH));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		scroll -= scrollY * LINE_H * 3;
		clampScroll();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (IsotopiaClient.HANDBOOK_KEY.matches(event)) {
			onClose();
			return true;
		}
		switch (event.key()) {
			case InputConstants.KEY_DOWN -> { scroll += LINE_H; clampScroll(); return true; }
			case InputConstants.KEY_UP -> { scroll -= LINE_H; clampScroll(); return true; }
			case InputConstants.KEY_PAGEDOWN -> { select(Math.min(CHAPTERS.size() - 1, selected + 1)); return true; }
			case InputConstants.KEY_PAGEUP -> { select(Math.max(0, selected - 1)); return true; }
			default -> { return super.keyPressed(event); }
		}
	}

	/** Bölüm seçer (testler ve dış çağıranlar için). */
	public void selectChapter(int index) {
		select(Math.clamp(index, 0, CHAPTERS.size() - 1));
	}

	private void select(int index) {
		if (index == selected) return;
		selected = lastChapter = index;
		scroll = 0;
		layout();
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}
}
