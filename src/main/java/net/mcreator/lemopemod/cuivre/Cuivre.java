package net.mcreator.lemopemod.cuivre;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.loot.LootContext;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.HoeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.MineraisItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Collections;

/**
 * Le cuivre et le bronze (12 decembre 2026) :
 * - bronze (3 cuivre + 1 etain) : outils et armure entre la pierre et le fer ;
 * - cuivre taille qui verdit avec le temps (cire d'abeille pour le garder, hache pour le gratter) ;
 * - lanterne, veilleuse (aucun monstre n'apparait autour, faible lumiere pour les caves), cloche (fait briller les monstres proches), paratonnerre (attire la foudre, donne un signal de redstone),
 * gouttiere fine (remplit chaudrons et cuves sous la pluie). La plaque de cuisson a ete retiree (retour du 16 decembre).
 * Textures, modeles et recettes : python3 outils/cuivre/fabriquer.py
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Cuivre extends Lemopemodv2ModElements.ModElement {
	public static final Block[] tailles = new Block[4];
	public static Block blocBronze, lanterne, veilleuse, cloche, paratonnerre, gouttiere;
	public static TileEntityType<ParatonnerreBlock.TE> paratonnerreTE;

	public Cuivre(Lemopemodv2ModElements instance) {
		super(instance, 9760);
		MinecraftForge.EVENT_BUS.register(this);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
	}

	private static Item.Properties p() {
		return new Item.Properties().group(MineraisItemGroup.tab);
	}

	private static Block.Properties metal(float durete) {
		return Block.Properties.create(Material.IRON).hardnessAndResistance(durete, 6f).sound(SoundType.METAL).harvestTool(ToolType.PICKAXE)
				.harvestLevel(1).setRequiresTool();
	}

	@Override
	public void initElements() {
		String[] noms = {"cuivre_taille", "cuivre_taille_terni", "cuivre_taille_oxyde", "cuivre_taille_vert"};
		for (int i = 0; i < 4; i++) {
			int k = i;
			elements.blocks.add(() -> tailles[k] = new CuivreTailleBlock(k, metal(3f)).setRegistryName(noms[k]));
			elements.items.add(() -> new InfoItem(tailles[k], p(), k < 3 ? "Verdit avec le temps, plus vite sous la pluie." : "Tout vert : il ne change plus.",
					"Cire d'abeille : garde sa couleur. Hache : gratte la cire ou le vert.").setRegistryName(noms[k]));
		}
		// bronze
		elements.items.add(() -> new Item(p()).setRegistryName("lingot_bronze"));
		elements.items.add(() -> new Item(p()).setRegistryName("pepite_bronze"));
		elements.blocks.add(() -> blocBronze = new Simple(metal(4f), null).setRegistryName("bloc_bronze"));
		elements.items.add(() -> new BlockItem(blocBronze, p()).setRegistryName("bloc_bronze"));
		elements.items.add(() -> new SwordItem(BRONZE, 3, -2.4f, p()).setRegistryName("epee_bronze"));
		elements.items.add(() -> new PickaxeItem(BRONZE, 1, -2.8f, p()).setRegistryName("pioche_bronze"));
		elements.items.add(() -> new AxeItem(BRONZE, 6.5f, -3.1f, p()).setRegistryName("hache_bronze"));
		elements.items.add(() -> new ShovelItem(BRONZE, 1.5f, -3f, p()).setRegistryName("pelle_bronze"));
		elements.items.add(() -> new HoeItem(BRONZE, -2, -1.5f, p()).setRegistryName("houe_bronze"));
		elements.items.add(() -> new Piece(EquipmentSlotType.HEAD).setRegistryName("casque_bronze"));
		elements.items.add(() -> new Piece(EquipmentSlotType.CHEST).setRegistryName("plastron_bronze"));
		elements.items.add(() -> new Piece(EquipmentSlotType.LEGS).setRegistryName("jambieres_bronze"));
		elements.items.add(() -> new Piece(EquipmentSlotType.FEET).setRegistryName("bottes_bronze"));
		// objets en cuivre
		elements.blocks.add(() -> lanterne = new Lanterne().setRegistryName("lanterne_cuivre"));
		elements.items.add(() -> new InfoItem(lanterne, p(), "Éclaire fort. Se pose ou se suspend.", null).setRegistryName("lanterne_cuivre"));
		elements.blocks.add(() -> veilleuse = new VeilleuseBlock().setRegistryName("veilleuse_cuivre"));
		elements.items.add(() -> new InfoItem(veilleuse, p(), "Aucun monstre n'apparaît à " + VeilleuseBlock.RAYON + " blocs.",
				"Faible lumière : parfaite pour les champignons et le fromage.").setRegistryName("veilleuse_cuivre"));
		elements.blocks.add(() -> cloche = new ClocheBlock().setRegistryName("cloche_cuivre"));
		elements.items.add(() -> new InfoItem(cloche, p(), "Clic droit ou signal de redstone : sonne l'alerte.",
				"Les monstres à 32 blocs brillent 15 secondes.").setRegistryName("cloche_cuivre"));
		elements.blocks.add(() -> paratonnerre = new ParatonnerreBlock().setRegistryName("paratonnerre"));
		elements.items.add(() -> new InfoItem(paratonnerre, p(), "Attire la foudre à 48 blocs : ta base ne brûle plus.",
				"Frappé : signal de redstone et cuivre proche nettoyé.").setRegistryName("paratonnerre"));
		elements.blocks.add(() -> gouttiere = new GouttiereBlock().setRegistryName("gouttiere_cuivre"));
		elements.items.add(() -> new InfoItem(gouttiere, p(), "Pose-la au-dessus d'un chaudron ou d'une cuve.",
				"Sous la pluie, elle les remplit d'eau.").setRegistryName("gouttiere_cuivre"));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (Block b : new Block[]{lanterne, veilleuse, cloche, paratonnerre, gouttiere})
			RenderTypeLookup.setRenderLayer(b, RenderType.getCutout());
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			paratonnerreTE = TileEntityType.Builder.create(ParatonnerreBlock.TE::new, paratonnerre).build(null);
			paratonnerreTE.setRegistryName("paratonnerre");
			event.getRegistry().register(paratonnerreTE);
		}
	}

	// ------------------------------------------------------------------ foudre

	/** La foudre (sauf celle des sorts) tombe sur le paratonnerre le plus proche, a 48 blocs. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void foudre(EntityJoinWorldEvent event) {
		Entity e = event.getEntity();
		if (!(e instanceof LightningBoltEntity) || !(event.getWorld() instanceof ServerWorld) || e.getPersistentData().getBoolean("lemope_sort")
				|| e.getPersistentData().getBoolean("lemope_paratonnerre"))
			return;
		ServerWorld w = (ServerWorld) event.getWorld();
		BlockPos proche = null;
		double mieux = 48 * 48;
		for (TileEntity t : w.loadedTileEntityList) {
			if (!(t instanceof ParatonnerreBlock.TE) || t.isRemoved())
				continue;
			BlockPos p = t.getPos();
			double dx = p.getX() + 0.5 - e.getPosX(), dz = p.getZ() + 0.5 - e.getPosZ();
			double d = dx * dx + dz * dz;
			if (d < mieux) {
				mieux = d;
				proche = p;
			}
		}
		if (proche == null)
			return;
		event.setCanceled(true);
		LightningBoltEntity b = EntityType.LIGHTNING_BOLT.create(w);
		if (b == null)
			return;
		b.getPersistentData().putBoolean("lemope_paratonnerre", true);
		b.setPosition(proche.getX() + 0.5, proche.getY() + 1, proche.getZ() + 0.5);
		w.addEntity(b);
		BlockState s = w.getBlockState(proche);
		if (s.getBlock() instanceof ParatonnerreBlock)
			((ParatonnerreBlock) s.getBlock()).frappe(w, proche, s);
	}

	// ------------------------------------------------------------------ bronze

	/** Entre la pierre et le fer : extrait le fer mais pas le diamant, plus solide que la pierre, facile a enchanter. */
	public static final IItemTier BRONZE = new IItemTier() {
		@Override
		public int getMaxUses() {
			return 240;
		}

		@Override
		public float getEfficiency() {
			return 5f;
		}

		@Override
		public float getAttackDamage() {
			return 1.5f;
		}

		@Override
		public int getHarvestLevel() {
			return 1;
		}

		@Override
		public int getEnchantability() {
			return 16;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(item("lingot_bronze"));
		}
	};

	public static final IArmorMaterial ARMURE = new IArmorMaterial() {
		@Override
		public int getDurability(EquipmentSlotType slot) {
			return new int[]{13, 15, 16, 11}[slot.getIndex()] * 14;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType slot) {
			return new int[]{1, 4, 5, 2}[slot.getIndex()];
		}

		@Override
		public int getEnchantability() {
			return 14;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_IRON;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(item("lingot_bronze"));
		}

		@OnlyIn(Dist.CLIENT)
		@Override
		public String getName() {
			return "lemopemodv2:bronze";
		}

		@Override
		public float getToughness() {
			return 0f;
		}

		@Override
		public float getKnockbackResistance() {
			return 0f;
		}
	};

	/** L'armure d'aventurier antique. Ses coeurs en plus sont dans equilibre/Armures. Modele, texture et icones : outils/bronze/fabriquer.py. */
	public static class Piece extends ArmorItem {
		Piece(EquipmentSlotType place) {
			super(ARMURE, place, p());
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
			return (A) net.mcreator.lemopemod.cuivre.client.BronzeModele.pour(place);
		}

		@Override
		public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
			return "lemopemodv2:textures/entities/armure_bronze.png";
		}
	}

	static Item item(String id) {
		Item i = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
		return i == null ? net.minecraft.item.Items.AIR : i;
	}

	// ------------------------------------------------------------------ petits blocs

	/** Bloc simple qui se rend lui-meme quand on le casse (forme facultative). */
	public static class Simple extends Block {
		private final VoxelShape forme;

		public Simple(Block.Properties p, @Nullable VoxelShape forme) {
			super(p);
			this.forme = forme;
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext c) {
			return forme != null ? forme : super.getShape(s, w, pos, c);
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return Collections.singletonList(new ItemStack(this));
		}
	}

	public static class Lanterne extends LanternBlock {
		public Lanterne() {
			super(Block.Properties.create(Material.IRON).hardnessAndResistance(3.5f).sound(SoundType.LANTERN).setLightLevel(s -> 15).notSolid());
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return Collections.singletonList(new ItemStack(this));
		}
	}

	/** Objet de bloc avec une ou deux lignes d'aide. */
	public static class InfoItem extends BlockItem {
		private final String l1, l2;

		public InfoItem(Block b, Item.Properties p, String l1, @Nullable String l2) {
			super(b, p);
			this.l1 = l1;
			this.l2 = l2;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GRAY + l1));
			if (l2 != null)
				t.add(new StringTextComponent(TextFormatting.GRAY + l2));
		}
	}
}
