package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.mrbt0907.thetitans.entity.boss.EntityZombieTitanProto;

public class RenderZombieTitanProto extends AbstractRenderZombieTitan<EntityZombieTitanProto>
{
	public RenderZombieTitanProto(EntityRendererProvider.Context context)
	{
		super(context, ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_INNER_ARMOR, ModelLayers.ZOMBIE_OUTER_ARMOR, "textures/entity/zombie/zombie.png");
	}
}
