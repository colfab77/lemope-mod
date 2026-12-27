package net.mcreator.lemopemod.magie;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.item.Rarity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;

import net.mcreator.lemopemod.agriculture.Recettes;
import net.mcreator.lemopemod.agriculture.Potager;
import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Les objets de la magie élémentaire : Grimoire des Arcanes (il garde le mana), les 9 grimoires d'élément (ouvrent une école),
 * les parchemins (vierges : sorts Novice ; anciens : Adepte et Maître ; pages légendaires : sorts Ultimes), les 9 cristaux,
 * les 4 nouvelles essences de l'alambic, le bloc de lumière du feu follet, l'entité des sorts.
 * Et où on les trouve : coffres, peuples, boss, minage selon le biome, foudre.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class MagieObjets extends Lemopemodv2ModElements.ModElement {
	public static ItemGroup tab;
	public static Item grimoireArcanes;
	public static Block lueurBloc;
	public static final Map<String, Item> ITEMS = new HashMap<>();

	public static final EntityType<SortEntity> sortType = EntityType.Builder.<SortEntity>create(SortEntity::new, EntityClassification.MISC)
			.size(0.6F, 0.6F).setTrackingRange(96).setUpdateInterval(1).setShouldReceiveVelocityUpdates(true).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new SortEntity(MagieObjets.sortType, w)).build("sort_elementaire");
	static {
		sortType.setRegistryName("sort_elementaire");
	}

	public MagieObjets(Lemopemodv2ModElements instance) {
		super(instance, 9750);
		MagieReseau.enregistrer(instance);
		MinecraftForge.EVENT_BUS.register(this);
	}

	public static Item item(String id) {
		Item i = ITEMS.get(id);
		return i != null ? i : ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
	}

	private static Item reg(String id, Item i) {
		i.setRegistryName(id);
		ITEMS.put(id, i);
		return i;
	}

	@Override
	public void initElements() {
		tab = Onglets.MAGIE;
		elements.blocks.add(() -> lueurBloc = new LueurBlock().setRegistryName("lueur_magique"));
		elements.items.add(() -> grimoireArcanes = reg("grimoire_arcanes", new GrimoireArcanesItem()));
		for (Element e : Element.values())
			elements.items.add(() -> reg("grimoire_" + e.id, new GrimoireElementItem(e)));
		for (Element e : Element.values())
			elements.items.add(() -> reg("parchemin_" + e.id, new ParcheminItem(e, false)));
		for (Element e : Element.values())
			elements.items.add(() -> reg("parchemin_ancien_" + e.id, new ParcheminItem(e, true)));
		elements.items.add(() -> reg("page_legendaire", new PageLegendaireItem()));
		for (Element e : Element.values())
			elements.items.add(() -> reg(e.cristal, new CristalItem(e)));
		for (String s : new String[]{"essence_rosee", "essence_brise", "essence_argile", "essence_solaire"})
			elements.items.add(() -> reg(s, new Potager.EssenceItem(new Item.Properties().group(Agriculture.tab).maxStackSize(16))));
		elements.entities.add(() -> sortType);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
		net.mcreator.lemopemod.magie.client.MagieClient.init();
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		// l'alambic distille les 4 nouvelles essences (les fleurs d'étoile et tiges d'or donnent maintenant l'essence solaire)
		for (String s : new String[]{"riz", "chou", "salade", "nenuphare", "minecraft:lily_pad", "minecraft:kelp", "minecraft:sea_pickle"})
			Recettes.ALAMBIC.put(s, "essence_rosee");
		for (String s : new String[]{"fibre_lin", "coton", "minecraft:dandelion", "grainepicenlie", "minecraft:feather"})
			Recettes.ALAMBIC.put(s, "essence_brise");
		for (String s : new String[]{"radis", "oignon", "gousse_ail", "minecraft:beetroot", "minecraft:potato", "minecraft:carrot"})
			Recettes.ALAMBIC.put(s, "essence_argile");
		for (String s : new String[]{"courge_lanterne", "fruitfleureetoile", "tigedorfruit", "minecraft:sunflower", "minecraft:glowstone_dust"})
			Recettes.ALAMBIC.put(s, "essence_solaire");
	}

	public static void donnerGrimoire(PlayerEntity p) {
		if (!MagieJoueur.aLeGrimoire(p) && grimoireArcanes != null && !p.inventory.addItemStackToInventory(new ItemStack(grimoireArcanes)))
			p.dropItem(new ItemStack(grimoireArcanes), false);
	}

	public static ItemStack parchemin(Sort s) {
		ItemStack st = new ItemStack(s.rang() == 3 ? item("page_legendaire") : item((s.rang() == 0 ? "parchemin_" : "parchemin_ancien_") + s.element.id));
		st.getOrCreateTag().putString("sort", s.name());
		return st;
	}

	@Nullable
	public static Sort sortDe(ItemStack st) {
		if (!st.hasTag() || !st.getTag().contains("sort"))
			return null;
		try {
			return Sort.valueOf(st.getTag().getString("sort"));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static void info(List<ITextComponent> t, Sort s) {
		t.add(new StringTextComponent(MagieJoueur.couleur(s.element) + s.element.nom + " · " + Sort.RANGS[s.rang()] + TextFormatting.GRAY + " · "
				+ s.mana + " mana"));
		t.add(new StringTextComponent(TextFormatting.GRAY + s.description));
		if (s.reactif > 0)
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Consomme : " + s.reactifTexte()));
	}

	/** Apprendre un sort depuis un parchemin : messages, son, lumière. */
	static boolean lire(ServerPlayerEntity p, Sort s, ItemStack st) {
		String obstacle = MagieJoueur.obstacle(p, s);
		if (obstacle != null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + obstacle), false);
			return false;
		}
		MagieJoueur.apprendre(p, s);
		if (!p.abilities.isCreativeMode)
			st.shrink(1);
		p.sendStatusMessage(new StringTextComponent(MagieJoueur.couleur(s.element) + "✦ Sort appris : " + TextFormatting.BOLD + s.nom + TextFormatting.RESET
				+ TextFormatting.GRAY + " (" + Sort.RANGS[s.rang()] + "). Maintiens Z pour la roue, C pour lancer."), false);
		ServerWorld w = p.getServerWorld();
		w.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1F, 1.2F);
		w.playSound(null, p.getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6F, 1.6F);
		w.spawnParticle(ParticleTypes.ENCHANT, p.getPosX(), p.getPosY() + 1.2, p.getPosZ(), 60, 0.6, 0.8, 0.6, 0.6);
		w.addEntity(SortEntity.creer(w, s, SortEntity.CERCLE, p.getPosX(), p.getPosY() + 0.05, p.getPosZ(), 1.6F, 40));
		donnerGrimoire(p);
		return true;
	}

	// ================================================================ objets

	public static class GrimoireArcanesItem extends Item {
		public GrimoireArcanesItem() {
			super(new Item.Properties().group(tab).maxStackSize(1).rarity(Rarity.EPIC));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand h) {
			if (w.isRemote)
				net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.magie.client.MagieClient.ouvrirGrimoire(-1));
			else if (MagieJoueur.nbEcoles(p) == 0)
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Lis le grimoire d'un élément pour ouvrir ta première école de magie."), true);
			return ActionResult.resultSuccess(p.getHeldItem(h));
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Il garde ton mana de magie élémentaire."));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Garde-le sur toi pour lancer tes sorts et recharger ton mana."));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : tes sorts.  Z (maintenir) : la roue.  C : lancer.  X / V : sort précédent / suivant."));
		}
	}

	public static class GrimoireElementItem extends Item {
		final Element e;

		public GrimoireElementItem(Element e) {
			super(new Item.Properties().group(tab).maxStackSize(1).rarity(Rarity.RARE));
			this.e = e;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand h) {
			ItemStack st = p.getHeldItem(h);
			if (w.isRemote) {
				net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
						() -> () -> net.mcreator.lemopemod.magie.client.MagieClient.ouvrirGrimoire(e.ordinal()));
				return ActionResult.resultSuccess(st);
			}
			ServerPlayerEntity sp = (ServerPlayerEntity) p;
			if (MagieJoueur.ouvrirEcole(sp, e)) {
				if (!p.abilities.isCreativeMode)
					st.shrink(1);
				donnerGrimoire(p);
				p.sendStatusMessage(new StringTextComponent(MagieJoueur.couleur(e) + "✦ L'école " + MagieJoueur.de(e) + " s'inscrit dans ton Grimoire des Arcanes."
						+ TextFormatting.GRAY + " (+40 mana max)"), false);
				if (MagieJoueur.coeur(p) == e)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "C'est ta première école : " + e.nom
							+ " devient ton élément de cœur (10 % de mana en moins)."), false);
				ServerWorld sw = sp.getServerWorld();
				sw.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1F, 0.8F);
				sw.playSound(null, p.getPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.5F, 1.2F);
				sw.addEntity(SortEntity.creer(sw, Sort.de(e, 0), SortEntity.CERCLE, p.getPosX(), p.getPosY() + 0.05, p.getPosZ(), 2.5F, 60));
			} else
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Cette école est déjà ouverte."), true);
			return ActionResult.resultSuccess(st);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(MagieJoueur.couleur(e) + "Clic droit : ouvre l'école " + MagieJoueur.de(e) + "."));
			t.add(new StringTextComponent(TextFormatting.GRAY + e.bonus()));
		}
	}

	public static class ParcheminItem extends Item {
		final Element e;
		final boolean ancien;

		public ParcheminItem(Element e, boolean ancien) {
			super(new Item.Properties().group(tab).maxStackSize(16).rarity(ancien ? Rarity.RARE : Rarity.UNCOMMON));
			this.e = e;
			this.ancien = ancien;
		}

		@Override
		public ITextComponent getDisplayName(ItemStack st) {
			Sort s = sortDe(st);
			if (s != null)
				return new StringTextComponent("Parchemin : " + s.nom);
			return super.getDisplayName(st);
		}

		@Override
		public void fillItemGroup(ItemGroup g, NonNullList<ItemStack> l) {
			if (!isInGroup(g))
				return;
			l.add(new ItemStack(this));
			for (Sort s : Sort.de(e))
				if (s.rang() < 3 && (s.rang() == 0) != ancien)
					l.add(parchemin(s));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand h) {
			ItemStack st = p.getHeldItem(h);
			if (w.isRemote)
				return ActionResult.resultSuccess(st);
			ServerPlayerEntity sp = (ServerPlayerEntity) p;
			if (!MagieJoueur.ecoleOuverte(p, e)) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Lis d'abord le Grimoire " + MagieJoueur.de(e) + " pour ouvrir cette école."), false);
				return ActionResult.resultFail(st);
			}
			Sort s = sortDe(st);
			if (s == null) {
				List<Sort> possibles = new ArrayList<>();
				for (Sort x : Sort.de(e))
					if (x.rang() < 3 && (ancien ? x.rang() > 0 : x.rang() == 0) && MagieJoueur.obstacle(p, x) == null)
						possibles.add(x);
				if (possibles.isEmpty()) {
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + (ancien
							? "Ce parchemin ancien ne t'apprend rien pour l'instant : il faut connaître 2 sorts Novice (puis 2 Adepte) " + MagieJoueur.de(e) + "."
							: "Tu connais déjà les 3 sorts Novice " + MagieJoueur.de(e) + " : cherche des parchemins anciens.")), false);
					return ActionResult.resultFail(st);
				}
				// le parchemin vierge apprend les sorts dans l'ordre ; l'ancien en tire un au hasard parmi ceux possibles
				s = ancien ? possibles.get(w.rand.nextInt(possibles.size())) : possibles.get(0);
			}
			return lire(sp, s, st) ? ActionResult.resultConsume(st) : ActionResult.resultFail(st);
		}

		@Override
		public void addInformation(ItemStack st, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			Sort s = sortDe(st);
			if (s != null)
				info(t, s);
			else if (ancien)
				t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : apprend un sort Adepte ou Maître " + MagieJoueur.de(e) + " (au hasard)."));
			else
				t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : apprend le prochain sort Novice " + MagieJoueur.de(e) + "."));
		}
	}

	public static class PageLegendaireItem extends Item {
		public PageLegendaireItem() {
			super(new Item.Properties().group(tab).maxStackSize(1).rarity(Rarity.EPIC));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}

		@Override
		public ITextComponent getDisplayName(ItemStack st) {
			Sort s = sortDe(st);
			if (s != null)
				return new StringTextComponent("Page légendaire : " + s.nom);
			return super.getDisplayName(st);
		}

		@Override
		public void fillItemGroup(ItemGroup g, NonNullList<ItemStack> l) {
			if (!isInGroup(g))
				return;
			for (Sort s : Sort.TOUS)
				if (s.rang() == 3)
					l.add(parchemin(s));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand h) {
			ItemStack st = p.getHeldItem(h);
			Sort s = sortDe(st);
			if (w.isRemote || s == null)
				return ActionResult.resultSuccess(st);
			return lire((ServerPlayerEntity) p, s, st) ? ActionResult.resultConsume(st) : ActionResult.resultFail(st);
		}

		@Override
		public void addInformation(ItemStack st, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			Sort s = sortDe(st);
			if (s != null) {
				info(t, s);
				t.add(new StringTextComponent(TextFormatting.GOLD + "Il faut connaître 2 sorts Maître " + MagieJoueur.de(s.element) + "."));
			}
		}
	}

	public static class CristalItem extends Item {
		final Element e;

		public CristalItem(Element e) {
			super(new Item.Properties().group(tab).maxStackSize(64).rarity(Rarity.UNCOMMON));
			this.e = e;
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(MagieJoueur.couleur(e) + "Cristal de la magie " + MagieJoueur.de(e) + "."));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Sert au grimoire de l'élément et aux sorts Ultimes."));
		}
	}

	/** Le bloc invisible de lumière posé par le feu follet (Lueur). Il disparaît tout seul. */
	public static class LueurBlock extends Block {
		public LueurBlock() {
			super(AbstractBlock.Properties.create(Material.AIR).doesNotBlockMovement().noDrops().zeroHardnessAndResistance().setLightLevel(s -> 15)
					.notSolid());
		}

		@Override
		public BlockRenderType getRenderType(BlockState s) {
			return BlockRenderType.INVISIBLE;
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
			return VoxelShapes.empty();
		}

		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos p, Random r) {
			// une lueur oubliée (rechargement du monde) s'éteint
			if (!MagieMonde.estTemporaire(w, p))
				w.removeBlock(p, false);
		}

		@Override
		public boolean ticksRandomly(BlockState s) {
			return true;
		}
	}

	// ================================================================ où les trouver

	private static final Map<String, Element[]> COFFRES = new HashMap<>();
	static {
		Element[] tous = Element.values();
		for (String c : new String[]{"simple_dungeon", "abandoned_mineshaft", "stronghold_library", "stronghold_corridor", "pillager_outpost",
				"woodland_mansion", "ruined_portal", "nether_bridge", "bastion_treasure", "end_city_treasure", "desert_pyramid", "jungle_temple",
				"igloo_chest", "shipwreck_treasure", "buried_treasure", "underwater_ruin_big", "village/village_temple"})
			COFFRES.put("chests/" + c, tous);
		COFFRES.put("chests/desert_pyramid", new Element[]{Element.TERRE, Element.FEU, Element.AIR, Element.LUMIERE});
		COFFRES.put("chests/jungle_temple", new Element[]{Element.PLANTE, Element.TERRE, Element.EAU});
		COFFRES.put("chests/igloo_chest", new Element[]{Element.GLACE});
		COFFRES.put("chests/shipwreck_treasure", new Element[]{Element.EAU, Element.AIR, Element.FOUDRE});
		COFFRES.put("chests/buried_treasure", new Element[]{Element.EAU});
		COFFRES.put("chests/underwater_ruin_big", new Element[]{Element.EAU});
		COFFRES.put("chests/woodland_mansion", new Element[]{Element.OBSCUR, Element.PLANTE});
		COFFRES.put("chests/nether_bridge", new Element[]{Element.FEU, Element.OBSCUR});
		COFFRES.put("chests/bastion_treasure", new Element[]{Element.FEU, Element.OBSCUR});
		COFFRES.put("chests/ruined_portal", new Element[]{Element.FEU});
		COFFRES.put("chests/end_city_treasure", new Element[]{Element.LUMIERE, Element.AIR, Element.FOUDRE});
		COFFRES.put("chests/village/village_temple", new Element[]{Element.LUMIERE, Element.EAU, Element.PLANTE});
	}

	@SubscribeEvent
	public void coffres(LootTableLoadEvent event) {
		ResourceLocation n = event.getName();
		if (!"minecraft".equals(n.getNamespace()) || !COFFRES.containsKey(n.getPath()))
			return;
		Element[] els = COFFRES.get(n.getPath());
		boolean riche = els.length < 9 || n.getPath().contains("stronghold") || n.getPath().contains("end_city");
		LootPool.Builder b = LootPool.builder().name("lemope_magie").rolls(RandomValueRange.of(0, riche ? 2 : 1));
		for (Element e : els) {
			b.addEntry(ItemLootEntry.builder(item("parchemin_ancien_" + e.id)).weight(riche ? 4 : 2));
			b.addEntry(ItemLootEntry.builder(item("parchemin_" + e.id)).weight(3));
			b.addEntry(ItemLootEntry.builder(item(e.cristal)).weight(3));
			b.addEntry(ItemLootEntry.builder(item("grimoire_" + e.id)).weight(1));
		}
		b.addEntry(ItemLootEntry.builder(Items.AIR).weight(els.length * 6));
		event.getTable().addPool(b.build());
	}

	/** Les boss et dragons donnent la page légendaire de leur élément. */
	private static final Map<String, Sort> PAGES = new HashMap<>();
	/** Les peuples et élémentaires donnent parfois un parchemin ancien (et les élémentaires, leur cristal). */
	private static final Map<String, Element> PEUPLES = new HashMap<>();
	private static final Map<String, Element> ELEMENTAIRES = new HashMap<>();
	static {
		PAGES.put("dragon_eau", Sort.GRANDE_MAREE);
		PAGES.put("dragon_simoun", Sort.OURAGAN);
		PAGES.put("dragon_terre", Sort.TITAN);
		PAGES.put("dragon_lumiere", Sort.JUGEMENT);
		PAGES.put("dragon_fleur", Sort.EVEIL_FORET);
		PAGES.put("tarasque", Sort.ECLIPSE);
		PAGES.put("dragon_nuit", Sort.ECLIPSE);
		PAGES.put("dragon_long", Sort.OURAGAN);
		PAGES.put("phenix", Sort.COEUR_VOLCAN);
		PAGES.put("dragon_acier", Sort.TITAN);
		PAGES.put("dragon_sable", Sort.TITAN);
		PAGES.put("dragon_feu", Sort.COEUR_VOLCAN);
		PAGES.put("felin_onyx_roi", Sort.ECLIPSE);
		PAGES.put("felin_albatre_reine", Sort.JUGEMENT);
		PAGES.put("papillongeantboss", Sort.JUGEMENT);
		PAGES.put("dragon_jungle", Sort.EVEIL_FORET);
		PAGES.put("dragon_vouivre", Sort.EVEIL_FORET);
		PAGES.put("elfe_dame", Sort.EVEIL_FORET);
		PAGES.put("dragon_wyverne", Sort.COLERE_DIEU_DRAGON);
		PAGES.put("dragon_dore", Sort.COLERE_DIEU_DRAGON);
		PAGES.put("grandyeti", Sort.ERE_GLACIAIRE);
		PAGES.put("dragon_glace", Sort.ERE_GLACIAIRE);
		PAGES.put("reinetortueavecdress", Sort.GRANDE_MAREE);
		ELEMENTAIRES.put("elementaireeau", Element.EAU);
		ELEMENTAIRES.put("elementairedair", Element.AIR);
		ELEMENTAIRES.put("elementairedeterre", Element.TERRE);
		ELEMENTAIRES.put("elemetaireacier", Element.TERRE);
		ELEMENTAIRES.put("elementairedefeu", Element.FEU);
		ELEMENTAIRES.put("elementairedetenebre", Element.OBSCUR);
		ELEMENTAIRES.put("elementairedebois", Element.PLANTE);
		ELEMENTAIRES.put("elementairedetemps", Element.FOUDRE);
		ELEMENTAIRES.put("glacies", Element.GLACE);
	}

	private static Element peuple(String id) {
		if (id.startsWith("rat_") || id.startsWith("felin_onyx"))
			return Element.OBSCUR;
		if (id.startsWith("felin_albatre"))
			return Element.LUMIERE;
		if (id.startsWith("fennec_"))
			return Math.random() < 0.5 ? Element.AIR : Element.TERRE;
		if (id.startsWith("kobold_") || id.startsWith("porcin_") || id.startsWith("hure_"))
			return Element.GLACE;
		if (id.startsWith("elfe_"))
			return Element.PLANTE;
		if (id.startsWith("papillongeant"))
			return Element.LUMIERE;
		return null;
	}

	@SubscribeEvent
	public void butin(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !(event.getSource().getTrueSource() instanceof PlayerEntity))
			return;
		ResourceLocation rl = e.getType().getRegistryName();
		if (rl == null || !"lemopemodv2".equals(rl.getNamespace()))
			return;
		String id = rl.getPath();
		Random r = e.world.rand;
		List<ItemStack> gains = new ArrayList<>();
		Sort page = PAGES.get(id);
		if (page != null)
			gains.add(parchemin(page));
		Element el = ELEMENTAIRES.get(id);
		if (el != null) {
			if (r.nextInt(2) == 0)
				gains.add(new ItemStack(item(el.cristal)));
			if (r.nextInt(6) == 0)
				gains.add(new ItemStack(item("parchemin_ancien_" + el.id)));
		}
		Element pe = peuple(id);
		if (pe != null && r.nextInt(12) == 0)
			gains.add(new ItemStack(item("parchemin_ancien_" + pe.id)));
		if (pe != null && r.nextInt(20) == 0)
			gains.add(new ItemStack(item(pe.cristal)));
		for (ItemStack s : gains)
			event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), s));
	}

	/** Les cristaux se trouvent en minant, selon le lieu. Ceux de la roche (nuee, roche-mere, ombre, aube) : pas dans l'Overworld. */
	@SubscribeEvent
	public void minage(BlockEvent.BreakEvent event) {
		PlayerEntity p = event.getPlayer();
		if (p == null || p.abilities.isCreativeMode || !(event.getWorld() instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) event.getWorld();
		BlockPos pos = event.getPos();
		Block b = event.getState().getBlock();
		Biome.Category cat = w.getBiome(pos).getCategory();
		Random r = w.rand;
		boolean overworld = w.getDimensionKey() == World.OVERWORLD;
		boolean pierre = !overworld && (b == Blocks.STONE || b == Blocks.ANDESITE || b == Blocks.DIORITE || b == Blocks.GRANITE
				|| event.getState().isIn(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD));
		Element el = null;
		if ((b == Blocks.SAND || b == Blocks.GRAVEL || b == Blocks.CLAY || b == Blocks.PRISMARINE || b == Blocks.SEA_LANTERN)
				&& (cat == Biome.Category.OCEAN || cat == Biome.Category.RIVER || cat == Biome.Category.BEACH) && r.nextInt(35) == 0)
			el = Element.EAU;
		else if (pierre && pos.getY() >= 110 && r.nextInt(30) == 0)
			el = Element.AIR;
		else if ((pierre && pos.getY() < 20 && r.nextInt(150) == 0) || !overworld && (b == Blocks.DIAMOND_ORE || b == Blocks.EMERALD_ORE) && r.nextInt(4) == 0)
			el = Element.TERRE;
		else if ((b == Blocks.NETHERRACK || b == Blocks.MAGMA_BLOCK || b == Blocks.BASALT || b == Blocks.BLACKSTONE) && r.nextInt(70) == 0)
			el = Element.FEU;
		else if (pierre && w.getLight(pos) == 0 && !w.canSeeSky(pos.up()) && r.nextInt(400) == 0)
			el = Element.OBSCUR;
		else if (b == Blocks.GLOWSTONE && r.nextInt(6) == 0 || pierre && w.isDaytime() && w.canSeeSky(pos.up()) && pos.getY() > 90 && r.nextInt(35) == 0)
			el = Element.LUMIERE;
		else if ((event.getState().isIn(net.minecraft.tags.BlockTags.LEAVES) || b == Blocks.VINE || b == Blocks.MELON || b == Blocks.COCOA)
				&& cat == Biome.Category.JUNGLE && r.nextInt(60) == 0)
			el = Element.PLANTE;
		else if (w.isThundering() && w.canSeeSky(pos.up()) && r.nextInt(40) == 0)
			el = Element.FOUDRE;
		else if ((b == Blocks.ICE || b == Blocks.PACKED_ICE || b == Blocks.BLUE_ICE || event.getState().isIn(net.minecraft.tags.BlockTags.ICE)
				|| net.mcreator.lemopemod.deco.SolsBiomes.neige(event.getState())) && !MagieMonde.estTemporaire(w, pos)
				&& r.nextInt(25) == 0)
			el = Element.GLACE;
		if (el == null)
			return;
		Block.spawnAsEntity(w, pos, new ItemStack(item(el.cristal)));
		w.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 0.6F, 1.8F);
		w.spawnParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
	}

	/** La foudre naturelle laisse parfois un cristal d'orage là où elle tombe. */
	@SubscribeEvent
	public void foudre(EntityJoinWorldEvent event) {
		Entity e = event.getEntity();
		if (!(e instanceof LightningBoltEntity) || !(event.getWorld() instanceof ServerWorld) || e.getPersistentData().getBoolean("lemope_sort"))
			return;
		ServerWorld w = (ServerWorld) event.getWorld();
		if (w.rand.nextInt(3) != 0)
			return;
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		// pas tout de suite : le feu de l'éclair brûlerait le cristal
		MagieMonde.plusTard(60, () -> {
			ItemEntity it = new ItemEntity(w, x, y + 1.5, z, new ItemStack(item("cristal_orage")));
			it.setInvulnerable(true);
			w.addEntity(it);
			w.spawnParticle(ParticleTypes.END_ROD, x, y + 1.5, z, 20, 0.3, 0.5, 0.3, 0.05);
		});
	}

	public static List<Element> tous() {
		return Arrays.asList(Element.values());
	}
}
