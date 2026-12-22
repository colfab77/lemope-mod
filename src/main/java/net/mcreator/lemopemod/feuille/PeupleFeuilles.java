package net.mcreator.lemopemod.feuille;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.FeuillesItemGroup;
import net.mcreator.lemopemod.gobelin.ForetSpores;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des feuilles et ses betes (Jardin des Geants), et le clan des champignons (Foret des Spores, avec quelques patrouilles
 * dans le Jardin). La reine vit dans les cites ({@link CiteFeuilles}), le marechal dans les bastions ({@link Bastion}).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PeupleFeuilles extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<Feuillu.Lancier> lancier = type("feuille_lancier", Feuillu.Lancier::new, 0.8F, 2.6F);
	public static final EntityType<Feuillu.Duelliste> duelliste = type("feuille_duelliste", Feuillu.Duelliste::new, 0.8F, 2.6F);
	public static final EntityType<Feuillu.Tireur> tireur = type("feuille_tireur", Feuillu.Tireur::new, 0.8F, 2.5F);
	public static final EntityType<Feuillu.Mage> mage = type("feuille_mage", Feuillu.Mage::new, 0.8F, 2.7F);
	public static final EntityType<ReineFleur> reine = type("feuille_reine", ReineFleur::new, 1.2F, 3.4F);
	public static final EntityType<Champignon.Trouffion> trouffion = type("champignon_trouffion", Champignon.Trouffion::new, 0.9F, 2.0F);
	public static final EntityType<Champignon.Piquier> piquier = type("champignon_piquier", Champignon.Piquier::new, 0.8F, 2.5F);
	public static final EntityType<Champignon.Grenadier> grenadier = type("champignon_grenadier", Champignon.Grenadier::new, 1.0F, 1.9F);
	public static final EntityType<Champignon.Brute> brute = type("champignon_brute", Champignon.Brute::new, 1.6F, 3.0F);
	public static final EntityType<Champignon.Chamane> chamane = type("champignon_chamane", Champignon.Chamane::new, 0.9F, 2.2F);
	public static final EntityType<Marechal> marechal = type("champignon_chef", Marechal::new, 1.9F, 3.8F);
	public static final EntityType<MontureFeuille.Moineau> moineau = type("feuillage_moineau", MontureFeuille.Moineau::new, 1.8F, 2.8F);
	public static final EntityType<MontureFeuille.Scolopendre> scolopendre = type("feuillage_scolopendre", MontureFeuille.Scolopendre::new, 1.5F, 1.3F);
	public static final EntityType<MontureFeuille.Araignee> araignee = type("feuillage_araignee", MontureFeuille.Araignee::new, 2.4F, 1.7F);
	public static final EntityType<Colibri> colibri = type("feuillage_colibri", Colibri::new, 1.8F, 2.4F);

	/** Seve de vie (mages), petale royal (reine), plume de colibri, chapeau moisi (preuve de chasse, monnaie de la reine). */
	public static Item seve, petale, plume, chapeauMoisi;

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public PeupleFeuilles(Lemopemodv2ModElements instance) {
		super(instance, 9790);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static Item.Properties props() {
		return new Item.Properties().group(FeuillesItemGroup.tab);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> seve = new Item(props().maxStackSize(16).rarity(Rarity.UNCOMMON)
				.food(new Food.Builder().hunger(2).saturation(0.6F).setAlwaysEdible().effect(() -> new EffectInstance(Effects.REGENERATION, 160, 2), 1F).build()))
						.setRegistryName("seve_de_vie"));
		elements.items.add(() -> petale = new Item(props().maxStackSize(16).rarity(Rarity.EPIC)
				.food(new Food.Builder().hunger(6).saturation(1.2F).setAlwaysEdible().effect(() -> new EffectInstance(Effects.REGENERATION, 400, 1), 1F)
						.effect(() -> new EffectInstance(Effects.ABSORPTION, 2400, 2), 1F).effect(() -> new EffectInstance(Effects.RESISTANCE, 1200, 0), 1F).build()))
								.setRegistryName("petale_royal"));
		elements.items.add(() -> plume = new Plume(props().rarity(Rarity.UNCOMMON)).setRegistryName("plume_colibri"));
		elements.items.add(() -> chapeauMoisi = new Item(props()).setRegistryName("chapeau_moisi"));
		ajouter(lancier, "feuille_lancier", 0x3F8A34, 0xB0C87A);
		ajouter(duelliste, "feuille_duelliste", 0xC2541C, 0xE8B040);
		ajouter(tireur, "feuille_tireur", 0x5C7A2C, 0xC8B060);
		ajouter(mage, "feuille_mage", 0xE2E8CC, 0x78FF96);
		ajouter(reine, "feuille_reine", 0xF6E2D6, 0xD0287C);
		ajouter(trouffion, "champignon_trouffion", 0xB81E18, 0xF0E6D0);
		ajouter(piquier, "champignon_piquier", 0xD8CCAE, 0x2A2038);
		ajouter(grenadier, "champignon_grenadier", 0x6A5058, 0xD0E040);
		ajouter(brute, "champignon_brute", 0x9A5220, 0xC6AC7C);
		ajouter(chamane, "champignon_chamane", 0x1E4A6A, 0x40E0FF);
		ajouter(marechal, "champignon_chef", 0x6A1018, 0xC0C0C8);
		ajouter(moineau, "feuillage_moineau", 0x8A5028, 0xE0D8C4);
		ajouter(scolopendre, "feuillage_scolopendre", 0x5A1C14, 0xE0A02C);
		ajouter(araignee, "feuillage_araignee", 0x6A5840, 0xC4F060);
		ajouter(colibri, "feuillage_colibri", 0x14A078, 0xD02840);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, props()).setRegistryName(nom + "_spawn_egg"));
	}

	/** Clic droit : on se sent leger comme un colibri. */
	private static class Plume extends Item {
		Plume(Properties p) {
			super(p);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
			ItemStack s = joueur.getHeldItem(main);
			if (!world.isRemote) {
				joueur.addPotionEffect(new EffectInstance(Effects.JUMP_BOOST, 900, 2));
				joueur.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 1000, 0));
				joueur.addPotionEffect(new EffectInstance(Effects.SPEED, 900, 1));
				world.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_PARROT_FLY, SoundCategory.PLAYERS, 1F, 1.6F);
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
			}
			return ActionResult.func_233538_a_(s, world.isRemote);
		}
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (JardinGeants.ID.equals(event.getName())) {
			ajouter(event, lancier, 8, 2, 3);
			ajouter(event, tireur, 5, 1, 2);
			ajouter(event, duelliste, 4, 1, 2);
			ajouter(event, mage, 3, 1, 1);
			ajouter(event, moineau, 4, 1, 3);
			ajouter(event, scolopendre, 2, 1, 1);
			ajouter(event, araignee, 2, 1, 1);
			ajouter(event, colibri, 4, 1, 2);
			ajouter(event, trouffion, 3, 2, 4); // une patrouille ennemie
		} else if (ForetSpores.ID.equals(event.getName())) {
			ajouter(event, trouffion, 9, 2, 4);
			ajouter(event, piquier, 5, 1, 2);
			ajouter(event, grenadier, 3, 1, 1);
			ajouter(event, chamane, 2, 1, 1);
			ajouter(event, brute, 1, 1, 1);
		}
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<? extends MonsterEntity> t : java.util.Arrays.asList(lancier, duelliste, tireur, mage, reine, moineau, scolopendre, araignee))
			placer(t, 3);
		for (EntityType<? extends MonsterEntity> t : java.util.Arrays.asList(trouffion, piquier, grenadier, brute, chamane, marechal))
			placer(t, 6);
		EntitySpawnPlacementRegistry.register(colibri, EntitySpawnPlacementRegistry.PlacementType.NO_RESTRICTIONS, Heightmap.Type.MOTION_BLOCKING,
				(t, w, r, p, rnd) -> w.getLight(p) > 7 && rnd.nextInt(3) == 0);
	}

	/** De nuit, et de jour une fois sur « jour ». */
	private static <T extends MonsterEntity> void placer(EntityType<T> t, int jour) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> MonsterEntity.canMonsterSpawnInLight(tt, w, r, p, rnd) || rnd.nextInt(jour) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul).create();
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(lancier, base(0.29, 46, 9, 8, 0.4));
			event.put(duelliste, base(0.33, 44, 7, 8, 0.2));
			event.put(tireur, base(0.31, 34, 4, 5, 0));
			event.put(mage, base(0.27, 42, 4, 5, 0.2));
			event.put(reine, base(0.28, 360, 8, 11, 0.9));
			event.put(trouffion, base(0.28, 28, 5, 6, 0.1));
			event.put(piquier, base(0.27, 30, 4, 7, 0.1));
			event.put(grenadier, base(0.25, 32, 5, 6, 0.3));
			event.put(brute, base(0.23, 95, 8, 13, 0.9));
			event.put(chamane, base(0.27, 34, 3, 4, 0));
			event.put(marechal, base(0.28, 420, 10, 14, 1.0));
			event.put(moineau, MontureTribu.attributs(0.30, 50, 3, 6).create());
			event.put(scolopendre, MontureTribu.attributs(0.36, 60, 8, 8).create());
			event.put(araignee, MontureTribu.attributs(0.31, 70, 6, 9).create());
			event.put(colibri, base(0.3, 30, 0, 1, 0));
		}
	}
}
