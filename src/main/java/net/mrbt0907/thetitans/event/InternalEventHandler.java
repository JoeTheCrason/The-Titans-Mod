package net.mrbt0907.thetitans.event;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.api.event.EventProjectileHitbox;

/**Handles how projectiles hit the hitboxes of titans*/
public class InternalEventHandler
{
	private static final Method ON_HIT = ObfuscationReflectionHelper.findMethod(Projectile.class, "m_6532_", HitResult.class);

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onProjectileHitbox(EventProjectileHitbox event)
	{
		if (event.projectile instanceof AbstractArrow || event.projectile instanceof LlamaSpit || event.projectile instanceof ShulkerBullet)
		{
			hit((Projectile) event.projectile, new EntityHitResult(event.entityPart));
			event.setResult(Result.ALLOW);
			event.setCanceled(true);
		}
		else if (event.projectile instanceof EvokerFangs fangs)
		{
			event.entityPart.hurt(fangs.damageSources().indirectMagic(fangs, fangs.getOwner()), 6.0F);
			event.setResult(Result.ALLOW);
			event.setCanceled(true);
		}
		else if (event.projectile instanceof FishingHook)
		{
			event.setResult(Result.DENY);
			event.setCanceled(true);
		}
	}

	private static void hit(Projectile projectile, HitResult result)
	{
		try
		{
			ON_HIT.invoke(projectile, result);
		}
		catch (IllegalAccessException | InvocationTargetException e)
		{
			TheTitans.error(e);
		}
	}
}
