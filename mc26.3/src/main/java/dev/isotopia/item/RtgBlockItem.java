package dev.isotopia.item;

import dev.isotopia.block.RtgBlockEntity;
import dev.isotopia.registry.ModComponents;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class RtgBlockItem extends BlockItem {
	public RtgBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		int fuel = stack.getOrDefault(ModComponents.RTG_FUEL, 0);
		if (fuel <= 0) {
			out.accept(Component.translatable("tooltip.isotopia.rtg.empty").withStyle(ChatFormatting.GRAY));
		} else {
			out.accept(Component.translatable("tooltip.isotopia.radioactive").withStyle(ChatFormatting.GREEN));
			out.accept(Component.translatable("tooltip.isotopia.rtg.fuel",
				String.format(Locale.ROOT, "%.2f", fuel / (double) RtgBlockEntity.DAY)).withStyle(ChatFormatting.GOLD));
		}
	}
}
