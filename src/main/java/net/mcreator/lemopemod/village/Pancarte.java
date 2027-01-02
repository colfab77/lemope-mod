package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.HotelDeVilleBlock;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

/**
 * La pancarte devant chaque batiment fini : son nom, et qui y habite ou y travaille. La cite la pose et la tient a jour toute seule.
 * Un clic dessus, ou accroupi et mains vides sur n'importe quel bloc du batiment, ouvre sa fiche dans le menu du royaume (client/RoyaumeScreen).
 */
public class Pancarte extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape NS = Block.makeCuboidShape(0, 0, 6, 16, 16, 10), EO = Block.makeCuboidShape(6, 0, 0, 10, 16, 16);
	/** Noms ecrits au plus. */
	private static final int NOMS = 4;

	public Pancarte() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(1F).sound(SoundType.WOOD).doesNotBlockMovement().notSolid().noDrops());
		setRegistryName("pancarte_cite");
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return s.get(FACING).getAxis() == Direction.Axis.Z ? NS : EO;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return VoxelShapes.empty();
	}

	@Override
	public boolean hasTileEntity(BlockState s) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState s, IBlockReader w) {
		return new TE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && main == Hand.MAIN_HAND && j instanceof ServerPlayerEntity) {
			Territoires.Cite c = Territoires.citeA(w, pos);
			if (c != null)
				for (Chantier ch : c.chantiers)
					if (pos.equals(ch.pancarte))
						ouvrir((ServerPlayerEntity) j, c, ch);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** Cassee par le joueur : elle ne revient que s'il repare le batiment. */
	@Override
	public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean bouge) {
		if (!w.isRemote && nouveau.getBlock() != this) {
			Territoires.Cite c = Territoires.citeA(w, pos);
			if (c != null)
				for (Chantier ch : c.chantiers)
					if (pos.equals(ch.pancarte)) {
						ch.pancarte = null;
						ch.sansPancarte = true;
						Territoires.garder(w.getServer());
					}
		}
		super.onReplaced(s, w, pos, nouveau, bouge);
	}

	// ---------------------------------------------------------------- poser et ecrire

	/** Pose les pancartes qui manquent et met leur texte a jour. */
	static void seconde(ServerWorld w, Territoires.Cite c) {
		for (Chantier ch : c.chantiers) {
			if (!ch.fini || ch.sansPancarte || !Terrain.charge(w, ch))
				continue;
			if (ch.pancarte == null) {
				BlockPos p = place(w, c, ch);
				if (p == null)
					continue;
				w.setBlockState(p, VillageModule.pancarte.getDefaultState().with(FACING, ch.rotation().rotate(Direction.NORTH)), 3);
				ch.pancarte = p;
				Territoires.garder(w.getServer());
			}
			if (!w.isBlockLoaded(ch.pancarte))
				continue;
			TileEntity t = w.getTileEntity(ch.pancarte);
			if (t instanceof TE)
				((TE) t).ecrire(ch.bat == Batiment.MAISON_A || ch.bat == Batiment.MAISON_B ? "Maison" : ch.titre(), texte(c, ch), ch.bat.id);
			else
				ch.pancarte = null; // disparue sans qu'on l'ait cassee : on la remet
		}
	}

	/** L'enleve pendant un chantier, ou quand le batiment est retire. */
	static void retirer(ServerWorld w, Chantier ch) {
		BlockPos p = ch.pancarte;
		ch.pancarte = null;
		if (p != null && w.getBlockState(p).getBlock() instanceof Pancarte)
			w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
	}

	/** Une place libre a cote de l'entree, jamais devant la porte. */
	private static BlockPos place(ServerWorld w, Territoires.Cite c, Chantier ch) {
		Direction f = ch.rotation().rotate(Direction.NORTH);
		for (int z : new int[]{0, -1, 1})
			for (int d : new int[]{2, -2, 3, -3, 4, -4, 5, -5}) {
				int x = ch.tx() / 2 + d;
				if (x < 0 || x >= ch.tx())
					continue;
				BlockPos sol = ch.terrain(x, z);
				if (z < 0 && pris(c, sol))
					continue;
				for (int h = 1; h <= 3; h++) {
					BlockPos p = sol.up(h);
					if (libre(w, p) && libre(w, p.up()) && libre(w, p.offset(f)) && w.getBlockState(p.down()).isSolidSide(w, p.down(), Direction.UP))
						return p;
				}
			}
		return null;
	}

	/** Hors du terrain : un autre batiment ou une route est-il la ? */
	private static boolean pris(Territoires.Cite c, BlockPos p) {
		for (Chantier o : c.chantiers)
			if (o.couvre(p.getX(), p.getZ()))
				return true;
		for (Route r : c.registre.routes)
			for (int[] k : r.cases())
				if (k[0] == p.getX() && k[1] == p.getZ())
					return true;
		return false;
	}

	private static boolean libre(ServerWorld w, BlockPos p) {
		return w.isAirBlock(p);
	}

	/** Ceux qui dorment ici (maisons et hotel de ville) ou qui y travaillent. */
	private static List<Habitant> gens(Territoires.Cite c, Chantier ch) {
		List<Habitant> l = new ArrayList<>();
		for (Habitant h : c.habitants)
			if (Metier.de(ch.bat) == null ? h.maison == ch.id : h.poste == ch.id)
				l.add(h);
		return l;
	}

	private static List<String> texte(Territoires.Cite c, Chantier ch) {
		List<Habitant> l = gens(c, ch);
		List<String> t = new ArrayList<>();
		if (ch.bat == Batiment.HOTEL_DE_VILLE)
			t.add(c.nom());
		for (int i = 0; i < l.size() && t.size() < NOMS; i++)
			t.add(t.size() == NOMS - 1 && l.size() - i > 1 ? "et " + (l.size() - i) + " autres" : l.get(i).nom);
		if (l.isEmpty() && Metier.de(ch.bat) != null)
			t.add("Personne au travail");
		else if (l.isEmpty() && (ch.bat == Batiment.MAISON_A || ch.bat == Batiment.MAISON_B))
			t.add("Maison libre");
		return t;
	}

	// ---------------------------------------------------------------- les reglages du batiment

	/** Accroupi, mains vides, sur un bloc de son batiment. */
	@Mod.EventBusSubscriber
	public static final class Clic {
		@SubscribeEvent
		public static void onClic(PlayerInteractEvent.RightClickBlock e) {
			PlayerEntity j = e.getPlayer();
			if (e.getHand() != Hand.MAIN_HAND || !(j instanceof ServerPlayerEntity) || !j.isSneaking() || j.isSpectator() || !j.getHeldItemMainhand().isEmpty() || !j.getHeldItemOffhand().isEmpty())
				return;
			BlockPos p = e.getPos();
			Territoires.Cite c = Territoires.citeA(e.getWorld(), p);
			if (c == null || !c.proprietaire.equals(j.getUniqueID()) || e.getWorld().getBlockState(p).getBlock() instanceof HotelDeVilleBlock)
				return;
			for (Chantier ch : c.chantiers)
				if (ch.couvre(p.getX(), p.getZ()) && p.getY() >= ch.coin.getY() && p.getY() < ch.coin.getY() + 40) {
					ouvrir((ServerPlayerEntity) j, c, ch);
					e.setCanceled(true);
					e.setCancellationResult(ActionResultType.SUCCESS);
					return;
				}
		}
	}

	static void ouvrir(ServerPlayerEntity p, Territoires.Cite c, Chantier ch) {
		if (!c.proprietaire.equals(p.getUniqueID())) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + ch.titre() + TextFormatting.GRAY + " · " + c.nom()), true);
			return;
		}
		Royaume.envoyer(p, p.getServerWorld(), c, true, "batiments", ch.id, "");
	}

	// ---------------------------------------------------------------- le texte

	public static class TE extends TileEntity {
		public String titre = "";
		/** Le batiment, pour le dessin de l'enseigne. */
		public Batiment bat;
		public List<String> lignes = Collections.emptyList();

		public TE() {
			super(VillageModule.pancarteTE);
		}

		void ecrire(String titre, List<String> lignes, String bat) {
			if (this.titre.equals(titre) && this.lignes.equals(lignes) && this.bat == Batiment.de(bat))
				return;
			this.bat = Batiment.de(bat);
			this.titre = titre;
			this.lignes = lignes;
			markDirty();
			world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 2);
		}

		/** L'enseigne depasse au-dessus du bloc. */
		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return new net.minecraft.util.math.AxisAlignedBB(pos.add(-1, 0, -1), pos.add(2, 3, 2));
		}

		@Override
		public void read(BlockState s, CompoundNBT n) {
			super.read(s, n);
			titre = n.getString("titre");
			bat = Batiment.de(n.getString("bat"));
			lignes = new ArrayList<>();
			for (int i = 0; i < n.getList("lignes", 8).size(); i++)
				lignes.add(n.getList("lignes", 8).getString(i));
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.putString("titre", titre);
			if (bat != null)
				n.putString("bat", bat.id);
			ListNBT l = new ListNBT();
			for (String x : lignes)
				l.add(StringNBT.valueOf(x));
			n.put("lignes", l);
			return n;
		}

		@Override
		public CompoundNBT getUpdateTag() {
			return write(new CompoundNBT());
		}

		@Override
		public SUpdateTileEntityPacket getUpdatePacket() {
			return new SUpdateTileEntityPacket(pos, 0, getUpdateTag());
		}

		@Override
		public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket p) {
			read(getBlockState(), p.getNbtCompound());
		}
	}
}
