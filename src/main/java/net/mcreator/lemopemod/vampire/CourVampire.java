package net.mcreator.lemopemod.vampire;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.function.Supplier;

/**
 * La cour d'Arkhangrad (peuple des vampires) : les neuf nobles du roman de Brunelia.
 * Leurs montures volantes (Nocturn, le Chuchoteur des Ombres, Sombrevol) sont avec les dragons legendaires (legendes/).
 * Oeufs dans l'onglet « Cour d'Arkhangrad ». Pas encore d'apparition naturelle : ils vivront dans leur chateau
 * (lot suivant : chateau, goules, reputation et quetes).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class CourVampire extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<VampireNoble.Lilispera> lilispera = type("vampire_lilispera", VampireNoble.Lilispera::new, 0.8F, 1.85F);
	public static final EntityType<VampireNoble.Lyssandra> lyssandra = type("vampire_lyssandra", VampireNoble.Lyssandra::new, 0.6F, 1.85F);
	public static final EntityType<VampireNoble.Vermilia> vermilia = type("vampire_vermilia", VampireNoble.Vermilia::new, 0.6F, 1.9F);
	public static final EntityType<VampireNoble.Sanguina> sanguina = type("vampire_sanguina", VampireNoble.Sanguina::new, 0.7F, 2.0F);
	public static final EntityType<VampireNoble.Mordred> mordred = type("vampire_mordred", VampireNoble.Mordred::new, 0.6F, 1.9F);
	public static final EntityType<VampireNoble.Ravena> ravena = type("vampire_ravena", VampireNoble.Ravena::new, 0.6F, 1.85F);
	public static final EntityType<VampireNoble.Maximilien> maximilien = type("vampire_maximilien", VampireNoble.Maximilien::new, 0.6F, 2.0F);
	public static final EntityType<VampireNoble.Vladislav> vladislav = type("vampire_vladislav", VampireNoble.Vladislav::new, 0.6F, 2.05F);
	public static final EntityType<VampireNoble.Varlock> varlock = type("vampire_varlock", VampireNoble.Varlock::new, 0.7F, 2.0F);

	// la cour d'Arkhangrad (planche v6 : grande, robes et capes refaites, nouveaux pouvoirs) ; les types vampire_* ci-dessus sont l'ancienne
	// cour, gardee seulement pour les mondes ou elle vit deja
	public static final EntityType<VampireNoble.Neuf> sanguina2 = neuf("arkhangrad_sanguina", VampireNoble.SANGUINA, 0.8F, 2.9F);
	public static final EntityType<VampireNoble.Neuf> maximilien2 = neuf("arkhangrad_maximilien", VampireNoble.MAXIMILIEN, 0.7F, 2.5F);
	public static final EntityType<VampireNoble.Neuf> vermilia2 = neuf("arkhangrad_vermilia", VampireNoble.VERMILIA, 0.7F, 2.3F);
	public static final EntityType<VampireNoble.Neuf> lyssandra2 = neuf("arkhangrad_lyssandra", VampireNoble.LYSSANDRA, 0.7F, 2.35F);
	public static final EntityType<VampireNoble.Neuf> mordred2 = neuf("arkhangrad_mordred", VampireNoble.MORDRED, 0.7F, 2.35F);
	public static final EntityType<VampireNoble.Neuf> ravena2 = neuf("arkhangrad_ravena", VampireNoble.RAVENA, 0.7F, 2.3F);
	public static final EntityType<VampireNoble.Neuf> lilispera2 = neuf("arkhangrad_lilispera", VampireNoble.LILISPERA, 0.8F, 2.3F);
	public static final EntityType<VampireNoble.Neuf> vladislav2 = neuf("arkhangrad_vladislav", VampireNoble.VLADISLAV, 0.7F, 2.55F);
	public static final EntityType<VampireNoble.Neuf> varlock2 = neuf("arkhangrad_varlock", VampireNoble.VARLOCK, 0.8F, 2.55F);

	public static ItemGroup onglet;

	private static EntityType<VampireNoble.Neuf> neuf(String nom, int q, float l, float h) {
		return type(nom, (t, w) -> new VampireNoble.Neuf(t, w, q), l, h);
	}

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public CourVampire(Lemopemodv2ModElements instance) {
		super(instance, 9510);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		onglet = Onglets.VAMPIRES;
		// l'ancienne cour : plus d'oeufs dans le menu, et ceux qui vivent deja dans un monde deviennent les nouveaux (VampireNoble.convertir)
		ancien(sanguina, () -> new SpawnEggItem(sanguina2, 0x3A1E50, 0xCCCCD8, new Item.Properties().group(null)).setRegistryName("vampire_sanguina_spawn_egg"));
		ancien(maximilien, () -> new SpawnEggItem(maximilien2, 0x1E1E24, 0xD6B050, new Item.Properties().group(null)).setRegistryName("vampire_maximilien_spawn_egg"));
		ancien(vermilia, () -> new SpawnEggItem(vermilia2, 0x1A1820, 0xE2E4EC, new Item.Properties().group(null)).setRegistryName("vampire_vermilia_spawn_egg"));
		ancien(lyssandra, () -> new SpawnEggItem(lyssandra2, 0x9C1820, 0xE6BA56, new Item.Properties().group(null)).setRegistryName("vampire_lyssandra_spawn_egg"));
		ancien(ravena, () -> new SpawnEggItem(ravena2, 0x1E1A28, 0xA01822, new Item.Properties().group(null)).setRegistryName("vampire_ravena_spawn_egg"));
		ancien(mordred, () -> new SpawnEggItem(mordred2, 0x1C1A20, 0x5A3882, new Item.Properties().group(null)).setRegistryName("vampire_mordred_spawn_egg"));
		ancien(lilispera, () -> new SpawnEggItem(lilispera2, 0x241C24, 0xC4C2CC, new Item.Properties().group(null)).setRegistryName("vampire_lilispera_spawn_egg"));
		ancien(vladislav, () -> new SpawnEggItem(vladislav2, 0x161618, 0xBEC2CE, new Item.Properties().group(null)).setRegistryName("vampire_vladislav_spawn_egg"));
		ancien(varlock, () -> new SpawnEggItem(varlock2, 0x2E2E38, 0xF02832, new Item.Properties().group(null)).setRegistryName("vampire_varlock_spawn_egg"));
		ajouter(sanguina2, "arkhangrad_sanguina", 0x3A1E50, 0xCCCCD8);
		ajouter(maximilien2, "arkhangrad_maximilien", 0x1E1E24, 0xD6B050);
		ajouter(vermilia2, "arkhangrad_vermilia", 0x1A1820, 0xE2E4EC);
		ajouter(lyssandra2, "arkhangrad_lyssandra", 0x9C1820, 0xE6BA56);
		ajouter(ravena2, "arkhangrad_ravena", 0x1E1A28, 0xA01822);
		ajouter(mordred2, "arkhangrad_mordred", 0x1C1A20, 0x5A3882);
		ajouter(lilispera2, "arkhangrad_lilispera", 0x241C24, 0xC4C2CC);
		ajouter(vladislav2, "arkhangrad_vladislav", 0x161618, 0xBEC2CE);
		ajouter(varlock2, "arkhangrad_varlock", 0x2E2E38, 0xF02832);
	}

	private void ancien(EntityType<?> t, Supplier<Item> oeuf) {
		elements.entities.add(() -> t);
		elements.items.add(oeuf);
	}

	/** Le noble d'Arkhangrad (nouvelle cour) qui remplace un ancien (indice dans VampireNoble.NOMS). */
	static EntityType<VampireNoble.Neuf> nouveau(int q) {
		switch (q) {
			case VampireNoble.LILISPERA :
				return lilispera2;
			case VampireNoble.LYSSANDRA :
				return lyssandra2;
			case VampireNoble.VERMILIA :
				return vermilia2;
			case VampireNoble.SANGUINA :
				return sanguina2;
			case VampireNoble.MORDRED :
				return mordred2;
			case VampireNoble.RAVENA :
				return ravena2;
			case VampireNoble.VLADISLAV :
				return vladislav2;
			case VampireNoble.VARLOCK :
				return varlock2;
			default :
				return maximilien2;
		}
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(onglet)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vie, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, 6).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(sanguina, base(300, 10).createMutableAttribute(Attributes.ARMOR, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(maximilien, base(180, 8).create());
			event.put(vermilia, base(160, 7).create());
			event.put(lyssandra, base(150, 8).create());
			event.put(mordred, base(160, 8).create());
			event.put(ravena, base(150, 9).createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.33).create());
			event.put(lilispera, base(110, 6).create());
			event.put(vladislav, base(170, 8).createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32).create());
			event.put(varlock, base(200, 11).createMutableAttribute(Attributes.ARMOR, 12).create());
			event.put(sanguina2, base(340, 11).createMutableAttribute(Attributes.ARMOR, 12).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(maximilien2, base(200, 9).createMutableAttribute(Attributes.ARMOR, 10).create());
			event.put(vermilia2, base(170, 7).create());
			event.put(lyssandra2, base(170, 8).create());
			event.put(mordred2, base(180, 9).create());
			event.put(ravena2, base(165, 10).createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.34).create());
			event.put(lilispera2, base(130, 6).create());
			event.put(vladislav2, base(190, 10).createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.33).create());
			event.put(varlock2, base(230, 13).createMutableAttribute(Attributes.ARMOR, 14).create());
		}
	}
}
