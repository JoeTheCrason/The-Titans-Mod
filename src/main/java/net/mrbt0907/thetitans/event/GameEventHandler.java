package net.mrbt0907.thetitans.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.mrbt0907.thetitans.entity.EntityMultiPart;
import net.mrbt0907.thetitans.util.TranslateUtil;
import net.mrbt0907.thetitans.util.chunk.MobChunkLoader;

public class GameEventHandler
{
	@SubscribeEvent
	public static void onExplosion(ExplosionEvent.Detonate event)
	{
		event.getAffectedEntities().removeIf(entity -> entity instanceof EntityMultiPart);
	}

	/**Weakens extreme amounts of damage with toughness and armor*/
	@SubscribeEvent
	public static void onEntityDamaged(LivingHurtEvent event)
	{
		float damage = event.getAmount();
		if (damage > 100.0F)
		{
			LivingEntity entity = event.getEntity();
			float toughness = (float) (1.0D + entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 0.25D);
			event.setAmount(Mth.clamp(damage / toughness - entity.getArmorValue(), 1.0F, Float.MAX_VALUE));
		}
	}

	/**Allows every arrow that was shot at once to deal damage*/
	@SubscribeEvent
	public static void onProjectileImpact(ProjectileImpactEvent event)
	{
		if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult result && event.getProjectile().getPersistentData().getBoolean("multiShot"))
			result.getEntity().invulnerableTime = 0;
	}

	/**Bedrock does not have a loot table*/
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBlockBroken(BlockEvent.BreakEvent event)
	{
		if (event.getState().is(Blocks.BEDROCK) && event.getLevel() instanceof ServerLevel level && !event.getPlayer().isCreative()
			&& event.getPlayer().hasCorrectToolForDrops(event.getState()) && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS))
		{
			BlockPos pos = event.getPos();
			Block.popResource(level, pos, new ItemStack(Items.BEDROCK));
		}
	}

	@SubscribeEvent
	public static void onMobDeath(LivingDeathEvent event)
	{
		LivingEntity entity = event.getEntity();
		Entity killer = event.getSource().getEntity();
		if (!entity.level().isClientSide && killer != null && entity.isBaby() && killer.getName().getString().equals("Mrbt0907"))
			TranslateUtil.sendChatAll("dialog.mrbt0907.finally", killer.getName(), entity.getName());
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event)
	{
		MobChunkLoader.reset();
	}
}
