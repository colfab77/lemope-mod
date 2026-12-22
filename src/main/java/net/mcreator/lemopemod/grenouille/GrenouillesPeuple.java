package net.mcreator.lemopemod.grenouille;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeMod;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanGrenouillesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des grenouilles, freres des lezards : six rangs et leur monture volante, la Libellule des Brumes.
 * Ils vivent seulement dans la dimension du mod : surtout au Lac de la Desolation, un peu aux Lacs de cratere volcanique.
 * Modeles, textures et animations : outils/grenouilles/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GrenouillesPeuple extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<HommeGrenouille.Sauteur> sauteur = type("grenouille_sauteur", HommeGrenouille.Sauteur::new, 0.7F, 1.6F);
	public static final EntityType<HommeGrenouille.Lame> lame = type("grenouille_lame", HommeGrenouille.Lame::new, 0.7F, 1.7F);
	public static final EntityType<HommeGrenouille.Chevalier> chevalier = type("grenouille_chevalier", HommeGrenouille.Chevalier::new, 0.8F, 2.0F);
	public static final EntityType<HommeGrenouille.Rempart> rempart = type("grenouille_rempart", HommeGrenouille.Rempart::new, 1.5F, 2.6F);
	public static final EntityType<HommeGrenouille.Chamane> chamane = type("grenouille_chamane", HommeGrenouille.Chamane::new, 0.9F, 2.0F);
	public static final EntityType<HommeGrenouille.Reine> reine = type("grenouille_reine", HommeGrenouille.Reine::new, 1.0F, 2.6F);
	public static final EntityType<MontureLibellule> libellule = type("libellule_des_brumes", MontureLibellule::new, 1.7F, 2.0F);
	public static final EntityType<Harpon> harpon = harpon();

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	private static EntityType<Harpon> harpon() {
		EntityType<Harpon> t = EntityType.Builder.<Harpon>create(Harpon::new, EntityClassification.MISC).setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64).setUpdateInterval(1).size(0.5F, 0.5F).build("grenouille_harpon");
		t.setRegistryName("grenouille_harpon");
		return t;
	}

	public GrenouillesPeuple(Lemopemodv2ModElements instance) {
		super(instance, 9541);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		ajouter(sauteur, "grenouille_sauteur", 0x68B03A, 0xF07E28);
		ajouter(lame, "grenouille_lame", 0x2E80F0, 0xC42C4A);
		ajouter(chevalier, "grenouille_chevalier", 0xF6B822, 0x36D6A0);
		ajouter(rempart, "grenouille_rempart", 0x8E843E, 0x96684A);
		ajouter(chamane, "grenouille_chamane", 0x8A6296, 0xAAFF8C);
		ajouter(reine, "grenouille_reine", 0xA8E0B2, 0x9678E2);
		ajouter(libellule, "libellule_des_brumes", 0x1C8470, 0x6EFFDC);
		elements.entities.add(() -> harpon);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanGrenouillesItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		String b = event.getName().getPath();
		boolean desolation = "le_lacdela_desolation".equals(b);
		if (!desolation && !"leslacsdecraterevolcanique".equals(b))
			return;
		int k = desolation ? 2 : 1; // le lac est leur royaume ; dans les crateres, ils visitent leurs freres
		ajouter(event, sauteur, 3 * k, 1, 3);
		ajouter(event, lame, 2 * k, 1, 2);
		ajouter(event, chevalier, 2 * k, 1, 1);
		ajouter(event, chamane, k, 1, 1);
		ajouter(event, libellule, k, 1, 2);
		if (desolation) {
			ajouter(event, rempart, 2, 1, 1);
			ajouter(event, reine, 1, 1, 1);
		}
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(sauteur);
		placer(lame);
		placer(chevalier);
		placer(rempart);
		placer(chamane);
		placer(reine);
		placer(libellule);
	}

	/** De nuit comme de jour (un peu moins de jour), comme les autres peuples. */
	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> MonsterEntity.canMonsterSpawnInLight(tt, w, r, p, rnd) || rnd.nextInt(3) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul)
					.createMutableAttribute(ForgeMod.SWIM_SPEED.get(), 2.4);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(sauteur, base(0.31, 28, 3, 5, 0).create());
			event.put(lame, base(0.35, 34, 5, 6, 0).create());
			event.put(chevalier, base(0.3, 50, 11, 8, 0.2).create());
			event.put(rempart, base(0.22, 120, 16, 13, 1.0).create());
			event.put(chamane, base(0.27, 42, 5, 4, 0).create());
			event.put(reine, base(0.3, 140, 12, 12, 0.7).create());
			event.put(libellule, MontureTribu.attributs(0.3, 50, 6, 7).createMutableAttribute(Attributes.FOLLOW_RANGE, 36).create());
		}
	}
}
