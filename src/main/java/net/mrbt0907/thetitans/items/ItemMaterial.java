package net.mrbt0907.thetitans.items;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**Defines the stats of a set of tools or armor*/
public class ItemMaterial implements Tier, ArmorMaterial
{
	private static final int[] BASE_DURABILITY = {11, 16, 15, 13};

	private final String name;
	/** The tag of the blocks that need at least this material to be harvested*/
	private final TagKey<Block> tag;
	/** The number of uses this material allows.*/
	private final int durability;
	/** The strength of this tool material against blocks which it is effective against.*/
	private final float efficiency;
	/** Damage versus entities.*/
	private final float damage;
	/** The armor points of the helmet, chestplate, leggings, and boots*/
	private final int[] armor;
	private final float toughness;
	/** Defines the natural enchantability factor of the material.*/
	private final int enchantability;
	private final SoundEvent equipSound;

	private ItemMaterial(String name, TagKey<Block> tag, int durability, float efficiency, float damage, int[] armor, float toughness, int enchantability, SoundEvent equipSound)
	{
		this.name = name;
		this.tag = tag;
		this.durability = durability;
		this.efficiency = efficiency;
		this.damage = damage;
		this.armor = armor;
		this.toughness = toughness;
		this.enchantability = enchantability;
		this.equipSound = equipSound;
	}

	/**Creates a new item material for tools and weapons*/
	public ItemMaterial(String name, TagKey<Block> tag, int durability, float efficiency, float damage, int enchantability)
	{
		this(name, tag, durability, efficiency, damage, new int[4], 0.0F, enchantability, null);
	}

	/**Creates a new item material for armor sets*/
	public ItemMaterial(String name, int durability, int helmetArmor, int chestplateArmor, int leggingsArmor, int bootsArmor, float toughness, int enchantability, SoundEvent equipSound)
	{
		this(name, null, durability, 0.0F, 0.0F, new int[] {helmetArmor, chestplateArmor, leggingsArmor, bootsArmor}, toughness, enchantability, equipSound);
	}

	private static int index(ArmorItem.Type type)
	{
		return switch (type)
		{
			case HELMET -> 0;
			case CHESTPLATE -> 1;
			case LEGGINGS -> 2;
			case BOOTS -> 3;
		};
	}

	@Override
	public int getUses() {return durability;}

	@Override
	public float getSpeed() {return efficiency;}

	@Override
	public float getAttackDamageBonus() {return damage;}

	/**Superseded by the tier sorting registry*/
	@Override
	@Deprecated
	public int getLevel() {return 4;}

	@Override
	public TagKey<Block> getTag() {return tag;}

	@Override
	public int getDurabilityForType(ArmorItem.Type type) {return BASE_DURABILITY[index(type)] * durability;}

	@Override
	public int getDefenseForType(ArmorItem.Type type) {return armor[index(type)];}

	@Override
	public SoundEvent getEquipSound() {return equipSound;}

	@Override
	public float getToughness() {return toughness;}

	@Override
	public float getKnockbackResistance() {return 0.0F;}

	@Override
	public int getEnchantmentValue() {return enchantability;}

	@Override
	public Ingredient getRepairIngredient() {return Ingredient.EMPTY;}

	@Override
	public String getName() {return name;}
}
