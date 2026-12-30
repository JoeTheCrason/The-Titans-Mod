package net.mrbt0907.thetitans.entity.titan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.entity.PartEntity;
import net.mrbt0907.thetitans.client.ClientHooks;
import net.mrbt0907.thetitans.config.ConfigMain;
import net.mrbt0907.thetitans.entity.EntityMultiPart;
import net.mrbt0907.thetitans.registries.EntityRegistry;
import net.mrbt0907.thetitans.registries.SoundRegistry;
import net.mrbt0907.thetitans.util.DamageSources;
import net.mrbt0907.thetitans.util.TranslateUtil;
import net.mrbt0907.thetitans.util.WorldUtil;
import net.mrbt0907.thetitans.util.chunk.MobChunkLoader;
import net.mrbt0907.thetitans.util.math.Maths;
import net.mrbt0907.thetitans.util.math.Vec;

/**The base of all true titans. Health is stored with double precision and can only be lowered by dealing damage*/
public abstract class EntityTitan extends Mob
{
	public static final Predicate<Entity> IS_NOT_TITAN = entity -> !(entity instanceof EntityTitan);
	public static final Predicate<Entity> IS_VALID_TARGET = entity -> entity instanceof LivingEntity && entity.isAlive() && !entity.isSpectator();

	protected final EntityMultiPart[] hitboxes;
	protected int deathTicks;
	protected int stage;
	protected double previousDamage;
	protected Entity previousAttackingEntity;
	protected long ticksTalked;
	private int hurtResistance = 25;
	/**The strength of each camera shake and the tick it ends on*/
	protected final Map<Float, Integer> cameraShakeDuration = new HashMap<>();

	protected EntityTitan(EntityType<? extends EntityTitan> type, Level level)
	{
		super(type, level);
		noCulling = true;
		hitboxes = onHitboxCreate(new ArrayList<>()).toArray(EntityMultiPart[]::new);
		setId(ENTITY_COUNTER.getAndAdd(hitboxes.length + 1) + 1);
		applyEntityAttributes();
		getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(getTrueMaxHealth());
		setStamina(getMaxStamina());
	}

	public static AttributeSupplier.Builder createAttributes()
	{
		return Mob.createMobAttributes()
			.add(Attributes.ATTACK_DAMAGE)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
			.add(Attributes.FOLLOW_RANGE, 512.0D)
			.add(EntityRegistry.HEALTH.get())
			.add(EntityRegistry.STAMINA.get());
	}

	/**Applies attributes that depend on the config*/
	protected void applyEntityAttributes()
	{
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(getTrueMaxHealth());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt)
	{
		super.readAdditionalSaveData(nbt);
		applyEntityAttributes();
		if (nbt.contains("healthTitan"))
		{
			getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(Math.min(nbt.getDouble("healthTitan"), getTrueMaxHealth()));
			setStamina(nbt.getDouble("stamina"));
			stage = nbt.getInt("stage");
			deathTicks = nbt.getInt("deathTicks");
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt)
	{
		super.addAdditionalSaveData(nbt);
		nbt.putDouble("healthTitan", getTrueHealth());
		nbt.putDouble("stamina", getStamina());
		nbt.putInt("stage", stage);
		nbt.putInt("deathTicks", deathTicks);
	}

	//------- TICK METHODS -------\\

	@Override
	public void tick()
	{
		super.tick();
		onHitboxUpdate();
		if (isStunned())
			onStunUpdate();

		if (level().isClientSide && !cameraShakeDuration.isEmpty())
		{
			cameraShakeDuration.keySet().forEach(strength -> shakeCamera(getSoundVolume(), strength));
			cameraShakeDuration.values().removeIf(end -> tickCount >= end);
		}
	}

	@Override
	public void aiStep()
	{
		super.aiStep();
		lastHurt = Integer.MAX_VALUE;
		hurtResistance = isStunned() ? 5 : 25;
		setMaxUpStep(getBbHeight() * 0.5F);
		if (ticksTalked > 0L)
			ticksTalked--;

		Vec3 motion = getDeltaMovement();
		double top = level().getMaxBuildHeight() + 44.0D;
		double bottom = level().getMinBuildHeight();
		if (getY() > top)
		{
			setDeltaMovement(motion.x, 0.0D, motion.z);
			setPos(getX(), top, getZ());
		}
		else if (getY() <= bottom)
		{
			setPos(getX(), bottom, getZ());
			setOnGround(true);
			fallDistance = 0.0F;
			setDeltaMovement(motion.x, Math.max(motion.y, 0.0D), motion.z);
		}

		if (!level().isClientSide)
		{
			if (isAlive())
				MobChunkLoader.updateLoaded(this);
			else
				MobChunkLoader.stopLoading(this);
		}

		updateTarget();
		updateSwingTime();
	}

	private void updateTarget()
	{
		if (!isAlive()) return;
		LivingEntity target = getTarget();
		if (target == null)
		{
			for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(100.0D), EntitySelector.ENTITY_STILL_ALIVE.and(EntitySelector.NO_CREATIVE_OR_SPECTATOR)))
				if (distanceTo(entity) <= 200.0F && !(entity instanceof AmbientCreature) && entity.getClass() != getClass())
				{
					setTarget(entity);
					break;
				}
			return;
		}

