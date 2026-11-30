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

/** Le Belbe bleu (oeufs de la tribu des tortues) : modele d'origine, variantes de couleur, apprivoisable, selle, petits coffres. Voir rat/MontureTribu. */
@Lemopemodv2ModElements.ModElement.Tag
public class MonturesquelettiquenonsquelettiqueEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(1.5f, 1.4f)).build("monturesquelettiquenonsquelettique").setRegistryName("monturesquelettiquenonsquelettique");

	public MonturesquelettiquenonsquelettiqueEntity(Lemopemodv2ModElements instance) {
		super(instance, 14);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0x9E8FBD, 0xF0622C, new Item.Properties().group(TributdestortuetabsItemGroup.tab))
				.setRegistryName("monturesquelettiquenonsquelettique_spawn_egg"));
	}

	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		if (!new ResourceLocation("lemopemodv2:sanctuaire_verdoyant").equals(event.getName()))
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, 3, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawn);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, MontureTribu.attributs(0.30, 40, 2, 6).create());
		}
	}

	public static class CustomEntity extends MontureTribu {
		public CustomEntity(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected double siege() {
			return 0.72D;
		}
	}
}
