package net.mcreator.lemopemod.vampire;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * La cour d'Arkhangrad (peuple des vampires) : les neuf nobles du roman de Brunelia et le Chuchoteur des Ombres.
 * Leurs montures volantes (Nocturn, Sombrevol) sont avec les dragons legendaires (legendes/).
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
	public static final EntityType<ChuchoteurOmbres> chuchoteur = EntityType.Builder.create(ChuchoteurOmbres::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(0.6F, 0.9F).build("chuchoteur_ombres");
	static {
		chuchoteur.setRegistryName("chuchoteur_ombres");
	}

	public static ItemGroup onglet;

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
		onglet = new ItemGroup("tabcour_vampire") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(Items.WITHER_ROSE);
			}
		};
		ajouter(sanguina, "vampire_sanguina", 0x2A1E30, 0xC0182A);
		ajouter(maximilien, "vampire_maximilien", 0x1E1E22, 0xC8CAD4);
		ajouter(vermilia, "vampire_vermilia", 0x1A1820, 0x8C5CB0);
		ajouter(lyssandra, "vampire_lyssandra", 0x96181E, 0xE2B854);
		ajouter(ravena, "vampire_ravena", 0x1E1C20, 0xA01822);
		ajouter(mordred, "vampire_mordred", 0x1A1820, 0x7A4EAA);
		ajouter(lilispera, "vampire_lilispera", 0x1E1A20, 0xB0B0B8);
		ajouter(vladislav, "vampire_vladislav", 0x1A1A1E, 0xE0141E);
		ajouter(varlock, "vampire_varlock", 0x1E1E22, 0x781220);
		ajouter(chuchoteur, "chuchoteur_ombres", 0x463468, 0xAC9CCC);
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
			event.put(chuchoteur, ChuchoteurOmbres.attributs().create());
		}
	}
}
