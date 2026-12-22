package net.mcreator.lemopemod.gobelin;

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
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.GobelinsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le clan de la Main Rouge : sept castes et leur roi. Ils vivent seulement dans la Foret des Spores (dimension du mod), en bandes
 * et dans leurs camps ({@link CampGobelins}) ; le roi n'existe que dans les camps royaux.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Gobelins extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<Gobelin.Larbin> larbin = type("gobelin_larbin", Gobelin.Larbin::new, 0.6F, 1.15F);
	public static final EntityType<Gobelin.Rodeur> rodeur = type("gobelin_rodeur", Gobelin.Rodeur::new, 0.6F, 1.25F);
	public static final EntityType<Gobelin.Egorgeur> egorgeur = type("gobelin_egorgeur", Gobelin.Egorgeur::new, 0.6F, 1.25F);
	public static final EntityType<Gobelin.Chamane> chamane = type("gobelin_chamane", Gobelin.Chamane::new, 0.65F, 1.35F);
	public static final EntityType<Gobelin.Soldat> soldat = type("gobelin_soldat", Gobelin.Soldat::new, 0.8F, 2.05F);
	public static final EntityType<Gobelin.Broyeur> broyeur = type("gobelin_broyeur", Gobelin.Broyeur::new, 1.4F, 2.6F);
	public static final EntityType<Gobelin.Capitaine> capitaine = type("gobelin_capitaine", Gobelin.Capitaine::new, 0.9F, 2.2F);
	public static final EntityType<RoiGobelin> roi = type("gobelin_roi", RoiGobelin::new, 1.9F, 3.2F);

	/** Preuve de chasse, demandee par la guilde. */
	public static Item oreille;

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Gobelins(Lemopemodv2ModElements instance) {
		super(instance, 9780);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> oreille = new Item(new Item.Properties().group(GobelinsItemGroup.tab)).setRegistryName("oreille_gobelin"));
		ajouter(larbin, "gobelin_larbin", 0x7C9A34, 0x6B4A2A);
		ajouter(rodeur, "gobelin_rodeur", 0x5F8A2C, 0xD8CDB0);
		ajouter(egorgeur, "gobelin_egorgeur", 0x3F7A58, 0x2C2838);
		ajouter(chamane, "gobelin_chamane", 0x4C9A7C, 0x5CFF8C);
		ajouter(soldat, "gobelin_soldat", 0xA08A2C, 0xB01E1E);
		ajouter(broyeur, "gobelin_broyeur", 0x9A5426, 0x5A5650);
		ajouter(capitaine, "gobelin_capitaine", 0x9A3A24, 0x34343C);
		ajouter(roi, "gobelin_roi", 0x2F5A2C, 0xE8B030);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(GobelinsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (!ForetSpores.ID.equals(event.getName()))
			return;
		ajouter(event, larbin, 12, 3, 5);
		ajouter(event, rodeur, 5, 1, 2);
		ajouter(event, egorgeur, 4, 1, 2);
		ajouter(event, chamane, 2, 1, 1);
		ajouter(event, soldat, 5, 1, 3);
		ajouter(event, broyeur, 1, 1, 1);
		ajouter(event, capitaine, 1, 1, 1);
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(larbin);
		placer(rodeur);
		placer(egorgeur);
		placer(chamane);
		placer(soldat);
		placer(broyeur);
		placer(capitaine);
		placer(roi);
	}

	/** De nuit et dans les grottes ; de jour aussi, mais bien moins : les gobelins n'aiment pas le soleil. */
	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> MonsterEntity.canMonsterSpawnInLight(tt, w, r, p, rnd) || rnd.nextInt(5) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul).create();
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(larbin, base(0.3, 14, 1, 3.5, 0));
			event.put(rodeur, base(0.3, 18, 2, 3, 0));
			event.put(egorgeur, base(0.33, 20, 3, 5, 0));
			event.put(chamane, base(0.27, 24, 2, 3, 0));
			event.put(soldat, base(0.27, 36, 10, 7, 0.4));
			event.put(broyeur, base(0.23, 85, 8, 13, 0.9));
			event.put(capitaine, base(0.29, 100, 14, 10, 0.6));
			event.put(roi, base(0.28, 380, 10, 14, 1.0));
		}
	}
}
