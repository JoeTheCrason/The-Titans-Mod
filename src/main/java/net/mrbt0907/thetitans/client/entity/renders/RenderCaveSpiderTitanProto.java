package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.mrbt0907.thetitans.entity.boss.EntityCaveSpiderTitanProto;

public class RenderCaveSpiderTitanProto extends RenderPreTitan<EntityCaveSpiderTitanProto, SpiderModel<EntityCaveSpiderTitanProto>>
{
	public RenderCaveSpiderTitanProto(EntityRendererProvider.Context context)
	{
		super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 1.0F, "textures/entity/spider/cave_spider.png");
		addLayer(new SpiderEyesLayer<>(this));
	}

	@Override
	protected boolean flipsOnDeath()
	{
		return true;
	}
}
