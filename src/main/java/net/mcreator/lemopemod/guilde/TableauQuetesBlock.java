package net.mcreator.lemopemod.guilde;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.Mirror;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.pathfinding.PathType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.PushReaction;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.quete.QuetesServeur;

/**
 * Le panneau de guilde (tableau des quetes) : un meuble de 2 blocs de large sur 2 de haut, en quatre morceaux.
 * Clic droit n'importe ou dessus pour voir les affiches (rang F a SS+) et en prendre une. Modele : outils/guilde/panneau.py.
 */
public class TableauQuetesBlock extends Block {
	public static final net.minecraft.state.DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	/** Quel morceau, vu de face. Les deux a faux : le morceau de base, en bas a gauche, le seul qui rend l'objet. */
	public static final BooleanProperty DROITE = BooleanProperty.create("droite"), HAUT = BooleanProperty.create("haut");
	/** Formes par direction (nord, est, sud, ouest), puis par morceau (droite = 1, haut = 2). */
	private static final VoxelShape[][] FORMES = new VoxelShape[4][4];
	static {
		for (int m = 0; m < 4; m++) {
			// vu de face, la gauche est du cote des x hauts quand le panneau regarde le nord
			boolean droite = (m & 1) == 1, haut = (m & 2) == 2;
			double[][] boites = haut
					? new double[][]{{0, 0, 11, 16, 9, 16}, {droite ? 6 : 0, 9, 8, droite ? 16 : 10, 12, 16}, {droite ? 11 : 0, 12, 8, droite ? 16 : 5, 15.5, 16},
							{0, 7.5, 8, 16, 9, 16}}
					: new double[][]{{droite ? 0.5 : 11.5, 0, 11, droite ? 4.5 : 15.5, 5.5, 16}, {0, 5.5, 9, 16, 6.5, 16}, {0, 6.5, 12, 16, 16, 16}};
			for (int d = 0; d < 4; d++) {
				VoxelShape f = VoxelShapes.empty();
				for (double[] b : boites)
					f = VoxelShapes.or(f, tourner(b, d));
				FORMES[d][m] = f;
			}
		}
	}

	/** Une boite dessinee pour le nord, tournee de d quarts de tour (nord, est, sud, ouest). */
	private static VoxelShape tourner(double[] b, int d) {
		double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
		for (int i = 0; i < d; i++) {
			double nx0 = 16 - z1, nx1 = 16 - z0;
			z0 = x0;
			z1 = x1;
			x0 = nx0;
			x1 = nx1;
		}
		return Block.makeCuboidShape(x0, b[1], z0, x1, b[4], z1);
	}

