package net.mrbt0907.thetitans.entity.god;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.api.TitanAPI;
import net.mrbt0907.thetitans.config.ConfigMain;
import net.mrbt0907.thetitans.config.TitanOptions;
import net.mrbt0907.thetitans.entity.EntityMultiPart;
import net.mrbt0907.thetitans.entity.EntityUrLightning;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;
import net.mrbt0907.thetitans.network.PacketTargeting;
import net.mrbt0907.thetitans.registries.ItemRegistry;
import net.mrbt0907.thetitans.registries.SoundRegistry;
import net.mrbt0907.thetitans.util.WorldUtil;
import net.mrbt0907.thetitans.util.math.Maths;

public final class EntityWitherzilla extends EntityTitan implements RangedAttackMob, Enemy
{
	private final List<LivingEntity> targets = new ArrayList<>();
	private final float[] headPitches = new float[2];
	private final float[] headRotations = new float[2];
	private int quoteIndex;

	public EntityWitherzilla(EntityType<? extends EntityWitherzilla> type, Level level)
	{
		super(type, level);
		xpReward = getOptions().experience.get();
	}

	private static TitanOptions.Witherzilla getOptions()
	{
		return ConfigMain.tab_titans.tab_witherzilla;
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(getOptions().movement_speed.get());
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getOptions().attack_damage.get());
		getAttribute(Attributes.ARMOR).setBaseValue(getOptions().armor.get());
		getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(getSizeMultiplier() * 1.5D);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt)
	{
		super.readAdditionalSaveData(nbt);
		quoteIndex = nbt.getInt("quoteIndex");
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt)
	{
		super.addAdditionalSaveData(nbt);
		nbt.putInt("quoteIndex", quoteIndex);
	}

	//------- TICK METHODS -------\\

	@Override
	public void aiStep()
	{
		noPhysics = true;
		setNoGravity(true);
		super.aiStep();
		targets.removeIf(target -> !target.isAlive() || target.level() != level());

		LivingEntity primaryTarget = getPrimaryTarget();
		if (level() instanceof ServerLevel level && isAlive())
		{
			updateWorld(level);
			updateMotion(primaryTarget);

			if (primaryTarget != null && tickCount % 20 == 0)
				performRangedAttack(primaryTarget, 0.0F);

			if (tickCount % 10 == 0)
				for (LivingEntity target : List.copyOf(targets))
					if (!(target instanceof Player) && target.isAlive() && Maths.chance(1))
						attackUrLightning(target);

			if (random.nextInt(100) == 0)
				WorldUtil.spawnStorm(this, getSizeMultiplier() * 0.4F);

			if (random.nextInt(250) == 0 && ticksTalked == 0L)
				level.players().forEach(player -> onQuote(player, 4, level.dimension() == TheTitans.DIMENSION_VOID ? stage : stage + 2));
		}

		if (primaryTarget != null)
			getLookControl().setLookAt(primaryTarget.getX(), primaryTarget.getEyeY(), primaryTarget.getZ(), 10.0F, 10.0F);
		for (int i = 0; i < 2; ++i)
			updateHead(i, getTarget() != null ? getTarget() : getTarget(i));
	}

	/**The world is locked into an endless storm*/
	private static void updateWorld(ServerLevel level)
	{
		if (level.getDayTime() != 8000L)
			level.setDayTime(8000L);
		if (!level.getLevelData().isRaining())
			level.setWeatherParameters(0, 1000000, true, true);
	}

	private void updateMotion(@Nullable LivingEntity target)
	{
		Vec3 motion = getDeltaMovement();
		double x = 0.0D;
		double y = Math.min(motion.y * 0.9D, 1.0D);
		double z = 0.0D;
		if (target != null)
		{
			if (getY() > target.getY() + 8.0D)
				y -= 0.2D;
			double distanceX = target.getX() - getX();
			double distanceZ = target.getZ() - getZ();
			double distance = Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
			if (distance > 256.0D)
			{
				double speed = getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.1D;
				x = motion.x + distanceX / distance * speed;
				z = motion.z + distanceZ / distance * speed;
			}
		}
		setDeltaMovement(x, y, z);
	}

	private void updateHead(int index, @Nullable LivingEntity target)
	{
		float rotation = 0.0F;
		float pitch = yBodyRot;
		if (target != null)
		{
			double x = target.getX() - getX();
			double y = target.getEyeY() - getHeadPosY();
			double z = target.getZ() - getZ();
			pitch = (float) (Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90.0F;
			rotation = (float) -(Mth.atan2(y, Math.sqrt(x * x + z * z)) * Mth.RAD_TO_DEG);
		}
		headRotations[index] = Mth.approachDegrees(headRotations[index], rotation, 10.0F);
		headPitches[index] = Mth.approachDegrees(headPitches[index], pitch, 10.0F);
	}

	@Override
	protected void customServerAiStep()
	{
		super.customServerAiStep();
		if (tickCount % 200 != 0) return;

		targets.clear();
		LivingEntity primaryTarget = getTarget();
		for (Entity target : WorldUtil.getEntities(this, getAttributeValue(Attributes.FOLLOW_RANGE), IS_VALID_TARGET))
			if (target != primaryTarget && !isAlliedTo(target))
				targets.add((LivingEntity) target);
		PacketTargeting.sendTargets(level(), this, targets);
	}

	@Override
	protected void tickDeath()
	{
		super.tickDeath();
		if (deathTicks == 1 && level() instanceof ServerLevel level)
		{
			playAmbientSound();
			for (Player player : level.getServer().getPlayerList().getPlayers())
			{
				player.spawnAtLocation(new ItemStack(ItemRegistry.ultimaBlade.get()));
				onQuote(player, 10, 0);
			}
		}
	}

	//------- EVENTS -------\\

	@Override
	protected List<EntityMultiPart> onHitboxCreate(List<EntityMultiPart> hitboxes)
	{
		hitboxes.add(new EntityMultiPart(this, "main", 0, (int) getBbHeight(), 0, getSizeMultiplier(), getSizeMultiplier(), true, false));
		return hitboxes;
	}

	@Override
	protected void dropLoot()
	{
		if (level() instanceof ServerLevel level)
		{
			createBeaconPortal(level, getBlockX(), getBlockZ());
			if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
				dropCustomDeathLoot(damageSources().generic(), 0, true);
		}
	}

	//------- FUNCTIONAL METHODS -------\\

	@Override
	public void performRangedAttack(LivingEntity target, float distanceFactor)
	{
		if (!TitanAPI.isEntityGiant(target))
			attackWitherSkull(target);
		else if (distanceTo(target) < target.getBbWidth() + getBbWidth())
			doHurtTarget(target);
	}

	public void attackUrLightning(Entity entity)
	{
		if (entity == null) return;
		if (!TitanAPI.isEntityGiant(entity))
			entity.push(0.0D, 0.5D, 0.0D);
		level().addFreshEntity(new EntityUrLightning(level(), entity.getX(), entity.getY(), entity.getZ(), false));
	}

	/**The skull has never been added to the world by this attack, so only the sound of it plays*/
	private void attackWitherSkull(LivingEntity target)
	{
		level().levelEvent(null, 1024, blockPosition(), 0);
	}

	private static void createBeaconPortal(ServerLevel level, int posX, int posZ)
	{
		int y = 64;
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++)
				if (x * x + z * z <= 3.5D * 3.5D)
					setBlock(level, posX + x, y - 1, posZ + z, Blocks.BEDROCK);

		for (int i = 0; i <= 3; i++)
			setBlock(level, posX, y + i, posZ, Blocks.BEDROCK);
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
			{
				setBlock(level, posX + x, y + 4, posZ + z, Blocks.DIAMOND_BLOCK);
				if (Math.abs(x) + Math.abs(z) == 1)
				{
					var torch = Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, net.minecraft.core.Direction.fromDelta(x, 0, z));
					level.setBlockAndUpdate(new BlockPos(posX + x, y + 2, posZ + z), torch);
				}
			}
		setBlock(level, posX, y + 5, posZ, Blocks.BEACON);
	}

	private static void setBlock(ServerLevel level, int x, int y, int z, Block block)
	{
		level.setBlockAndUpdate(new BlockPos(x, y, z), block.defaultBlockState());
	}

	//------- GETTER/SETTER METHODS -------\\

	/**Witherzilla is only in its true form while in the overworld*/
	public boolean isInOmegaForm()
	{
		return level().dimension() == Level.OVERWORLD;
	}

	@Nullable
	public LivingEntity getPrimaryTarget()
	{
		LivingEntity target = getTarget();
		return target == null ? getTarget(0) : target;
	}

	@Nullable
	public LivingEntity getTarget(int index)
	{
		return targets.isEmpty() ? null : targets.get(Math.min(index, targets.size() - 1));
	}

	/**Updates the additional targets on the client*/
	public void updateTargets(CompoundTag nbt)
	{
		targets.clear();
		for (String key : nbt.getAllKeys())
			if (level().getEntity(nbt.getInt(key)) instanceof LivingEntity target)
				targets.add(target);
	}

	private double getHeadPosY()
	{
		return getY() + getSizeMultiplier();
	}

	public float getHeadPitch(int headIndex)
	{
		return headPitches[headIndex];
	}

	public float getHeadRotation(int headIndex)
	{
		return headRotations[headIndex];
	}

	//------- OVERRIDES -------\\

	@Override
	public Component getName()
	{
		return tickCount % 3 + random.nextInt(3) == 0
			? Component.translatable("entity.witherzilla.name.true").withStyle(ChatFormatting.OBFUSCATED)
			: Component.translatable("entity.witherzilla.name").withStyle(ChatFormatting.BOLD);
	}

	@Override
	public double getTrueMaxHealth() {return getOptions().health.get();}

	@Override
	public double getMaxStamina() {return Double.MAX_VALUE;}

	@Override
	protected void setStamina(double value) {}

	@Override
	public double getStamina() {return Double.MAX_VALUE;}

	@Override
	protected SoundEvent getAmbientSound() {return SoundRegistry.get("witherzilla.living");}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {return SoundRegistry.get("witherzilla.grunt");}

	@Override
	protected SoundEvent getDeathSound() {return SoundRegistry.get("witherzilla.death");}

	@Override
	public float getSizeMultiplier()
	{
		return (isInOmegaForm() ? getOptions().true_scale : getOptions().scale).get().floatValue();
	}
}
