package net.mrbt0907.thetitans.world;

import com.mojang.serialization.MapCodec;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**Shapes the void dimension into a single island at 0, 0. Same as the main island in the end, but without any outer islands*/
public record VoidIslandDensity() implements DensityFunction.SimpleFunction
{
	public static final KeyDispatchDataCodec<VoidIslandDensity> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(new VoidIslandDensity()));

	@Override
	public double compute(FunctionContext context)
	{
		float x = context.blockX() / 8;
		float z = context.blockZ() / 8;
		float height = Mth.clamp(100.0F - Mth.sqrt(x * x + z * z) * 8.0F, -100.0F, 80.0F);
		return (height - 8.0D) / 128.0D;
	}

	@Override
	public double minValue()
	{
		return -0.84375D;
	}

	@Override
	public double maxValue()
	{
		return 0.5625D;
	}

	@Override
	public KeyDispatchDataCodec<? extends DensityFunction> codec()
	{
		return CODEC;
	}
}
