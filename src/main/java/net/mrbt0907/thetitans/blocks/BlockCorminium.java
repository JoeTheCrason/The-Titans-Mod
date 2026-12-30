package net.mrbt0907.thetitans.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

/**An unbreakable block*/
public class BlockCorminium extends Block
{
	public BlockCorminium()
	{
		super(Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(-1.0F, Float.MAX_VALUE * 0.08F).noLootTable());
	}
}
