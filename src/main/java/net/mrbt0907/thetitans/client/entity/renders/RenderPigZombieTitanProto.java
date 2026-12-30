package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.mrbt0907.thetitans.entity.boss.EntityPigZombieTitanProto;

public class RenderPigZombieTitanProto extends AbstractRenderZombieTitan<EntityPigZombieTitanProto>
{
	public RenderPigZombieTitanProto(EntityRendererProvider.Context context)
	{
		super(context, ModelLayers.ZOMBIFIED_PIGLIN, ModelLayers.ZOMBIFIED_PIGLIN_INNER_ARMOR, ModelLayers.ZOMBIFIED_PIGLIN_OUTER_ARMOR, "textures/entity/piglin/zombified_piglin.png");
	}
}
