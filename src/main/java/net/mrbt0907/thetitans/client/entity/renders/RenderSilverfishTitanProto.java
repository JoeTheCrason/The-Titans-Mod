package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.mrbt0907.thetitans.client.entity.models.ModelSilverfishTitan;
import net.mrbt0907.thetitans.entity.boss.EntitySilverfishTitanProto;

public class RenderSilverfishTitanProto extends RenderPreTitan<EntitySilverfishTitanProto, ModelSilverfishTitan>
{
	public RenderSilverfishTitanProto(EntityRendererProvider.Context context)
	{
		super(context, new ModelSilverfishTitan(context.bakeLayer(ModelLayers.SILVERFISH)), 0.3F, "textures/entity/silverfish.png");
	}

	@Override
	protected boolean flipsOnDeath()
	{
		return true;
	}
}
