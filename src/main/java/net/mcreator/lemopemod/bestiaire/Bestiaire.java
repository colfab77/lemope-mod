package net.mcreator.lemopemod.bestiaire;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.FluidTags;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.Random;
import java.util.List;

/**
 * Enregistrement du bestiaire : cinq betes a combattre (Bete), trois montures, l'oeuf de la Matriarche et les coeurs de golem.
 * Tout ne vit que dans les biomes du mod. Les boss naissent avec le terrain (zones jamais explorees), rares et espaces.
 * Modeles, textures, animations : outils/bestiaire/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Bestiaire extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<BeteBossEntity> fenrir = type(Bete.FENRIR);
	public static final EntityType<BeteBossEntity> decharne = type(Bete.DECHARNE);
	public static final EntityType<BeteBossEntity> taureau_celeste = type(Bete.TAUREAU);
	public static final EntityType<BeteBossEntity> golem_ancien = type(Bete.GOLEM);
	public static final EntityType<BeteBossEntity> matriarche = type(Bete.MATRIARCHE);
	public static final EntityType<AraigneeMonture> araignee_monture = monture("araignee_monture", AraigneeMonture::new, EntityClassification.CREATURE, 2.5F, 1.8F);
	public static final EntityType<GolemMonture> golem_monture = monture("golem_monture", GolemMonture::new, EntityClassification.CREATURE, 2.2F, 4.6F);
	public static final EntityType<HippocampeEntity> hippocampe = monture("hippocampe", HippocampeEntity::new, EntityClassification.WATER_CREATURE, 1.7F, 3.6F);

	public static Item oeuf_matriarche, coeur_golem, coeur_golem_sable;

	private static EntityType<BeteBossEntity> type(Bete b) {
		EntityType.Builder<BeteBossEntity> c = EntityType.Builder.<BeteBossEntity>create((t, w) -> new BeteBossEntity(t, w, b),
				b.boss ? EntityClassification.CREATURE : EntityClassification.MONSTER);
		EntityType<BeteBossEntity> t = c.setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(2).size(b.largeur, b.hauteur).build(b.nom);
		t.setRegistryName(b.nom);
		return t;
	}

	private static <T extends MontureBete> EntityType<T> monture(String nom, EntityType.IFactory<T> f, EntityClassification classe, float largeur, float hauteur) {
		EntityType<T> t = EntityType.Builder.create(f, classe).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(2)
				.size(largeur, hauteur).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Bestiaire(Lemopemodv2ModElements instance) {
		super(instance, 9540);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		creature(fenrir, 0x33323E, 0xFFAA2C);
		creature(decharne, 0x70768A, 0x60E0FF);
		creature(taureau_celeste, 0x3E363E, 0xD6A23E);
		creature(golem_ancien, 0x7A7E82, 0x6EFFAA);
		creature(matriarche, 0x322C3E, 0xCE5CFF);
		creature(hippocampe, 0x1E7686, 0xE8623A);
		elements.entities.add(() -> araignee_monture);
		elements.entities.add(() -> golem_monture);
		elements.items.add(() -> oeuf_matriarche = new Germe("oeuf_matriarche", () -> araignee_monture, 0, "Pose-le : une araignée à toi en sortira.",
				"Elle éclot en 4 minutes. Ensuite seulement, nourris-la de viande pour la faire grandir."));
		elements.items.add(() -> coeur_golem = new Germe("coeur_golem", () -> golem_monture, 0, "Pose-le au sol : ton golem de pierre va pousser.",
				"Il naît en 6 minutes. Ensuite seulement, donne-lui pierre et minerais pour le faire grandir."));
		elements.items.add(() -> coeur_golem_sable = new Germe("coeur_golem_sable", () -> golem_monture, 1, "Pose-le au sol : ton golem de sable va pousser.",
				"Il naît en 6 minutes. Ensuite seulement, donne-lui sable et minerais pour le faire grandir."));
	}

	private void creature(EntityType<?> t, int fond, int taches) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName(t.getRegistryName().getPath() + "_spawn_egg"));
	}

	/** L'oeuf de la Matriarche garde la robe de sa mere. */
	public static ItemStack oeuf(int robe) {
		ItemStack s = new ItemStack(oeuf_matriarche);
		if (robe > 0)
			s.getOrCreateTag().putInt("Robe", robe);
		return s;
	}

	// ------------------------------------------------------------------ apparitions
	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "givrelame" :
				ajouter(event, fenrir, 2);
				break;
			case "valleedu_blizzard" :
			case "montblizard" :
				event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(decharne, 6, 1, 1));
				break;
			case "froidhiver" :
				ajouter(event, matriarche, 1);
				break;
			case "valse_macabre" :
				ajouter(event, matriarche, 2);
				break;
			case "sokono_moriforetdebambou" :
				ajouter(event, matriarche, 2);
				ajouter(event, golem_ancien, 1);
				break;
			case "le_desertde_braises_blanches" :
				ajouter(event, taureau_celeste, 2);
				break;
			case "les_dunes_sans_fin" :
			case "les_terres_de_secheresse" :
			case "leslacsdecraterevolcanique" :
				ajouter(event, golem_ancien, 2);
				break;
			default :
				break;
		}
		if (event.getClimate().temperature > 0F)
			event.getSpawns().getSpawner(EntityClassification.WATER_CREATURE).add(new MobSpawnInfo.Spawners(hippocampe, 3, 1, 2));
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids) {
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, poids, 1, 1));
	}

	/**
	 * Un boss de zone nait avec le terrain, jamais ensuite, et seulement dans certains carres de 64 blocs (un carre de 128 sur deux) :
	 * on n'en croise pas deux de la meme espece cote a cote.
	 */
	public static boolean placeDeBoss(EntityType<?> t, SpawnReason raison, BlockPos p) {
		if (raison != SpawnReason.CHUNK_GENERATION)
			return false;
		if ((p.getX() & 127) >= 64 || (p.getZ() & 127) >= 64)
			return false;
		long graine = (p.getX() >> 7) * 341873128712L ^ (p.getZ() >> 7) * 132897987541L ^ t.getRegistryName().hashCode();
		return new Random(graine).nextInt(2) == 0;
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<BeteBossEntity> t : java.util.Arrays.asList(fenrir, taureau_celeste, golem_ancien, matriarche))
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, hasard) -> placeDeBoss(type, raison, pos) && monde.getBlockState(pos.down()).getMaterial().isSolid());
		EntitySpawnPlacementRegistry.register(decharne, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> hasard.nextInt(4) == 0 && monde.canSeeSky(pos) && MonsterEntity.canMonsterSpawnInLight(type, monde, raison, pos, hasard));
		EntitySpawnPlacementRegistry.register(hippocampe, EntitySpawnPlacementRegistry.PlacementType.IN_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> monde.getFluidState(pos).isTagged(FluidTags.WATER) && monde.getFluidState(pos.up(2)).isTagged(FluidTags.WATER));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			mettre(event, fenrir, Bete.FENRIR);
			mettre(event, decharne, Bete.DECHARNE);
			mettre(event, taureau_celeste, Bete.TAUREAU);
			mettre(event, golem_ancien, Bete.GOLEM);
			mettre(event, matriarche, Bete.MATRIARCHE);
			event.put(araignee_monture, MontureTribu.attributs(0.27, 90, 6, 9).create());
			event.put(golem_monture, MontureTribu.attributs(0.22, 200, 12, 14).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).create());
			event.put(hippocampe, MontureTribu.attributs(0.16, 60, 4, 6).create());
		}

		private static void mettre(EntityAttributeCreationEvent event, EntityType<BeteBossEntity> t, Bete b) {
			event.put(t, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, b.vitesse).createMutableAttribute(Attributes.MAX_HEALTH, b.vie)
					.createMutableAttribute(Attributes.ARMOR, b.armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, b.degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 32).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).create());
		}
	}

	// ------------------------------------------------------------------ l'oeuf et les coeurs, a poser
	public static class Germe extends Item {
		private final Supplier<EntityType<? extends MontureBete>> type;
		private final int robe;
		private final String[] textes;

		Germe(String nom, Supplier<EntityType<? extends MontureBete>> type, int robe, String... textes) {
			super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC).isImmuneToFire());
			this.type = type;
			this.robe = robe;
			this.textes = textes;
			setRegistryName(nom);
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			MontureBete b = this.type.get().create(w);
			if (b == null)
				return ActionResultType.FAIL;
			BlockPos pos = ctx.getPos().offset(ctx.getFace());
			ItemStack s = ctx.getItem();
			PlayerEntity joueur = ctx.getPlayer();
			b.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, w.rand.nextFloat() * 360F, 0);
			b.naitre(joueur, s.hasTag() && s.getTag().contains("Robe") ? s.getTag().getInt("Robe") : this.robe);
			w.addEntity(b);
			w.playSound(null, pos, SoundEvents.ENTITY_TURTLE_LAY_EGG, SoundCategory.BLOCKS, 1F, 0.7F);
			if (joueur == null || !joueur.abilities.isCreativeMode)
				s.shrink(1);
			return ActionResultType.CONSUME;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag flag) {
			lignes.add(new StringTextComponent(TextFormatting.GOLD + this.textes[0]));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + this.textes[1]));
		}
	}
}
