package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.mrbt0907.thetitans.entity.boss.EntityHuskTitanProto;

public class RenderHuskTitanProto extends AbstractRenderZombieTitan<EntityHuskTitanProto>
{
	public RenderHuskTitanProto(EntityRendererProvider.Context context)
	{
		super(context, ModelLayers.HUSK, ModelLayers.HUSK_INNER_ARMOR, ModelLayers.HUSK_OUTER_ARMOR, "textures/entity/zombie/husk.png");
	}
}
