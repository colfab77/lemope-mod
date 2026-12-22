package net.mcreator.lemopemod.nord;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.material.Material;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/** Le yeti cyclope a une corne : rare, toujours seul, dans la neige du Montblizard, de jour comme de nuit. */
@Lemopemodv2ModElements.ModElement.Tag
public class YetisCorne extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<YetiCorneEntity> yeti_corne = construire();

	private static EntityType<YetiCorneEntity> construire() {
		EntityType<YetiCorneEntity> t = EntityType.Builder.<YetiCorneEntity>create(YetiCorneEntity::new, EntityClassification.MONSTER)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).size(1.9F, 4.4F).build("yeti_corne");
		t.setRegistryName("yeti_corne");
		return t;
	}

	public YetisCorne(Lemopemodv2ModElements instance) {
		super(instance, 9455);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> yeti_corne);
		elements.items.add(() -> new SpawnEggItem(yeti_corne, 0x4A3630, 0xF0A020, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName("yeti_corne_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (new ResourceLocation("lemopemodv2:montblizard").equals(event.getName()))
			event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(yeti_corne, 4, 1, 1));
	}

	/** Sur la neige, a ciel ouvert, et jamais deux a moins de 96 blocs. */
	private static boolean place(EntityType<YetiCorneEntity> type, IServerWorld monde, SpawnReason raison, BlockPos pos, Random alea) {
		if (monde.getDifficulty() == Difficulty.PEACEFUL)
			return false;
		if (raison == SpawnReason.SPAWN_EGG || raison == SpawnReason.COMMAND)
			return true;
		Material m = monde.getBlockState(pos.down()).getMaterial();
		if (m != Material.ORGANIC && m != Material.SNOW_BLOCK && m != Material.EARTH && m != Material.SNOW)
			return false;
		return monde.canSeeSky(pos) && monde.getEntitiesWithinAABB(YetiCorneEntity.class, new AxisAlignedBB(pos).grow(96, 64, 96)).isEmpty();
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(yeti_corne, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, YetisCorne::place);
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(yeti_corne, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.24)
					.createMutableAttribute(Attributes.MAX_HEALTH, 120).createMutableAttribute(Attributes.ARMOR, 6)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8)
					.createMutableAttribute(Attributes.ATTACK_KNOCKBACK, 0.5).createMutableAttribute(Attributes.ATTACK_DAMAGE, 11).create());
		}
	}
}
