package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.mrbt0907.thetitans.client.entity.models.ModelSkeletonTitan;
import net.mrbt0907.thetitans.entity.boss.EntitySkeletonTitanProto;

public class RenderSkeletonTitanProto extends RenderPreTitan<EntitySkeletonTitanProto, ModelSkeletonTitan<EntitySkeletonTitanProto>>
{
	public RenderSkeletonTitanProto(EntityRendererProvider.Context context)
	{
		super(context, new ModelSkeletonTitan<>(context.bakeLayer(ModelLayers.SKELETON)), 0.5F, "textures/entity/skeleton/skeleton.png");
		addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}
}
