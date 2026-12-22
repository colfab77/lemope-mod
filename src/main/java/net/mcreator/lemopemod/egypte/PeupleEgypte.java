package net.mcreator.lemopemod.egypte;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple d'Egypte. Il vit seulement dans la dimension du mod : Desert de Braises Blanches (sa maison) et Dunes sans fin.
 * Modeles, textures et animations : outils/egypte/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PeupleEgypte extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<HommeSerpent.Garde> garde = type("egypte_garde", HommeSerpent.Garde::new, 1.1F, 2.8F, false);
	public static final EntityType<HommeSerpent.Pretresse> pretresse = type("egypte_pretresse", HommeSerpent.Pretresse::new, 1.0F, 2.9F, true);
	public static final EntityType<Momie.Soldat> soldat = type("egypte_soldat", Momie.Soldat::new, 0.7F, 2.0F, false);
	public static final EntityType<Momie.Gardien> gardien = type("egypte_gardien", Momie.Gardien::new, 1.6F, 3.5F, false);
	public static final EntityType<Hierophante> hierophante = type("egypte_hierophante", Hierophante::new, 1.1F, 3.3F, false);
	public static final EntityType<SphinxScorpion> sphinx = type("sphinx_scorpion", SphinxScorpion::new, 4.6F, 5.6F, true);

	public static ItemGroup onglet;

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h, boolean ignifuge) {
		EntityType.Builder<T> b = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h);
		if (ignifuge)
			b.immuneToFire();
		EntityType<T> t = b.build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public PeupleEgypte(Lemopemodv2ModElements instance) {
		super(instance, 9550);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		onglet = new ItemGroup("tabpeuple_egypte") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(Items.GOLDEN_HELMET);
			}
		};
		ajouter(garde, "egypte_garde", 0x683E20, 0xE8B038);
		ajouter(pretresse, "egypte_pretresse", 0xE8DEC8, 0xFFA028);
		ajouter(soldat, "egypte_soldat", 0xDECCA4, 0x32D6C2);
		ajouter(gardien, "egypte_gardien", 0xDEA030, 0x1E3C96);
		ajouter(hierophante, "egypte_hierophante", 0x1A2C42, 0x3CD6C4);
		ajouter(sphinx, "sphinx_scorpion", 0xE2D2B2, 0xDEA030);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(onglet)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		boolean braises = "le_desertde_braises_blanches".equals(event.getName().getPath());
		if (!braises && !"les_dunes_sans_fin".equals(event.getName().getPath()))
			return;
		ajouter(event, soldat, braises ? 10 : 5, 2, 4);
		ajouter(event, garde, braises ? 6 : 3, 1, 3);
		ajouter(event, pretresse, 2, 1, 1);
		ajouter(event, gardien, 2, 1, 1);
		ajouter(event, hierophante, 1, 1, 1);
		if (braises)
			ajouter(event, sphinx, 1, 1, 1);
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		// les vivants sortent de jour comme de nuit ; les morts attendent l'obscurite
		vivants(garde);
		vivants(pretresse);
		morts(soldat);
		morts(gardien);
		EntitySpawnPlacementRegistry.register(hierophante, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				Hierophante::peutApparaitre);
		EntitySpawnPlacementRegistry.register(sphinx, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				SphinxScorpion::peutApparaitre);
	}

	private static <T extends MonsterEntity> void vivants(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> rnd.nextInt(3) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	private static <T extends MonsterEntity> void morts(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawnInLight);
	}

	private static class Attributs {
		private static AttributeModifierMap base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul).create();
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(garde, base(0.29, 65, 8, 8, 0.4));
			event.put(pretresse, base(0.28, 40, 4, 7, 0.2));
			event.put(soldat, base(0.26, 26, 4, 5, 0));
			event.put(gardien, base(0.22, 110, 12, 13, 0.9));
			event.put(hierophante, base(0.26, 220, 8, 8, 0.7));
			event.put(sphinx, base(0.25, 550, 14, 16, 1.0));
		}
	}
}
