package net.mcreator.lemopemod.nain;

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

import net.mcreator.lemopemod.itemgroup.ClanNainsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des nains : le clan de Forge-Noire (premiere etape : les modeles en jeu, par les oeufs de l'onglet « Clan des nains »).
 * Fouisseur (pioche), Gardien de pierre (marteau et bouclier), Arbaletrier des remparts, Runiste de la terre (magie de terre),
 * Brasseur de guerre (tonneau, chope, maillet), le Thane de Forge-Noire (grande hache runique).
 * A venir : forteresses, minerais vivants, biere, runes, maitrise de la magie de terre.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class NainsClan extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<NainEntity.Guerrier> mineur = type("nain_mineur", (t, w) -> new NainEntity.Guerrier(t, w, 2.2, 0), 0.8F, 1.45F);
	public static final EntityType<NainEntity.Guerrier> gardien = type("nain_gardien", (t, w) -> new NainEntity.Guerrier(t, w, 2.3, 0), 0.9F, 1.6F);
	public static final EntityType<NainEntity.Arbaletrier> arbaletrier = type("nain_arbaletrier", NainEntity.Arbaletrier::new, 0.8F, 1.5F);
	public static final EntityType<NainEntity.Runiste> runiste = type("nain_runiste", NainEntity.Runiste::new, 0.8F, 1.55F);
	public static final EntityType<NainEntity.Brasseur> brasseur = type("nain_brasseur", NainEntity.Brasseur::new, 0.9F, 1.55F);
	public static final EntityType<NainEntity.Guerrier> roi = type("nain_roi", (t, w) -> new NainEntity.Guerrier(t, w, 2.8, 3), 1.0F, 1.85F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public NainsClan(Lemopemodv2ModElements instance) {
		super(instance, 9380);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(mineur, "nain_mineur", 0x5C3C28, 0xFFAA3C);
		ajouter(gardien, "nain_gardien", 0x34323A, 0xCC9A3E);
		ajouter(arbaletrier, "nain_arbaletrier", 0x5C3C28, 0x34323A);
		ajouter(runiste, "nain_runiste", 0x2C3038, 0xFFA032);
		ajouter(brasseur, "nain_brasseur", 0x684226, 0x681A1E);
		ajouter(roi, "nain_roi", 0x1E1C22, 0xCC9A3E);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanNainsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// petits et lents, mais solides : beaucoup d'armure, ils ne reculent presque pas
			event.put(mineur, base(0.25, 34, 6, 6).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(gardien, base(0.22, 60, 16, 8).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
			event.put(arbaletrier, base(0.24, 30, 7, 4).createMutableAttribute(Attributes.FOLLOW_RANGE, 44).create());
			event.put(runiste, base(0.23, 40, 5, 4).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(brasseur, base(0.24, 54, 6, 7).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(roi, base(0.24, 220, 18, 16).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}
}
