package net.mrbt0907.thetitans.util;

import javax.annotation.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.mrbt0907.thetitans.TheTitans;

/**What each damage type bypasses is defined in the damage type tags*/
public class DamageSources
{
	public static final ResourceKey<DamageType> TITAN_DAMAGE = create("titan_damage");
	public static final ResourceKey<DamageType> TITAN_DAMAGE_ABSOLUTE = create("titan_damage_absolute");
	public static final ResourceKey<DamageType> PROTO_TITAN_PIERCING = create("proto_titan_piercing");
	public static final ResourceKey<DamageType> PROTO_TITAN_ABSOLUTE = create("proto_titan_absolute");
	public static final ResourceKey<DamageType> PROTO_TITAN_OMNIPOTENT = create("proto_titan_omnipotent");
	public static final ResourceKey<DamageType> GAMMA_BOLT = create("gamma_bolt");
	public static final ResourceKey<DamageType> LIGHTNING_BOLT = create("lightning_bolt");

	private static ResourceKey<DamageType> create(String name)
	{
		return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(TheTitans.MODID, name));
	}

	public static DamageSource source(Level level, ResourceKey<DamageType> type, @Nullable Entity attacker)
	{
		return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), attacker);
	}

	public static DamageSource gammaBolt(Level level)
	{
		return source(level, GAMMA_BOLT, null);
	}

	public static DamageSource lightningBolt(Level level)
	{
		return source(level, LIGHTNING_BOLT, null);
	}

	public static DamageSource causeTitanDamage(Entity attacker)
	{
		return causeTitanDamage(attacker, true);
	}

	public static DamageSource causeTitanDamage(Entity attacker, boolean bypass)
	{
		return source(attacker.level(), bypass ? TITAN_DAMAGE_ABSOLUTE : TITAN_DAMAGE, attacker);
	}

	public static boolean isTitanDamage(DamageSource source)
	{
		return source.is(TITAN_DAMAGE) || source.is(TITAN_DAMAGE_ABSOLUTE);
	}
}
