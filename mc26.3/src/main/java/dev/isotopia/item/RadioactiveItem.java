package dev.isotopia.item;

import dev.isotopia.radiation.RadiationSources;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class RadioactiveItem extends Item {
	public RadioactiveItem(Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("tooltip.isotopia.radioactive").withStyle(ChatFormatting.GREEN));
		if (flag.isAdvanced()) {
			float per = RadiationSources.itemStrength(stack.copyWithCount(1));
			out.accept(Component.translatable("tooltip.isotopia.radioactive.rate", String.format(Locale.ROOT, "%.3f", per))
				.withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
