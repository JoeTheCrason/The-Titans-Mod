package net.mrbt0907.thetitans.client.entity.renders;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.client.entity.models.ModelWitherzilla;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;

public class RenderWitherzilla extends RenderTitan<EntityWitherzilla, ModelWitherzilla>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation(TheTitans.MODID, "textures/entities/titans/god_titans/witherzilla.png");
	private static final ResourceLocation TEXTURE_OMEGA = new ResourceLocation(TheTitans.MODID, "textures/entities/titans/god_titans/witherzilla_omega.png");

	public RenderWitherzilla(EntityRendererProvider.Context context)
	{
		super(context, new ModelWitherzilla(context.bakeLayer(ModelWitherzilla.LAYER)));
	}

	@Override
	public ResourceLocation getTextureLocation(EntityWitherzilla titan)
	{
		return titan.isInOmegaForm() ? TEXTURE_OMEGA : TEXTURE;
	}
}
