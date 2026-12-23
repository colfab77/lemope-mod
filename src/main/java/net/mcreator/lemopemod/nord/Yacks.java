package net.mcreator.lemopemod.nord;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.material.Material;

import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Le Yack de givre des terres gelees (modele : outils/epique/yack2.py) : une proie deguisee en predateur, qui se tond a la cisaille. */
@Lemopemodv2ModElements.ModElement.Tag
public class Yacks extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<YackEntity> yack = construire();

	private static EntityType<YackEntity> construire() {
		EntityType<YackEntity> t = EntityType.Builder.<YackEntity>create(YackEntity::new, EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(2.4F, 2.9F).build("yack");
		t.setRegistryName("yack");
		return t;
	}

	public Yacks(Lemopemodv2ModElements instance) {
		super(instance, 9453);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> yack);
		elements.items.add(() -> new SpawnEggItem(yack, 0xE8E2D2, 0x4A3E38, new Item.Properties().group(ClanKoboldsItemGroup.tab))
				.setRegistryName("yack_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		ResourceLocation n = event.getName();
		if (n == null)
			return;
		String s = n.toString();
		if (s.equals("lemopemodv2:froidhiver") || s.equals("lemopemodv2:montblizard") || s.equals("lemopemodv2:valleedu_blizzard"))
			event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(yack, 10, 2, 4));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(yack, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, world, reason, pos, random) -> {
					Material m = world.getBlockState(pos.down()).getMaterial();
					return (m == Material.ORGANIC || m == Material.SNOW_BLOCK || m == Material.EARTH) && world.getLightSubtracted(pos, 0) > 8;
				});
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(yack, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.2)
					.createMutableAttribute(Attributes.MAX_HEALTH, 50).createMutableAttribute(Attributes.ARMOR, 2)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).createMutableAttribute(Attributes.ATTACK_DAMAGE, 6).create());
		}
	}
}
