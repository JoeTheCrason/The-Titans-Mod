package net.mrbt0907.thetitans.client.entity.models;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;

public class ModelWitherzilla extends HierarchicalModel<EntityWitherzilla>
{
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(TheTitans.MODID, "witherzilla"), "main");
	private final ModelPart root;
	private final ModelPart[] heads = new ModelPart[3];
	private final ModelPart[] spine = new ModelPart[3];

	public ModelWitherzilla(ModelPart root)
	{
		this.root = root;
		for (int i = 0; i < 3; i++)
		{
			heads[i] = root.getChild("head" + i);
			spine[i] = root.getChild("spine" + i);
		}
	}

	public static LayerDefinition createBodyLayer()
	{
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(0, 16).addBox(-10.0F, 3.9F, -0.5F, 20.0F, 3.0F, 3.0F), PartPose.ZERO);
		root.addOrReplaceChild("spine1", CubeListBuilder.create()
			.texOffs(0, 22).addBox(0.0F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F)
			.texOffs(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11.0F, 2.0F, 2.0F)
			.texOffs(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11.0F, 2.0F, 2.0F)
			.texOffs(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11.0F, 2.0F, 2.0F), PartPose.offset(-2.0F, 6.9F, -0.5F));
		root.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(12, 22).addBox(0.0F, 0.0F, 0.0F, 3.0F, 6.0F, 3.0F), PartPose.ZERO);
		root.addOrReplaceChild("head0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
		root.addOrReplaceChild("head1", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
		root.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public ModelPart root()
	{
		return root;
	}

	@Override
	public void setupAnim(EntityWitherzilla titan, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch)
	{
		for (int i = 1; i < 3; i++)
		{
			heads[i].yRot = (titan.getHeadPitch(i - 1) - titan.yBodyRot) * Mth.DEG_TO_RAD;
			heads[i].xRot = titan.getHeadRotation(i - 1) * Mth.DEG_TO_RAD;
		}

		if (!titan.isAlive())
		{
			// Falls apart when dying
			for (int i = 0; i < 3; i++)
			{
				scramble(heads[i], titan.getRandom());
				scramble(spine[i], titan.getRandom());
			}
			return;
		}

		heads[0].setPos(0.0F, 3.0F, 0.0F);
		heads[1].setPos(-10.0F, 7.0F, 0.0F);
		heads[2].setPos(10.0F, 7.0F, 0.0F);
		heads[0].yRot = headYaw * Mth.DEG_TO_RAD;
		heads[0].xRot = headPitch / 15.295776F;
		spine[0].setPos(0.0F, 3.0F, 0.0F);
		spine[1].setPos(-2.0F, 9.9F, -0.5F);
		spine[1].xRot = (0.065F + 0.025F * Mth.cos(ageInTicks * 0.05F)) * Mth.PI;
		spine[2].setPos(-2.0F, 9.9F + Mth.cos(spine[1].xRot) * 10.0F, -0.5F + Mth.sin(spine[1].xRot) * 10.0F);
		spine[2].xRot = (0.265F + 0.1F * Mth.cos(ageInTicks * 0.05F - 1.0F)) * Mth.PI;
	}

	private static void scramble(ModelPart part, RandomSource random)
	{
		part.setPos((float) random.nextGaussian() * 2.0F, (float) random.nextGaussian() * 2.0F, (float) random.nextGaussian() * 2.0F);
	}
}
