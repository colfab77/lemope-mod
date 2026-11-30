package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Tortue guerriere a lance sur un Belbe : rare, pacifique tant que la tribu n'est pas provoquee. */
@Lemopemodv2ModElements.ModElement.Tag
public class BelbeLancierEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(1.3f, 3.0f)).build("belbe_tortue_lancier").setRegistryName("belbe_tortue_lancier");

	public BelbeLancierEntity(Lemopemodv2ModElements instance) {
		super(instance, 9301);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0x1A9634, 0xCE4E16, new Item.Properties().group(TributdestortuetabsItemGroup.tab))
				.setRegistryName("belbe_tortue_lancier_spawn_egg"));
	}

	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		if (!new ResourceLocation("lemopemodv2:sanctuaire_verdoyant").equals(event.getName()))
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, 1, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawn);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, MontureTribu.attributs(0.30, 40, 5, 7).create());
		}
	}

	public static class CustomEntity extends MontureTribu.Lancier {
		public CustomEntity(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}
	}
}
