package net.mcreator.lemopemod.bestiaire;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les Flakes (memes identifiants que ceux de MCreator, les mondes deja joues les gardent). Ils ont quitte la neige : en attendant
 * les Plaines des Pommiers sauvages (biomes.md), ils vivent dans la foret des petales. Le chef arrive avec sa bande.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Flakes extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<FlakeEntity> villageoisflake = type("villageoisflake", 0.6F, 1.4F);
	public static final EntityType<FlakeEntity> roiflake = type("roiflake", 1.1F, 1.9F);

	private static EntityType<FlakeEntity> type(String nom, float largeur, float hauteur) {
		EntityType<FlakeEntity> t = EntityType.Builder.<FlakeEntity>create(FlakeEntity::new, EntityClassification.CREATURE).setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64).setUpdateInterval(3).size(largeur, hauteur).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Flakes(Lemopemodv2ModElements instance) {
		super(instance, 151);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> villageoisflake);
		elements.entities.add(() -> roiflake);
		elements.items.add(() -> new SpawnEggItem(villageoisflake, 0xDEB658, 0x3A7068, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName("villageoisflake_spawn_egg"));
		elements.items.add(() -> new SpawnEggItem(roiflake, 0xDEB658, 0xC42C28, new Item.Properties().group(CreaturesItemGroup.tab)).setRegistryName("roiflake_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() != null && "lemopemodv2:hanabirano_hayashi_forestof_petals".equals(event.getName().toString()))
			event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(roiflake, 3, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		// la bande nait avec le terrain : pas de nouvelles bandes en continu
		EntitySpawnPlacementRegistry.register(roiflake, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> raison == SpawnReason.CHUNK_GENERATION && monde.getBlockState(pos.down()).isIn(Blocks.GRASS_BLOCK));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(villageoisflake, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.27)
					.createMutableAttribute(Attributes.MAX_HEALTH, 10).create());
			event.put(roiflake, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25).createMutableAttribute(Attributes.MAX_HEALTH, 24)
					.create());
		}
	}
}
