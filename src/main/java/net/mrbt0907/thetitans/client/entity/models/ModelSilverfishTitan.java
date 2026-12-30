package net.mrbt0907.thetitans.client.entity.models;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.mrbt0907.thetitans.entity.boss.EntitySilverfishTitanProto;

/**The vanilla silverfish model, but moves slower the bigger it is*/
public class ModelSilverfishTitan extends HierarchicalModel<EntitySilverfishTitanProto>
{
	private final ModelPart root;
	private final ModelPart[] body = new ModelPart[7];
	private final ModelPart[] wings = new ModelPart[3];

	public ModelSilverfishTitan(ModelPart root)
	{
		this.root = root;
		for (int i = 0; i < body.length; i++)
			body[i] = root.getChild("segment" + i);
		for (int i = 0; i < wings.length; i++)
			wings[i] = root.getChild("layer" + i);
	}

	@Override
	public ModelPart root()
	{
		return root;
	}

	@Override
	public void setupAnim(EntitySilverfishTitanProto titan, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch)
	{
		float speed = 0.9F - titan.getSizeMultiplier() * 0.0125F;
		for (int i = 0; i < body.length; ++i)
		{
			float angle = ageInTicks * speed + i * 0.15F * Mth.PI;
			body[i].yRot = Mth.cos(angle) * Mth.PI * 0.05F * (1 + Math.abs(i - 2));
			body[i].x = Mth.sin(angle) * Mth.PI * 0.2F * Math.abs(i - 2);
		}

		wings[0].yRot = body[2].yRot;
		wings[1].yRot = body[4].yRot;
		wings[1].x = body[4].x;
		wings[2].yRot = body[1].yRot;
		wings[2].x = body[1].x;
	}
}