		if (!target.isAlive() || target.level() != level())
		{
			setTarget(null);
			return;
		}

		getLookControl().setLookAt(target, 1.0F, 1.0F);
		if (level().isClientSide || !ConfigMain.tab_other.enable_nightmare_mode.get()) return;

		if (target instanceof Mob && !(target instanceof EntityTitan) && target.getMaxHealth() > 1.0E9F)
		{
			level().playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, getSoundSource(), 2.0F, 1.0F + random.nextFloat());
			if (target.getHealth() <= 1.0F)
			{
				level().explode(this, target.getX(), target.getY(), target.getZ(), 14.0F, Level.ExplosionInteraction.NONE);
				target.discard();
			}
		}
		else if (target instanceof ServerPlayer player && player.getAbilities().invulnerable && !player.getAbilities().instabuild)
			player.connection.disconnect(TranslateUtil.translate("event.kick.cheat"));
	}

	/**Called upon entity creation to register hitboxes for the titan. Fields of subclasses are not initialized yet when this is called*/
	protected abstract List<EntityMultiPart> onHitboxCreate(List<EntityMultiPart> hitboxes);

	@Override
	protected void tickDeath()
	{
		if (isAlive()) return;

		if (deathTicks == 0)
		{
			shakeCamera(getSoundVolume(), 0.25F, 100);
			playSound(getDeathSound(), getSoundVolume(), getVoicePitch());
		}
		hurtTime = hurtDuration = 10;
		spawnAnim();
		setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
		yHeadRot += 10.0F;
		yBodyRot = yHeadRot;
		setYRot(yHeadRot);
		setTarget(null);

		if (deathTicks > 200 && !level().isClientSide)
			discard();
		deathTicks++;
	}

	@Override
	public void die(DamageSource source)
	{
		if (isAlive() || dead || ForgeHooks.onLivingDeath(this, source)) return;
		dead = true;
		if (!(source.getEntity() instanceof LivingEntity killer) || !(level() instanceof ServerLevel level)) return;

		TranslateUtil.sendChatAll("entity.titan.kill", getName(), killer.getName());
		int looting = ForgeHooks.getLootingLevel(this, killer, source);
		boolean recentlyHit = lastHurtByPlayerTime > 0;
		captureDrops(new ArrayList<>());
		if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
		{
			dropFromLootTable(source, recentlyHit);
			dropCustomDeathLoot(source, looting, recentlyHit);
		}
		var drops = captureDrops(null);
		if (!ForgeHooks.onLivingDrops(this, source, drops, looting, recentlyHit))
			drops.forEach(level::addFreshEntity);

		if (deathScore >= 0)
			killer.awardKillScore(this, deathScore, source);
		killer.killedEntity(level, this);
		level.broadcastEntityEvent(this, (byte) 3);
	}

	protected void onStunUpdate() {}

	protected void onHitboxUpdate()
	{
		for (EntityMultiPart hitbox : hitboxes)
		{
			hitbox.tickPart();
			Vec pos = Maths.rotate(new Vec(getX(), getZ()), new Vec(hitbox.xOffset, hitbox.zOffset), yBodyRot * Mth.DEG_TO_RAD);
			hitbox.moveTo(pos.posX, getY() + hitbox.yOffset, pos.posZ);
			if (hitbox.canCrush && isAlive())
				onCrushingEntity(hitbox.getBoundingBox());
		}
	}

	protected void onCrushingEntity(AABB boundingBox)
	{
		if (level().isClientSide || getDeltaMovement().lengthSqr() <= 0.1D) return;
		WorldUtil.getEntities(this, boundingBox, IS_NOT_TITAN).forEach(entity ->
		{
			if (entity instanceof LivingEntity && entity.onGround())
				entity.hurt(damageSources().mobAttack(this), 10.0F);
		});
	}

	//------- EVENTS -------\\

	/**Sends dialog to the player depending on what index is set.<br>
	 * 0 - On Spawn<br>
	 * 1 - On Failed Spawn<br>
	 * 2 - On Hit By Player<br>
	 * 3 - On Hit<br>
	 * 4 - On Living Tick<br>
	 * 10 - On Death*/
	public void onQuote(Player player, int index, int subIndex) {}

	/**Runs when the titan disappears after dying*/
	protected abstract void dropLoot();

	//------- FUNCTIONAL METHODS -------\\

	public boolean attackChoosenEntity(Entity victim, float damage, int knockbackAmount, boolean bypass)
	{
		if (victim == null || isEntityBlacklisted(victim)) return false;
		DamageSource source = DamageSources.causeTitanDamage(this, bypass);
		if (!bypass && victim.isInvulnerableTo(source)) return false;

		damage *= switch (level().getDifficulty())
		{
			case HARD -> 1.5F;
			case EASY -> 0.5F;
			case PEACEFUL -> 0.25F;
			default -> 1.0F;
		};

		victim.invulnerableTime = 0;
		knockbackAmount += EnchantmentHelper.getKnockbackBonus(this);
		int fireAspect = EnchantmentHelper.getFireAspect(this);
		if (fireAspect > 0)
			victim.setSecondsOnFire(fireAspect * 100);
		if (victim instanceof LivingEntity living)
			damage = Mth.clamp(damage + EnchantmentHelper.getDamageBonus(getMainHandItem(), living.getMobType()), 0.0F, Float.MAX_VALUE);
		if (knockbackAmount > 0)
		{
			float yaw = yBodyRot * Mth.DEG_TO_RAD;
			double strength = (1 + knockbackAmount) * 0.2D;
			victim.push(-Mth.sin(yaw) * strength, random.nextDouble() + strength, Mth.cos(yaw) * strength);
			victim.hurtMarked = true;
		}

		victim.hurt(source, damage);
		return true;
	}

	/**Shakes the camera of the client based on how far they are from the titan. Does nothing on the server*/
	public void shakeCamera(double distance, float strength)
	{
		shakeCamera(distance, strength, 0);
	}

	public void shakeCamera(double distance, float strength, int duration)
	{
		if (!level().isClientSide) return;
		ClientHooks.shakeCamera(this, getSizeMultiplier(), strength);
		if (duration > 0)
			cameraShakeDuration.merge(strength, duration + tickCount, Math::max);
	}

	//------- GETTER/SETTER METHODS -------\\

	public abstract double getTrueMaxHealth();

	public abstract double getMaxStamina();

	public abstract float getSizeMultiplier();

	@Override
	protected abstract SoundEvent getHurtSound(DamageSource source);

	@Override
	protected abstract SoundEvent getDeathSound();

	@Override
	protected abstract SoundEvent getAmbientSound();

	@Override
	protected SoundEvent getSwimSound() {return SoundEvents.HOSTILE_SWIM;}

	@Override
	protected SoundEvent getSwimSplashSound() {return SoundEvents.HOSTILE_SPLASH;}

	protected SoundEvent getSpawnSound() {return SoundRegistry.get("titan.birth");}

	@Override
	protected float getSoundVolume() {return 1000.0F;}

	/**Mobs only run this on the server, so the client is told to shake with an entity event*/
	@Override
	public void playAmbientSound()
	{
		if (!level().isClientSide)
			level().broadcastEntityEvent(this, EVENT_AMBIENT_SHAKE);
		super.playAmbientSound();
	}

	private static final byte EVENT_AMBIENT_SHAKE = 100;

	@Override
	public void handleEntityEvent(byte id)
	{
		if (id == EVENT_AMBIENT_SHAKE)
			shakeCamera(getSoundVolume(), 0.15F, 40);
		else
			super.handleEntityEvent(id);
	}

	@Override
	public void handleDamageEvent(DamageSource source)
	{
		super.handleDamageEvent(source);
		shakeCamera(getSoundVolume(), 0.15F);
	}

	public final double getTrueHealth()
	{
		return getAttributeValue(EntityRegistry.HEALTH.get());
	}

	@Override
	public float getHealth()
	{
		return (float) Math.min(getTrueHealth(), Float.MAX_VALUE);
	}

	/**Raises the health of the titan. Attempting to lower the health does nothing*/
	@Override
	public void setHealth(float health)
	{
		double current = getTrueHealth();
		double max = getTrueMaxHealth();
		if (current > max)
			getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(max);
		else if (current < health)
			getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(Math.min(health, max));
	}

	@Override
	public void heal(float value)
	{
		if (isAlive())
			getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(Math.min(getTrueHealth() + Math.abs(value), getTrueMaxHealth()));
	}

	public boolean isStunned()
	{
		return getStamina() <= 0.0D;
	}

	protected void setStamina(double value)
	{
		getAttribute(EntityRegistry.STAMINA.get()).setBaseValue(value);
	}

	public double getStamina()
	{
		return getAttributeValue(EntityRegistry.STAMINA.get());
	}

	public double getAttackDamage()
	{
		return getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	protected boolean isEntityBlacklisted(Entity entity)
	{
		return entity instanceof FallingBlockEntity || entity instanceof ItemEntity || entity instanceof ExperienceOrb;
	}

	//------- OVERRIDES -------\\

	@Override
	public void setId(int id)
	{
		super.setId(id);
		if (hitboxes != null)
			for (int i = 0; i < hitboxes.length; i++)
				hitboxes[i].setId(id + i + 1);
	}

	@Override
	public boolean isMultipartEntity() {return true;}

	@Override
	public PartEntity<?>[] getParts() {return hitboxes;}

	@Override
	public boolean isAlive()
	{
		return !isRemoved() && getTrueHealth() > 0.0D;
	}

	@Override
	public boolean hurt(DamageSource source, float amount)
	{
		if (level().isClientSide || !isAlive() || isInvulnerableTo(source)) return false;
		Entity attacker = source.getEntity();
		if (attacker != null && attacker == getVehicle()) return false;

		if (attacker != null && amount <= 100.0F)
		{
			previousAttackingEntity = attacker;
			level().players().forEach(player -> onQuote(player, 3, 0));
		}
		if (ConfigMain.tab_other.enable_nightmare_mode.get() && amount <= 100.0F) return false;

		previousAttackingEntity = attacker;
		boolean isNewHit = invulnerableTime <= hurtResistance / 2;
		if (isNewHit)
		{
			invulnerableTime = hurtResistance;
			lastHurt = amount;
			actuallyHurt(source, amount);
		}
		else
		{
			if (amount <= lastHurt) return false;
			float damage = amount - lastHurt;
			lastHurt = amount;
			actuallyHurt(source, damage);
		}

		if (attacker instanceof LivingEntity living)
		{
			setTarget(living);
			setLastHurtByMob(living);
			lastHurtByPlayer = living instanceof Player player ? player : null;
		}
		if (attacker != null)
			lastHurtByPlayerTime = 200;
		if (isNewHit)
			level().broadcastDamageEvent(this, source);

		if (!isAlive())
			die(source);
		else if (isNewHit)
			playHurtSound(source);
		return true;
	}

	@Override
	protected void actuallyHurt(DamageSource source, float damage)
	{
		if (isInvulnerableTo(source)) return;

		damage = ForgeHooks.onLivingHurt(this, source, damage);
		if (damage <= 0.0F)
		{
			previousDamage = 0.0D;
			return;
		}

		damage = getDamageAfterMagicAbsorb(source, damage);
		previousDamage = damage;
		float absorbed = Math.min(damage, getAbsorptionAmount());
		setAbsorptionAmount(getAbsorptionAmount() - absorbed);
		damage = ForgeHooks.onLivingDamage(this, source, damage - absorbed);
		if (damage > 0.0F)
		{
			getCombatTracker().recordDamage(source, damage);
			getAttribute(EntityRegistry.HEALTH.get()).setBaseValue(getTrueHealth() - damage);
		}

		if (ticksTalked == 0L)
		{
			int index = source.getEntity() instanceof Player ? 2 : 3;
			int subIndex = previousDamage >= 5000000.0D ? 3 : previousDamage >= 750000.0D ? 2 : previousDamage > 100.0D ? 1 : 0;
			level().players().forEach(player -> onQuote(player, index, subIndex));
		}
	}

	/**Titans are immune to the kill command*/
	@Override
	public void kill()
	{
		if (!isAlive())
			discard();
	}

	/**Titans can only be removed from the world by killing them*/
	@Override
	public void remove(RemovalReason reason)
	{
		if (reason.shouldDestroy() && level() instanceof ServerLevel level)
		{
			if (isAlive() || deathTicks <= 0) return;
			level.players().forEach(player -> onQuote(player, 10, 0));
			level.explode(this, getX(), getY() + 3.0D, getZ(), 0.0F, Level.ExplosionInteraction.NONE);
			dropLoot();
			MobChunkLoader.stopLoading(this);
		}
		super.remove(reason);
	}

	@Override
	public boolean doHurtTarget(Entity victim)
	{
		attackChoosenEntity(victim, (float) getAttackDamage(), 1, false);
		getLookControl().setLookAt(victim, 180.0F, getMaxHeadXRot());
		return true;
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source)
	{
		if (DamageSources.isTitanDamage(source)) return false;
		if (ConfigMain.tab_other.enable_nightmare_mode.get() && (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.WITCH_RESISTANT_TO) || source.is(DamageTypeTags.IS_PROJECTILE))) return true;
		return source.is(DamageTypeTags.BYPASSES_EFFECTS) || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.FALLING_ANVIL) || source.is(DamageTypes.FALLING_BLOCK) || super.isInvulnerableTo(source);
	}

	@Override
	protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions)
	{
		return getSizeMultiplier();
	}

	@Override
	public boolean isPickable() {return false;}

	@Override
	public boolean isPushable() {return false;}

	@Override
	public boolean canChangeDimensions() {return false;}

	@Override
	public void makeStuckInBlock(BlockState state, Vec3 speed) {}

	@Override
	public int getMaxSpawnClusterSize() {return 1;}

	@Override
	public boolean requiresCustomPersistence() {return true;}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {return false;}

	@Override
	public boolean displayFireAnimation() {return false;}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {return true;}
}
