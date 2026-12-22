package net.mcreator.lemopemod.panda;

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
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanPandasItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des pandas (culture sino-nippone, armes de bambou et de jade) : cinq rangs et leur monture, le grand tigre blanc.
 * Ils vivent seulement dans la dimension du mod : Sokono Mori, la foret de bambou.
 * Modeles, textures et animations : outils/pandas/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PandasPeuple extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<PandaEntity.Sentinelle> sentinelle = type("panda_sentinelle", PandaEntity.Sentinelle::new, 1.1F, 2.0F);
	public static final EntityType<PandaEntity.Lutteur> lutteur = type("panda_lutteur", PandaEntity.Lutteur::new, 1.4F, 2.4F);
	public static final EntityType<PandaEntity.MaitreThe> maitreThe = type("panda_maitre_the", PandaEntity.MaitreThe::new, 1.1F, 2.1F);
	public static final EntityType<PandaEntity.Eclaireuse> eclaireuse = type("panda_eclaireuse", PandaEntity.Eclaireuse::new, 0.8F, 1.9F);
	public static final EntityType<PandaEntity.General> general = type("panda_general", PandaEntity.General::new, 1.4F, 2.5F);
	public static final EntityType<TigreBlanc> tigreBlanc = type("tigre_blanc", TigreBlanc::new, 1.9F, 2.7F);
	public static final EntityType<TigreFeu> tigreFeu = nommer("tigre_feu",
			EntityType.Builder.<TigreFeu>create(TigreFeu::new, EntityClassification.MONSTER).immuneToFire(), 1.9F, 2.7F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		return nommer(nom, EntityType.Builder.create(f, EntityClassification.MONSTER), l, h);
	}

	private static <T extends MonsterEntity> EntityType<T> nommer(String nom, EntityType.Builder<T> b, float l, float h) {
		EntityType<T> t = b.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public PandasPeuple(Lemopemodv2ModElements instance) {
		super(instance, 9541);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		ajouter(sentinelle, "panda_sentinelle", 0xF0EEE6, 0x5C9A3C);
		ajouter(lutteur, "panda_lutteur", 0xF0EEE6, 0x54F0B2);
		ajouter(maitreThe, "panda_maitre_the", 0xF0EEE6, 0x1C5C44);
		ajouter(eclaireuse, "panda_eclaireuse", 0xC05A22, 0xF0E6D2);
		ajouter(general, "panda_general", 0x22202A, 0xD6A83C);
		ajouter(tigreBlanc, "tigre_blanc", 0xF4F6F8, 0x1E1E2C);
		ajouter(tigreFeu, "tigre_feu", 0xF4F0EA, 0xFF7A1E);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanPandasItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2:sokono_moriforetdebambou".equals(event.getName().toString()))
			return;
		ajouter(event, sentinelle, 8, 2, 4);
		ajouter(event, eclaireuse, 5, 1, 2);
		ajouter(event, lutteur, 3, 1, 1);
		ajouter(event, maitreThe, 2, 1, 1);
		ajouter(event, general, 1, 1, 1);
		ajouter(event, tigreBlanc, 1, 1, 1);
		ajouter(event, tigreFeu, 1, 1, 1); // encore plus rare : voir init
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(sentinelle);
		placer(lutteur);
		placer(maitreThe);
		placer(eclaireuse);
		placer(general);
		placer(tigreBlanc);
		EntitySpawnPlacementRegistry.register(tigreFeu, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> rnd.nextInt(5) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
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
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(sentinelle, base(0.29, 48, 10, 8, 0.4).create());
			event.put(lutteur, base(0.27, 100, 10, 10, 0.8).create());
			event.put(maitreThe, base(0.27, 40, 4, 5, 0.2).create());
			event.put(eclaireuse, base(0.33, 26, 4, 4, 0).create());
			event.put(general, base(0.29, 130, 14, 12, 0.7).create());
			event.put(tigreFeu, MontureTribu.attributs(0.32, 120, 10, 13).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(tigreBlanc, MontureTribu.attributs(0.32, 90, 8, 11).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
		}
	}
}
