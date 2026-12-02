package net.mcreator.lemopemod.fennec;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/**
 * Le clan des fennecs : nomades ruses du Desert de Braises Blanches et des Dunes sans Fin.
 * Eclaireur, pisteur, trappeur, marchand, chef de caravane (sur son scorpion geant), et le scorpion (os ou braise).
 * Modeles faits par outils/fennecs/fabriquer.py. Tout est dans l'onglet creatif « Clan des fennecs ».
 */
@Lemopemodv2ModElements.ModElement.Tag
public class FennecsClan extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<FennecsClasses.Eclaireur> eclaireur = type("fennec_eclaireur", FennecsClasses.Eclaireur::new, 0.6F, 1.5F);
	public static final EntityType<FennecsClasses.Pisteur> pisteur = type("fennec_pisteur", FennecsClasses.Pisteur::new, 0.6F, 1.5F);
	public static final EntityType<FennecsClasses.Trappeur> trappeur = type("fennec_trappeur", FennecsClasses.Trappeur::new, 0.6F, 1.5F);
	public static final EntityType<FennecsClasses.Marchand> marchand = type("fennec_marchand", FennecsClasses.Marchand::new, 0.6F, 1.5F);
	public static final EntityType<FennecsClasses.Chef> chef = type("fennec_chef", FennecsClasses.Chef::new, 0.7F, 1.6F);
	public static final EntityType<FennecsClasses.Pirate> pirate = type("fennec_pirate", FennecsClasses.Pirate::new, 0.6F, 1.5F);
	public static final EntityType<Scorpion> scorpion = type("scorpion_fennec", Scorpion::new, 1.8F, 1.1F);
	public static final EntityType<DesertBetes.ScarabeeBat> scarabee = type("scarabee_bat", DesertBetes.ScarabeeBat::new, 1.9F, 1.4F);
	public static final EntityType<DesertBetes.GerboiseCourse> gerboise = type("gerboise_course", DesertBetes.GerboiseCourse::new, 1.0F, 1.6F);
	public static final EntityType<DesertBetes.LezardCollerette> lezard = type("lezard_collerette", DesertBetes.LezardCollerette::new, 1.2F, 0.9F);
	public static final EntityType<DesertBetes.CharAVoile> charVoile = type("char_a_voile", DesertBetes.CharAVoile::new, 2.0F, 1.2F);
	public static final EntityType<DesertBetes.CharPirate> charPirate = type("char_pirate", DesertBetes.CharPirate::new, 2.0F, 1.2F);
	public static final EntityType<VerDesSables> ver = type("ver_des_sables", VerDesSables::new, 2.2F, 0.5F);

	public static Item cage, cagePleine, oeufOs, oeufBraise, charObjet, sacoche;

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public FennecsClan(Lemopemodv2ModElements instance) {
		super(instance, 9330);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> eclaireur);
		elements.entities.add(() -> pisteur);
		elements.entities.add(() -> trappeur);
		elements.entities.add(() -> marchand);
		elements.entities.add(() -> chef);
		elements.entities.add(() -> pirate);
		elements.entities.add(() -> scorpion);
		elements.entities.add(() -> scarabee);
		elements.entities.add(() -> gerboise);
		elements.entities.add(() -> lezard);
		elements.entities.add(() -> charVoile);
		elements.entities.add(() -> charPirate);
		elements.entities.add(() -> ver);
		oeuf(eclaireur, "fennec_eclaireur", 0xE0B880, 0x2E50A0);
		oeuf(pisteur, "fennec_pisteur", 0xC47646, 0xDED2B4);
		oeuf(trappeur, "fennec_trappeur", 0x968C84, 0xAA783C);
		oeuf(marchand, "fennec_marchand", 0x8E3A9E, 0xF0C860);
		oeuf(chef, "fennec_chef", 0x604C40, 0xFF8228);
		oeuf(pirate, "fennec_pirate", 0x4A3E3C, 0x8A2228);
		oeuf(scorpion, "scorpion_fennec", 0xE2D8BE, 0x2E282A);
		oeuf(scarabee, "scarabee_bat", 0xAA7828, 0x3C2814);
		oeuf(gerboise, "gerboise_course", 0xF4E6C8, 0x6A4A30);
		oeuf(lezard, "lezard_collerette", 0x4E8A3A, 0xFF7A2E);
		oeuf(ver, "ver_des_sables", 0x8A5A3A, 0xFF5A6A);
		elements.items.add(() -> charObjet = new CharAVoileObjet());
		elements.items.add(() -> cage = new CageDeCapture("cage_de_capture", false));
		elements.items.add(() -> cagePleine = new CageDeCapture("cage_de_capture_pleine", true));
		elements.items.add(() -> oeufOs = new OeufScorpion("oeuf_scorpion_os", Scorpion.OS));
		elements.items.add(() -> oeufBraise = new OeufScorpion("oeuf_scorpion_braise", Scorpion.BRAISE));
		elements.items.add(() -> sacoche = new SacocheContrebandier());
	}

	private void oeuf(EntityType<?> t, String nom, int c1, int c2) {
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanFennecsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static final ResourceLocation BRAISES = new ResourceLocation("lemopemodv2:le_desertde_braises_blanches");
	private static final ResourceLocation DUNES = new ResourceLocation("lemopemodv2:les_dunes_sans_fin");

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (!BRAISES.equals(event.getName()) && !DUNES.equals(event.getName()))
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(eclaireur, 8, 1, 3));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(pisteur, 6, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(trappeur, 5, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(marchand, 3, 1, 1));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chef, 2, 1, 1));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(scorpion, 3, 1, 1));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(pirate, 2, 1, 1));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(scarabee, 3, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(gerboise, 4, 1, 3));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(lezard, 5, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(ver, 1, 1, 1));
	}

	/** Nomades : de nuit comme de jour (un peu moins de jour). */
	private static boolean peutApparaitre(EntityType<? extends MonsterEntity> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		if (MonsterEntity.canMonsterSpawnInLight(t, w, r, p, rnd))
			return true;
		return rnd.nextInt(3) == 0 && MobEntity.canSpawnOn(t, w, r, p, rnd);
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(eclaireur);
		placer(pisteur);
		placer(trappeur);
		placer(marchand);
		placer(chef);
		placer(pirate);
		placer(scorpion);
		placer(scarabee);
		placer(gerboise);
		placer(lezard);
		EntitySpawnPlacementRegistry.register(ver, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				VerDesSables::peutApparaitre);
	}

	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> peutApparaitre(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// longue vue : l'eclaireur repere de tres loin
			event.put(eclaireur, base(0.31, 20, 2, 3).createMutableAttribute(Attributes.FOLLOW_RANGE, 56).create());
			event.put(pisteur, base(0.34, 24, 3, 5).create());
			event.put(trappeur, base(0.29, 26, 4, 5).create());
			event.put(marchand, base(0.26, 24, 2, 3).create());
			event.put(pirate, base(0.32, 26, 4, 6).create());
			event.put(chef, base(0.29, 70, 10, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(scorpion, MontureTribu.attributs(0.27, 50, 8, 7).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(scarabee, MontureTribu.attributs(0.22, 70, 12, 6).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(gerboise, MontureTribu.attributs(0.32, 26, 2, 3).create());
			event.put(lezard, MontureTribu.attributs(0.26, 30, 4, 4).create());
			event.put(charVoile, MontureTribu.attributs(0.16, 40, 0, 0).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(charPirate, MontureTribu.attributs(0.16, 40, 0, 0).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(ver, VerDesSables.attributs().create());
		}
	}
}
