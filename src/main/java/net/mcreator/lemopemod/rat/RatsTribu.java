package net.mcreator.lemopemod.rat;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.TribuRatsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/**
 * La tribu des rats des Terres de Secheresse : soldat, assassin, chaman, chef de guerre (sur son rat geant)
 * et un mousquetaire d'essai. Modeles faits par outils/rats/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class RatsTribu extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<RatsClasses.Soldat> soldat = type("rat_soldat", RatsClasses.Soldat::new, 0.7F, 1.4F);
	public static final EntityType<RatsClasses.Assassin> assassin = type("rat_assassin", RatsClasses.Assassin::new, 0.6F, 1.3F);
	public static final EntityType<RatsClasses.Chaman> chaman = type("rat_chaman", RatsClasses.Chaman::new, 0.7F, 1.4F);
	public static final EntityType<RatsClasses.Chef> chef = type("rat_chef", RatsClasses.Chef::new, 0.8F, 1.7F);
	public static final EntityType<RatsClasses.Mousquetaire> mousquetaire = type("rat_mousquetaire", RatsClasses.Mousquetaire::new, 0.7F, 1.4F);
	public static final EntityType<RatsClasses.Monture> monture = type("rat_monture", RatsClasses.Monture::new, 1.3F, 1.3F);
	public static final EntityType<RatsClasses.Vautour> vautour = type("vautour_guerre", RatsClasses.Vautour::new, 1.5F, 1.9F);
	public static final EntityType<RatsClasses.General> general = type("rat_general", RatsClasses.General::new, 0.8F, 1.8F);
	public static final EntityType<GrandVautour> grand_vautour = type("grand_vautour", GrandVautour::new, 2.6F, 3.3F);

	private static <T extends RatTribuEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public RatsTribu(Lemopemodv2ModElements instance) {
		super(instance, 9300);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> soldat);
		elements.entities.add(() -> assassin);
		elements.entities.add(() -> chaman);
		elements.entities.add(() -> chef);
		elements.entities.add(() -> mousquetaire);
		elements.entities.add(() -> monture);
		elements.entities.add(() -> vautour);
		elements.entities.add(() -> general);
		elements.entities.add(() -> grand_vautour);
		oeuf(soldat, "rat_soldat", 0x6E6A66, 0x7C2822);
		oeuf(assassin, "rat_assassin", 0x2E2B30, 0x4E6032);
		oeuf(chaman, "rat_chaman", 0x74503A, 0x5AFF6E);
		oeuf(chef, "rat_chef", 0xDED8CE, 0x5C3E2E);
		oeuf(mousquetaire, "rat_mousquetaire", 0x3A4A8A, 0xD0A040);
		oeuf(monture, "rat_monture", 0x4A3A30, 0xE090A0);
		oeuf(vautour, "vautour_guerre", 0x684830, 0xC46056);
		oeuf(general, "rat_general", 0x8A1E1E, 0xE0B040);
		oeuf(grand_vautour, "grand_vautour", 0xE2D6BE, 0x281E1A);
		elements.items.add(() -> new RatsObjets.Eclosion("raton_de_monte", () -> monture,
				"Un raton de rat géant. Pose-le au sol : il grandit et devient ta monture."));
		elements.items.add(() -> new RatsObjets.Eclosion("oeuf_vautour_guerre", () -> vautour,
				"Pose-le au sol : il éclot et devient ton vautour messager, que tu peux chevaucher (accroupi + clic droit : son coffre)."));
		elements.items.add(() -> new RatsObjets.Eclosion("oeuf_grand_vautour", () -> grand_vautour,
				"Pose-le au sol : il éclot et devient ton grand vautour de guerre. Planche en main + clic droit : change de plateforme. Tes amis peuvent monter dessus."));
	}

	private void oeuf(EntityType<?> t, String nom, int c1, int c2) {
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(TribuRatsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (!new ResourceLocation("lemopemodv2:les_terres_de_secheresse").equals(event.getName()))
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(soldat, 12, 2, 4));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(assassin, 6, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chaman, 5, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(mousquetaire, 3, 1, 2));
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(chef, 2, 1, 1));
	}

	/** La nuit comme les autres monstres ; le jour aussi, mais plus rarement (c'est leur territoire). */
	private static boolean peutApparaitre(EntityType<? extends MonsterEntity> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		if (MonsterEntity.canMonsterSpawnInLight(t, w, r, p, rnd))
			return true;
		return rnd.nextInt(6) == 0 && MobEntity.canSpawnOn(t, w, r, p, rnd);
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(soldat);
		placer(assassin);
		placer(chaman);
		placer(chef);
		placer(mousquetaire);
		placer(monture);
	}

	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> peutApparaitre(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse)
					.createMutableAttribute(Attributes.MAX_HEALTH, vie).createMutableAttribute(Attributes.ARMOR, armure)
					.createMutableAttribute(Attributes.ATTACK_DAMAGE, degats).createMutableAttribute(Attributes.FOLLOW_RANGE, 28);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(soldat, base(0.27, 26, 6, 6).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.3).create());
			event.put(assassin, base(0.34, 18, 2, 5).create());
			event.put(chaman, base(0.25, 20, 2, 3).create());
			event.put(chef, base(0.28, 60, 10, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(mousquetaire, base(0.25, 20, 3, 4).create());
			event.put(monture, base(0.33, 36, 4, 7).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.4).create());
			event.put(vautour, base(0.25, 50, 4, 8).createMutableAttribute(Attributes.FLYING_SPEED, 0.7)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.3).create());
			event.put(general, base(0.26, 90, 14, 13).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(grand_vautour, base(0.25, 160, 8, 14).createMutableAttribute(Attributes.FLYING_SPEED, 0.75)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
		}
	}
}
