package net.mrbt0907.thetitans.client.entity.models;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.mrbt0907.thetitans.TheTitans;

/**
 * ModelCreeperTitanNuclear - AvimalaJade
 * Created using Tabula 8.0.0. No entity uses this model yet
 */
public class ModelCreeperTitanNuclear extends HierarchicalModel<Entity>
{
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(TheTitans.MODID, "creeper_titan_nuclear"), "main");
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart[] neck = new ModelPart[3];
	private final ModelPart shoulderL;
	private final ModelPart shoulderR;
	private final ModelPart thighL;
	private final ModelPart thighR;

	public ModelCreeperTitanNuclear(ModelPart root)
	{
		this.root = root;
		head = root.getChild("Body").getChild("Torso").getChild("neck1").getChild("neck2").getChild("neck3").getChild("Head");
		neck[0] = root.getChild("Body").getChild("Torso").getChild("neck1");
		neck[1] = root.getChild("Body").getChild("Torso").getChild("neck1").getChild("neck2");
		neck[2] = root.getChild("Body").getChild("Torso").getChild("neck1").getChild("neck2").getChild("neck3");
		shoulderL = root.getChild("Body").getChild("Torso").getChild("ShoulderL");
		shoulderR = root.getChild("Body").getChild("Torso").getChild("ShoulderR");
		thighL = root.getChild("ThighL");
		thighR = root.getChild("ThighR");
	}

	public static LayerDefinition createBodyLayer()
	{
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition Body = root.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(0, 273).addBox(-28, -24, -80, 56.0F, 48.0F, 80.0F, new CubeDeformation(1)), PartPose.offset(0, -190, 60));
		Body.addOrReplaceChild("Tail", CubeListBuilder.create().texOffs(209, 160).addBox(-8, -8, 0, 16.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, -8, 0.6981317007977318F, 0, 0));
		PartDefinition Torso = Body.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 129).addBox(-32, -32, -80, 64.0F, 64.0F, 80.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 0, -70, 0.13962634015954636F, 0, 0));
		PartDefinition neck1 = Torso.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(256, 0).addBox(-24, -48, -16, 48.0F, 48.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -20, -65, 0.4886921905584123F, 0, 0));
		PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(416, 0).addBox(-24, -48, -16, 48.0F, 48.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -42.5F, -0.5F, -0.3490658503988659F, 0, 0));
		neck2.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(485, 109).addBox(-26, -6, -20, 52.0F, 12.0F, 40.0F, new CubeDeformation(1)), PartPose.offset(0, -30, 0));
		PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(576, 0).addBox(-24, -48, -16, 48.0F, 48.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -42.5F, -0.5F, -0.3490658503988659F, 0, 0));
		PartDefinition Head = neck3.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(-32, -64, -32, 64.0F, 64.0F, 64.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -45, 0, 0.06981317007977318F, 0, 0));
		PartDefinition HeadSpike1L = Head.addOrReplaceChild("HeadSpike1L", CubeListBuilder.create().texOffs(317, 82).addBox(0, -6, -6, 48.0F, 12.0F, 12.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(28, -40, 15, 0.6981317007977318F, -0.15707963267948966F, -0.3141592653589793F));
		PartDefinition part1 = HeadSpike1L.addOrReplaceChild("part1", CubeListBuilder.create().texOffs(319, 84).addBox(0, -5, -5, 48.0F, 10.0F, 10.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, -0.03909537541112055F, 0.0781907508222411F));
		PartDefinition part2 = part1.addOrReplaceChild("part2", CubeListBuilder.create().texOffs(323, 88).addBox(0, -4, -4, 48.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, -0.03909537541112055F, 0.0781907508222411F));
		PartDefinition part3 = part2.addOrReplaceChild("part3", CubeListBuilder.create().texOffs(323, 89).addBox(0, -3, -3, 48.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, -0.03909537541112055F, 0.0781907508222411F));
		part3.addOrReplaceChild("part4", CubeListBuilder.create().texOffs(325, 91).addBox(0, -2, -2, 48.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, -0.03909537541112055F, 0.0781907508222411F));
		PartDefinition HeadSpike1R = Head.addOrReplaceChild("HeadSpike1R", CubeListBuilder.create().texOffs(317, 82).addBox(0, -6, -6, 48.0F, 12.0F, 12.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-28, -40, 15, -0.6981317007977318F, -2.9845130209103035F, 0.3141592653589793F));
		PartDefinition part5 = HeadSpike1R.addOrReplaceChild("part5", CubeListBuilder.create().texOffs(319, 84).addBox(0, -5, -5, 48.0F, 10.0F, 10.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, 0.03909537541112055F, 0.0781907508222411F));
		PartDefinition part6 = part5.addOrReplaceChild("part6", CubeListBuilder.create().texOffs(321, 86).addBox(0, -4, -4, 48.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, 0.03909537541112055F, 0.0781907508222411F));
		PartDefinition part7 = part6.addOrReplaceChild("part7", CubeListBuilder.create().texOffs(323, 88).addBox(0, -3, -3, 48.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, 0.03909537541112055F, 0.0781907508222411F));
		part7.addOrReplaceChild("part8", CubeListBuilder.create().texOffs(325, 90).addBox(0, -2, -2, 48.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(46, 0, 0, 0, 0.03909537541112055F, 0.0781907508222411F));
		PartDefinition HeadSpike4L = Head.addOrReplaceChild("HeadSpike4L", CubeListBuilder.create().texOffs(650, 92).addBox(0, -3, -3, 36.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(25, -5, -10, 0.6981317007977318F, 0.3141592653589793F, 0.3127630032889644F));
		HeadSpike4L.addOrReplaceChild("part19", CubeListBuilder.create().texOffs(652, 94).addBox(0, -2, -2, 36.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(35, 0, 0, 0, 0.3141592653589793F, 0));
		Head.addOrReplaceChild("EyebrowR", CubeListBuilder.create().texOffs(0, 22).addBox(-13, -2, -1, 26.0F, 4.0F, 2.0F, new CubeDeformation(1)), PartPose.offset(-19.5F, -36.5F, -32));
		PartDefinition Mouth = Head.addOrReplaceChild("Mouth", CubeListBuilder.create().texOffs(736, 0).addBox(-12, 0, -24, 24.0F, 12.0F, 24.0F, new CubeDeformation(1)), PartPose.offset(0, -24, -32));
		Mouth.addOrReplaceChild("fang2", CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-2, 0, 0, 2.0F, 6.0F, 4.0F, new CubeDeformation(1)), PartPose.offset(-9.5F, 12, -19));
		Mouth.addOrReplaceChild("fang1", CubeListBuilder.create().texOffs(18, 0).addBox(0, 0, 0, 2.0F, 6.0F, 4.0F, new CubeDeformation(1)), PartPose.offset(9.5F, 12, -19));
		Mouth.addOrReplaceChild("bridge", CubeListBuilder.create().texOffs(832, 0).addBox(-6, 0, -24, 12.0F, 12.0F, 24.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -8, 0, 0.3490658503988659F, 0, 0));
		PartDefinition Jaw = Mouth.addOrReplaceChild("Jaw", CubeListBuilder.create().texOffs(736, 36).addBox(-12, 0, -24, 24.0F, 14.0F, 24.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 10, 0, 0.19547687289441354F, 0, 0));
		Jaw.addOrReplaceChild("tusk", CubeListBuilder.create().texOffs(0, 0).addBox(0, -16, 0, 4.0F, 16.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-12, 4, -7, 0, 0, -0.5082398928281348F));
		Head.addOrReplaceChild("PupilL", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -2.5F, -2, 9.0F, 5.0F, 2.0F, new CubeDeformation(1)), PartPose.offset(19.5F, -32.2F, -30.3F));
		PartDefinition HeadSpike4R = Head.addOrReplaceChild("HeadSpike4R", CubeListBuilder.create().texOffs(650, 92).addBox(0, -3, -3, 36.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-25, -5, -10, 0.6981317007977318F, 2.827433388230814F, -0.3127630032889644F));
		HeadSpike4R.addOrReplaceChild("part20", CubeListBuilder.create().texOffs(652, 94).addBox(0, -2, -2, 36.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(35, 0, 0, 0, 0.03839724437611309F, 0.19547687289441354F));
		Head.addOrReplaceChild("HeadSpike5L", CubeListBuilder.create().texOffs(738, 95).addBox(0, -2, -2, 30.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(20, -5, -18, 0, 0.7037167490777915F, 0.7037167490777915F));
		PartDefinition HeadSpike3R = Head.addOrReplaceChild("HeadSpike3R", CubeListBuilder.create().texOffs(550, 88).addBox(0, -4, -4, 40.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-26, -15, 0, -0.6981317007977318F, 2.9852110354320134F, -0.0781907508222411F));
		PartDefinition part17 = HeadSpike3R.addOrReplaceChild("part17", CubeListBuilder.create().texOffs(552, 90).addBox(0, -3, -3, 40.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(39, 0, 0, 0, -0.11728612207217244F, 0));
		part17.addOrReplaceChild("part18", CubeListBuilder.create().texOffs(554, 92).addBox(0, -2, -2, 40.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(39, 0, 0, 0, -0.11728612207217244F, 0));
		Head.addOrReplaceChild("HeadSpike5R", CubeListBuilder.create().texOffs(738, 95).addBox(0, -2, -2, 30.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-20, -5, -18, 0, 2.4378757713539474F, -0.7037167490777915F));
		PartDefinition HeadSpike2L = Head.addOrReplaceChild("HeadSpike2L", CubeListBuilder.create().texOffs(437, 84).addBox(0, -5, -5, 44.0F, 10.0F, 10.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(28, -30, 5, 0.6981317007977318F, -0.1563815016444822F, 0));
		PartDefinition part9 = HeadSpike2L.addOrReplaceChild("part9", CubeListBuilder.create().texOffs(438, 88).addBox(0, -4, -4, 44.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		PartDefinition part10 = part9.addOrReplaceChild("part10", CubeListBuilder.create().texOffs(440, 89).addBox(0, -3, -3, 44.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		part10.addOrReplaceChild("part11", CubeListBuilder.create().texOffs(442, 91).addBox(0, -2, -2, 44.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		PartDefinition HeadSpike3L = Head.addOrReplaceChild("HeadSpike3L", CubeListBuilder.create().texOffs(550, 88).addBox(0, -4, -4, 40.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(26, -15, 0, 0.6981317007977318F, 0.1563815016444822F, 0.0781907508222411F));
		PartDefinition part15 = HeadSpike3L.addOrReplaceChild("part15", CubeListBuilder.create().texOffs(552, 90).addBox(0, -3, -3, 40.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(39, 0, 0, 0, 0.11728612207217244F, 0));
		part15.addOrReplaceChild("part16", CubeListBuilder.create().texOffs(554, 92).addBox(0, -2, -2, 40.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(39, 0, 0, 0, 0.11728612207217244F, 0));
		Head.addOrReplaceChild("EyebrowL", CubeListBuilder.create().texOffs(0, 22).addBox(-13, -2, -1, 26.0F, 4.0F, 2.0F, new CubeDeformation(1)), PartPose.offset(19.5F, -36.5F, -32));
		PartDefinition Hair1 = Head.addOrReplaceChild("Hair1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -63, 22.5F, 0, 0, -0.7819074915776542F));
		PartDefinition Hair2 = Hair1.addOrReplaceChild("Hair2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offset(0, 0, -8));
		PartDefinition h1_1 = Hair2.addOrReplaceChild("h1_1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_1 = h1_1.addOrReplaceChild("h2_1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h3_1 = h2_1.addOrReplaceChild("h3_1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h4_1 = h3_1.addOrReplaceChild("h4_1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offset(0, -13, 0));
		h4_1.addOrReplaceChild("h5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offset(0, -13, 0));
		PartDefinition Hair3 = Hair2.addOrReplaceChild("Hair3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 0, -8, 0, 0, 0.35185837453889574F));
		PartDefinition Hair4 = Hair3.addOrReplaceChild("Hair4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 0, -8, 0, 0, 0.35185837453889574F));
		PartDefinition Hair5 = Hair4.addOrReplaceChild("Hair5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 0, -8, 0, 0, -0.23457224414434488F));
		PartDefinition Hair6 = Hair5.addOrReplaceChild("Hair6", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -1, -8, 0, 0, -0.46914448828868976F));
		PartDefinition Hair7 = Hair6.addOrReplaceChild("Hair7", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1.0F)), PartPose.offsetAndRotation(0, 0, -7, 0.0781907508222411F, -0.0781907508222411F, -0.11728612207217244F));
		PartDefinition Hair8 = Hair7.addOrReplaceChild("Hair8", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 0, -1.5F, 0.5473352640780661F, -0.35185837453889574F, -0.11728612207217244F));
		PartDefinition h1_7 = Hair8.addOrReplaceChild("h1_7", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_7 = h1_7.addOrReplaceChild("h2_7", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.5473352640780661F));
		PartDefinition h3_7 = h2_7.addOrReplaceChild("h3_7", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7037167490777915F));
		h3_7.addOrReplaceChild("h4_7", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.27366763203903305F));
		PartDefinition h1_6 = Hair7.addOrReplaceChild("h1_6", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_6 = h1_6.addOrReplaceChild("h2_6", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.5473352640780661F));
		PartDefinition h3_6 = h2_6.addOrReplaceChild("h3_6", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7037167490777915F));
		PartDefinition h4_6 = h3_6.addOrReplaceChild("h4_6", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.27366763203903305F));
		h4_6.addOrReplaceChild("h5_5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.23457224414434488F));
		PartDefinition h1_5 = Hair6.addOrReplaceChild("h1_5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_5 = h1_5.addOrReplaceChild("h2_5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.5473352640780661F));
		PartDefinition h3_5 = h2_5.addOrReplaceChild("h3_5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7037167490777915F));
		PartDefinition h4_5 = h3_5.addOrReplaceChild("h4_5", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.27366763203903305F));
		h4_5.addOrReplaceChild("h5_4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.23457224414434488F));
		PartDefinition h1_4 = Hair5.addOrReplaceChild("h1_4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_4 = h1_4.addOrReplaceChild("h2_4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h3_4 = h2_4.addOrReplaceChild("h3_4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7037167490777915F));
		PartDefinition h4_4 = h3_4.addOrReplaceChild("h4_4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.27366763203903305F));
		h4_4.addOrReplaceChild("h5_3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.23457224414434488F));
		PartDefinition h1_3 = Hair4.addOrReplaceChild("h1_3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_3 = h1_3.addOrReplaceChild("h2_3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h3_3 = h2_3.addOrReplaceChild("h3_3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h4_3 = h3_3.addOrReplaceChild("h4_3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.35185837453889574F));
		h4_3.addOrReplaceChild("h5_2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.3127630032889644F));
		PartDefinition h1_2 = Hair3.addOrReplaceChild("h1_2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2_2 = h1_2.addOrReplaceChild("h2_2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h3_2 = h2_2.addOrReplaceChild("h3_2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h4_2 = h3_2.addOrReplaceChild("h4_2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.23457224414434488F));
		h4_2.addOrReplaceChild("h5_1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -13, 0, 0, 0, -0.11728612207217244F));
		PartDefinition h1 = Hair1.addOrReplaceChild("h1", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -14, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h2 = h1.addOrReplaceChild("h2", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, -15, 0, 0, 0, -0.7819074915776542F));
		PartDefinition h3 = h2.addOrReplaceChild("h3", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(1, -14, 0, 0, 0, -0.7819074915776542F));
		h3.addOrReplaceChild("h4", CubeListBuilder.create().texOffs(192, 0).addBox(-10, -16, -4, 10.0F, 16.0F, 8.0F, new CubeDeformation(1)), PartPose.offset(0, -13, 0));
		PartDefinition HeadSpike2R = Head.addOrReplaceChild("HeadSpike2R", CubeListBuilder.create().texOffs(437, 84).addBox(0, -5, -5, 44.0F, 10.0F, 10.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-28, -30, 5, -0.6981317007977318F, -2.9852110354320134F, 0));
		PartDefinition part12 = HeadSpike2R.addOrReplaceChild("part12", CubeListBuilder.create().texOffs(438, 88).addBox(0, -4, -4, 44.0F, 8.0F, 8.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		PartDefinition part13 = part12.addOrReplaceChild("part13", CubeListBuilder.create().texOffs(440, 89).addBox(0, -3, -3, 44.0F, 6.0F, 6.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		part13.addOrReplaceChild("part14", CubeListBuilder.create().texOffs(442, 91).addBox(0, -2, -2, 44.0F, 4.0F, 4.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(40, 0, 0, 0, 0, 0.03909537541112055F));
		Head.addOrReplaceChild("PupilR", CubeListBuilder.create().texOffs(0, 39).addBox(-4.5F, -2.5F, -2, 9.0F, 5.0F, 2.0F, new CubeDeformation(1)), PartPose.offset(-19.5F, -32.2F, -30.5F));
		PartDefinition ShoulderR = Torso.addOrReplaceChild("ShoulderR", CubeListBuilder.create().texOffs(225, 402).mirror().addBox(-24, -10, -16, 24.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-30, -4, -60, 0, 0.2617993877991494F, 0));
		PartDefinition UpperLegR = ShoulderR.addOrReplaceChild("UpperLegR", CubeListBuilder.create().texOffs(0, 499).mirror().addBox(-12, 0, -16, 24.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-12, 42, 5, -0.7853981633974483F, 0, 0));
		PartDefinition LowerForelegR = UpperLegR.addOrReplaceChild("LowerForelegR", CubeListBuilder.create().texOffs(128, 611).mirror().addBox(-16, 0, -16, 32.0F, 128.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 55, -4, 0.6457718232379019F, 0, 0));
		LowerForelegR.addOrReplaceChild("Claw13", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(14, 120, 6, 0, -1.0471975511965976F, 0));
		LowerForelegR.addOrReplaceChild("Claw10", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-8, 120, -8, 0, 0.3490658503988659F, 0));
		LowerForelegR.addOrReplaceChild("Claw11", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offset(0, 120, -13));
		LowerForelegR.addOrReplaceChild("Claw12", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(8, 120, -9, 0, -0.3490658503988659F, 0));
		PartDefinition ShoulderL = Torso.addOrReplaceChild("ShoulderL", CubeListBuilder.create().texOffs(0, 402).addBox(0, -10, -16, 24.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(30, -4, -60, 0, -0.2617993877991494F, 0));
		PartDefinition UpperLegL = ShoulderL.addOrReplaceChild("UpperLegL", CubeListBuilder.create().texOffs(0, 499).addBox(-12, 0, -16, 24.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(12, 42, 5, -0.7853981633974483F, 0, 0));
		PartDefinition LowerForelegL = UpperLegL.addOrReplaceChild("LowerForelegL", CubeListBuilder.create().texOffs(0, 595).addBox(-16, 0, -16, 32.0F, 128.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 55, -4, 0.6457718232379019F, 0, 0));
		LowerForelegL.addOrReplaceChild("Claw1", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-8, 120, -9, 0, 0.3490658503988659F, 0));
		LowerForelegL.addOrReplaceChild("Claw5", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-14, 120, 6, 0, 1.0471975511965976F, 0));
		LowerForelegL.addOrReplaceChild("Claw4", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(8, 120, -8, 0, -0.3490658503988659F, 0));
		LowerForelegL.addOrReplaceChild("Claw2", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offset(0, 120, -13));
		PartDefinition ThighR = root.addOrReplaceChild("ThighR", CubeListBuilder.create().texOffs(112, 402).mirror().addBox(-24, -10, -16, 24.0F, 80.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-16, -190, 40, 0.3490658503988659F, 0, 0.03909537541112055F));
		PartDefinition upperHindLegR = ThighR.addOrReplaceChild("upperHindLegR", CubeListBuilder.create().texOffs(112, 514).mirror().addBox(-11.5F, 0, -16, 23.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-12, 58.5F, -5, 0.7853981633974483F, 0, 0));
		PartDefinition FootR = upperHindLegR.addOrReplaceChild("FootR", CubeListBuilder.create().texOffs(376, 607).mirror().addBox(-14, 0, -16, 28.0F, 145.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 53, 11, -1.1344640137963142F, 0, 0));
		FootR.addOrReplaceChild("Claw17", CubeListBuilder.create().texOffs(273, 130).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(6, 117, 0, 0.7853981633974483F, -1.0471975511965976F, 0));
		FootR.addOrReplaceChild("Claw15", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-0.5F, 137, -7, 0, 0.17453292519943295F, 0));
		FootR.addOrReplaceChild("Claw16", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(8, 137, -8, 0, -0.17453292519943295F, 0));
		FootR.addOrReplaceChild("Claw14", CubeListBuilder.create().texOffs(259, 82).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-5, 137, -6, 0, 0.6108652381980153F, 0));
		PartDefinition ThighL = root.addOrReplaceChild("ThighL", CubeListBuilder.create().texOffs(113, 402).addBox(0, -10, -16, 24.0F, 80.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(16, -190, 40, 0.3490658503988659F, 0, -0.03909537541112055F));
		PartDefinition upperHindLegL = ThighL.addOrReplaceChild("upperHindLegL", CubeListBuilder.create().texOffs(113, 514).addBox(-11.5F, 0, -16, 23.0F, 64.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(12, 58.5F, -5, 0.7853981633974483F, 0, 0));
		PartDefinition FootL = upperHindLegL.addOrReplaceChild("FootL", CubeListBuilder.create().texOffs(256, 607).addBox(-14, 0, -16, 28.0F, 145.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0, 53, 11, -1.1344640137963142F, 0, 0));
		FootL.addOrReplaceChild("Claw8", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(5, 137, -6, 0, -0.6108652381980153F, 0));
		FootL.addOrReplaceChild("Claw9", CubeListBuilder.create().texOffs(353, 130).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-6, 117, 0, 0.7853981633974483F, 1.0471975511965976F, 0));
		FootL.addOrReplaceChild("Claw7", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(0.5F, 137, -7, 0, -0.17453292519943295F, 0));
		FootL.addOrReplaceChild("Claw6", CubeListBuilder.create().texOffs(401, 114).addBox(-4, -8, -32, 8.0F, 16.0F, 32.0F, new CubeDeformation(1)), PartPose.offsetAndRotation(-8, 137, -8, 0, 0.17453292519943295F, 0));
		return LayerDefinition.create(mesh, 1024, 1024);
	}

	@Override
	public ModelPart root()
	{
		return root;
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch)
	{
		float speed = (float) Math.min(entity.getDeltaMovement().lengthSqr() * 0.4D, 1.0D);
		float pitch = headPitch * Mth.DEG_TO_RAD * 0.5F;
		float yaw = headYaw * Mth.DEG_TO_RAD;
		float swing = Mth.cos(limbSwing * 0.6662F) * 0.6F * limbSwingAmount * speed;

		head.setRotation(pitch, yaw * 0.5F, 0.0F);
		for (ModelPart part : neck)
			part.setRotation(pitch, yaw * 0.33F, 0.0F);
		shoulderR.setRotation(swing, 0.0F, 0.0F);
		shoulderL.setRotation(-swing, 0.0F, 0.0F);
		thighR.setRotation(swing, 0.0F, 0.0F);
		thighL.setRotation(-swing, 0.0F, 0.0F);
	}
}
