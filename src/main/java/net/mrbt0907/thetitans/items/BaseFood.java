package net.mrbt0907.thetitans.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class BaseFood extends Item
{
	public BaseFood(int hunger, float saturation, boolean isWolfFood, Properties properties)
	{
		super(properties.food(createFood(hunger, saturation, isWolfFood)));
	}

	private static FoodProperties createFood(int hunger, float saturation, boolean isWolfFood)
	{
		FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(hunger).saturationMod(saturation);
		return (isWolfFood ? builder.meat() : builder).build();
	}
}
