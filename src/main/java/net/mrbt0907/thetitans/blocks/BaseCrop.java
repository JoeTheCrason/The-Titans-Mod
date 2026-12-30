package net.mrbt0907.thetitans.blocks;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BaseCrop extends CropBlock
{
	private final Supplier<? extends ItemLike> seed;
	private final boolean bonemeal;
	private final int bonemealValue;

	public BaseCrop(Supplier<? extends ItemLike> seed)
	{
		this(seed, true, 5);
	}

	public BaseCrop(Supplier<? extends ItemLike> seed, boolean canUseBonemeal, int bonemealValue)
	{
		super(Properties.copy(Blocks.WHEAT));
		this.seed = seed;
		this.bonemeal = canUseBonemeal;
		this.bonemealValue = Math.max(bonemealValue, 3);
	}

	@Override
	protected ItemLike getBaseSeedId()
	{
		return seed.get();
	}

	@Override
	protected int getBonemealAgeIncrease(Level level)
	{
		return Mth.nextInt(level.random, 2, bonemealValue);
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient)
	{
		return bonemeal && super.isValidBonemealTarget(level, pos, state, isClient);
	}
}
