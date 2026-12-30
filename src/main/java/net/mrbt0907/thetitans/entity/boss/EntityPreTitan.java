package net.mrbt0907.thetitans.entity.boss;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.entity.PartEntity;
import net.mrbt0907.thetitans.config.ConfigMain;
import net.mrbt0907.thetitans.entity.EntityMultiPart;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;
import net.mrbt0907.thetitans.registries.SoundRegistry;
import net.mrbt0907.thetitans.util.DamageSources;
import net.mrbt0907.thetitans.util.WorldUtil;
import net.mrbt0907.thetitans.util.chunk.MobChunkLoader;
import net.mrbt0907.thetitans.util.interfaces.IBossBar;

/**The lesser versions of the titans. They grow stronger by killing others of their kind*/
public abstract class EntityPreTitan extends Mob implements RangedAttackMob, IBossBar, Enemy
{
	private static final EntityDataAccessor<Integer> INVULNERABILITY_TIME = SynchedEntityData.defineId(EntityPreTitan.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(EntityPreTitan.class, EntityDataSerializers.INT);
	public static final int MAX_VARIANT = 63;

	public int attackTimer;
	public int deathTicks;
	/**The strongest titan nearby which this titan follows*/
	private EntityPreTitan topDog;
	/**Covers the entire body. The world only finds large entities near their feet, but is able to find parts anywhere*/
	private final EntityMultiPart body;
	private final EntityMultiPart[] parts;

	protected EntityPreTitan(EntityType<? extends EntityPreTitan> type, Level level)
	{
		super(type, level);
		noCulling = true;
		body = new EntityMultiPart(this, "body", 0, 0, 0, getBbWidth(), getBbHeight(), true, false, true);
		parts = new EntityMultiPart[] {body};
		setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
	}

	public static AttributeSupplier.Builder createAttributes()
	{
		return Mob.createMobAttributes()
			.add(Attributes.ATTACK_DAMAGE)
			.add(Attributes.FOLLOW_RANGE, 200.0D)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
			.add(Attributes.ARMOR, 8.0D)
			.add(Attributes.ARMOR_TOUGHNESS, 4.0D);
	}

	@Override
	protected void defineSynchedData()
	{
		super.defineSynchedData();
		entityData.define(INVULNERABILITY_TIME, 0);
		entityData.define(VARIANT, 0);
	}

	//------- PARTS -------\\

	@Override
	public void setId(int id)
	{
		super.setId(id);
		if (parts != null)
			for (int i = 0; i < parts.length; i++)
				parts[i].setId(id + i + 1);
	}

	@Override
	public boolean isMultipartEntity()
	{
		return true;
	}

	@Override
	public PartEntity<?>[] getParts()
	{
		return parts;
	}

	@Override
	public boolean isPickable()
	{
		return false;
	}

	//------- STATS -------\\

	public abstract double getMobHealth();

	public abstract double getMobAttack();

	public abstract double getMobSpeed();

	/**The type of mob this titan was before it became one*/
	protected abstract EntityType<?> getBaseMob();

	@Nullable
	protected abstract ItemLike getDropItem();

	/**How much stronger the titan is based on how suppressed it is*/
	protected double getStatMultiplier()
	{
		double multiplier = 1.0D;
		if (getVariant() >= 63) multiplier *= 10.0D;
		if (getVariant() >= 31) multiplier *= 5.0D;
		if (getVariant() >= 15) multiplier *= 2.0D;
		if (getVariant() >= 7) multiplier *= 2.0D;
		return multiplier;
	}

	private void updateStats()
	{
		if (level().isClientSide || !isAlive() || !ConfigMain.tab_mobs.scale_stats.get()) return;

		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getMobAttack());
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(getMobSpeed());
		AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
		double health = getMobHealth();
		if (maxHealth.getBaseValue() != health)
		{
			boolean grew = health > maxHealth.getBaseValue();
			maxHealth.setBaseValue(health);
			setHealth(grew ? getMaxHealth() : getHealth());
		}
	}

