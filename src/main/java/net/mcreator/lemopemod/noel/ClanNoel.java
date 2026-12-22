package net.mcreator.lemopemod.noel;

import java.util.List;
import java.util.Random;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Le clan de Noel : creatures, traineau, cadeaux et onglet creatif.
 * Il vit dans les biomes de neige de la dimension du mod (Froid d'hiver, Mont Blizzard, Vallee du Blizzard).
 * En decembre il sort aussi le jour. Modeles : outils/noel/fabriquer.py. Cadeaux de decembre : Fetes.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanNoel extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<NoelEntity> pere = type("noel_pere", NoelEntity::new, EntityClassification.MONSTER, 1.0F, 2.7F);
	public static final EntityType<NoelEntity> mere = type("noel_mere", NoelEntity::new, EntityClassification.MONSTER, 0.7F, 2.15F);
	public static final EntityType<NoelEntity> fouettard = type("noel_fouettard", NoelEntity::new, EntityClassification.MONSTER, 0.8F, 2.5F);
	public static final EntityType<NoelEntity> garde = type("noel_garde", NoelEntity::new, EntityClassification.MONSTER, 0.5F, 1.35F);
	public static final EntityType<NoelEntity> artificier = type("noel_artificier", NoelEntity::new, EntityClassification.MONSTER, 0.5F, 1.35F);
	public static final EntityType<NoelEntity> archer = type("noel_archer", NoelEntity::new, EntityClassification.MONSTER, 0.5F, 1.35F);
	public static final EntityType<CadeauPiege> cadeauPiege = type("noel_cadeau", CadeauPiege::new, EntityClassification.MONSTER, 0.75F, 0.9F);
	public static final EntityType<Traineau> traineau = type("noel_traineau", Traineau::new, EntityClassification.MISC, 2.0F, 1.6F);

	public static ItemGroup onglet;
	public static Item cadeau, grandCadeau, grelot;

	private static <T extends MobEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, EntityClassification c, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, c).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public ClanNoel(Lemopemodv2ModElements instance) {
		super(instance, 9530);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		onglet = new ItemGroup("tabclan_noel") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(grandCadeau);
			}
		};
		cadeau = new CadeauObjet("cadeau_noel", false);
		grandCadeau = new CadeauObjet("grand_cadeau_noel", true);
		grelot = new GrelotTraineau();
		elements.items.add(() -> cadeau);
		elements.items.add(() -> grandCadeau);
		elements.items.add(() -> grelot);
		oeuf(pere, "noel_pere", 0x96161E, 0xE8E2D4);
		oeuf(mere, "noel_mere", 0x96161E, 0xE8B84C);
		oeuf(fouettard, "noel_fouettard", 0x2E282C, 0xFF7A24);
		oeuf(garde, "noel_garde", 0x245434, 0xB2BCCA);
		oeuf(artificier, "noel_artificier", 0x8A1A20, 0x245434);
		oeuf(archer, "noel_archer", 0x283058, 0x96A8C0);
		oeuf(cadeauPiege, "noel_cadeau", 0x9C1A22, 0xE8B84C);
		elements.entities.add(() -> traineau);
	}

	private void oeuf(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(onglet)).setRegistryName(nom + "_spawn_egg"));
	}

	// ================================================================== apparitions
	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		ResourceLocation n = event.getName();
		if (n == null || !n.getNamespace().equals("lemopemodv2"))
			return;
		String s = n.getPath();
		if (!s.equals("froidhiver") && !s.equals("montblizard") && !s.equals("valleedu_blizzard"))
			return;
		List<MobSpawnInfo.Spawners> l = event.getSpawns().getSpawner(EntityClassification.MONSTER);
		l.add(new MobSpawnInfo.Spawners(garde, 14, 2, 4));
		l.add(new MobSpawnInfo.Spawners(artificier, 8, 1, 2));
		l.add(new MobSpawnInfo.Spawners(archer, 8, 1, 2));
		l.add(new MobSpawnInfo.Spawners(cadeauPiege, 8, 1, 2));
		l.add(new MobSpawnInfo.Spawners(pere, 2, 1, 1));
		l.add(new MobSpawnInfo.Spawners(mere, 2, 1, 1));
		l.add(new MobSpawnInfo.Spawners(fouettard, 3, 1, 1));
	}

	/** La nuit comme les monstres ; en decembre aussi le jour. */
	private static boolean peutApparaitre(EntityType<? extends MonsterEntity> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		if (Fetes.decembre() && rnd.nextInt(3) == 0)
			return MobEntity.canSpawnOn(t, w, r, p, rnd);
		return MonsterEntity.canMonsterSpawnInLight(t, w, r, p, rnd);
	}

	/** Les trois chefs sont uniques dans les environs (64 blocs). */
	private static boolean chefPeutApparaitre(EntityType<NoelEntity> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		return peutApparaitre(t, w, r, p, rnd) && w.getEntitiesWithinAABB(NoelEntity.class, new AxisAlignedBB(p).grow(64, 32, 64), n -> n.getType() == t).isEmpty();
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(garde);
		placer(artificier);
		placer(archer);
		placer(cadeauPiege);
		chef(pere);
		chef(mere);
		chef(fouettard);
	}

	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> peutApparaitre(tt, w, r, p, rnd));
	}

	private static void chef(EntityType<NoelEntity> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				ClanNoel::chefPeutApparaitre);
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(pere, base(0.26, 350, 12, 12, 1.0).create());
			event.put(mere, base(0.28, 160, 6, 6, 0.5).create());
			event.put(fouettard, base(0.3, 200, 8, 9, 0.8).create());
			event.put(garde, base(0.28, 30, 8, 6, 0.2).create());
			event.put(artificier, base(0.3, 20, 2, 3, 0).create());
			event.put(archer, base(0.3, 20, 2, 3, 0).create());
			event.put(cadeauPiege, base(0.3, 12, 0, 2, 0).create());
			event.put(traineau, base(0.3, 40, 0, 0, 1.0).create());
		}
	}
}
