package net.mcreator.lemopemod.serpent;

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
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.legendes.DragonPattes;
import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Enregistrement des grands serpents. Ils ne vivent que dans les biomes du mod (dimension Arcanum Mortem) et sont rares.
 * Modeles, textures et animations : outils/serpents/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GrandsSerpents extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<GrandSerpentEntity> sonnette = type(Espece.SONNETTE);
	public static final EntityType<GrandSerpentEntity> plumes = type(Espece.PLUMES);
	public static final EntityType<GrandSerpentEntity> basilic = type(Espece.BASILIC);
	public static final EntityType<GrandSerpentEntity> glace = type(Espece.GLACE);
	public static final EntityType<GrandSerpentEntity> collerette = type(Espece.COLLERETTE);

	private static EntityType<GrandSerpentEntity> type(Espece e) {
		EntityType.Builder<GrandSerpentEntity> b = EntityType.Builder.<GrandSerpentEntity>create((t, w) -> new GrandSerpentEntity(t, w, e), EntityClassification.CREATURE)
				.setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(2).size(e.largeur, e.hauteur);
		if (e == Espece.SONNETTE)
			b.immuneToFire();
		EntityType<GrandSerpentEntity> t = b.build(e.nom);
		t.setRegistryName(e.nom);
		return t;
	}

	public GrandsSerpents(Lemopemodv2ModElements instance) {
		super(instance, 9520);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	private void ajouter(EntityType<GrandSerpentEntity> t, Espece e, int fond, int taches) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(DragonsItemGroup.tab)).setRegistryName(e.nom + "_spawn_egg"));
	}

	@Override
	public void initElements() {
		ajouter(sonnette, Espece.SONNETTE, 0xC48A34, 0x203F8A);
		ajouter(plumes, Espece.PLUMES, 0x12805C, 0xD02024);
		ajouter(basilic, Espece.BASILIC, 0x224230, 0xC4FF28);
		ajouter(glace, Espece.GLACE, 0xEAF0F8, 0x4088D6);
		ajouter(collerette, Espece.COLLERETTE, 0xEAF0F8, 0xCE1C26);
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "les_dunes_sans_fin" :
			case "le_desertde_braises_blanches" :
				ajouter(event, sonnette, 3);
				break;
			case "sokono_moriforetdebambou" :
			case "sanctuaire_verdoyant" :
				ajouter(event, plumes, 2);
				break;
			case "les_terres_de_secheresse" :
			case "le_lacdela_desolation" :
				ajouter(event, basilic, 2);
				break;
			case "montblizard" :
			case "valleedu_blizzard" :
				ajouter(event, glace, 2);
				break;
			case "givrelame" :
				ajouter(event, glace, 3);
				ajouter(event, collerette, 2);
				break;
			default :
				break;
		}
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<GrandSerpentEntity> t, int poids) {
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, poids, 1, 1));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<GrandSerpentEntity> t : java.util.Arrays.asList(sonnette, plumes, basilic, glace, collerette))
			// sur un sol solide et a ciel ouvert, un seul repaire par zone, comme les dragons (voir DragonPattes.peutApparaitre)
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, world, raison, pos, random) -> random.nextInt(raison == SpawnReason.CHUNK_GENERATION ? 8 : 30) == 0
							&& DragonPattes.repaire(world.getWorld().getSeed() + 7919L, pos) && world.getBlockState(pos.down()).getMaterial().isSolid()
							&& world.canSeeSky(pos)
							&& world.getEntitiesWithinAABB(GrandSerpentEntity.class, new AxisAlignedBB(pos).grow(DragonPattes.ECART), s -> !s.isTamed()).isEmpty());
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			mettre(event, sonnette, Espece.SONNETTE);
			mettre(event, plumes, Espece.PLUMES);
			mettre(event, basilic, Espece.BASILIC);
			mettre(event, glace, Espece.GLACE);
			mettre(event, collerette, Espece.COLLERETTE);
		}

		private static void mettre(EntityAttributeCreationEvent event, EntityType<GrandSerpentEntity> t, Espece e) {
			event.put(t, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, e.vitesse)
					.createMutableAttribute(Attributes.MAX_HEALTH, e.vie).createMutableAttribute(Attributes.ARMOR, e.armure)
					.createMutableAttribute(Attributes.ATTACK_DAMAGE, e.degats).createMutableAttribute(Attributes.FOLLOW_RANGE, 28)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
		}
	}
}
