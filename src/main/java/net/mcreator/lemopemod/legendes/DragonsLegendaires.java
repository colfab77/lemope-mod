package net.mcreator.lemopemod.legendes;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les dragons legendaires (crees de zero) : Dragon de Feu, Dragon de Glace.
 * Pas d'apparition naturelle : on les fait venir avec leur oeuf d'apparition (creatif).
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
	static {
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
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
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
