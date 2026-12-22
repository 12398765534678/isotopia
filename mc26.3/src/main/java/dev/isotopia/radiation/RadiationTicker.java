package dev.isotopia.radiation;

import dev.isotopia.Isotopia;
import dev.isotopia.registry.ModAttachments;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Her oyuncu için saniyede bir: doz hızını ölç, dozu biriktir, belirtileri uygula.
 * Yük dağılsın diye oyuncular entity id'lerine göre farklı tick'lere yayılır.
 */
public final class RadiationTicker {
	public static final ResourceKey<DamageType> RADIATION_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Isotopia.id("radiation"));
	private static final Identifier SICKNESS_MODIFIER = Isotopia.id("radiation_sickness");

	/** Bu hızın altında vücut kendini onarır (mSv/s). */
	public static final double REPAIR_THRESHOLD = 0.02;
	/** Saniyede onarılan doz (Sv). 1 Sv ≈ 83 dakika. */
	public static final double REPAIR_PER_SECOND = 0.0002;

	/** Belirti eşikleri (Sv). */
	public static final double[] THRESHOLDS = {0.5, 1.0, 2.0, 3.0, 4.5, 6.0};
	public static final double LETHAL = 6.0;

	/** Efekt süresi: 5 sn. Kalan süre 2 sn'nin altına inmeden yeniden gönderilmez (paket tasarrufu). */
	private static final int EFFECT_TICKS = 100, REFRESH_BELOW = 40;

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(RadiationTicker::onServerTick);
	}

	private static void onServerTick(MinecraftServer server) {
		int tick = server.getTickCount();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (((tick + player.getId()) % 20) == 0 && player.isAlive()) {
				update(player);
			}
		}
	}

	public static void update(ServerPlayer player) {
		ServerLevel level = player.level();
		double rate = RadiationSources.totalRate(level, player);
		RadiationState old = player.getAttachedOrCreate(ModAttachments.RADIATION);

		boolean immune = player.isCreative() || player.isSpectator();
		double dose = immune ? old.dose() : nextDose(old.dose(), rate);

		// Her setAttached istemciye bir paket demek: hızı nicemle, sadece gerçekten değişince yaz.
		// Doz yalnızca 1 nSv'ye yuvarlanır: daha kaba yuvarlama düşük maruziyette her saniyenin artışını yutuyordu.
		RadiationState now = new RadiationState(dose, quantizeRate(rate));
		if (!now.equals(old)) {
			player.setAttached(ModAttachments.RADIATION, now);
		}

		announceThresholds(player, old.dose(), dose);
		applySymptoms(player, immune ? 0.0 : dose);
	}

	/** Bir saniyelik doz değişimi (Sv): maruziyet eklenir, düşük hızda vücut onarır. */
	public static double accumulate(double dose, double rate) {
		dose += rate / 1000.0; // mSv/s * 1 s -> Sv
		if (rate < REPAIR_THRESHOLD) dose = Math.max(0.0, dose - REPAIR_PER_SECOND);
		return dose;
	}

	/** Saklanacak bir sonraki doz: birikim + 1 nSv'ye yuvarlama (kayan nokta gürültüsü paket üretmesin). */
	public static double nextDose(double dose, double rate) {
		return quantize(accumulate(dose, rate), 1.0E-9);
	}

	private static double quantize(double v, double step) {
		return Math.round(v / step) * step;
	}

	/** 3 anlamlı basamak: kararlı ortamda hız sabit kalır ve paket gitmez. */
	private static double quantizeRate(double rate) {
		if (rate < 1.0E-5) return 0.0;
		double mag = Math.pow(10.0, Math.floor(Math.log10(rate)) - 2.0);
		return Math.round(rate / mag) * mag;
	}

	private static void announceThresholds(ServerPlayer player, double before, double after) {
		for (int i = 0; i < THRESHOLDS.length; i++) {
			if (before < THRESHOLDS[i] && after >= THRESHOLDS[i]) {
				ChatFormatting color = i < 2 ? ChatFormatting.YELLOW : i < 4 ? ChatFormatting.GOLD : ChatFormatting.RED;
				player.sendSystemMessage(Component.translatable("message.isotopia.dose." + i).withStyle(color));
			}
		}
	}

	private static void applySymptoms(ServerPlayer player, double dose) {
		AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		double penalty = dose >= 4.5 ? 12.0 : dose >= 3.0 ? 8.0 : dose >= 2.0 ? 4.0 : 0.0;
		if (maxHealth != null) {
			// Attribute değişikliği istemciye senkronlanır: sadece kademe değişince dokun.
			AttributeModifier current = maxHealth.getModifier(SICKNESS_MODIFIER);
			double currentPenalty = current == null ? 0.0 : -current.amount();
			if (currentPenalty != penalty) {
				if (penalty > 0.0) {
					maxHealth.addOrUpdateTransientModifier(new AttributeModifier(SICKNESS_MODIFIER, -penalty, AttributeModifier.Operation.ADD_VALUE));
					if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
				} else {
					maxHealth.removeModifier(SICKNESS_MODIFIER);
				}
			}
		}
		if (dose < THRESHOLDS[0]) return;

		var random = player.getRandom();
		// 0.5 Sv: ara sıra mide bulantısı
		if (random.nextInt(dose >= 3.0 ? 6 : 15) == 0) {
			refresh(player, MobEffects.NAUSEA, 0);
		}
		// 1 Sv: halsizlik ve iştahsızlık
		if (dose >= 1.0) {
			refresh(player, MobEffects.WEAKNESS, dose >= 3.0 ? 1 : 0);
			refresh(player, MobEffects.HUNGER, 0);
		}
		// 3 Sv: kas zayıflığı
		if (dose >= 3.0) {
			refresh(player, MobEffects.SLOWNESS, 0);
		}
		// 4.5 Sv: doku hasarı
		if (dose >= 4.5 && random.nextInt(4) == 0) {
			refresh(player, MobEffects.WITHER, 0);
		}
		// 6 Sv: ölümcül
		if (dose >= LETHAL) {
			ServerLevel level = player.level();
			player.hurtServer(level, level.damageSources().source(RADIATION_DAMAGE), 2.0F);
		}
	}

	private static void refresh(ServerPlayer player, Holder<MobEffect> type, int amp) {
		MobEffectInstance cur = player.getEffect(type);
		if (cur != null && cur.getAmplifier() >= amp && cur.getDuration() > REFRESH_BELOW) return;
		player.addEffect(new MobEffectInstance(type, EFFECT_TICKS, amp, true, false, true));
	}

	private RadiationTicker() {}
}
