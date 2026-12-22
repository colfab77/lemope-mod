package net.mcreator.lemopemod.corbeau;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.gen.Heightmap;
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
import net.mcreator.lemopemod.itemgroup.ClanCorbeauxItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les corbeaux pillards : quatre rangs et leur monture, le Fumecorbeau. Ils n'ont pas encore de biome : ils viennent par les
 * raids (voir {@link RaidCorbeaux}), dans la dimension du mod seulement.
 * Modeles, textures et animations : outils/corbeaux/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class CorbeauxPeuple extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<PillardEntity.Rodeur> rodeur = type("pillard_rodeur", PillardEntity.Rodeur::new, 0.9F, 2.1F);
	public static final EntityType<PillardEntity.Harponneur> harponneur = type("pillard_harponneur", PillardEntity.Harponneur::new, 1.1F, 2.4F);
	public static final EntityType<PillardEntity.Enfumeuse> enfumeuse = type("pillard_enfumeuse", PillardEntity.Enfumeuse::new, 0.9F, 2.3F);
	public static final EntityType<PillardEntity.Roi> roi = type("pillard_roi", PillardEntity.Roi::new, 1.4F, 2.9F);
	public static final EntityType<Fumecorbeau> fumecorbeau = type("fumecorbeau", Fumecorbeau::new, 2.4F, 3.3F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96)
				.setUpdateInterval(2).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public CorbeauxPeuple(Lemopemodv2ModElements instance) {
		super(instance, 9551);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(rodeur, "pillard_rodeur", 0x201E2A, 0xB4201E);
		ajouter(harponneur, "pillard_harponneur", 0x201E2A, 0x8A8E98);
		ajouter(enfumeuse, "pillard_enfumeuse", 0x201E2A, 0xE6DCC0);
		ajouter(roi, "pillard_roi", 0x201E2A, 0xD6A83C);
		ajouter(fumecorbeau, "fumecorbeau", 0x16141E, 0xFF7A1E);
		elements.items.add(() -> new PlumeAugure().setRegistryName("plume_augure"));
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanCorbeauxItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(rodeur);
		placer(harponneur);
		placer(enfumeuse);
		placer(roi);
		placer(fumecorbeau);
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
			event.put(rodeur, base(0.34, 34, 4, 7, 0).create());
			event.put(harponneur, base(0.29, 50, 10, 9, 0.3).create());
			event.put(enfumeuse, base(0.29, 38, 4, 5, 0).create());
			event.put(roi, base(0.3, 170, 12, 13, 0.7).create());
			event.put(fumecorbeau, MontureTribu.attributs(0.28, 80, 6, 9).createMutableAttribute(Attributes.FLYING_SPEED, 0.7).create());
		}
	}
}
