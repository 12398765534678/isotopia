package dev.isotopia.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isotopia.Isotopia;
import dev.isotopia.item.HandbookItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class IsotopiaClient implements ClientModInitializer {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Isotopia.id("main"));
	/** El kitabını her yerden açar (varsayılan: U). */
	public static final KeyMapping HANDBOOK_KEY = new KeyMapping("key.isotopia.handbook", InputConstants.KEY_U, CATEGORY);

	@Override
	public void onInitializeClient() {
		GeigerClient.init();
		KeyMappingHelper.registerKeyMapping(HANDBOOK_KEY);
		HandbookItem.openScreen = IsotopiaClient::openHandbook;
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (HANDBOOK_KEY.consumeClick()) {
				if (mc.gui.screen() == null && mc.player != null) openHandbook();
			}
		});
	}

	public static void openHandbook() {
		Minecraft mc = Minecraft.getInstance();
		mc.gui.setScreen(new HandbookScreen());
	}
}
