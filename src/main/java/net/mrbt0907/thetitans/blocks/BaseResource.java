package net.mrbt0907.thetitans.blocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public class BaseResource extends BaseBlock
{
	public BaseResource()
	{
		super(Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL), 3.0F, 3.0F);
	}
}
