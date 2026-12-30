package net.mrbt0907.thetitans.client.entity.renders;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.mrbt0907.thetitans.entity.EntityGammaLightning;

/**Vanilla lightning with a custom color*/
public class RenderGammaLightning extends EntityRenderer<EntityGammaLightning>
{
	/**The direction of each corner of the bolt*/
	private static final int[][] CORNERS = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}, {-1, -1}};

	public RenderGammaLightning(EntityRendererProvider.Context context)
	{
		super(context);
	}

	@Override
	public void render(EntityGammaLightning lightning, float yaw, float partialTick, PoseStack stack, MultiBufferSource buffers, int light)
	{
		float[] offsetsX = new float[8];
		float[] offsetsZ = new float[8];
		float originX = 0.0F;
		float originZ = 0.0F;
		RandomSource random = RandomSource.create(lightning.seed);
		for (int i = 7; i >= 0; --i)
		{
			offsetsX[i] = originX;
			offsetsZ[i] = originZ;
			originX += random.nextInt(11) - 5;
			originZ += random.nextInt(11) - 5;
		}

		float[] color = lightning.getColor();
		VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
		Matrix4f pose = stack.last().pose();
		for (int layer = 0; layer < 4; ++layer)
		{
			RandomSource branchRandom = RandomSource.create(lightning.seed);
			for (int branch = 0; branch < 3; ++branch)
			{
				int top = branch > 0 ? 7 - branch : 7;
				int bottom = branch > 0 ? top - 2 : 0;
				int spread = branch == 0 ? 5 : 15;
				float x = offsetsX[top] - originX;
				float z = offsetsZ[top] - originZ;
				for (int segment = top; segment >= bottom; --segment)
				{
					float upperX = x;
					float upperZ = z;
					x += branchRandom.nextInt(spread * 2 + 1) - spread;
					z += branchRandom.nextInt(spread * 2 + 1) - spread;
					float upperWidth = 0.1F + layer * 0.2F;
					float lowerWidth = upperWidth;
					if (branch == 0)
					{
						upperWidth *= segment * 0.1F + 1.0F;
						lowerWidth *= (segment - 1) * 0.1F + 1.0F;
					}

					for (int i = 0; i < 4; ++i)
					{
						int[] a = CORNERS[i];
						int[] b = CORNERS[i + 1];
						vertex(buffer, pose, x + a[0] * lowerWidth, segment * 16, z + a[1] * lowerWidth, color);
						vertex(buffer, pose, upperX + a[0] * upperWidth, (segment + 1) * 16, upperZ + a[1] * upperWidth, color);
						vertex(buffer, pose, upperX + b[0] * upperWidth, (segment + 1) * 16, upperZ + b[1] * upperWidth, color);
						vertex(buffer, pose, x + b[0] * lowerWidth, segment * 16, z + b[1] * lowerWidth, color);
					}
				}
			}
		}
	}

	private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float z, float[] color)
	{
		buffer.vertex(pose, x, y, z).color(color[0], color[1], color[2], 0.45F).endVertex();
	}

	@Override
	public ResourceLocation getTextureLocation(EntityGammaLightning lightning)
	{
		return TextureAtlas.LOCATION_BLOCKS;
	}
}
