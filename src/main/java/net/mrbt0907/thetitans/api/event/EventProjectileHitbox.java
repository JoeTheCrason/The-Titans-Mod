package net.mrbt0907.thetitans.api.event;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import net.mrbt0907.thetitans.entity.EntityMultiPart;

/**Fired when a projectile touches a hitbox of a titan. Cancel this event or set the result to DENY to make the projectile pass through*/
@Cancelable
@Event.HasResult
public class EventProjectileHitbox extends Event
{
	public final EntityMultiPart entityPart;
	public final Entity projectile;

	public EventProjectileHitbox(EntityMultiPart entityPart, Entity projectile)
	{
		this.entityPart = entityPart;
		this.projectile = projectile;
	}
}
