package net.mcreator.lemopemod.kobold;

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
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le clan des kobolds (terres gelees du Grand Yeti) et leurs smilodons.
 * Chasseur des neiges, Croc-de-Givre, Chaman du Givre, Maitre-Crocs (dresseur, toujours en selle),
 * Ecraseur, Chef de Meute (sur son smilodon de guerre). Oeufs dans l'onglet « Clan des kobolds ».
 * Ils apparaissent (rarement) dans les biomes de l'antre du Grand Yeti.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class KoboldsClan extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<KoboldEntity.Chasseur> chasseur = type("kobold_chasseur", KoboldEntity.Chasseur::new, 0.6F, 1.3F);
	public static final EntityType<KoboldEntity.Bouclier> guerrier = type("kobold_guerrier", KoboldEntity.Bouclier::new, 0.6F, 1.35F);
	public static final EntityType<KoboldEntity.Chaman> chaman = type("kobold_chaman", KoboldEntity.Chaman::new, 0.6F, 1.3F);
	public static final EntityType<KoboldEntity.Guerrier> dresseur = type("kobold_dresseur",
			(t, w) -> new KoboldEntity.Guerrier(t, w, 3.2, "attack_dague", 1F, false), 0.6F, 1.3F);
	public static final EntityType<KoboldEntity.Ecraseur> ecraseur = type("kobold_ecraseur", KoboldEntity.Ecraseur::new, 0.8F, 1.6F);
	public static final EntityType<KoboldEntity.Chef> chef = type("kobold_chef", KoboldEntity.Chef::new, 0.7F, 1.55F);
	public static final EntityType<Smilodon> smilodon = type("smilodon_kobold", Smilodon::new, 1.6F, 2.0F);
	/** Deuxieme version, plus massive et bestiale (les deux restent en jeu pour comparer). */
	public static final EntityType<Smilodon> smilodonFeroce = type("smilodon_feroce", Smilodon::new, 1.9F, 2.2F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public KoboldsClan(Lemopemodv2ModElements instance) {
		super(instance, 9360);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		ajouter(chasseur, "kobold_chasseur", 0x7C7876, 0x3C6EC8);
		ajouter(guerrier, "kobold_guerrier", 0x7C7876, 0xDED4BA);
		ajouter(chaman, "kobold_chaman", 0xE8E6E0, 0x8CE6FF);
		ajouter(dresseur, "kobold_dresseur", 0xB0663A, 0x3A281E);
		ajouter(ecraseur, "kobold_ecraseur", 0x52565F, 0xE8DCB4);
		ajouter(chef, "kobold_chef", 0xE8E6E0, 0x46AAEB);
		ajouter(smilodon, "smilodon_kobold", 0xC6A06E, 0xE8DCB4);
		ajouter(smilodonFeroce, "smilodon_feroce", 0xC49660, 0x5C381E);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanKoboldsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	/** Les biomes ou se trouve l'antre du Grand Yeti. */
	private static final String[] BIOMES = {"froidhiver", "givrelame", "montblizard", "valleedu_blizzard"};

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		boolean ok = false;
		for (String b : BIOMES)
			ok |= new ResourceLocation("lemopemodv2", b).equals(event.getName());
		if (!ok)
			return;
		net.minecraftforge.common.world.MobSpawnInfoBuilder s = event.getSpawns();
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chasseur, 6, 2, 3));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(guerrier, 5, 1, 3));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chaman, 2, 1, 1));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(dresseur, 3, 1, 1));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(ecraseur, 2, 1, 1));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chef, 1, 1, 1));
		// l'ancien smilodon des glaciers n'est plus qu'un oeuf de Paques (voir placer : 1 chance sur 10 de plus)
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(smilodon, 1, 1, 1));
		s.getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(smilodonFeroce, 3, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(chasseur);
		placer(guerrier);
		placer(chaman);
		placer(dresseur);
		placer(ecraseur);
		placer(chef);
		placer(smilodon, 10);
		placer(smilodonFeroce);
	}

	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		placer(t, 1);
	}

	/** rarete : 1 = normal ; n = encore une chance sur n de plus (easter egg). */
	private static <T extends MonsterEntity> void placer(EntityType<T> t, int rarete) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> (rarete <= 1 || r != SpawnReason.NATURAL || rnd.nextInt(rarete) == 0)
						&& (MonsterEntity.canMonsterSpawnInLight(tt, w, r, p, rnd) || (rnd.nextInt(3) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd))));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(chasseur, base(0.32, 20, 2, 3).createMutableAttribute(Attributes.FOLLOW_RANGE, 44).create());
			event.put(guerrier, base(0.3, 28, 6, 5).create());
			event.put(chaman, base(0.27, 22, 2, 3).create());
			event.put(dresseur, base(0.3, 26, 4, 5).create());
			event.put(ecraseur, base(0.26, 60, 12, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(chef, base(0.3, 90, 12, 11).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(smilodon, MontureTribu.attributs(0.31, 60, 6, 9).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).create());
			event.put(smilodonFeroce, MontureTribu.attributs(0.29, 85, 8, 12).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).create());
		}
	}
}
