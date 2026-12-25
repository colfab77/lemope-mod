package net.mcreator.lemopemod.plante;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.plante.PlanteCarnivore.Espece;
import net.mcreator.lemopemod.plante.CactusEntity.Rang;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/** Enregistrement des cactus vivants et des plantes carnivores (modeles : outils/plantes). */
@Lemopemodv2ModElements.ModElement.Tag
public class PlantesVivantes extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<CactusEntity> colosse = cactus(Rang.COLOSSE), guerrier = cactus(Rang.GUERRIER), chamane = cactus(Rang.CHAMANE);
	public static final EntityType<PlanteCarnivore> dionee = plante(Espece.DIONEE), nepenthes = plante(Espece.NEPENTHES), rossolis = plante(Espece.ROSSOLIS),
			rafflesia = plante(Espece.RAFFLESIA);

	/** Le cactus gardien : il ne nait que d'une bouture. */
	public static final EntityType<GardienPiquant> gardien = gardien();

	/** L'air lumineux du prince de lune. */
	public static Block lueur;

	private static EntityType<GardienPiquant> gardien() {
		EntityType<GardienPiquant> t = EntityType.Builder.<GardienPiquant>create(GardienPiquant::new, EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).size(Rang.GARDIEN.largeur, Rang.GARDIEN.hauteur)
				.build(Rang.GARDIEN.nom);
		t.setRegistryName(Rang.GARDIEN.nom);
		return t;
	}

	private static EntityType<CactusEntity> cactus(Rang r) {
		EntityType<CactusEntity> t = EntityType.Builder.<CactusEntity>create((type, w) -> new CactusEntity(type, w, r), EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).size(r.largeur, r.hauteur).build(r.nom);
		t.setRegistryName(r.nom);
		return t;
	}

	private static EntityType<PlanteCarnivore> plante(Espece e) {
		EntityType<PlanteCarnivore> t = EntityType.Builder.<PlanteCarnivore>create((type, w) -> new PlanteCarnivore(type, w, e), EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).size(e.largeur, e.hauteur).build(e.nom);
		t.setRegistryName(e.nom);
		return t;
	}

	public PlantesVivantes(Lemopemodv2ModElements instance) {
		super(instance, 9542);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> lueur = new LueurDeLune());
		creature(colosse, 0x2C5C3E, 0xFAF0D6);
		creature(guerrier, 0x5CAC6A, 0xF25C8E);
		creature(chamane, 0x3E8070, 0xFF3C82);
		creature(gardien, 0x5CAC6A, 0xFFD24A);
		creature(dionee, 0x46A034, 0xCE2042);
		creature(nepenthes, 0xDEA03C, 0x801C42);
		creature(rossolis, 0xA0383C, 0x6EE8FF);
		creature(rafflesia, 0xBE2C28, 0xFACE96);
	}

	private void creature(EntityType<?> t, int fond, int taches) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName(t.getRegistryName().getPath() + "_spawn_egg"));
	}

	// ------------------------------------------------------------------ apparitions (seulement dans la dimension du mod)
	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "les_dunes_sans_fin" :
			case "les_terres_de_secheresse" :
			case "le_desertde_braises_blanches" :
				ajouter(event, guerrier, 5, 2, 4);
				ajouter(event, chamane, 2, 1, 1);
				ajouter(event, colosse, 4, 1, 1);
				break;
			case "le_lacdela_desolation" :                                  // le marais
				ajouter(event, dionee, 4, 1, 1);
				ajouter(event, nepenthes, 3, 1, 1);
				ajouter(event, rossolis, 4, 1, 1);
				ajouter(event, rafflesia, 3, 1, 1);
				break;
			default :
				break;
		}
	}

	/** L'infante de corail protege les champs. */
	@SubscribeEvent
	public void pietinement(BlockEvent.FarmlandTrampleEvent event) {
		if (event.getWorld() instanceof World && GardienPiquant.cultureGardee((World) event.getWorld(), event.getPos()))
			event.setCanceled(true);
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	/** Les geants et les plantes naissent avec le terrain, dans un carre de 32 blocs sur trois : jamais deux de la meme espece cote a cote. */
	private static boolean place(EntityType<?> t, IServerWorld monde, SpawnReason raison, BlockPos p) {
		if (raison == SpawnReason.NATURAL || !monde.getBlockState(p.down()).getMaterial().isSolid() || !monde.getFluidState(p).isEmpty())
			return false;
		if (raison != SpawnReason.CHUNK_GENERATION)
			return true;
		if ((p.getX() & 31) >= 16 || (p.getZ() & 31) >= 16)
			return false;
		long graine = (p.getX() >> 5) * 341873128712L ^ (p.getZ() >> 5) * 132897987541L ^ t.getRegistryName().hashCode();
		if (new Random(graine).nextInt(3) != 0)
			return false;
		for (int x = -2; x <= 2; x += 2)                                     // un sol a peu pres plat, et du ciel au-dessus
			for (int z = -2; z <= 2; z += 2) {
				if ((p.getX() + x) >> 4 != p.getX() >> 4 || (p.getZ() + z) >> 4 != p.getZ() >> 4)
					continue;                                               // pendant la creation du terrain, lire le troncon voisin fait planter le jeu
				if (!monde.isAirBlock(p.add(x, 2, z)) || monde.isAirBlock(p.add(x, -2, z)))
					return false;
			}
		return true;
	}

	/** Le colosse nait avec le terrain, mais aussi plus tard dans les terres deja visitees : jamais deux a moins de 80 blocs. */
	private static boolean placeColosse(IServerWorld monde, SpawnReason raison, BlockPos p) {
		if (!monde.getBlockState(p.down()).getMaterial().isSolid() || !monde.getFluidState(p).isEmpty())
			return false;
		if (raison == SpawnReason.NATURAL)
			return monde.canSeeSky(p) && monde.getEntitiesWithinAABB(CactusEntity.class, new AxisAlignedBB(p).grow(80), c -> c.rang == Rang.COLOSSE).isEmpty();
		// pendant la generation, seule la colonne ou il se tient est lue : les chunks voisins n'existent peut-etre pas encore
		return raison != SpawnReason.CHUNK_GENERATION || monde.isAirBlock(p.up(2)) && monde.isAirBlock(p.up(5));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<CactusEntity> t : java.util.Arrays.asList(guerrier, chamane))
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, hasard) -> MobEntity.canSpawnOn(type, monde, raison, pos, hasard));
		EntitySpawnPlacementRegistry.register(colosse, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> placeColosse(monde, raison, pos));
		for (EntityType<PlanteCarnivore> t : java.util.Arrays.asList(dionee, nepenthes, rossolis, rafflesia))
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, hasard) -> place(type, monde, raison, pos));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 20).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul);
		}

		private static void cactus(EntityAttributeCreationEvent event, EntityType<? extends CactusEntity> t, Rang r) {
			event.put(t, base(r.vitesse, r.vie, r.armure, r.degats, r == Rang.COLOSSE ? 1 : 0.2).create());
		}

		private static void plante(EntityAttributeCreationEvent event, EntityType<PlanteCarnivore> t, Espece e) {
			event.put(t, base(0, e.vie, 2, e.degats, 1).create());
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			cactus(event, colosse, Rang.COLOSSE);
			cactus(event, guerrier, Rang.GUERRIER);
			cactus(event, chamane, Rang.CHAMANE);
			cactus(event, gardien, Rang.GARDIEN);
			plante(event, dionee, Espece.DIONEE);
			plante(event, nepenthes, Espece.NEPENTHES);
			plante(event, rossolis, Espece.ROSSOLIS);
			plante(event, rafflesia, Espece.RAFFLESIA);
		}
	}
}
