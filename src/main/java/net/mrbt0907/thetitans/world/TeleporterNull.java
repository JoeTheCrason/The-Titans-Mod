package net.mrbt0907.thetitans.world;

import java.util.function.Function;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

/**Moves entities between dimensions without making a portal*/
public class TeleporterNull implements ITeleporter
{
	@Override
	public PortalInfo getPortalInfo(Entity entity, ServerLevel level, Function<ServerLevel, PortalInfo> defaultInfo)
	{
		return new PortalInfo(new Vec3(Mth.floor(entity.getX()), Mth.floor(entity.getY()) - 1, Mth.floor(entity.getZ())), Vec3.ZERO, entity.getYRot(), 0.0F);
	}

	@Override
	public Entity placeEntity(Entity entity, ServerLevel currentLevel, ServerLevel level, float yaw, Function<Boolean, Entity> repositionEntity)
	{
		return repositionEntity.apply(false);
	}
}
