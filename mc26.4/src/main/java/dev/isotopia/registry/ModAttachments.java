package dev.isotopia.registry;

import com.mojang.serialization.Codec;
import dev.isotopia.Isotopia;
import dev.isotopia.radiation.RadiationState;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

public final class ModAttachments {
	/** Oyuncunun birikimli dozu (Sv) ve anlık doz hızı (mSv/s). Sadece sahibine senkronlanır (Geiger HUD'u için). */
	public static final AttachmentType<RadiationState> RADIATION = AttachmentRegistry.create(Isotopia.id("radiation"), b -> b
		.persistent(RadiationState.CODEC)
		.initializer(() -> RadiationState.ZERO)
		.syncWith(RadiationState.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	/** Chunk kirliliği: o chunk'taki herkese uygulanan ortam doz hızı (mSv/s). */
	public static final AttachmentType<Float> CONTAMINATION = AttachmentRegistry.create(Isotopia.id("contamination"), b -> b
		.persistent(Codec.FLOAT)
		.initializer(() -> 0.0F));

	/** Oyuncu el kitabını ilk girişte aldı mı (ölümde de korunur, bir kez verilir). */
	public static final AttachmentType<Boolean> RECEIVED_HANDBOOK = AttachmentRegistry.create(Isotopia.id("received_handbook"), b -> b
		.persistent(Codec.BOOL)
		.copyOnDeath());

	public static void init() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			var player = handler.getPlayer();
			if (!player.getAttachedOrElse(RECEIVED_HANDBOOK, false)) {
				player.setAttached(RECEIVED_HANDBOOK, true);
				ItemStack book = new ItemStack(ModItems.HANDBOOK);
				// Envanter doluysa add() başarısız olur: kitap kaybolmasın, oyuncunun önüne bırak.
				if (!player.getInventory().add(book)) player.drop(book, false, Prediction.SERVER_ONLY);
			}
		});
	}

	private ModAttachments() {}
}
