package net.mrbt0907.thetitans.items;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BaseSeed extends ItemNameBlockItem
{
	private final SoundEvent sound;

	public BaseSeed(Block crop, Properties properties)
	{
		this(crop, null, properties);
	}

	public BaseSeed(Block crop, SoundEvent sound, Properties properties)
	{
		super(crop, properties);
		this.sound = sound;
	}

	@Override
	protected SoundEvent getPlaceSound(BlockState state, Level level, BlockPos pos, Player player)
	{
		return sound != null ? sound : super.getPlaceSound(state, level, pos, player);
	}
}
