package net.mcreator.lemopemod.porcin;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanPorcinItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le clan porcin, peuple du grand froid (premiere etape : les modeles et le comportement de base, par les oeufs de l'onglet « Clan porcin »).
 * Troupes : Fendeur (hache a deux tetes), Harponneur des glaces, Groin-Sorcier du givre, Sonneur de cor, General a pointes, le Grand Verrat.
 * Betes : sanglier de guerre (taille d'un rhinoceros, defenses d'elephant), mastodonte de guerre (tour sur le dos),
 * traineau de guerre (os, cuir et chair, tire par deux sangliers).
 * A venir : biome froid, campements, apparition naturelle.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PorcinsClan extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<PorcinEntity.Guerrier> fendeur = type("porcin_fendeur",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.0, "attack_marteau", 0), 1.0F, 2.4F);
	public static final EntityType<PorcinEntity.Lanceur> harponneur = type("porcin_harponneur", PorcinEntity.Lanceur::new, 0.9F, 2.3F);
	public static final EntityType<PorcinEntity.Chaman> chaman = type("porcin_chaman", PorcinEntity.Chaman::new, 0.9F, 2.2F);
	public static final EntityType<PorcinEntity.Sonneur> sonneur = type("porcin_sonneur", PorcinEntity.Sonneur::new, 1.0F, 2.4F);
	public static final EntityType<PorcinEntity.Guerrier> general = type("porcin_general",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.2, "attack_marteau", 3), 1.2F, 2.8F);
	public static final EntityType<PorcinEntity.Guerrier> chef = type("porcin_chef",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.4, "attack_marteau", 2), 1.5F, 3.0F);

	public static final EntityType<PorcinBetes.SanglierGuerre> sanglier = type("sanglier_guerre", PorcinBetes.SanglierGuerre::new, 2.2F, 2.3F);
	public static final EntityType<PorcinBetes.Mastodonte> mastodonte = type("mastodonte", PorcinBetes.Mastodonte::new, 3.6F, 4.8F);
	public static final EntityType<PorcinBetes.Traineau> traineau = type("traineau_guerre", PorcinBetes.Traineau::new, 2.4F, 1.6F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public PorcinsClan(Lemopemodv2ModElements instance) {
		super(instance, 9370);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(fendeur, "porcin_fendeur", 0x70503A, 0x5A5458);
		ajouter(harponneur, "porcin_harponneur", 0x70503A, 0xDED8CA);
		ajouter(chaman, "porcin_chaman", 0x70503A, 0x78DCFF);
		ajouter(sonneur, "porcin_sonneur", 0x70503A, 0xE2D4B0);
		ajouter(general, "porcin_general", 0x3A3638, 0x7C2C20);
		ajouter(chef, "porcin_chef", 0x9C5E34, 0xF0ECE0);
		ajouter(sanglier, "sanglier_guerre", 0x46322A, 0xE2D4B0);
		ajouter(mastodonte, "mastodonte", 0x684630, 0x9C9A96);
		ajouter(traineau, "traineau_guerre", 0xAA8864, 0x962E2C);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanPorcinItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			// poursuite courte : territoriaux, ils chargent ceux qui approchent du campement
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 20);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(fendeur, base(0.26, 56, 8, 11).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(harponneur, base(0.28, 40, 5, 5).createMutableAttribute(Attributes.FOLLOW_RANGE, 28).create());
			event.put(chaman, base(0.25, 38, 4, 4).create());
			event.put(sonneur, base(0.26, 50, 7, 8).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(general, base(0.24, 140, 16, 15).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
			event.put(chef, base(0.22, 300, 14, 20).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(sanglier, MontureTribu.attributs(0.27, 90, 8, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(mastodonte, MontureTribu.attributs(0.2, 260, 12, 18).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(traineau, MontureTribu.attributs(0.2, 140, 6, 0).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}
}