	public float getSizeMultiplier()
	{
		float size = getVariant() + 1;
		if (getInvulTime() > 0)
			size -= getInvulTime() * 0.02F;
		return Math.max(size, 1.0F);
	}

	public float getBaseWidth() {return 0.5F;}

	public float getBaseHeight() {return 2.0F;}

	public float getBaseEyeHeight() {return 1.74F;}

	/**Lesser titans use the sounds of the mob they were*/
	protected boolean usesVanillaSounds()
	{
		return getSizeMultiplier() <= 7.0F || tickCount <= 1;
	}

	public int getInvulTime()
	{
		return entityData.get(INVULNERABILITY_TIME);
	}

	public void setInvulTime(int time)
	{
		entityData.set(INVULNERABILITY_TIME, time);
	}

	public void setVariant(int type)
	{
		entityData.set(VARIANT, Math.min(type, MAX_VARIANT));
	}

	public int getVariant()
	{
		return entityData.get(VARIANT);
	}

	public int getAttackTimer()
	{
		return attackTimer;
	}

	@Override
	public EntityDimensions getDimensions(Pose pose)
	{
		return EntityDimensions.scalable(getBaseWidth() * getSizeMultiplier(), deathTicks > 100 ? 0.1F : getBaseHeight() * getSizeMultiplier());
	}

