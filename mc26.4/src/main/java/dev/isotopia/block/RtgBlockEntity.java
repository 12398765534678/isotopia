package dev.isotopia.block;

import dev.isotopia.mixin.AbstractFurnaceBlockEntityAccessor;
import dev.isotopia.registry.ModBlockEntities;
import dev.isotopia.registry.ModComponents;
import dev.isotopia.registry.ModItems;
import dev.isotopia.registry.ModSounds;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class RtgBlockEntity extends BlockEntity {
	/** 1 Minecraft günü = 24000 tick. Uranyum 1 gün, plütonyum (gerçek RTG'lerin Pu-238'i) 3 gün. */
	public static final int DAY = 24000;
	public static final int URANIUM_FUEL = DAY;
	public static final int PLUTONIUM_FUEL = DAY * 3;
	public static final int MAX_FUEL = DAY * 8;
	/** Fırına tazelenen yanma süresi. */
	private static final int FURNACE_HEAT = 200;
	private static final int HEAT_INTERVAL = 10;
	private static final Direction[] DIRECTIONS = Direction.values();

	private int fuel;
	private int lastSignal = -1;
	/** Son tick'lendiği oyun zamanı: chunk yüklü değilken geçen süre de bozunmaya sayılır. 0 = bilinmiyor. */
	private long lastTick;

	public RtgBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.RTG, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, RtgBlockEntity rtg) {
		rtg.catchUpDecay(level.getGameTime());
		boolean active = rtg.fuel > 0;
		if (active) {
			rtg.fuel--;
			// Fırına 200 tick yanma payı veriliyor; 10 tick'te bir tazelemek yeterli (6 BE araması/10 tick).
			if ((level.getGameTime() + pos.asLong()) % HEAT_INTERVAL == 0) for (Direction dir : DIRECTIONS) {
				BlockPos np = pos.relative(dir);
				if (level.getBlockEntity(np) instanceof AbstractFurnaceBlockEntity furnace) {
					heat(level, np, furnace);
				}
			}
			if (rtg.fuel % 20 == 0) {
				rtg.setChanged();
				// Komşu güncellemesi sadece comparator sinyali gerçekten değişince (~her 0.5 günde bir).
				int signal = rtg.comparatorSignal();
				if (signal != rtg.lastSignal) {
					rtg.lastSignal = signal;
					level.updateNeighbourForOutputSignal(pos, state.getBlock());
				}
			}
		}
		boolean nowActive = rtg.fuel > 0;
		if (state.getValue(RtgBlock.ACTIVE) != nowActive) {
			level.setBlock(pos, state.setValue(RtgBlock.ACTIVE, nowActive), 3);
			rtg.setChanged();
		}
	}

	private static void heat(Level level, BlockPos pos, AbstractFurnaceBlockEntity furnace) {
		var acc = (AbstractFurnaceBlockEntityAccessor) furnace;
		if (acc.isotopia$getLitTimeRemaining() < FURNACE_HEAT - HEAT_INTERVAL) {
			acc.isotopia$setLitTimeRemaining(FURNACE_HEAT);
			acc.isotopia$setLitTotalTime(FURNACE_HEAT);
			furnace.setChanged();
		}
		BlockState fs = level.getBlockState(pos);
		if (fs.hasProperty(AbstractFurnaceBlock.LIT) && !fs.getValue(AbstractFurnaceBlock.LIT)) {
			level.setBlock(pos, fs.setValue(AbstractFurnaceBlock.LIT, true), 3);
		}
	}

	/**
	 * Radyoaktif bozunma durmaz: chunk yüklü değilken (oyuncu uzaktayken) geçen oyun süresi kadar
	 * yakıt düşülür. Item halindeyken (kırılıp taşınırken) süre sayılmaz.
	 */
	public void catchUpDecay(long gameTime) {
		if (lastTick > 0 && gameTime > lastTick + 1 && fuel > 0) {
			long missed = gameTime - lastTick - 1;
			fuel = (int) Math.max(0, fuel - Math.min(missed, Integer.MAX_VALUE));
			setChanged();
		}
		lastTick = gameTime;
	}

	/** Bu item'ın RTG'ye verdiği yakıt (tick), yakıt değilse 0. */
	public static int fuelValue(ItemStack stack) {
		if (stack.is(ModItems.PLUTONIUM_INGOT)) return PLUTONIUM_FUEL;
		if (stack.is(ModItems.URANIUM_INGOT)) return URANIUM_FUEL;
		return 0;
	}

	public int fuel() {
		return fuel;
	}

	public boolean tryInsertFuel(ItemStack stack) {
		int value = fuelValue(stack);
		if (value <= 0 || fuel + value > MAX_FUEL) return false;
		fuel += value;
		stack.shrink(1);
		setChanged();
		if (level != null) {
			level.playSound(null, worldPosition, ModSounds.RTG_FUEL, SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
			level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
		}
		return true;
	}

	public int comparatorSignal() {
		return fuel <= 0 ? 0 : Mth.ceil(fuel * 15.0F / MAX_FUEL);
	}

	public Component statusMessage() {
		if (fuel <= 0) return Component.translatable("message.isotopia.rtg.empty");
		double days = fuel / (double) DAY;
		return Component.translatable("message.isotopia.rtg.status", String.format(Locale.ROOT, "%.2f", days),
			Mth.floor(fuel * 100.0F / MAX_FUEL));
	}

	// Kırılınca yakıt item'da kalır (loot table: copy_components isotopia:rtg_fuel).
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		fuel = Math.clamp(components.getOrDefault(ModComponents.RTG_FUEL, 0), 0, MAX_FUEL);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (fuel > 0) components.set(ModComponents.RTG_FUEL, fuel);
	}

	@Override
	public void removeComponentsFromTag(ValueOutput output) {
		super.removeComponentsFromTag(output);
		output.discard("fuel");
		output.discard("last_tick");
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		fuel = Math.clamp(input.getIntOr("fuel", 0), 0, MAX_FUEL);
		lastTick = Math.max(0L, input.getLongOr("last_tick", 0L));
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("fuel", fuel);
		output.putLong("last_tick", lastTick);
	}
}
