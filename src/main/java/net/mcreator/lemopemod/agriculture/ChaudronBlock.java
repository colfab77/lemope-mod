package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Chaudron d'herboriste : sur un feu, rempli d'eau (seau), on y jette jusqu'a 3 ingredients (clic droit).
 * Si c'est une recette, la potion est prete : 3 doses a recuperer avec des fioles vides. Accroupi main vide : on le vide.
 */
public class ChaudronBlock extends Block {
	/** 0 vide, 1 eau, 2 potion prete */
	public static final IntegerProperty CONTENU = IntegerProperty.create("contenu", 0, 2);
	private static final VoxelShape FORME = Block.makeCuboidShape(1, 0, 1, 15, 14, 15);

	public ChaudronBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f).sound(SoundType.METAL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(CONTENU, 0));
		setRegistryName("chaudron_herboriste");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(CONTENU);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new TE();
	}

	private static void dire(PlayerEntity j, String t) {
		j.sendStatusMessage(new StringTextComponent(t), true);
	}

	private static String nom(String id) {
		net.minecraft.item.Item it = Recettes.item(id);
		if (it == null)
			it = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(id));
		return it == null ? id : new ItemStack(it).getDisplayName().getString();
	}

	/** Clic droit main vide : explique le chaudron dans le tchat (etape en cours + recettes connues). */
	private static void expliquer(PlayerEntity j, TE te, int c, boolean chaud) {
		List<String> l = new ArrayList<>();
		l.add(TextFormatting.GOLD + "Chaudron d'herboriste" + TextFormatting.GRAY + " : il fait des potions de plantes (3 doses).");
		l.add(TextFormatting.GRAY + "1. Un feu ou un feu de camp dessous " + (chaud ? TextFormatting.GREEN + "(ok)" : TextFormatting.RED + "(pas de feu)"));
		l.add(TextFormatting.GRAY + "2. Un seau d'eau dedans " + (c >= 1 ? TextFormatting.GREEN + "(ok)" : TextFormatting.RED + "(vide)"));
		l.add(TextFormatting.GRAY + "3. Les 3 ingrédients d'une recette, un par un (clic droit) "
				+ (c == 1 ? TextFormatting.YELLOW + "(" + te.ingredients.size() + "/3)" : ""));
		l.add(TextFormatting.GRAY + "4. Récupère la potion avec des fioles vides "
				+ (c == 2 ? TextFormatting.LIGHT_PURPLE + "(prête : " + nom(te.resultat) + ", " + te.doses + " doses)" : ""));
		l.add(TextFormatting.DARK_GRAY + "Accroupi main vide : vider. Les essences viennent de l'alambic.");
		l.add(TextFormatting.GOLD + "Recettes :");
		for (String[] r : Recettes.CHAUDRON)
			l.add(TextFormatting.AQUA + " " + nom(r[0]) + TextFormatting.GRAY + " = " + nom(r[1]) + " + " + nom(r[2]) + " + " + nom(r[3]));
		for (String s : l)
			j.sendMessage(new StringTextComponent(s), j.getUniqueID());
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TE))
			return ActionResultType.PASS;
		TE te = (TE) t;
		ItemStack tenu = j.getHeldItem(main);
		int c = state.get(CONTENU);
		boolean aide = tenu.isEmpty() && !j.isSneaking();
		if (aide && main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		boolean creatif = j.abilities.isCreativeMode;
		// main vide : a quoi sert le chaudron, ou il en est, et ses recettes
		if (aide) {
			expliquer(j, te, c, Recettes.chaud(w, pos));
			return ActionResultType.SUCCESS;
		}
		// vider
		if (tenu.isEmpty() && j.isSneaking()) {
			te.vider();
			w.setBlockState(pos, state.with(CONTENU, 0), 3);
			w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.6f, 0.8f);
			return ActionResultType.SUCCESS;
		}
		// remplir d'eau
		if (tenu.getItem() == Items.WATER_BUCKET && c == 0) {
			if (!creatif)
				j.setHeldItem(main, new ItemStack(Items.BUCKET));
			w.setBlockState(pos, state.with(CONTENU, 1), 3);
			w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1f, 1f);
			return ActionResultType.SUCCESS;
		}
		// recuperer une dose
		if (Recettes.fiole(tenu)) {
			if (c == 2 && te.doses > 0) {
				ItemStack p = Recettes.pile(te.resultat, 1);
				if (!creatif)
					tenu.shrink(1);
				if (!j.inventory.addItemStackToInventory(p))
					j.dropItem(p, false);
				te.doses--;
				if (te.doses <= 0) {
					te.vider();
					w.setBlockState(pos, state.with(CONTENU, 0), 3);
				}
				te.markDirty();
				w.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1f, 1f);
			} else
				dire(j, TextFormatting.GRAY + "La potion n'est pas prête.");
			return ActionResultType.SUCCESS;
		}
		// ajouter un ingredient
		if (!tenu.isEmpty() && Recettes.ingredientChaudron(tenu.getItem())) {
			if (c != 1) {
				dire(j, TextFormatting.YELLOW + (c == 0 ? "Remplis d'abord le chaudron avec un seau d'eau." : "Une potion est déjà prête."));
				return ActionResultType.SUCCESS;
			}
			if (!Recettes.chaud(w, pos)) {
				dire(j, TextFormatting.YELLOW + "Allume un feu (ou un feu de camp) sous le chaudron.");
				return ActionResultType.SUCCESS;
			}
			if (te.ingredients.size() >= 3) {
				dire(j, TextFormatting.RED + "Ces ingrédients ne donnent rien... Accroupi, main vide, pour vider.");
				return ActionResultType.SUCCESS;
			}
			te.ingredients.add(Recettes.id(tenu.getItem()));
			if (!creatif)
				tenu.shrink(1);
			String r = Recettes.potion(te.ingredients);
			((ServerWorld) w).spawnParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.02);
			w.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.BLOCKS, 0.5f, 1.2f);
			if (r != null) {
				te.resultat = r;
				te.doses = 3;
				w.setBlockState(pos, state.with(CONTENU, 2), 3);
				((ServerWorld) w).spawnParticle(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 20, 0.3, 0.2, 0.3, 0.05);
				dire(j, TextFormatting.LIGHT_PURPLE + "La potion est prête : 3 doses (fioles vides).");
			} else
				dire(j, TextFormatting.GRAY + "Le chaudron bouillonne... (" + te.ingredients.size() + "/3 ingrédients)");
			te.markDirty();
			return ActionResultType.SUCCESS;
		}
		return ActionResultType.PASS;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}

	public static class TE extends TileEntity {
		public List<String> ingredients = new ArrayList<>();
		public String resultat = "";
		public int doses;

		public TE() {
			super(Potager.chaudronTE);
		}

		void vider() {
			ingredients.clear();
			resultat = "";
			doses = 0;
			markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			ingredients.clear();
			ListNBT l = n.getList("ingredients", 8);
			for (int i = 0; i < l.size(); i++)
				ingredients.add(l.getString(i));
			resultat = n.getString("resultat");
			doses = n.getInt("doses");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			ListNBT l = new ListNBT();
			for (String s : ingredients)
				l.add(StringNBT.valueOf(s));
			n.put("ingredients", l);
			n.putString("resultat", resultat);
			n.putInt("doses", doses);
			return n;
		}
	}
}
