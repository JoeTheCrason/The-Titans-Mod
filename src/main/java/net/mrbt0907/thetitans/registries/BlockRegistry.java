package net.mrbt0907.thetitans.registries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.blocks.BaseBlock;
import net.mrbt0907.thetitans.blocks.BaseOre;
import net.mrbt0907.thetitans.blocks.BaseResource;
import net.mrbt0907.thetitans.blocks.BlockCorminium;

public class BlockRegistry
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TheTitans.MODID);

	private record BaseMaterial(String name, float hardness, float resistance) {}
	private static final BaseMaterial[] BASE_BLOCKS =
	{
		new BaseMaterial("stone", 3.0F, 10.0F),
		new BaseMaterial("end_stone", 3.0F, 15.0F),
		new BaseMaterial("netherrack", 0.4F, 0.0F),
		new BaseMaterial("obsidian", 50.0F, 2000.0F),
		new BaseMaterial("bedrock", 10000.0F, 6000000.0F),
		new BaseMaterial("adminium", 90000.0F, 54000000.0F)
	};

	public static final RegistryObject<Block> ADMINIUM = add("adminium", () -> new BaseBlock(90000.0F, getResistance(90000.0F, 54000000.0F)));
	public static final RegistryObject<Block> CORMINIUM = add("corminium", BlockCorminium::new);
	/**The first index of every list is the solid block of the material. The rest are the ores*/
	public static final List<RegistryObject<Block>> demontium_ore = addOre("demontium", 200.0F, 1490.0F);
	public static final List<RegistryObject<Block>> harcadium_ore = addOre("harcadium", 400.0F, 5990.0F);
	public static final List<RegistryObject<Block>> hellsite_ore = addOre("hellsite", 400.0F, 5990.0F);
	public static final List<RegistryObject<Block>> titanus_ore = addOre("titanus", 1000.0F, 23990.0F);
	public static final List<RegistryObject<Block>> void_ore = addOre("void", 1000.0F, 23990.0F);
	public static final List<RegistryObject<Block>> adamantium_ore = addOre("adamantium", 9000.0F, 5000000.0F);

	private static List<RegistryObject<Block>> addOre(String id, float hardness, float resistance)
	{
		List<RegistryObject<Block>> blocks = new ArrayList<>();
		blocks.add(add(id + "_block", BaseResource::new));
		for (BaseMaterial base : BASE_BLOCKS)
		{
			float totalHardness = base.hardness + hardness;
			float totalResistance = getResistance(totalHardness, base.resistance + resistance);
			blocks.add(add(id + "_ore_" + base.name, () -> new BaseOre(totalHardness, totalResistance)));
		}
		return List.copyOf(blocks);
	}

	/**Converts blast resistance from the 1.12.2 scale*/
	private static float getResistance(float hardness, float resistance)
	{
		return Math.max(resistance, hardness * 5.0F) / 5.0F;
	}

	private static RegistryObject<Block> add(String name, Supplier<Block> block)
	{
		RegistryObject<Block> object = BLOCKS.register(name, block);
		ItemRegistry.addBlock(object);
		return object;
	}
}