	@Override
	protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions)
	{
		return getBaseEyeHeight() * getSizeMultiplier();
	}

	private void updateSize()
	{
		EntityDimensions dimensions = getDimensions(getPose());
		if (dimensions.width != getBbWidth() || dimensions.height != getBbHeight())
			refreshDimensions();
		body.setPartSize(getBbWidth(), getBbHeight());
		setMaxUpStep(getBbHeight() * 0.5F);
	}

	//------- SPAWNING AND SAVING -------\\

	/**Initializes the spawn sequence and makes the titan invulnerable while it grows. Called immediately after spawning*/
	public void ignite()
	{
		setInvulTime(50 * (1 + getVariant()) - 49);
		playAmbientSound();
		playSound(SoundRegistry.get("titan.birth"), 10.0F, 1.0F);
	}

	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag nbt)
	{
		populateDefaultEquipmentSlots(random, difficulty);
		populateDefaultEquipmentEnchantments(random, difficulty);

		int variant = 0;
		while (variant < 6 && random.nextFloat() < 0.5F)
			variant++;
		setVariant(variant);
		ignite();
		updateSize();
		updateStats();
		return super.finalizeSpawn(level, difficulty, reason, data, nbt);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt)
	{
		super.addAdditionalSaveData(nbt);
		nbt.putInt("Invul", getInvulTime());
		nbt.putInt("Variant", getVariant());
		nbt.putInt("DeathTicks", deathTicks);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt)
	{
		super.readAdditionalSaveData(nbt);
		setInvulTime(nbt.getInt("Invul"));
		setVariant(nbt.getInt("Variant"));
		deathTicks = nbt.getInt("DeathTicks");
		updateSize();
	}

	//------- TICK METHODS -------\\

	@Override
	public void tick()
	{
		super.tick();
		body.moveTo(getX(), getY(), getZ());
	}

	@Override
	public void aiStep()
	{
		setAirSupply(getMaxAirSupply());
		super.aiStep();
		invulnerableTime = 0;
		updateMotion();
		lastHurt = Float.MAX_VALUE;
		updateStats();
		updateSize();
		if (attackTimer > 0) --attackTimer;

		if (!level().isClientSide)
		{
			if (isAlive())
				MobChunkLoader.updateLoaded(this);
			else
				MobChunkLoader.stopLoading(this);
		}

		if (getInvulTime() > 0 && deathTicks <= 0)
			tickInvulnerable();
		else if (isAlive())
		{
			heal(0.001F * getSizeMultiplier());
			if (!level().isClientSide)
			{
				updateTopDog();
				crushEntities();
				updateTarget();
			}
		}

		if (getVariant() >= MAX_VARIANT && level() instanceof ServerLevel level)
			tickThunder(level);
	}

	private void updateMotion()
	{
		Vec3 motion = getDeltaMovement();
		double x = Mth.clamp(motion.x, -4.0D, 4.0D);
		double y = Math.min(motion.y - getVariant() * 0.05D, 32.0D);
		double z = Mth.clamp(motion.z, -4.0D, 4.0D);
		if (!onGround() && y <= 0.0D)
		{
			x = 0.0D;
			z = 0.0D;
			y -= 0.01D;
		}

		if (level().isClientSide && x * x + z * z != 0.0D && random.nextInt(5) == 0)
		{
			BlockState state = level().getBlockState(BlockPos.containing(getX(), getY() - 0.2D, getZ()));
			if (!state.isAir())
				level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), getRandomX(0.5D), getBoundingBox().minY + 0.1D, getRandomZ(0.5D), 4.0D * (random.nextFloat() - 0.5D), 0.5D, (random.nextFloat() - 0.5D) * 4.0D);
		}

		double top = level().getMaxBuildHeight() + 44.0D;
		if (getY() > top)
		{
			y = 0.0D;
			setPos(getX(), top, getZ());
		}

		// Titans walk on the bottom of the world instead of falling into the void
		double bottom = level().getMinBuildHeight();
		if (getY() <= bottom)
		{
			setPos(getX(), bottom, getZ());
			setOnGround(true);
			fallDistance = 0.0F;
			y = Math.max(y, 0.0D);
		}
		setDeltaMovement(x, y, z);
	}

	private void tickInvulnerable()
	{
		int time = getInvulTime() - 1;
		spawnBirthParticles();
		setDeltaMovement(Vec3.ZERO);
		walkAnimation.setSpeed(0.0F);
		invulnerableTime = 40;
		setXRot(0.0F);
		tickCount = Math.min(tickCount, 10);
		xo = xOld = getX();
		yo = yOld = getY();
		zo = zOld = getZ();

		if (getInvulTime() % 10 == 0)
		{
			playSound(SoundEvents.PORTAL_TRIGGER, getVariant(), 2.0F - getSizeMultiplier() / 32.0F);
			if (getSizeMultiplier() < 7.0F)
			{
				playHurtSound(damageSources().generic());
				hurtTime = hurtDuration = 10;
			}
		}

		if (!level().isClientSide)
		{
			if (time <= 0)
			{
				level().explode(this, getX(), getY(0.5D), getZ(), getSizeMultiplier() + 2.0F, Level.ExplosionInteraction.NONE);
				level().globalLevelEvent(1023, blockPosition(), 0);
			}
			setInvulTime(time);
		}
	}

	private void updateTopDog()
	{
		if (topDog != null && (!topDog.isAlive() || topDog.level() != level()))
			topDog = null;

		if (topDog == null)
		{
			if (getVariant() < MAX_VARIANT && tickCount % 20 == 0)
				for (Entity entity : level().getEntities(this, getBoundingBox().inflate(256.0D), entity -> entity.getClass() == getClass() && entity.isAlive()))
					if (((EntityPreTitan) entity).getVariant() >= MAX_VARIANT)
						topDog = (EntityPreTitan) entity;
		}
		else if (getTarget() == null)
		{
			getLookControl().setLookAt(topDog, getHeadRotSpeed(), getMaxHeadXRot());
			if (distanceTo(topDog) >= topDog.getBbWidth() + getBbWidth() + 16.0D)
				getMoveControl().setWantedPosition(topDog.getX(), topDog.getY(), topDog.getZ(), 1.0D);
			if (topDog.getTarget() != null)
				setTarget(topDog.getTarget());
		}
	}

	/**Damages and launches everything smaller that touches the titan*/
	private void crushEntities()
	{
		for (Entity entity : WorldUtil.getEntities(this, getBoundingBox().move(getDeltaMovement()).inflate(0.01D), entity -> entity.getBbHeight() <= getBbHeight() * 0.5F && !entity.noPhysics && !(entity instanceof AbstractHurtingProjectile) && entity.canChangeDimensions()))
		{
			if (!entity.getBoundingBox().intersects(getBoundingBox()) || entity.isSpectator()) continue;

			float distance = distanceTo(entity);
			level().playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.25F, 2.0F);
			if (entity instanceof LivingEntity && !(entity instanceof EntityPreTitan))
				entity.hurt(damageSources().mobAttack(this), getSizeMultiplier() * 10.0F - distance);
			if (distance >= 1.0F)
				launch(entity, getSizeMultiplier() * 0.2D, getSizeMultiplier() / 24.0D);
		}
	}

	/**Pushes an entity away from the titan*/
	private void launch(Entity entity, double horizontal, double vertical)
	{
		double x = entity.getX() - getX();
		double z = entity.getZ() - getZ();
		double distance = Math.max(x * x + z * z, 1.0E-4D);
		entity.push(x / distance * horizontal, vertical, z / distance * horizontal);
		entity.hurtMarked = true;
	}

	private void updateTarget()
	{
		LivingEntity attacker = getLastHurtByMob();
		if (attacker != null && getTarget() != attacker && !isAlliedTo(attacker))
			setTarget(attacker);

		LivingEntity target = getTarget();
		float size = getSizeMultiplier();
		if (target != null)
		{
			getLookControl().setLookAt(target, getHeadRotSpeed(), getMaxHeadXRot());
			getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
			if (attackTimer <= 0)
			{
				if (position().add(0.0D, getBbHeight() * 0.5D, 0.0D).distanceTo(target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D)) <= getBbWidth() + target.getBbWidth() + size * 0.8F)
					doHurtTarget(target);
				else
				{
					performRangedAttack(target, 1.0F);
					leapAt(target);
				}
			}

			if (!target.isAlive() || distanceTo(target) > 32.0F * size && topDog == null || isAlliedTo(target))
				setTarget(null);
		}
		else if (topDog == null)
		{
			Player player = level().getNearestPlayer(this, 16.0D * size);
			if (player != null)
				getLookControl().setLookAt(player, getHeadRotSpeed(), getMaxHeadXRot());

			if (random.nextFloat() <= 0.3F)
				for (Entity entity : WorldUtil.getEntities(this, getBoundingBox().inflate(size * 16.0D), entity -> entity instanceof LivingEntity && entity.isAlive()))
					if (random.nextInt(20) == 0 && !isAlliedTo(entity) && !(entity instanceof Player victim && victim.getAbilities().invulnerable))
					{
						setTarget((LivingEntity) entity);
						break;
					}
		}
	}

	private void leapAt(LivingEntity target)
	{
		double height = target.getY() - getY();
		boolean canLeap = target.getY() > getY() + getBbHeight() + target.getBbHeight() + 4.0D || distanceTo(target) <= getBbWidth() + target.getBbWidth() + getSizeMultiplier();
		if (!canLeap || !onGround() || random.nextInt(200 - (int) Math.min(height, 190.0D)) != 0) return;

		jumpFromGround();
		double x = target.getX() - getX();
		double z = target.getZ() - getZ();
		double distance = Math.max(Math.sqrt(x * x + z * z), 1.0E-4D);
		double speed = distance * 0.025D;
		Vec3 motion = getDeltaMovement();
		setDeltaMovement(x / distance * speed * speed + motion.x * 0.5D, motion.y + 1.0D + (height + getBbHeight() + target.getBbHeight() + 4.0D) * 0.1D, z / distance * speed * speed + motion.z * 0.5D);
	}

	/**The odds of any mob in the world getting struck by lightning every half second*/
	protected int getThunderChance() {return 3000;}

	protected float getThunderDamage() {return 500.0F;}

	/**The odds of a lightning storm happening around the titan every tick*/
	protected int getStormChance() {return 400;}

	private void tickThunder(ServerLevel level)
	{
		if (tickCount % 10 == 0)
		{
			List<LivingEntity> victims = new java.util.ArrayList<>();
			for (Entity entity : level.getAllEntities())
				if (entity instanceof LivingEntity victim && victim != this && victim.isAlive() && random.nextInt(getThunderChance()) == 0)
					victims.add(victim);
			for (LivingEntity victim : victims)
			{
				victim.hurt(DamageSources.lightningBolt(level), getThunderDamage());
				WorldUtil.spawnLightning(level, victim.getX(), victim.getY(), victim.getZ());
			}
		}

		if (random.nextInt(getStormChance()) == 0)
			WorldUtil.spawnStorm(this, getSizeMultiplier() * 2.0F);
	}

	private void spawnBirthParticles()
	{
		if (!level().isClientSide) return;
		double x = getX() + (random.nextFloat() - 0.5F) * getBbWidth();
		double y = getY() + random.nextFloat() * getBbHeight();
		double z = getZ() + (random.nextFloat() - 0.5F) * getBbWidth();
		ParticleOptions explosion = getSizeMultiplier() > 8.0F ? ParticleTypes.EXPLOSION_EMITTER : getSizeMultiplier() > 4.0F ? ParticleTypes.EXPLOSION : ParticleTypes.POOF;
		level().addParticle(explosion, x, y, z, 0.0D, 0.0D, 0.0D);
		for (int i = 0; i <= getSizeMultiplier() + 8; ++i)
			level().addParticle(ParticleTypes.FIREWORK, x, y, z, 0.0D, 0.0D, 0.0D);
	}

	//------- COMBAT -------\\

	@Override
	public boolean doHurtTarget(Entity target)
	{
		if (!isAlive()) return false;
		DamageSource source = getAttackSource();
		if (target instanceof EnderDragon dragon && dragon.getHealth() > 1.0F)
		{
			source = damageSources().explosion(this, this);
			level().explode(null, target.getX(), target.getY() + 2.0D, target.getZ(), 3.0F, Level.ExplosionInteraction.MOB);
		}

		int damage = (int) getAttributeValue(Attributes.ATTACK_DAMAGE);
		boolean isGiant = target.getEyeHeight() >= 8.0F || target.getBbHeight() >= 8.0F || target instanceof EntityPreTitan || target instanceof EntityTitan;
		if (!target.hurt(source, damage * (isGiant ? 20.0F : 1.0F))) return false;

		swing(InteractionHand.MAIN_HAND);
		doEnchantDamageEffects(this, target);
		attackTimer = 20;
		level().broadcastEntityEvent(this, (byte) 4);
		if (!(target instanceof EntityPreTitan))
			attackWithAdditionalEffects(target);
		for (Entity entity : WorldUtil.getEntities(this, target.getBoundingBox().inflate(getSizeMultiplier() * 0.25D + 1.0D), entity -> !(entity instanceof AbstractHurtingProjectile)))
		{
			entity.hurt(damageSources().mobAttack(this), damage * 0.25F);
			attackWithAdditionalEffects(entity);
		}
		return true;
	}

	/**Stronger titans are able to ignore more types of protection*/
	private DamageSource getAttackSource()
	{
		if (getVariant() >= 63) return DamageSources.source(level(), DamageSources.PROTO_TITAN_OMNIPOTENT, this);
		if (getVariant() >= 47) return DamageSources.source(level(), DamageSources.PROTO_TITAN_ABSOLUTE, this);
		if (getVariant() >= 31) return DamageSources.source(level(), DamageSources.PROTO_TITAN_PIERCING, this);
		return damageSources().mobAttack(this);
	}

	public void attackWithAdditionalEffects(Entity entity)
	{
		double amount = getSizeMultiplier() / 16.0D;
		if (level().getDifficulty() == Difficulty.EASY)
			amount *= 0.75D;
		if (level().getDifficulty() == Difficulty.HARD)
			amount *= 1.5D;
		if (entity instanceof LivingEntity living)
			amount *= 2.0D - living.getAttributeBaseValue(Attributes.KNOCKBACK_RESISTANCE);

		float yaw = getYHeadRot() * Mth.DEG_TO_RAD;
		Vec3 motion = entity.getDeltaMovement();
		entity.setDeltaMovement(motion.x / 3.0D - Mth.sin(yaw) * amount, motion.y / 2.0D + amount, motion.z / 3.0D + Mth.cos(yaw) * amount);
		entity.hasImpulse = true;
		entity.hurtMarked = true;
	}

	@Override
	public void performRangedAttack(LivingEntity target, float distanceFactor) {}

	/**Titans absorb the power of others of their kind*/
	@Override
	public boolean killedEntity(ServerLevel level, LivingEntity victim)
	{
		boolean result = super.killedEntity(level, victim);
		if (victim instanceof EntityPreTitan titan && titan.getClass() == getClass())
		{
			if (getVariant() >= MAX_VARIANT)
				heal(titan.getMaxHealth());
			else
			{
				setVariant(getVariant() + titan.getVariant() + 1);
				setInvulTime(50 * (titan.getVariant() + 1));
				++titan.deathTicks;
				titan.discard();
			}
		}
		return result;
	}

	@Override
	public boolean hurt(DamageSource source, float amount)
	{
		if (isInvulnerableTo(source) || source.getEntity() == null || isAlliedTo(source.getEntity())) return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean isAlliedTo(Entity entity)
	{
		if (entity == this) return true;
		if (entity instanceof EntityPreTitan titan)
		{
			if (titan.getInvulTime() > 1) return true;
			if (titan.getClass() == getClass() && (getVariant() >= MAX_VARIANT || topDog != null || titan.getVariant() >= MAX_VARIANT)) return true;
		}
		return super.isAlliedTo(entity);
	}

	@Override
	public void handleEntityEvent(byte id)
	{
		if (id == 4)
			attackTimer = 20;
		else
			super.handleEntityEvent(id);
	}

	/**Titans create a shockwave when they land*/
	@Override
	public boolean causeFallDamage(float distance, float multiplier, DamageSource source)
	{
		float size = getSizeMultiplier();
		if (distance > 2.0F * size)
		{
			playSound(SoundEvents.GENERIC_EXPLODE, distance, getVoicePitch() / size);
			if (!level().isClientSide)
				for (Entity entity : WorldUtil.getEntities(this, getBoundingBox().inflate(size * 2.0D + distance), entity -> !entity.isSpectator()))
				{
					float range = distanceTo(entity);
					if (entity instanceof LivingEntity && range > 0.0F && multiplier > 0.0F)
						entity.hurt(damageSources().mobAttack(this), 100.0F * distance - range * size * multiplier);
					launch(entity, size * (0.5D + distance * 0.05D), size * (0.1D + distance * 0.01D) + 1.5D + distance * 0.01D - range * 0.1D);
				}
		}
		return false;
	}

	//------- DEATH -------\\

	@Override
	protected void tickDeath()
	{
		++deathTicks;
		hurtTime = 20;
		setDeltaMovement(0.0D, getDeltaMovement().y - 1.0D, 0.0D);
		walkAnimation.setSpeed(0.0F);
		invulnerableTime = 40;
		tickCount = Math.min(tickCount, 10);
		setXRot(deathTicks <= 15 ? 50.0F : deathTicks <= 25 ? 55.0F - deathTicks * 5.0F : -30.0F);

		if (deathTicks == 1)
		{
			tickCount = 2;
			if (level() instanceof ServerLevel level)
			{
				level.playSound(null, blockPosition(), getDeathSound(), getSoundSource(), getSoundVolume(), getVoicePitch());
				if (topDog != null)
				{
					topDog.killedEntity(level, this);
					discard();
					return;
				}
			}
		}

		if (deathTicks == 100 && !level().isClientSide)
			level().playSound(null, blockPosition(), SoundRegistry.get("titan.fall"), getSoundSource(), getSoundVolume(), getSizeMultiplier() >= 23.0F ? 0.75F : 1.0F);

		if (deathTicks >= 140)
		{
			if (getVariant() <= 0)
				finishDeath();
			else
				shrink();
		}

		if (deathTicks >= 60)
			deathTime = Math.min(deathTime + 1, 50);
		else
		{
			deathTime = 0;
			spawnBirthParticles();
		}
	}

	private void finishDeath()
	{
		spawnAnim();
		if (!(level() instanceof ServerLevel level)) return;

		setInvulTime(0);
		playSound(SoundEvents.END_PORTAL_SPAWN, getVariant(), 2.0F - getSizeMultiplier() / 32.0F);
		level.explode(this, getX(), getY(), getZ(), 6.0F, Level.ExplosionInteraction.NONE);
		for (int i = 0; i < 5; i++)
			dropFewItems(4);
		dropCustomDeathLoot(getDeathSource(), 100, true);
		giveExperience(level, xpReward);
		discard();
	}

	/**Titans drop items as they slowly fade away*/
	private void shrink()
	{
		if (level() instanceof ServerLevel level)
		{
			if (shouldDropLoot() && level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
			{
				dropFewItems(0);
				giveExperience(level, xpReward / 50);
			}

			if (getInvulTime() > 50)
			{
				setVariant(getVariant() - 1);
				setInvulTime(1);
			}
			else
				setInvulTime(getInvulTime() + 1);
		}
		else
		{
			double spread = getSizeMultiplier() * 0.05D;
			for (int i = 0; i <= getSizeMultiplier() * 5.0F; ++i)
				level().addParticle(ParticleTypes.FIREWORK, true, getRandomX(spread), getY() + 0.25D, getRandomZ(spread), 0.0D, random.nextDouble() * 20.0D, 0.0D);
		}
	}

	private DamageSource getDeathSource()
	{
		DamageSource source = getLastDamageSource();
		return source != null ? source : damageSources().generic();
	}

	private static void giveExperience(ServerLevel level, int amount)
	{
		level.players().forEach(player -> player.giveExperiencePoints(amount));
	}

	@Override
	protected void dropAllDeathLoot(DamageSource source)
	{
		int looting = ForgeHooks.getLootingLevel(this, source.getEntity(), source);
		boolean recentlyHit = lastHurtByPlayerTime > 0;
		captureDrops(new java.util.ArrayList<>());
		if (shouldDropLoot() && level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
			dropFewItems(looting);
		var drops = captureDrops(null);
		if (!ForgeHooks.onLivingDrops(this, source, drops, looting, recentlyHit))
			drops.forEach(level()::addFreshEntity);
	}

	private void dropFewItems(int looting)
	{
		ItemLike item = getDropItem();
		if (item == null) return;
		int amount = random.nextInt(3) + (looting > 0 ? random.nextInt(looting + 1) : 0);
		for (int i = 0; i < amount; i++)
			spawnAtLocation(new ItemStack(item), 0.0F);
	}

	/**Launches the item into the air*/
	@Nullable
	@Override
	public ItemEntity spawnAtLocation(ItemStack stack, float offsetY)
	{
		if (stack.isEmpty() || level().isClientSide) return null;
		ItemEntity item = new ItemEntity(level(), getX(), getY() + 0.25D + offsetY, getZ(), stack);
		item.setInvulnerable(true);
		item.setDeltaMovement(random.nextDouble() * 0.1D - 0.05D, 1.0D + random.nextDouble() * 2.0D, random.nextDouble() * 0.1D - 0.05D);
		if (captureDrops() != null)
			captureDrops().add(item);
		else
			level().addFreshEntity(item);
		return item;
	}

	@Override
	public void kill()
	{
		discard();
	}

	@Override
	public void remove(RemovalReason reason)
	{
		if (reason.shouldDestroy())
		{
			if (level().isClientSide)
				spawnRemovalParticles();
			else
				MobChunkLoader.stopLoading(this);
		}
		super.remove(reason);
	}

	private void spawnRemovalParticles()
	{
		if (!isDeadOrDying()) return;
		for (int i = 0; i < getBbWidth() + getBbHeight() * 20.0F; ++i)
		{
			double x = getBlockX() + random.nextFloat();
			double y = getBlockY() + random.nextFloat();
			double z = getBlockZ() + random.nextFloat();
			Vec3 offset = new Vec3(x - getX(), y - getY(), z - getZ());
			double distance = Math.max(offset.length(), 1.0E-4D);
			Vec3 motion = offset.scale(0.5D / (distance / getBbHeight() + 0.1D) * (random.nextFloat() * random.nextFloat() + 0.3F) / distance);
			level().addParticle(ParticleTypes.POOF, (x + getX()) / 2.0D, (y + getEyeY()) / 2.0D, (z + getZ()) / 2.0D, motion.x, motion.y, motion.z);
			level().addParticle(ParticleTypes.SMOKE, (x + getX()) / 2.0D, (y + getEyeY()) / 2.0D, (z + getZ()) / 2.0D, motion.x, motion.y, motion.z);
			level().addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, motion.x, motion.y, motion.z);
		}
	}

	//------- NAME AND SOUNDS -------\\

	@Nullable
	protected Component getSuppression()
	{
		int level = getVariant() >= 63 ? 1 : getVariant() >= 31 ? 2 : getVariant() >= 15 ? 3 : getVariant() >= 7 ? 4 : 0;
		return level == 0 ? null : Component.translatable("entity.suppression." + level + ".name");
	}

	protected MutableComponent getBaseName()
	{
		Component customName = getCustomName();
		return customName != null ? customName.copy() : getBaseMob().getDescription().copy();
	}

	/**The name of the titan when it is strong enough to be considered as one*/
	protected MutableComponent getTitanName()
	{
		return getBaseName().append(" ").append(Component.translatable("entity.titan.name"));
	}

	@Override
	public Component getName()
	{
		Component suppression = getSuppression();
		if (suppression != null)
			return getTitanName().append(" ").append(suppression);
		return getBaseName().append(" ").append(Component.translatable("entity.demi.name")).append("-").append(Component.translatable("entity.titan.name"));
	}

	@Override
	protected float getSoundVolume()
	{
		return getSizeMultiplier();
	}

	@Override
	public float getVoicePitch()
	{
		return (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F - getSizeMultiplier() * 0.015F + (getSizeMultiplier() > 7.0F ? 0.325F : 0.0F);
	}

	@Override
	public SoundSource getSoundSource()
	{
		return SoundSource.HOSTILE;
	}

	//------- BOSS BAR -------\\

	@Override
	public double getBarHealth() {return getHealth();}

	@Override
	public double getBarMaxHealth() {return getMaxHealth();}

	@Override
	public String getBarName() {return getDisplayName().getString();}

	@Override
	public boolean isBarDead() {return isRemoved();}

	//------- OVERRIDES -------\\

	@Override
	public boolean canBeCollidedWith() {return isAlive();}

	@Override
	public boolean canChangeDimensions() {return false;}

	@Override
	protected boolean canRide(Entity vehicle) {return false;}

	@Override
	public boolean requiresCustomPersistence() {return true;}

	@Override
	public void makeStuckInBlock(BlockState state, Vec3 speed) {}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {return false;}

	@Override
	public void thunderHit(ServerLevel level, LightningBolt lightning) {}

	@Override
	public boolean ignoreExplosion() {return true;}

	@Override
	public boolean isInWater() {return false;}

	@Override
	public boolean isInWaterOrRain() {return false;}

	@Override
	public boolean isInLava() {return false;}

	@Override
	public boolean isPushedByFluid() {return false;}

	@Override
	protected boolean isAffectedByFluids() {return false;}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance)
	{
		double size = getBoundingBox().getSize();
		double range = (Double.isNaN(size) ? 1.0D : size) * 64.0D * getSizeMultiplier();
		return distance < range * range;
	}
}
