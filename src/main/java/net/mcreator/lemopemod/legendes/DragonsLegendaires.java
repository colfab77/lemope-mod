package net.mcreator.lemopemod.legendes;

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
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les dragons legendaires (crees de zero) : Dragon de Feu, Dragon de Glace.
 * Pas d'apparition naturelle : on les fait venir avec leur oeuf d'apparition (creatif), sauf les dragons a pattes
 * (terre, lumiere, fleur, Tarasque, nocturne, lent, dragonnet), le dragon long, le phenix et le cocatrix, tres rares dans quelques biomes du mod.
 * Modeles, textures et animations : outils/dragons/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsLegendaires extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<DragonFeu> dragon_feu = EntityType.Builder.<DragonFeu>create(DragonFeu::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(5.0F, 6.0F).build("dragon_feu");
	public static final EntityType<DragonGlace> dragon_glace = EntityType.Builder.<DragonGlace>create(DragonGlace::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(5.0F, 6.0F).build("dragon_glace");
	public static final EntityType<DragonAcier> dragon_acier = EntityType.Builder.<DragonAcier>create(DragonAcier::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(2.3F, 2.7F).build("dragon_acier");
	public static final EntityType<DragonJungle> dragon_jungle = EntityType.Builder.<DragonJungle>create(DragonJungle::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(1).size(2.2F, 2.0F).build("dragon_jungle");
	public static final EntityType<DragonSable> dragon_sable = EntityType.Builder.<DragonSable>create(DragonSable::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(3.0F, 4.2F).build("dragon_sable");
	public static final EntityType<DragonEau> dragon_eau = EntityType.Builder.<DragonEau>create(DragonEau::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(6.5F, 4.0F).build("dragon_eau");
	public static final EntityType<DragonVouivre> dragon_vouivre = EntityType.Builder.<DragonVouivre>create(DragonVouivre::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(2.6F, 2.4F).build("dragon_vouivre");
	public static final EntityType<DragonWyverne> dragon_wyverne = EntityType.Builder.<DragonWyverne>create(DragonWyverne::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(3.2F, 3.8F).build("dragon_wyverne");
	public static final EntityType<DragonDore> dragon_dore = EntityType.Builder.<DragonDore>create(DragonDore::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(3.0F, 4.2F).build("dragon_dore");
	public static final EntityType<DragonSimoun> dragon_simoun = EntityType.Builder.<DragonSimoun>create(DragonSimoun::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(3.3F, 4.0F).build("dragon_simoun");
	public static final EntityType<DragonNocturn> dragon_nocturn = EntityType.Builder.<DragonNocturn>create(DragonNocturn::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(4.0F, 4.8F).build("dragon_nocturn");
	public static final EntityType<DragonSombrevol> dragon_sombrevol = EntityType.Builder
			.<DragonSombrevol>create(DragonSombrevol::new, EntityClassification.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(96)
			.setUpdateInterval(1).size(3.0F, 2.8F).build("dragon_sombrevol");
	public static final EntityType<DragonChuchoteur> chuchoteur_ombres = EntityType.Builder
			.<DragonChuchoteur>create(DragonChuchoteur::new, EntityClassification.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(96)
			.setUpdateInterval(1).size(2.0F, 3.4F).build("chuchoteur_ombres");
	public static final EntityType<DragonTerre> dragon_terre = EntityType.Builder.<DragonTerre>create(DragonTerre::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(3.0F, 3.8F).build("dragon_terre");
	public static final EntityType<DragonLumiere> dragon_lumiere = EntityType.Builder.<DragonLumiere>create(DragonLumiere::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(2.8F, 4.4F).build("dragon_lumiere");
	public static final EntityType<DragonFleur> dragon_fleur = EntityType.Builder.<DragonFleur>create(DragonFleur::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(3.0F, 4.0F).build("dragon_fleur");
	public static final EntityType<Tarasque> tarasque = EntityType.Builder.<Tarasque>create(Tarasque::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(3.4F, 4.2F).build("tarasque");
	public static final EntityType<DragonNuit> dragon_nuit = EntityType.Builder.<DragonNuit>create(DragonNuit::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(2.0F, 2.5F).build("dragon_nuit");
	public static final EntityType<DragonLong> dragon_long = EntityType.Builder.<DragonLong>create(DragonLong::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(3.0F, 4.4F).build("dragon_long");
	public static final EntityType<DragonLent> dragon_lent = EntityType.Builder.<DragonLent>create(DragonLent::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).size(2.2F, 2.4F).build("dragon_lent");
	public static final EntityType<Phenix> phenix = EntityType.Builder.<Phenix>create(Phenix::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(2.2F, 3.4F).build("phenix");
	public static final EntityType<Dragonnet> dragonnet = EntityType.Builder.<Dragonnet>create(Dragonnet::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).size(0.55F, 0.6F).build("dragonnet");
	public static final EntityType<Cocatrix> cocatrix = EntityType.Builder.<Cocatrix>create(Cocatrix::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(1).size(0.8F, 1.6F).build("cocatrix");
	static {
		cocatrix.setRegistryName("cocatrix");
		dragon_nuit.setRegistryName("dragon_nuit");
		dragon_long.setRegistryName("dragon_long");
		dragon_lent.setRegistryName("dragon_lent");
		phenix.setRegistryName("phenix");
		dragonnet.setRegistryName("dragonnet");
		dragon_terre.setRegistryName("dragon_terre");
		dragon_lumiere.setRegistryName("dragon_lumiere");
		dragon_fleur.setRegistryName("dragon_fleur");
		tarasque.setRegistryName("tarasque");
		chuchoteur_ombres.setRegistryName("chuchoteur_ombres");
		dragon_nocturn.setRegistryName("dragon_nocturn");
		dragon_sombrevol.setRegistryName("dragon_sombrevol");
		dragon_simoun.setRegistryName("dragon_simoun");
		dragon_dore.setRegistryName("dragon_dore");
		dragon_wyverne.setRegistryName("dragon_wyverne");
		dragon_vouivre.setRegistryName("dragon_vouivre");
		dragon_eau.setRegistryName("dragon_eau");
		dragon_sable.setRegistryName("dragon_sable");
		dragon_jungle.setRegistryName("dragon_jungle");
		dragon_acier.setRegistryName("dragon_acier");
		dragon_feu.setRegistryName("dragon_feu");
		dragon_glace.setRegistryName("dragon_glace");
	}

	public DragonsLegendaires(Lemopemodv2ModElements instance) {
		super(instance, 9500);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "les_terres_de_secheresse" :
				ajouter(event, dragon_lent, 3);
				ajouter(event, cocatrix, 3);
				ajouter(event, dragon_terre, 2);
				break;
			case "leslacsdecraterevolcanique" :
				ajouter(event, phenix, 2);
				ajouter(event, dragon_terre, 2);
				ajouter(event, tarasque, 1);
				break;
			case "le_lacdela_desolation" :
				ajouter(event, dragon_nuit, 2);
				ajouter(event, cocatrix, 3);
				ajouter(event, tarasque, 2);
				break;
			case "ryujinno_okoku_kingdomofthe_dragon_god" :
				ajouter(event, dragon_long, 2);
				ajouter(event, dragon_lumiere, 2);
				break;
			case "sanctuaire_verdoyant" :
				ajouter(event, dragon_lent, 3);
				ajouter(event, dragon_nuit, 2);
				ajouter(event, dragonnet, 3);
				ajouter(event, dragon_lumiere, 1);
				ajouter(event, dragon_fleur, 2);
				break;
			case "hanabirano_hayashi_forestof_petals" :
				ajouter(event, dragon_lent, 2);
				ajouter(event, dragonnet, 4);
				ajouter(event, dragon_fleur, 2);
				break;
			case "sokono_moriforetdebambou" :
				ajouter(event, dragon_long, 1);
				ajouter(event, dragon_nuit, 2);
				ajouter(event, dragonnet, 3);
				break;
			case "le_desertde_braises_blanches" :
				ajouter(event, phenix, 2);
				break;
			default :
				break;
		}
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<? extends DragonPattes> t, int poids) {
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, poids, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(dragon_terre);
		placer(dragon_lumiere);
		placer(dragon_fleur);
		placer(tarasque);
		placer(dragon_long);
		placer(dragon_lent);
		placer(phenix);
		placer(dragonnet);
		placer(cocatrix);
		// celui-ci ne sort que la nuit
		EntitySpawnPlacementRegistry.register(dragon_nuit, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				DragonNuit::apparition);
	}

	private static <T extends DragonPattes> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				DragonPattes::peutApparaitre);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> dragon_feu);
		elements.items.add(() -> new SpawnEggItem(dragon_feu, 0xA8281C, 0xFFC030, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_feu_spawn_egg"));
		elements.entities.add(() -> dragon_glace);
		elements.items.add(() -> new SpawnEggItem(dragon_glace, 0xCDEBFF, 0x2A4A90, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_glace_spawn_egg"));
		elements.entities.add(() -> dragon_acier);
		elements.items.add(() -> new SpawnEggItem(dragon_acier, 0x8E949E, 0x24262C, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_acier_spawn_egg"));
		elements.entities.add(() -> dragon_jungle);
		elements.items.add(() -> new SpawnEggItem(dragon_jungle, 0x3E7A26, 0xE8C03A, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_jungle_spawn_egg"));
		elements.entities.add(() -> dragon_sable);
		elements.items.add(() -> new SpawnEggItem(dragon_sable, 0xB48A52, 0x4A2E18, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_sable_spawn_egg"));
		elements.entities.add(() -> dragon_eau);
		elements.items.add(() -> new SpawnEggItem(dragon_eau, 0x1A5A82, 0x50F0DC, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_eau_spawn_egg"));
		elements.entities.add(() -> dragon_vouivre);
		elements.items.add(() -> new SpawnEggItem(dragon_vouivre, 0x5A2E7A, 0xFF2A3A, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_vouivre_spawn_egg"));
		elements.entities.add(() -> dragon_wyverne);
		elements.items.add(() -> new SpawnEggItem(dragon_wyverne, 0x5C6880, 0xFFF060, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_wyverne_spawn_egg"));
		elements.entities.add(() -> dragon_dore);
		elements.items.add(() -> new SpawnEggItem(dragon_dore, 0xF0C040, 0x9A1418, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_dore_spawn_egg"));
		elements.entities.add(() -> dragon_simoun);
		elements.items.add(() -> new SpawnEggItem(dragon_simoun, 0xD8803A, 0x3A2010, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_simoun_spawn_egg"));
		// les montures de la cour d'Arkhangrad (vampires)
		elements.entities.add(() -> dragon_nocturn);
		elements.items.add(() -> new SpawnEggItem(dragon_nocturn, 0x16101A, 0x58346E, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_nocturn_spawn_egg"));
		elements.entities.add(() -> chuchoteur_ombres);
		elements.items.add(() -> new SpawnEggItem(chuchoteur_ombres, 0x463468, 0xAC9CCC, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("chuchoteur_ombres_spawn_egg"));
		elements.entities.add(() -> dragon_sombrevol);
		elements.items.add(() -> new SpawnEggItem(dragon_sombrevol, 0x1E1C22, 0xB08088, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_sombrevol_spawn_egg"));
		// les dragons a pattes (outils/serpents/fabriquer_dragons.py) : ils apparaissent aussi seuls, tres rarement
		elements.entities.add(() -> dragon_terre);
		elements.items.add(() -> new SpawnEggItem(dragon_terre, 0x8A5A34, 0xFFA028, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_terre_spawn_egg"));
		elements.entities.add(() -> dragon_lumiere);
		elements.items.add(() -> new SpawnEggItem(dragon_lumiere, 0xF4F0E4, 0xEEBA42, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_lumiere_spawn_egg"));
		elements.entities.add(() -> dragon_fleur);
		elements.items.add(() -> new SpawnEggItem(dragon_fleur, 0x4E8030, 0xD6286E, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_fleur_spawn_egg"));
		elements.entities.add(() -> tarasque);
		elements.items.add(() -> new SpawnEggItem(tarasque, 0x7E2622, 0xC8983E, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("tarasque_spawn_egg"));
		elements.entities.add(() -> dragon_nuit);
		elements.items.add(() -> new SpawnEggItem(dragon_nuit, 0x14142A, 0xB0CEFF, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_nuit_spawn_egg"));
		elements.entities.add(() -> dragon_long);
		elements.items.add(() -> new SpawnEggItem(dragon_long, 0x184A8E, 0xF0B040, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_long_spawn_egg"));
		elements.entities.add(() -> dragon_lent);
		elements.items.add(() -> new SpawnEggItem(dragon_lent, 0x526A7C, 0xB0683A, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragon_lent_spawn_egg"));
		elements.entities.add(() -> phenix);
		elements.items.add(() -> new SpawnEggItem(phenix, 0x96181F, 0xFFCE56, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("phenix_spawn_egg"));
		elements.entities.add(() -> dragonnet);
		elements.items.add(() -> new SpawnEggItem(dragonnet, 0x703EA4, 0x40AABE, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dragonnet_spawn_egg"));
		elements.entities.add(() -> cocatrix);
		elements.items.add(() -> new SpawnEggItem(cocatrix, 0xC87A22, 0x3E7A4A, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("cocatrix_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(dragon_nuit, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.36)
					.createMutableAttribute(Attributes.MAX_HEALTH, 140).createMutableAttribute(Attributes.ARMOR, 8)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 2).createMutableAttribute(Attributes.ATTACK_DAMAGE, 10)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(dragon_long, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 340).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 5).createMutableAttribute(Attributes.ATTACK_DAMAGE, 15)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_lent, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.23)
					.createMutableAttribute(Attributes.MAX_HEALTH, 220).createMutableAttribute(Attributes.ARMOR, 14)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 9)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 24).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(phenix, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 180).createMutableAttribute(Attributes.ARMOR, 8)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 2).createMutableAttribute(Attributes.ATTACK_DAMAGE, 11)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(cocatrix, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32)
					.createMutableAttribute(Attributes.MAX_HEALTH, 60).createMutableAttribute(Attributes.ARMOR, 6)
					.createMutableAttribute(Attributes.ATTACK_DAMAGE, 6).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.3).create());
			event.put(dragonnet, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 30).createMutableAttribute(Attributes.ARMOR, 4)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 0).createMutableAttribute(Attributes.ATTACK_DAMAGE, 3)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 20).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.0).create());
			event.put(dragon_terre, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 320).createMutableAttribute(Attributes.ARMOR, 16)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 8).createMutableAttribute(Attributes.ATTACK_DAMAGE, 17)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_lumiere, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.33)
					.createMutableAttribute(Attributes.MAX_HEALTH, 280).createMutableAttribute(Attributes.ARMOR, 10)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 15)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
			event.put(dragon_fleur, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.28)
					.createMutableAttribute(Attributes.MAX_HEALTH, 300).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 13)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(tarasque, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.29)
					.createMutableAttribute(Attributes.MAX_HEALTH, 360).createMutableAttribute(Attributes.ARMOR, 18)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 8).createMutableAttribute(Attributes.ATTACK_DAMAGE, 18)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_glace, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32)
					.createMutableAttribute(Attributes.MAX_HEALTH, 360).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 6).createMutableAttribute(Attributes.ATTACK_DAMAGE, 16)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_simoun, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.34)
					.createMutableAttribute(Attributes.MAX_HEALTH, 240).createMutableAttribute(Attributes.ARMOR, 9)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 3).createMutableAttribute(Attributes.ATTACK_DAMAGE, 14)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(dragon_dore, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 320).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 16)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_nocturn, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32)
					.createMutableAttribute(Attributes.MAX_HEALTH, 280).createMutableAttribute(Attributes.ARMOR, 10)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 15)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
			event.put(chuchoteur_ombres, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 110).createMutableAttribute(Attributes.ARMOR, 4)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 1).createMutableAttribute(Attributes.ATTACK_DAMAGE, 8)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.4).create());
			event.put(dragon_sombrevol, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 120).createMutableAttribute(Attributes.ARMOR, 5)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 1).createMutableAttribute(Attributes.ATTACK_DAMAGE, 9)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.4).create());
			event.put(dragon_wyverne, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.34)
					.createMutableAttribute(Attributes.MAX_HEALTH, 220).createMutableAttribute(Attributes.ARMOR, 9)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 3).createMutableAttribute(Attributes.ATTACK_DAMAGE, 13)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(dragon_vouivre, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 240).createMutableAttribute(Attributes.ARMOR, 10)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 3).createMutableAttribute(Attributes.ATTACK_DAMAGE, 14)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 44).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(dragon_eau, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.22)
					.createMutableAttribute(Attributes.MAX_HEALTH, 420).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 6).createMutableAttribute(Attributes.ATTACK_DAMAGE, 20)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_sable, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 300).createMutableAttribute(Attributes.ARMOR, 12)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 4).createMutableAttribute(Attributes.ATTACK_DAMAGE, 15)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_jungle, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.34)
					.createMutableAttribute(Attributes.MAX_HEALTH, 180).createMutableAttribute(Attributes.ARMOR, 8)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 2).createMutableAttribute(Attributes.ATTACK_DAMAGE, 12)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(dragon_acier, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.4)
					.createMutableAttribute(Attributes.MAX_HEALTH, 340).createMutableAttribute(Attributes.ARMOR, 20)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 10).createMutableAttribute(Attributes.ATTACK_DAMAGE, 20)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(dragon_feu, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 400).createMutableAttribute(Attributes.ARMOR, 14)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 6).createMutableAttribute(Attributes.ATTACK_DAMAGE, 18)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}
}
