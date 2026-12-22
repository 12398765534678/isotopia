package dev.isotopia.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Isotopia El Kitabı: istemcide rehber ekranını açar (ekran sınıfı client kaynak setinde). */
public class HandbookItem extends Item {
	/** İstemci başlatılırken HandbookScreen açan kanca ile değiştirilir; sunucuda hiçbir şey yapmaz. */
	public static Runnable openScreen = () -> {};

	public HandbookItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) openScreen.run();
		return InteractionResult.SUCCESS;
	}
}
