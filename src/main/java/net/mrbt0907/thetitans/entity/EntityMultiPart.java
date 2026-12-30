package net.mrbt0907.thetitans.entity;

import java.util.function.Predicate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.entity.PartEntity;
import net.mrbt0907.thetitans.api.event.EventProjectileHitbox;
import net.mrbt0907.thetitans.util.WorldUtil;

/**A hitbox of a titan. Anything that hits this will hit the titan instead*/
public class EntityMultiPart extends PartEntity<LivingEntity>
{
	public static final Predicate<Entity> IS_PROJECTILE = entity -> entity instanceof Projectile || entity instanceof EvokerFangs;
	public final String name;
	public final boolean canCrush;
	/**When true, projectiles hit this part like any other entity. When false, projectiles are processed with {@link EventProjectileHitbox}*/
	public final boolean usesVanillaProjectiles;
	public boolean canDamage;
	public int xOffset;
	public int yOffset;
	public int zOffset;
	private EntityDimensions size;

	public EntityMultiPart(LivingEntity parent, String partName, int xOffset, int yOffset, int zOffset, float width, float height, boolean canDamage, boolean canCrush)
	{
		this(parent, partName, xOffset, yOffset, zOffset, width, height, canDamage, canCrush, false);
	}

	public EntityMultiPart(LivingEntity parent, String partName, int xOffset, int yOffset, int zOffset, float width, float height, boolean canDamage, boolean canCrush, boolean usesVanillaProjectiles)
	{
		super(parent);
		this.name = partName;
		this.canCrush = canCrush;
		this.canDamage = canDamage;
		this.xOffset = xOffset;
		this.yOffset = yOffset;
		this.zOffset = -zOffset;
		this.usesVanillaProjectiles = usesVanillaProjectiles;
		setPartSize(width, height);
	}

	public void setPartSize(float width, float height)
	{
		if (size != null && size.width == width && size.height == height) return;
		size = EntityDimensions.scalable(width, height);
		refreshDimensions();
	}

	/**Moves the part without leaving any interpolation behind*/
	public void moveTo(double x, double y, double z)
	{
		xo = xOld = getX();
		yo = yOld = getY();
		zo = zOld = getZ();
		setPos(x, y, z);
	}

	/**Parts are not ticked by the world. The titan that owns this part ticks it instead*/
	public void tickPart()
	{
		if (level().isClientSide || usesVanillaProjectiles) return;

		LivingEntity parent = getParent();
		WorldUtil.getEntities(this, getBoundingBox(), IS_PROJECTILE).forEach(projectile ->
		{
			if (projectile instanceof Projectile shot && shot.getOwner() == parent || projectile.isRemoved()) return;

			EventProjectileHitbox event = new EventProjectileHitbox(this, projectile);
			MinecraftForge.EVENT_BUS.post(event);

			switch (event.getResult())
			{
				case ALLOW:
					break;
				case DENY:
					projectile.discard();
					break;
				default:
					Vec3 motion = projectile.getDeltaMovement();
					hurt(damageSources().generic(), (float) motion.lengthSqr() * 2.0F);
					projectile.discard();
			}
		});
	}

	@Override
	public EntityDimensions getDimensions(Pose pose)
	{
		return size == null ? super.getDimensions(pose) : size;
	}

	@Override
	public boolean isPickable()
	{
		return !isRemoved() && getParent().isAlive();
	}

	@Override
	public boolean canBeHitByProjectile()
	{
		return usesVanillaProjectiles && isPickable();
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand)
	{
		return getParent().interact(player, hand);
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source)
	{
		return !canDamage;
	}

	@Override
	public boolean hurt(DamageSource source, float amount)
	{
		return !isInvulnerableTo(source) && getParent().hurt(source, amount);
	}

	@Override
	public boolean is(Entity entity)
	{
		return this == entity || getParent() == entity;
	}

	@Override
	public boolean shouldBeSaved()
	{
		return false;
	}

	@Override
	protected void defineSynchedData() {}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {}
}
