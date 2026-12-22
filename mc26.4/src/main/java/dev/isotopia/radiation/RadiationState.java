package dev.isotopia.radiation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * @param dose birikimli doz, Sievert
 * @param rate son ölçülen doz hızı, mSv/s (zırh dahil)
 */
public record RadiationState(double dose, double rate) {
	public static final RadiationState ZERO = new RadiationState(0.0, 0.0);

	public static final Codec<RadiationState> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.DOUBLE.fieldOf("dose").forGetter(RadiationState::dose),
		Codec.DOUBLE.optionalFieldOf("rate", 0.0).forGetter(RadiationState::rate)
	).apply(i, RadiationState::new));

	public static final StreamCodec<ByteBuf, RadiationState> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.DOUBLE, RadiationState::dose,
		ByteBufCodecs.DOUBLE, RadiationState::rate,
		RadiationState::new);
}
