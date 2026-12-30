package net.mrbt0907.thetitans.registries;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.mrbt0907.thetitans.TheTitans;
import net.mrbt0907.thetitans.entity.EntityGammaLightning;
import net.mrbt0907.thetitans.entity.EntityUrLightning;
import net.mrbt0907.thetitans.entity.boss.*;
import net.mrbt0907.thetitans.entity.god.EntityWitherzilla;
import net.mrbt0907.thetitans.entity.titan.EntityTitan;

public class EntityRegistry
{
	public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheTitans.MODID);
	public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, TheTitans.MODID);
	/**In chunks. Same as 2048 blocks*/
	private static final int TRACKING_RANGE = 128;

	public static final RegistryObject<Attribute> HEALTH = ATTRIBUTES.register("titan.health", () -> new RangedAttribute("attribute.name.titan.health", 2000.0D, 0.0D, Double.MAX_VALUE).setSyncable(true));
	public static final RegistryObject<Attribute> STAMINA = ATTRIBUTES.register("titan.stamina", () -> new RangedAttribute("attribute.name.titan.stamina", 2000.0D, 0.0D, Double.MAX_VALUE).setSyncable(true));

	public static final RegistryObject<EntityType<EntitySilverfishTitanProto>> SILVERFISH_TITAN_PROTO = createEntityWithEgg("silverfish_titan_proto", EntitySilverfishTitanProto::new, 0.4F, 0.3F, 7237230, 3158064);
	public static final RegistryObject<EntityType<EntityCaveSpiderTitanProto>> CAVE_SPIDER_TITAN_PROTO = createEntityWithEgg("cave_spider_titan_proto", EntityCaveSpiderTitanProto::new, 0.98F, 0.56F, 803406, 11013646);
	public static final RegistryObject<EntityType<EntitySpiderTitanProto>> SPIDER_TITAN_PROTO = createEntityWithEgg("spider_titan_proto", EntitySpiderTitanProto::new, 1.4F, 0.8F, 3419431, 11013646);
	public static final RegistryObject<EntityType<EntitySkeletonTitanProto>> SKELETON_TITAN_PROTO = createEntityWithEgg("skeleton_titan_proto", EntitySkeletonTitanProto::new, 0.5F, 2.0F, 12698049, 4802889);
	public static final RegistryObject<EntityType<EntityZombieTitanProto>> ZOMBIE_TITAN_PROTO = createEntityWithEgg("zombie_titan_proto", EntityZombieTitanProto::new, 0.5F, 2.0F, 44975, 7969893);
	public static final RegistryObject<EntityType<EntityHuskTitanProto>> HUSK_TITAN_PROTO = createEntityWithEgg("husk_titan_proto", EntityHuskTitanProto::new, 0.53F, 2.125F, 7958625, 15125652);
	public static final RegistryObject<EntityType<EntityPigZombieTitanProto>> PIGZOMBIE_TITAN_PROTO = createEntityWithEgg("pigzombie_titan_proto", EntityPigZombieTitanProto::new, 0.5F, 2.0F, 15373203, 5009705);
	public static final RegistryObject<EntityType<EntityWitherzilla>> WITHERZILLA = createEntityWithEgg("witherzilla", EntityWitherzilla::new, 5.0F, 5.0F, 0x000000, 0xffffea);
	public static final RegistryObject<EntityType<EntityGammaLightning>> GAMMA_LIGHTNING = createLightning("gamma_lightning", EntityGammaLightning::new);
	public static final RegistryObject<EntityType<EntityUrLightning>> UR_LIGHTNING = createLightning("ur_lightning", EntityUrLightning::new);

	private static <T extends Mob> RegistryObject<EntityType<T>> createEntityWithEgg(String name, EntityType.EntityFactory<T> factory, float width, float height, int primary, int secondary)
	{
		RegistryObject<EntityType<T>> entity = createEntity(name, EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height).fireImmune().canSpawnFarFromPlayer());
		ItemRegistry.addSpawnEgg(entity, primary, secondary);
		return entity;
	}

	private static <T extends Entity> RegistryObject<EntityType<T>> createLightning(String name, EntityType.EntityFactory<T> factory)
	{
		return createEntity(name, EntityType.Builder.of(factory, MobCategory.MISC).noSave().sized(0.0F, 0.0F));
	}

	private static <T extends Entity> RegistryObject<EntityType<T>> createEntity(String name, EntityType.Builder<T> builder)
	{
		return ENTITIES.register(name, () -> builder.clientTrackingRange(TRACKING_RANGE).updateInterval(1).setShouldReceiveVelocityUpdates(true).build(TheTitans.MODID + ":" + name));
	}

	public static void registerAttributes(EntityAttributeCreationEvent event)
	{
		event.put(SILVERFISH_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(CAVE_SPIDER_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(SPIDER_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(SKELETON_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(ZOMBIE_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(HUSK_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(PIGZOMBIE_TITAN_PROTO.get(), EntityPreTitan.createAttributes().build());
		event.put(WITHERZILLA.get(), EntityTitan.createAttributes().build());
	}
}
