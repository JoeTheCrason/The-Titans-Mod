package net.mrbt0907.thetitans.items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**The teleporter does not have any functionality yet*/
public class ItemTeleporter extends Item
{
	public ItemTeleporter(Properties properties)
	{
		super(properties.stacksTo(1));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		return InteractionResultHolder.fail(player.getItemInHand(hand));
	}
}
