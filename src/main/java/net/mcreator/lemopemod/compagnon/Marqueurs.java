package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.common.Tags;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Set;
import java.util.List;
import java.util.Iterator;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.ArrayDeque;

/**
 * Les minerais que le compagnon montre a son maitre : un contour par filon, sans un mot. Seulement ce que l'un des deux a
 * vraiment vu (une face a l'air libre, rien devant) : jamais un minerai cache dans la roche.
 */
final class Marqueurs {
	private static final int MAX = 12, DUREE = 1200;

	private static class Filon {
		final Set<Long> blocs = new HashSet<>();
		BlockPos min, max;
		int couleur, fin;
	}

	private final List<Filon> filons = new ArrayList<>();
	private CompoundNBT envoye;
	private int prochainEnvoi, prochaineFouille;

	/** Une fois par seconde : cherche, oublie, et envoie au maitre ce qui a change. */
	void signaler(Compagnon c, boolean montrer) {
		ServerPlayerEntity p = c.maitrePartout();
		if (p == null || c.mission() == null && Compagnon.auLoin(p, -1) != null)
			return; // un autre compagnon est en mission : c'est lui qui parle au menu
		boolean pres = montrer && p.world == c.world && c.getDistanceSq(p) < 32 * 32;
		for (Iterator<Filon> i = this.filons.iterator(); i.hasNext();) {
			Filon f = i.next();
			f.blocs.removeIf(b -> c.world.isBlockLoaded(BlockPos.fromLong(b)) && !Terrain.minerai(c.world.getBlockState(BlockPos.fromLong(b))));
			if (!pres || f.blocs.isEmpty() || c.ticksExisted > f.fin)
				i.remove();
			else
				cadrer(f);
		}
		if (pres && c.ticksExisted >= this.prochaineFouille && this.filons.size() < MAX) {
			this.prochaineFouille = c.ticksExisted + 60;
			fouiller(c, p);
		}
		CompoundNBT t = new CompoundNBT();
		ListNBT l = new ListNBT();
		for (Filon f : this.filons) {
			CompoundNBT e = new CompoundNBT();
			e.putLong("a", f.min.toLong());
			e.putLong("b", f.max.toLong());
			e.putInt("c", f.couleur);
			l.add(e);
		}
		t.put("filons", l);
		t.putInt("id", c.getEntityId());
		t.putString("monde", Mission.cle(c.world));
		Mission m = c.mission();
		if (m != null) {
			CompoundNBT e = new CompoundNBT();
			e.putString("nom", c.nom());
			e.putInt("type", m.type);
			e.putInt("part", m.avancement());
			e.putBoolean("pause", m.pause);
			e.putLong("a", m.zone()[0].toLong());
			e.putLong("b", m.zone()[1].toLong());
			t.put("mission", e);
		}
		if (t.equals(this.envoye) && c.ticksExisted < this.prochainEnvoi)
			return;
		this.envoye = t;
		this.prochainEnvoi = c.ticksExisted + 200;
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new CompagnonModule.Signal(t));
	}

	private static void cadrer(Filon f) {
		BlockPos.Mutable a = new BlockPos.Mutable(Integer.MAX_VALUE, 255, Integer.MAX_VALUE), b = new BlockPos.Mutable(Integer.MIN_VALUE, 0, Integer.MIN_VALUE);
		for (long k : f.blocs) {
			BlockPos p = BlockPos.fromLong(k);
			a.setPos(Math.min(a.getX(), p.getX()), Math.min(a.getY(), p.getY()), Math.min(a.getZ(), p.getZ()));
			b.setPos(Math.max(b.getX(), p.getX()), Math.max(b.getY(), p.getY()), Math.max(b.getZ(), p.getZ()));
		}
		f.min = a.toImmutable();
		f.max = b.toImmutable();
	}

	private void fouiller(Compagnon c, ServerPlayerEntity p) {
		World w = c.world;
		BlockPos centre = p.getPosition();
		int rayons = 0;
		for (BlockPos m : BlockPos.getAllInBoxMutable(centre.add(-14, -7, -14), centre.add(14, 8, 14))) {
			BlockState s = w.getBlockState(m);
			if (!Terrain.minerai(s) || connu(m.toLong()))
				continue;
			BlockPos b = m.toImmutable();
			if (!visible(w, b, p, c))
				continue;
			Filon f = new Filon();
			f.couleur = couleur(s.getBlock());
			f.fin = c.ticksExisted + DUREE;
			// le filon : ses voisins du meme minerai, seulement ceux qui touchent l'air
			ArrayDeque<BlockPos> file = new ArrayDeque<>();
			file.add(b);
			f.blocs.add(b.toLong());
			while (!file.isEmpty() && f.blocs.size() < 32) {
				BlockPos q = file.poll();
				for (BlockPos v : BlockPos.getAllInBoxMutable(q.add(-1, -1, -1), q.add(1, 1, 1)))
					if (w.getBlockState(v).getBlock() == s.getBlock() && Metier.expose(w, v) && f.blocs.add(v.toLong()))
						file.add(v.toImmutable());
			}
			cadrer(f);
			this.filons.add(f);
			if (this.filons.size() >= MAX || ++rayons > 40)
				return;
		}
	}

	private boolean connu(long b) {
		for (Filon f : this.filons)
			if (f.blocs.contains(b))
				return true;
		return false;
	}

	private static boolean visible(World w, BlockPos b, ServerPlayerEntity p, Compagnon c) {
		for (Direction d : Direction.values()) {
			if (!w.isAirBlock(b.offset(d)))
				continue;
			Vector3d face = Vector3d.copyCentered(b).add(d.getXOffset() * 0.6, d.getYOffset() * 0.6, d.getZOffset() * 0.6);
			if (libre(w, p.getEyePosition(1F), face, p) || libre(w, c.getEyePosition(1F), face, p))
				return true;
		}
		return false;
	}

	private static boolean libre(World w, Vector3d oeil, Vector3d face, ServerPlayerEntity p) {
		return w.rayTraceBlocks(new RayTraceContext(oeil, face, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p)).getType() == RayTraceResult.Type.MISS;
	}

	private static int couleur(Block b) {
		if (Tags.Blocks.ORES_DIAMOND.contains(b))
			return 0x5CE8E8;
		if (Tags.Blocks.ORES_EMERALD.contains(b))
			return 0x3CDC5A;
		if (Tags.Blocks.ORES_GOLD.contains(b))
			return 0xFFD83C;
		if (Tags.Blocks.ORES_IRON.contains(b))
			return 0xE0B090;
		if (Tags.Blocks.ORES_LAPIS.contains(b))
			return 0x4A78FF;
		if (Tags.Blocks.ORES_REDSTONE.contains(b))
			return 0xFF4030;
		if (Tags.Blocks.ORES_COAL.contains(b))
			return 0x707078;
		if (Tags.Blocks.ORES_QUARTZ.contains(b))
			return 0xF4EEE4;
		return 0xC07CFF;
	}
}
