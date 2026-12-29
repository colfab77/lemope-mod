package net.mcreator.lemopemod.batisseur;

import net.minecraftforge.common.util.Constants;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.Mirror;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.IntNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Map;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Arrays;
import java.util.ArrayList;

/** Un morceau de monde copie : des blocs, et le contenu des coffres. Il se tourne, se retourne et se range en fichier de structure. */
public class Plan {
	public final int sx, sy, sz;
	public final BlockState[] blocs;
	final Map<Integer, CompoundNBT> contenus = new HashMap<>();

	public Plan(int sx, int sy, int sz) {
		this.sx = sx;
		this.sy = sy;
		this.sz = sz;
		this.blocs = new BlockState[sx * sy * sz];
		Arrays.fill(blocs, Blocks.AIR.getDefaultState());
	}

	public int index(int x, int y, int z) {
		return x + sx * (z + sz * y);
	}

	public BlockState bloc(int x, int y, int z) {
		return x < 0 || y < 0 || z < 0 || x >= sx || y >= sy || z >= sz ? Blocks.AIR.getDefaultState() : blocs[index(x, y, z)];
	}

	/** Ou va le coin du plan quand on vise cette case : le milieu du batiment, pose dessus. */
	public BlockPos coin(BlockPos vise) {
		return vise.add(-(sx / 2), 0, -(sz / 2));
	}

	static Plan copier(World w, BlockPos min, BlockPos max) {
		Plan r = new Plan(max.getX() - min.getX() + 1, max.getY() - min.getY() + 1, max.getZ() - min.getZ() + 1);
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int y = 0; y < r.sy; y++)
			for (int z = 0; z < r.sz; z++)
				for (int x = 0; x < r.sx; x++) {
					q.setPos(min.getX() + x, min.getY() + y, min.getZ() + z);
					int i = r.index(x, y, z);
					r.blocs[i] = w.getBlockState(q);
					TileEntity t = r.blocs[i].getBlock().hasTileEntity(r.blocs[i]) ? w.getTileEntity(q) : null;
					if (t != null)
						r.contenus.put(i, t.write(new CompoundNBT()));
				}
		return r;
	}

	/** Un quart de tour vers la droite. */
	Plan tourner() {
		Plan r = new Plan(sz, sy, sx);
		Map<BlockState, BlockState> vus = new IdentityHashMap<>();
		for (int y = 0; y < sy; y++)
			for (int z = 0; z < sz; z++)
				for (int x = 0; x < sx; x++)
					poser(r, index(x, y, z), r.index(sz - 1 - z, y, x), vus.computeIfAbsent(blocs[index(x, y, z)], b -> b.rotate(Rotation.CLOCKWISE_90)));
		return r;
	}

	/** Comme dans un miroir : l'est et l'ouest s'echangent. */
	Plan retourner() {
		Plan r = new Plan(sx, sy, sz);
		Map<BlockState, BlockState> vus = new IdentityHashMap<>();
		for (int y = 0; y < sy; y++)
			for (int z = 0; z < sz; z++)
				for (int x = 0; x < sx; x++)
					poser(r, index(x, y, z), r.index(sx - 1 - x, y, z), vus.computeIfAbsent(blocs[index(x, y, z)], b -> b.mirror(Mirror.FRONT_BACK)));
		return r;
	}

	private void poser(Plan r, int de, int vers, BlockState b) {
		r.blocs[vers] = b;
		if (contenus.containsKey(de))
			r.contenus.put(vers, contenus.get(de));
	}

	// ------------------------------------------------------------ reseau (sans le contenu des coffres)

	void ecrire(PacketBuffer b) {
		b.writeVarInt(sx).writeVarInt(sy).writeVarInt(sz);
		Map<BlockState, Integer> n = new IdentityHashMap<>();
		List<BlockState> palette = new ArrayList<>();
		int[] cases = numeros(n, palette);
		b.writeVarInt(palette.size());
		for (BlockState s : palette)
			b.writeVarInt(Block.getStateId(s));
		for (int c : cases)
			b.writeVarInt(c);
	}

	private int[] numeros(Map<BlockState, Integer> n, List<BlockState> palette) {
		int[] r = new int[blocs.length];
		for (int i = 0; i < blocs.length; i++) {
			Integer k = n.get(blocs[i]);
			if (k == null) {
				n.put(blocs[i], k = palette.size());
				palette.add(blocs[i]);
			}
			r[i] = k;
		}
		return r;
	}

	static Plan lire(PacketBuffer b) {
		Plan r = new Plan(b.readVarInt(), b.readVarInt(), b.readVarInt());
		BlockState[] palette = new BlockState[b.readVarInt()];
		for (int i = 0; i < palette.length; i++)
			palette[i] = Block.getStateById(b.readVarInt());
		for (int i = 0; i < r.blocs.length; i++)
			r.blocs[i] = palette[b.readVarInt()];
		return r;
	}

	// ------------------------------------------------------------ fichier, au format du bloc de structure de Minecraft

	CompoundNBT versStructure() {
		CompoundNBT r = new CompoundNBT();
		Map<BlockState, Integer> n = new IdentityHashMap<>();
		List<BlockState> palette = new ArrayList<>();
		int[] cases = numeros(n, palette);
		ListNBT p = new ListNBT(), l = new ListNBT();
		for (BlockState s : palette)
			p.add(NBTUtil.writeBlockState(s));
		for (int y = 0; y < sy; y++)
			for (int z = 0; z < sz; z++)
				for (int x = 0; x < sx; x++) {
					int i = index(x, y, z);
					CompoundNBT c = new CompoundNBT();
					c.put("pos", entiers(x, y, z));
					c.putInt("state", cases[i]);
					if (contenus.containsKey(i)) {
						CompoundNBT t = contenus.get(i).copy();
						t.remove("x");
						t.remove("y");
						t.remove("z");
						c.put("nbt", t);
					}
					l.add(c);
				}
		r.put("size", entiers(sx, sy, sz));
		r.put("palette", p);
		r.put("blocks", l);
		r.put("entities", new ListNBT());
		return r;
	}

	private static ListNBT entiers(int... v) {
		ListNBT l = new ListNBT();
		for (int i : v)
			l.add(IntNBT.valueOf(i));
		return l;
	}

	/** Relit un fichier de structure ; null s'il est vide ou trop grand. */
	static Plan deStructure(CompoundNBT n, long max) {
		ListNBT t = n.getList("size", Constants.NBT.TAG_INT), p = n.getList("palette", Constants.NBT.TAG_COMPOUND);
		if (t.size() < 3 || p.isEmpty() || t.getInt(0) < 1 || t.getInt(1) < 1 || t.getInt(2) < 1 || (long) t.getInt(0) * t.getInt(1) * t.getInt(2) > max)
			return null;
		Plan r = new Plan(t.getInt(0), t.getInt(1), t.getInt(2));
		BlockState[] palette = new BlockState[p.size()];
		for (int i = 0; i < palette.length; i++)
			palette[i] = NBTUtil.readBlockState(p.getCompound(i));
		ListNBT l = n.getList("blocks", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT c = l.getCompound(i);
			ListNBT q = c.getList("pos", Constants.NBT.TAG_INT);
			int k = r.index(q.getInt(0), q.getInt(1), q.getInt(2));
			r.blocs[k] = palette[c.getInt("state")];
			if (c.contains("nbt"))
				r.contenus.put(k, c.getCompound("nbt"));
		}
		return r;
	}
}
