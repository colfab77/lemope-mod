package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.BooleanProperty;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/** Une culture du mod : 4 stades, des qualites gardees par un TileEntity, recolte au clic droit quand elle est mure. */
public class PlanteBlock extends CropsBlock {
	/**
	 * Ne pas l'appeler AGE : CropsBlock a deja un AGE (0 a 7), et dans le .jar publie les sous-classes (PlanteHauteBlock)
	 * se retrouvaient a lire celui-la. Le jeu plantait des qu'on semait du mais, du haricot, du coton, du houblon ou de la vigne.
	 */
	public static final IntegerProperty STADE = BlockStateProperties.AGE_0_3;
	/** La plante pousse sur un tuteur (apres un croisement ou plantee sur un tuteur simple). */
	public static final BooleanProperty TUTEUR = BooleanProperty.create("tuteur");
	public final Espece espece;

	public PlanteBlock(Espece e) {
		super(Block.Properties.create(Material.PLANTS).doesNotBlockMovement().tickRandomly().hardnessAndResistance(0f, 0f).sound(SoundType.CROP)
				.setLightLevel(s -> s.get(STADE) == 3 ? e.lumiere : 0));
		this.espece = e;
		this.setDefaultState(this.stateContainer.getBaseState().with(STADE, 0).with(TUTEUR, false));
		setRegistryName("culture_" + e.id);
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
		builder.add(STADE, TUTEUR);
	}

	/** Toute terre labouree convient (celle de Minecraft et le terreau fertile). */
	@Override
	protected boolean isValidGround(BlockState state, IBlockReader w, BlockPos pos) {
		return state.getBlock() instanceof FarmlandBlock;
	}

	@Override
	public IntegerProperty getAgeProperty() {
		return STADE;
	}

	@Override
	public int getMaxAge() {
		return 3;
	}

	@Override
	protected IItemProvider getSeedsItem() {
		return espece.graine();
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new PlanteTE();
	}

	/** Le bloc qui porte les qualites : pour une grande plante, la moitie du bas. */
	public static BlockPos base(IBlockReader w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return s.getBlock() instanceof PlanteHauteBlock && PlanteHauteBlock.haut(s) ? p.down() : p;
	}

	/** La plante peut-elle passer au stade suivant ? (une grande plante a besoin de place au-dessus) */
	public boolean peutPousser(IBlockReader w, BlockPos pos, BlockState state) {
		return state.get(STADE) < 3;
	}

	public static Stats stats(IBlockReader w, BlockPos p) {
		p = base(w, p);
		TileEntity te = w.getTileEntity(p);
		return te instanceof PlanteTE ? ((PlanteTE) te).stats : Stats.SAUVAGE;
	}

