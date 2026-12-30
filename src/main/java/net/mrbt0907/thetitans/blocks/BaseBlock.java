package net.mrbt0907.thetitans.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**What a block drops is defined in its loot table, and which tool is able to harvest it is defined in the block tags*/
public class BaseBlock extends Block
{
	private int minExp;
	private int maxExp;

	public BaseBlock(float hardness, float blastResistance)
	{
		this(Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE), hardness, blastResistance);
	}

	public BaseBlock(Properties properties, float hardness, float blastResistance)
	{
		super(properties.strength(hardness, blastResistance).requiresCorrectToolForDrops());
	}

	/**Sets the amount of experience this block drops when mined without silk touch*/
	public BaseBlock setExpDropped(int min, int max)
	{
		minExp = min;
		maxExp = max;
		return this;
	}

	@Override
	public int getExpDrop(BlockState state, LevelReader level, RandomSource random, BlockPos pos, int fortune, int silkTouch)
	{
		return maxExp > 0 && silkTouch == 0 ? Mth.nextInt(random, minExp, maxExp) : 0;
	}
}
