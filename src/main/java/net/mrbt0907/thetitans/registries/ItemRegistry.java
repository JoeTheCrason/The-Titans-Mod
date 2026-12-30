package net.mrbt0907.thetitans.registries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.items.BaseArmor;
import net.mrbt0907.thetitans.items.BaseAxe;
import net.mrbt0907.thetitans.items.BaseHoe;
import net.mrbt0907.thetitans.items.BasePickaxe;
import net.mrbt0907.thetitans.items.BaseShovel;
import net.mrbt0907.thetitans.items.BaseTitanSword;
import net.mrbt0907.thetitans.items.ItemMaterial;
import net.mrbt0907.thetitans.items.ItemTeleporter;

public class ItemRegistry
{
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TheTitans.MODID);
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheTitans.MODID);

	private static final List<Supplier<? extends ItemLike>> TAB_BLOCKS = new ArrayList<>();
	private static final List<Supplier<? extends ItemLike>> TAB_ITEMS = new ArrayList<>();
	private static final List<Supplier<? extends ItemLike>> TAB_COMBAT = new ArrayList<>();
	private static final List<Supplier<? extends ItemLike>> TAB_TOOLS = new ArrayList<>();
	private static final List<Supplier<? extends ItemLike>> TAB_MOBS = new ArrayList<>();

	public static final ItemMaterial armorMaterialAdminium = new ItemMaterial("adminium", 100000000, 100000, 100000, 100000, 100000, 0.0F, 60, SoundEvents.ARMOR_EQUIP_NETHERITE);
	public static final ItemMaterial armorMaterialVoid = new ItemMaterial("void", 100000, 11, 17, 13, 9, 0.0F, 50, SoundEvents.ARMOR_EQUIP_NETHERITE);
	public static final ItemMaterial armorMaterialHellsite = new ItemMaterial("hellsite", 50000, 10, 15, 12, 9, 0.0F, 40, SoundEvents.ARMOR_EQUIP_NETHERITE);
	public static final ItemMaterial armorMaterialHarcadium = new ItemMaterial("harcadium", 20000, 9, 13, 10, 8, 0.0F, 30, SoundEvents.ARMOR_EQUIP_NETHERITE);
	public static final ItemMaterial armorMaterialDemontium = new ItemMaterial("demontium", 20000, 9, 13, 10, 8, 0.0F, 30, SoundEvents.ARMOR_EQUIP_NETHERITE);

	// From weakest to strongest. Each material is able to harvest everything that the ones before it are able to
	public static final ItemMaterial toolMaterialHarcadium = createTier("harcadium", Tiers.NETHERITE, 75000, 120.0F, 14996.0F, 30);
	public static final ItemMaterial toolMaterialHellsite = createTier("hellsite", toolMaterialHarcadium, 225000, 960.0F, 34996.0F, 40);
	public static final ItemMaterial toolMaterialTitanus = createTier("titanus", toolMaterialHellsite, 5000000, 4800.0F, 119996.0F, 50);
	public static final ItemMaterial toolMaterialVoid = createTier("void", toolMaterialTitanus, 5000000, 4800.0F, 249996.0F, 50);
	public static final ItemMaterial toolMaterialAdminium = createTier("adminium", toolMaterialVoid, 1000000000, 1000000000.0F, 999996.0F, 60);
	public static final ItemMaterial toolMaterialAdamantium = createTier("adamantium", toolMaterialAdminium, Integer.MAX_VALUE, 100000000000000.0F, 2500000.0F, 100);
	public static final ItemMaterial toolMaterialOmni = createTier("omni", toolMaterialAdamantium, Integer.MAX_VALUE, Float.MAX_VALUE, 10000000.0F, 256);

	public static final RegistryObject<Item> ultimaBlade = add("ultima_blade", TAB_COMBAT, () -> new BaseTitanSword(toolMaterialOmni, new Item.Properties()));
	public static final RegistryObject<Item> optimaAxe = add("optima_axe", TAB_COMBAT, () -> new BaseTitanSword(toolMaterialOmni, new Item.Properties()));
	public static final RegistryObject<Item> adamantiumSword = add("adamantium_sword", TAB_COMBAT, () -> new BaseTitanSword(toolMaterialAdamantium, new Item.Properties()));
	public static final RegistryObject<Item> demontiumIngot = add("demontium_ingot", TAB_ITEMS);
	public static final RegistryObject<Item> harcadium = add("harcadium", TAB_ITEMS);
	public static final RegistryObject<Item> harcadiumNugget = add("harcadium_nugget", TAB_ITEMS);
	public static final RegistryObject<Item> harcadiumWafer = add("harcadium_wafer", TAB_ITEMS);
	public static final RegistryObject<Item> harcadiumWaflet = add("harcadium_waflet", TAB_ITEMS);
	public static final RegistryObject<Item> hellsite = add("hellsite", TAB_ITEMS);
	public static final RegistryObject<Item> voidItem = add("void", TAB_ITEMS);
	public static final RegistryObject<Item> adamantium = add("adamantium", TAB_ITEMS);
	/**Pickaxe, axe, shovel, hoe, and sword*/
	public static final List<RegistryObject<Item>> harcadiumTools = addTools(toolMaterialHarcadium);
	public static final RegistryObject<Item> harcadiumArrow = add("harcadium_arrow", TAB_COMBAT);
	public static final RegistryObject<Item> harcadiumBow = add("harcadium_bow", TAB_COMBAT);
	/**Pickaxe, axe, shovel, hoe, and sword*/
	public static final List<RegistryObject<Item>> hellsiteTools = addTools(toolMaterialHellsite);
	/**Pickaxe, axe, shovel, hoe, and sword*/
	public static final List<RegistryObject<Item>> voidTools = addTools(toolMaterialVoid);
	public static final RegistryObject<Item> voidArrow = add("void_arrow", TAB_COMBAT);
	public static final RegistryObject<Item> voidBow = add("void_bow", TAB_COMBAT);
	/**Pickaxe, axe, shovel, hoe, and sword*/
	public static final List<RegistryObject<Item>> adminiumTools = addTools(toolMaterialAdminium);
	/**Helmet, chestplate, leggings, and boots*/
	public static final List<RegistryObject<Item>> demontiumArmorSet = addArmor(armorMaterialDemontium);
	/**Helmet, chestplate, leggings, and boots*/
	public static final List<RegistryObject<Item>> harcadiumArmorSet = addArmor(armorMaterialHarcadium);
	/**Helmet, chestplate, leggings, and boots*/
	public static final List<RegistryObject<Item>> hellsiteArmorSet = addArmor(armorMaterialHellsite);
	/**Helmet, chestplate, leggings, and boots*/
	public static final List<RegistryObject<Item>> voidArmorSet = addArmor(armorMaterialVoid);
	/**Helmet, chestplate, leggings, and boots*/
	public static final List<RegistryObject<Item>> adminiumArmorSet = addArmor(armorMaterialAdminium);
	public static final RegistryObject<Item> diamondString = add("diamond_string", TAB_ITEMS);
	public static final RegistryObject<Item> growthSerum = add("growth_serum", TAB_ITEMS);
	public static final RegistryObject<Item> teleporter = add("teleporter", TAB_ITEMS, () -> new ItemTeleporter(new Item.Properties()));
	public static final RegistryObject<Item> teleporter2 = add("teleporter2", TAB_ITEMS);
	public static final RegistryObject<Item> goodTurret = add("good_turret", TAB_ITEMS);
	public static final RegistryObject<Item> goodTurret2 = add("good_turret2", TAB_ITEMS);
	public static final RegistryObject<Item> goodTurret3 = add("good_turret3", TAB_ITEMS);
	public static final RegistryObject<Item> goldenPotatoe = add("golden_potatoe", TAB_ITEMS);
	public static final RegistryObject<Item> goldenBread = add("golden_bread", TAB_ITEMS);
	public static final RegistryObject<Item> goldenCookie = add("golden_cookie", TAB_ITEMS);
	public static final RegistryObject<Item> goldenMelon = add("golden_melon", TAB_ITEMS);
	public static final RegistryObject<Item> goldenPumpkinPie = add("golden_pumpkin_pie", TAB_ITEMS);
	public static final RegistryObject<Item> diamondApple = add("diamond_apple", TAB_ITEMS);
	public static final RegistryObject<Item> diamondPotatoe = add("diamond_potatoe", TAB_ITEMS);
	public static final RegistryObject<Item> diamondBread = add("diamond_bread", TAB_ITEMS);
	public static final RegistryObject<Item> diamondCookie = add("diamond_cookie", TAB_ITEMS);
	public static final RegistryObject<Item> diamondMelon = add("diamond_melon", TAB_ITEMS);
	public static final RegistryObject<Item> diamondPumpkinPie = add("diamond_pumpkin_pie", TAB_ITEMS);
	public static final RegistryObject<Item> pleasantBladeSeed = add("pleasant_blade_seed", TAB_ITEMS);
	public static final RegistryObject<Item> pleasantBladeLeaf = add("pleasant_blade_leaf", TAB_ITEMS);
	public static final RegistryObject<Item> pleasantBladeFlower = add("pleasant_blade_flower", TAB_ITEMS);
	public static final RegistryObject<Item> pleasantBladeBrew = add("pleasant_blade_brew", TAB_ITEMS);
	public static final RegistryObject<Item> malgrum = add("malgrum", TAB_ITEMS);
	public static final RegistryObject<Item> malgrumSeeds = add("malgrum_seeds", TAB_ITEMS);
	public static final RegistryObject<Item> chaff = add("chaff", TAB_ITEMS);
	public static final RegistryObject<Item> eggTitan = add("egg_titan", TAB_ITEMS);

	static
	{
		// Bedrock is harvestable in this mod
		TAB_BLOCKS.add(() -> Items.BEDROCK);

		addTab("blocks", TAB_BLOCKS, () -> BlockRegistry.harcadium_ore.get(0).get());
		addTab("items", TAB_ITEMS, harcadium);
		addTab("weapons", TAB_COMBAT, harcadiumTools.get(4));
		addTab("tools", TAB_TOOLS, harcadiumTools.get(0));
		addTab("mobs", TAB_MOBS, () -> Items.WITHER_SKELETON_SKULL);
	}

	private static ItemMaterial createTier(String name, Tier previous, int durability, float efficiency, float damage, int enchantability)
	{
		ItemMaterial material = new ItemMaterial(name, BlockTags.create(new ResourceLocation(TheTitans.MODID, "needs_" + name + "_tool")), durability, efficiency, damage, enchantability);
		TierSortingRegistry.registerTier(material, new ResourceLocation(TheTitans.MODID, name), List.of(previous), List.of());
		return material;
	}

	private static List<RegistryObject<Item>> addTools(ItemMaterial material)
	{
		String name = material.getName();
		return List.of
		(
			add(name + "_pickaxe", TAB_TOOLS, () -> new BasePickaxe(material, new Item.Properties())),
			add(name + "_axe", TAB_TOOLS, () -> new BaseAxe(material, new Item.Properties())),
			add(name + "_spade", TAB_TOOLS, () -> new BaseShovel(material, new Item.Properties())),
			add(name + "_hoe", TAB_TOOLS, () -> new BaseHoe(material, new Item.Properties())),
			add(name + "_sword", TAB_COMBAT, () -> new BaseTitanSword(material, new Item.Properties()))
		);
	}

	private static List<RegistryObject<Item>> addArmor(ItemMaterial material)
	{
		String name = material.getName();
		return List.of
		(
			add(name + "_helmet", TAB_COMBAT, () -> new BaseArmor(material, ArmorItem.Type.HELMET, new Item.Properties())),
			add(name + "_chestplate", TAB_COMBAT, () -> new BaseArmor(material, ArmorItem.Type.CHESTPLATE, new Item.Properties())),
			add(name + "_leggings", TAB_COMBAT, () -> new BaseArmor(material, ArmorItem.Type.LEGGINGS, new Item.Properties())),
			add(name + "_boots", TAB_COMBAT, () -> new BaseArmor(material, ArmorItem.Type.BOOTS, new Item.Properties()))
		);
	}

	private static void addTab(String name, List<Supplier<? extends ItemLike>> items, Supplier<? extends ItemLike> icon)
	{
		TABS.register(name, () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + TheTitans.MODID + "_" + name))
			.icon(() -> new ItemStack(icon.get()))
			.displayItems((parameters, output) -> items.forEach(item -> output.accept(item.get())))
			.build());
	}

	static void addBlock(RegistryObject<Block> block)
	{
		add(block.getId().getPath(), TAB_BLOCKS, () -> new BlockItem(block.get(), new Item.Properties()));
	}

	static void addSpawnEgg(RegistryObject<? extends EntityType<? extends Mob>> entity, int primary, int secondary)
	{
		add(entity.getId().getPath() + "_spawn_egg", TAB_MOBS, () -> new ForgeSpawnEggItem(entity, primary, secondary, new Item.Properties()));
	}

	private static RegistryObject<Item> add(String name, List<Supplier<? extends ItemLike>> tab)
	{
		return add(name, tab, () -> new Item(new Item.Properties()));
	}

	private static RegistryObject<Item> add(String name, List<Supplier<? extends ItemLike>> tab, Supplier<Item> item)
	{
		RegistryObject<Item> object = ITEMS.register(name, item);
		tab.add(object);
		return object;
	}
}