	/** Pousse : plus vite sur une terre humide et avec une bonne vigueur ; les plantes rares poussent plus lentement. */
	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (!w.isAreaLoaded(pos, 1) || (espece.nocturne() ? w.isDaytime() : w.getLightSubtracted(pos, 0) < 9))
			return;
		int age = state.get(STADE);
		if (!peutPousser(w, pos, state) && !(espece == Espece.TOPINAMBOUR && age >= 3))
			return;
		BlockState sol = w.getBlockState(pos.down());
		boolean humide = sol.getBlock() instanceof FarmlandBlock && sol.get(FarmlandBlock.MOISTURE) > 0;
		// sur terre humide, du semis a la recolte : environ 15 min (vigueur 1) a 8 min (vigueur 10) ; hybride 19 min, rare 26 min
		float chance = (0.2f + 0.02f * stats(w, pos).vigueur) * (humide ? 1f : 0.55f) * (espece.palier == 1 ? 1f : espece.palier == 2 ? 0.8f : 0.6f);
		if (sol.getBlock() instanceof TerreauLaboureBlock)
			chance *= 1.5f; // le terreau fertile fait pousser plus vite
		if (espece.nocturne())
			chance *= 2f; // elle ne pousse que la moitie du temps
		if (espece == Espece.PANAIS) // le panais pousse lentement, mais aime le froid
			chance *= w.getBiome(pos).getTemperature(pos) < 0.35f ? 1.1f : 0.5f;
		if (espece == Espece.TOPINAMBOUR && age >= 3) {
			etaler(w, pos, r);
			return;
		}
		if (net.minecraftforge.common.ForgeHooks.onCropsGrowPre(w, pos, state, r.nextFloat() < chance)) {
			w.setBlockState(pos, state.with(STADE, age + 1), 2);
			net.minecraftforge.common.ForgeHooks.onCropsGrowPost(w, pos, state);
		}
	}

	/** Le topinambour mur qu'on ne recolte pas se repand tout seul sur la terre labouree voisine. */
	private void etaler(ServerWorld w, BlockPos pos, Random r) {
		if (r.nextInt(6) != 0)
			return;
		BlockPos c = pos.add(r.nextInt(3) - 1, 0, r.nextInt(3) - 1);
		if (c.equals(pos) || !w.isAirBlock(c) || !(w.getBlockState(c.down()).getBlock() instanceof FarmlandBlock))
			return;
		w.setBlockState(c, getDefaultState(), 3);
	}

	/** Poudre d'os : un stade a la fois, sans perdre le tuteur. */
	@Override
	public void grow(World w, BlockPos pos, BlockState state) {
		if (!peutPousser(w, pos, state))
			return;
		int age = Math.min(3, state.get(STADE) + (espece.palier == 3 ? (w.rand.nextInt(2)) : 1));
		w.setBlockState(pos, state.with(STADE, age), 2);
	}

	@Override
	public ItemStack getItem(IBlockReader w, BlockPos pos, BlockState state) {
		return new ItemStack(espece.graine());
	}

	/** Clic droit sur une plante mure : on cueille la recolte et elle repart du premier stade. */
	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
		if (state.get(STADE) < 3 || joueur.getHeldItem(main).getItem() == Items.BONE_MEAL
				|| joueur.getHeldItem(main).getItem() instanceof PollenItem)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			for (ItemStack it : recolte(stats(w, pos), w.rand, false))
				spawnAsEntity(w, pos, it);
			w.setBlockState(pos, state.with(STADE, 0), 2);
			w.playSound(null, pos, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1.2f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** Ce que donne la plante mure. avecGraines : quand on la casse (on recupere aussi la graine, avec ses qualites). */
	public List<ItemStack> recolte(Stats st, Random r, boolean avecGraines) {
		List<ItemStack> l = new ArrayList<>();
		int n = espece.recolteMin + r.nextInt(espece.recolteMax - espece.recolteMin + 1);
		for (int i = 0; i < st.recolte - 1; i++)
			if (r.nextFloat() < 0.3f)
				n++;
		if (espece.produit() != null)
			l.add(new ItemStack(espece.produit(), n));
		if (espece == Espece.CHEVREFEUILLE)
			l.add(Recettes.pile("feuille_chevrefeille", 1 + r.nextInt(3)));
		if (!avecGraines && r.nextFloat() < 0.2f) // parfois une graine en plus quand on cueille
			l.add(st.sur(new ItemStack(espece.graine())));
		if (avecGraines) {
			l.add(st.sur(new ItemStack(espece.graine())));
			if (r.nextFloat() < 0.25f + st.recolte * 0.04f)
				l.add(st.sur(new ItemStack(espece.graine())));
		}
		return l;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		TileEntity te = builder.get(LootParameters.BLOCK_ENTITY);
		Stats st = te instanceof PlanteTE ? ((PlanteTE) te).stats : Stats.SAUVAGE;
		List<ItemStack> l;
		if (state.get(STADE) >= 3)
			l = recolte(st, builder.getWorld().rand, true);
		else {
			l = new ArrayList<>();
			l.add(st.sur(new ItemStack(espece.graine())));
		}
		if (state.get(TUTEUR) && Agriculture.tuteurItem != null)
			l.add(new ItemStack(Agriculture.tuteurItem));
		return l;
	}
}
