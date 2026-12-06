package net.mcreator.lemopemod.grue;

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

import net.mcreator.lemopemod.itemgroup.GruesLumiereItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import static net.mcreator.lemopemod.grue.GrueEntity.CUIVRE;
import static net.mcreator.lemopemod.grue.GrueEntity.ARGENT;
import static net.mcreator.lemopemod.grue.GrueEntity.OR;

/**
 * Le peuple des Grues de lumiere (premiere etape : les modeles en jeu, par les oeufs de l'onglet « Grues de lumiere »).
 * Cuivre (le peuple) : Lancier de Cuivre (heron), Scribe de Cuivre (ibis).
 * Argent (la noblesse) : Gardien d'Argent (cigogne), Oracle d'Argent (flamant).
 * Or (la haute cour) : Paladin d'Or (grue royale couronnee), le Souverain de l'Aube (grande grue blanche).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GruesLumiere extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<GrueEntity.Guerrier> lancier = type("grue_heron_lancier",
			(t, w) -> new GrueEntity.Guerrier(t, w, CUIVRE, 3.2, "attack_lance"), 0.7F, 2.5F);
	public static final EntityType<GrueEntity.Mage> scribe = type("grue_ibis_scribe", (t, w) -> new GrueEntity.Mage(t, w, CUIVRE), 0.7F, 2.3F);
	public static final EntityType<GrueEntity.Guerrier> gardien = type("grue_cigogne_gardien",
			(t, w) -> new GrueEntity.Guerrier(t, w, ARGENT, 2.6, "attack_lance"), 0.8F, 2.5F);
	public static final EntityType<GrueEntity.Mage> oracle = type("grue_flamant_oracle", (t, w) -> new GrueEntity.Mage(t, w, ARGENT), 0.7F, 2.7F);
	public static final EntityType<GrueEntity.Guerrier> paladin = type("grue_paladin",
			(t, w) -> new GrueEntity.Guerrier(t, w, OR, 3.0, "attack_epee"), 0.8F, 2.7F);
	public static final EntityType<GrueEntity.Mage> souverain = type("grue_souverain", (t, w) -> new GrueEntity.Mage(t, w, OR), 0.9F, 2.9F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public GruesLumiere(Lemopemodv2ModElements instance) {
		super(instance, 9380);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(lancier, "grue_heron_lancier", 0xF0F0EC, 0xCE7642);
		ajouter(scribe, "grue_ibis_scribe", 0xEEECE6, 0x1E1C22);
		ajouter(gardien, "grue_cigogne_gardien", 0xF2F2F0, 0xD6DCE8);
		ajouter(oracle, "grue_flamant_oracle", 0xF6B2B0, 0xD6DCE8);
		ajouter(paladin, "grue_paladin", 0xD6D8DE, 0xF4C652);
		ajouter(souverain, "grue_souverain", 0xFFFFFF, 0xF4C652);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(GruesLumiereItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// longues pattes : rapides ; la haute cour est plus solide et frappe plus fort
			event.put(lancier, base(0.32, 34, 5, 6).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.2).create());
			event.put(scribe, base(0.29, 28, 3, 3).create());
			event.put(gardien, base(0.3, 60, 12, 9).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(oracle, base(0.3, 44, 5, 4).create());
			event.put(paladin, base(0.31, 110, 16, 14).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(souverain, base(0.28, 220, 12, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
		}
	}
}
