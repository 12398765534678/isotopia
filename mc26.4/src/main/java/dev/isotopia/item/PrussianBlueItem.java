package dev.isotopia.item;

import dev.isotopia.radiation.RadiationState;
import dev.isotopia.registry.ModAttachments;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Prusya mavisi: vücuttaki radyoaktif maddeyi bağlar, dozu 0.75 Sv düşürür. 60 sn bekleme. */
public class PrussianBlueItem extends Item {
	public static final double DOSE_REDUCTION = 0.75;
	public static final int COOLDOWN = 1200;

	public PrussianBlueItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer sp) {
			RadiationState s = sp.getAttachedOrCreate(ModAttachments.RADIATION);
			if (s.dose() <= 0.0) {
				// Temiz oyuncuda ilaç boşa gitmesin, bekleme süresi de başlamasın.
				sp.sendOverlayMessage(Component.translatable("message.isotopia.prussian_blue.clean"));
				return InteractionResult.FAIL;
			}
			sp.setAttached(ModAttachments.RADIATION, new RadiationState(Math.max(0.0, s.dose() - DOSE_REDUCTION), s.rate()));
			sp.getCooldowns().addCooldown(stack, COOLDOWN);
			level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.6F, 1.2F);
			stack.consume(1, sp);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("tooltip.isotopia.prussian_blue").withStyle(ChatFormatting.BLUE));
	}
}