	public TableauQuetesBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2F, 1200F).sound(SoundType.WOOD).notSolid()
				.setLightLevel(s -> s.get(HAUT) ? 12 : 0)); // les deux lanternes
		setRegistryName("tableau_quetes");
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(DROITE, false).with(HAUT, false));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, DROITE, HAUT);
	}

	// ------------------------------------------------------------ les quatre morceaux

	/** La direction de la droite, pour quelqu'un qui regarde le panneau de face. */
	private static Direction versDroite(Direction face) {
		return face.getOpposite().rotateY();
	}

	/** Le morceau de base (en bas a gauche) du panneau dont fait partie ce morceau. */
	private static BlockPos base(BlockState s, BlockPos p) {
		return p.offset(versDroite(s.get(FACING)), s.get(DROITE) ? -1 : 0).down(s.get(HAUT) ? 1 : 0);
	}

	private static BlockPos place(BlockPos base, Direction face, int morceau) {
		return base.offset(versDroite(face), morceau & 1).up(morceau >> 1);
	}

	private BlockState etat(Direction face, int morceau) {
		return getDefaultState().with(FACING, face).with(DROITE, (morceau & 1) == 1).with(HAUT, (morceau & 2) == 2);
	}

	/** Pose un panneau entier. `drapeaux` : comme pour World.setBlockState. */
	public void poser(IWorld w, BlockPos base, Direction face, int drapeaux) {
		for (int m = 0; m < 4; m++)
			w.setBlockState(place(base, face, m), etat(face, m), drapeaux);
	}

	private static boolean libre(BlockItemUseContext ctx, BlockPos base, Direction face) {
		if (base.getY() < 0 || base.getY() + 1 >= ctx.getWorld().getHeight())
			return false;
		for (int m = 0; m < 4; m++)
			if (!ctx.getWorld().getBlockState(place(base, face, m)).isReplaceable(ctx))
				return false;
		return true;
	}

	/** Le panneau s'etend vers la droite du bloc vise, ou vers la gauche si la place manque. Sinon, il ne se pose pas. */
	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		Direction d = ctx.getFace().getAxis().isHorizontal() ? ctx.getFace() : ctx.getPlacementHorizontalFacing().getOpposite();
		if (libre(ctx, ctx.getPos(), d))
			return etat(d, 0);
		return libre(ctx, ctx.getPos().offset(versDroite(d), -1), d) ? etat(d, 1) : null;
	}

	@Override
	public void onBlockPlacedBy(World w, BlockPos pos, BlockState s, LivingEntity qui, ItemStack objet) {
		if (!w.isRemote())
			poser(w, base(s, pos), s.get(FACING), 3);
	}

	/** Un morceau dont le voisin a disparu disparait aussi. */
	@Override
	public BlockState updatePostPlacement(BlockState s, Direction dir, BlockState voisin, IWorld w, BlockPos pos, BlockPos q) {
		Direction droite = versDroite(s.get(FACING));
		boolean cote = dir == (s.get(DROITE) ? droite.getOpposite() : droite), dessus = dir == (s.get(HAUT) ? Direction.DOWN : Direction.UP);
		if (cote && voisin != s.with(DROITE, !s.get(DROITE)) || dessus && voisin != s.with(HAUT, !s.get(HAUT)))
			return Blocks.AIR.getDefaultState();
		return super.updatePostPlacement(s, dir, voisin, w, pos, q);
	}

	/** En creatif, casser un autre morceau que la base ne doit pas faire tomber l'objet. */
	@Override
	public void onBlockHarvested(World w, BlockPos pos, BlockState s, PlayerEntity p) {
		if (!w.isRemote() && p.isCreative() && (s.get(DROITE) || s.get(HAUT))) {
			BlockPos b = base(s, pos);
			BlockState bas = w.getBlockState(b);
			if (bas == etat(s.get(FACING), 0)) {
				w.setBlockState(b, Blocks.AIR.getDefaultState(), 35);
				w.playEvent(p, 2001, b, Block.getStateId(bas));
			}
		}
		super.onBlockHarvested(w, pos, s, p);
	}

	@Override
	public PushReaction getPushReaction(BlockState s) {
		return PushReaction.BLOCK;
	}

	@Override
	public boolean allowsMovement(BlockState s, IBlockReader w, BlockPos pos, PathType type) {
		return false;
	}

	@Override
	public BlockState rotate(BlockState s, Rotation r) {
		return s.with(FACING, r.rotate(s.get(FACING)));
	}

	/** Dans un miroir, la gauche devient la droite. */
	@Override
	public BlockState mirror(BlockState s, Mirror m) {
		return m == Mirror.NONE ? s : s.with(FACING, m.mirror(s.get(FACING))).with(DROITE, !s.get(DROITE));
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORMES[(s.get(FACING).getHorizontalIndex() + 2) % 4][(s.get(DROITE) ? 1 : 0) + (s.get(HAUT) ? 2 : 0)];
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity p, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote() && p instanceof ServerPlayerEntity)
			QuetesServeur.envoyerTableau((ServerPlayerEntity) p);
		return ActionResultType.func_233537_a_(w.isRemote());
	}

	/** Le joueur est-il devant un tableau des quetes ? */
	public static boolean procheDe(PlayerEntity p) {
		BlockPos c = p.getPosition();
		for (BlockPos q : BlockPos.getAllInBoxMutable(c.add(-6, -3, -6), c.add(6, 4, 6)))
			if (p.world.getBlockState(q).getBlock() instanceof TableauQuetesBlock)
				return true;
		return false;
	}
}
