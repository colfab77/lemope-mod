package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;
import java.util.Arrays;

/** Enregistre les tortues de metier (modeles et textures : outils/tortues). */
@Lemopemodv2ModElements.ModElement.Tag
public class TortuesMetier extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<TortueMetier> JARDINIERE = construire("tortue_jardiniere"), CHAMANE = construire("tortue_chamane"),
			BERGERE = construire("tortue_bergere");
	private static final List<EntityType<TortueMetier>> TOUTES = Arrays.asList(JARDINIERE, CHAMANE, BERGERE);
	private static final int[] COULEURS = {0x8FC7E8, 0x7B3FA0, 0x7CCB4E};

	private static EntityType<TortueMetier> construire(String nom) {
		EntityType<TortueMetier> t = EntityType.Builder.<TortueMetier>create(TortueMetier::new, EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(0.6F, 1.1F).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public TortuesMetier(Lemopemodv2ModElements instance) {
		super(instance, 9470);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		for (int i = 0; i < TOUTES.size(); i++) {
			EntityType<TortueMetier> t = TOUTES.get(i);
			int couleur = COULEURS[i];
			elements.entities.add(() -> t);
			elements.items.add(() -> new SpawnEggItem(t, 0x12A836, couleur, new Item.Properties().group(TributdestortuetabsItemGroup.tab))
					.setRegistryName(t.getRegistryName().getPath() + "_spawn_egg"));
		}
	}

	/** Quelques-unes vivent hors des villages ; dans un village, voir {@link VillagesTortues}. */
	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !event.getName().toString().equals("lemopemodv2:sanctuaire_verdoyant"))
			return;
		for (EntityType<TortueMetier> t : TOUTES)
			event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, 1, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<TortueMetier> t : TOUTES)
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, world, reason, pos, random) -> world.getBlockState(pos.down()).getBlock() == Blocks.GRASS_BLOCK);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.tortue.client.TortueMetierRendu.enregistrer();
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			for (EntityType<TortueMetier> t : TOUTES)
				event.put(t, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
						.createMutableAttribute(Attributes.MAX_HEALTH, 20).createMutableAttribute(Attributes.ARMOR, 2)
						.createMutableAttribute(Attributes.ATTACK_DAMAGE, 2).createMutableAttribute(Attributes.FOLLOW_RANGE, 16).create());
		}
	}
}
