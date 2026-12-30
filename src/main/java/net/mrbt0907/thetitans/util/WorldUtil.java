package net.mrbt0907.thetitans.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.entity.PartEntity;

public class WorldUtil
{
	/**Finds every entity touching the bounding box. Multipart entities are found through their parts and are only returned once.
	 * The searching entity and its own parts are never returned*/
	public static List<Entity> getEntities(Entity entity, @Nullable AABB searchBoundingBox, @Nullable Predicate<Entity> predicate)
	{
		if (searchBoundingBox == null) return new ArrayList<>();
		Entity self = getRoot(entity);
		Set<Entity> entities = new LinkedHashSet<>();

		for (Entity found : entity.level().getEntities(entity, searchBoundingBox, target -> true))
		{
			Entity target = getRoot(found);
			if (target != self && (predicate == null || predicate.test(target)))
				entities.add(target);
		}

		return new ArrayList<>(entities);
	}

	public static List<Entity> getEntities(Entity entity, double radius, @Nullable Predicate<Entity> predicate)
	{
		return getEntities(entity, entity.getBoundingBox().inflate(radius), target -> target.distanceTo(entity) <= radius && (predicate == null || predicate.test(target)));
	}

	/**Returns the entity that owns this part, or the entity itself if it is not a part*/
	public static Entity getRoot(Entity entity)
	{
		return entity instanceof PartEntity<?> part ? part.getParent() : entity;
	}

	public static void spawnLightning(ServerLevel level, double x, double y, double z)
	{
		LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
		if (lightning == null) return;
		lightning.moveTo(x, y, z);
		level.addFreshEntity(lightning);
	}

	/**Attempts to spawn lightning in random open areas around the entity*/
	public static void spawnStorm(Entity source, float radius)
	{
		if (!(source.level() instanceof ServerLevel level)) return;
		RandomSource random = level.random;
		for (int i = 0; i < 20; i++)
		{
			BlockPos pos = BlockPos.containing
			(
				source.getX() + Mth.nextFloat(random, -1.0F, 1.0F) * radius,
				source.getY() + Mth.nextFloat(random, -1.0F, 1.0F) * radius,
				source.getZ() + Mth.nextFloat(random, -1.0F, 1.0F) * radius
			);
			if (!level.isLoaded(pos) || level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= level.getMinBuildHeight()) continue;

			AABB area = EntityType.LIGHTNING_BOLT.getAABB(pos.getX(), pos.getY(), pos.getZ());
			if (level.noCollision(area) && !level.containsAnyLiquid(area))
				spawnLightning(level, pos.getX(), pos.getY(), pos.getZ());
		}
	}
}
