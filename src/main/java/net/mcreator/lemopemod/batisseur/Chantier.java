package net.mcreator.lemopemod.batisseur;

import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.RegistryKey;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.WallBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.FourWayBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Deque;
import java.util.ArrayList;
import java.util.ArrayDeque;

/**
 * Les gros travaux du baton d'architecte : ils sont etales dans le temps pour ne pas figer le jeu, et chacun garde ce qu'il y avait avant
 * (contenu des coffres compris) pour pouvoir l'annuler puis le refaire.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public final class Chantier {
	private static final int PAR_TIC = 8000, RETOURS = 50, MEMOIRE = 2000000;
	/** Vers les joueurs, sans reveiller les voisins, sans laisser tomber d'objets. */
	private static final int SANS_BRUIT = 2 | 16 | 32;

	/** Une liste de blocs a mettre, chaque place une seule fois. */
	static final class Edition {
		final RegistryKey<World> monde;
		final List<BlockPos> ou = new ArrayList<>();
		final List<BlockState> quoi = new ArrayList<>();
		final Map<BlockPos, CompoundNBT> contenus = new HashMap<>();

		Edition(RegistryKey<World> monde) {
			this.monde = monde;
		}

		void mettre(BlockPos p, BlockState s) {
			if (p.getY() < 0 || p.getY() > 255)
				return;
			ou.add(p.toImmutable());
			quoi.add(s);
		}
	}

	private static final class Travail {
		final Edition fait, retour;
		/** Relier barrieres, murets et escaliers a la fin. */
		final boolean relier, annulation;
		int i, j;
		boolean refus;

		Travail(Edition fait, boolean relier, boolean annulation) {
			this.fait = fait;
			this.relier = relier;
			this.annulation = annulation;
			this.retour = new Edition(fait.monde);
		}
	}

	private static final class Carnet {
		final Deque<Edition> annuler = new ArrayDeque<>(), refaire = new ArrayDeque<>();
		final Deque<Travail> file = new ArrayDeque<>();
	}

	private static final Map<UUID, Carnet> CARNETS = new HashMap<>();

	private Chantier() {
	}

	private static Carnet carnet(ServerPlayerEntity p) {
		return CARNETS.computeIfAbsent(p.getUniqueID(), k -> new Carnet());
	}

	static void lancer(ServerPlayerEntity p, Edition e, boolean relier) {
		if (e.ou.isEmpty()) {
			Batisseur.dire(p, TextFormatting.GRAY, "Rien à changer ici.");
			return;
		}
		Carnet c = carnet(p);
		c.refaire.clear();
		c.file.add(new Travail(e, relier, false));
	}

	static void revenir(ServerPlayerEntity p, boolean refaire) {
		Carnet c = carnet(p);
		if (!c.file.isEmpty()) {
			Batisseur.dire(p, TextFormatting.GRAY, "Attends la fin du travail en cours.");
			return;
		}
		Deque<Edition> pile = refaire ? c.refaire : c.annuler;
		if (pile.isEmpty()) {
			Batisseur.dire(p, TextFormatting.GRAY, refaire ? "Rien à refaire." : "Rien à annuler.");
			return;
		}
		if (pile.peek().monde != p.world.getDimensionKey()) {
			Batisseur.dire(p, TextFormatting.RED, "Ce travail est dans un autre monde.");
			return;
		}
		c.file.add(new Travail(pile.pop(), false, !refaire));
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		if (e.phase != TickEvent.Phase.END || CARNETS.isEmpty())
			return;
		net.minecraft.server.MinecraftServer serveur = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
		if (serveur == null)
			return;
		int reste = PAR_TIC;
		for (Iterator<Map.Entry<UUID, Carnet>> it = CARNETS.entrySet().iterator(); it.hasNext() && reste > 0;) {
			Map.Entry<UUID, Carnet> x = it.next();
			ServerPlayerEntity p = serveur.getPlayerList().getPlayerByUUID(x.getKey());
			Carnet c = x.getValue();
			while (p != null && !c.file.isEmpty() && reste > 0) {
				Travail t = c.file.peek();
				ServerWorld w = serveur.getWorld(t.fait.monde);
				if (w == null) {
					c.file.poll();
					continue;
				}
				reste = avancer(t, w, p, reste);
				if (reste > 0) {
					c.file.poll();
					finir(t, c, p);
				}
			}
		}
	}

	/** Rend ce qu'il reste a faire dans ce tic ; 0 = le travail n'est pas fini. */
	private static int avancer(Travail t, ServerWorld w, ServerPlayerEntity p, int reste) {
		Edition f = t.fait;
		for (; t.i < f.ou.size(); t.i++) {
			if (reste-- <= 0)
				return 0;
			BlockPos q = f.ou.get(t.i);
			BlockState avant = w.getBlockState(q), s = f.quoi.get(t.i);
			CompoundNBT contenu = f.contenus.get(q);
			TileEntity te = avant.getBlock().hasTileEntity(avant) ? w.getTileEntity(q) : null;
			if (avant == s && te == null && contenu == null)
				continue;
			if (Territoires.chezUnAutre(p, w, q)) {
				t.refus = true;
				continue;
			}
			t.retour.ou.add(q);
			t.retour.quoi.add(avant);
			if (te != null) {
				t.retour.contenus.put(q, te.write(new CompoundNBT()));
				// enlever d'abord le contenu : sinon le coffre laisse tomber ses objets
				w.removeTileEntity(q);
			}
			w.setBlockState(q, s, SANS_BRUIT);
			TileEntity neuf = contenu == null ? null : w.getTileEntity(q);
			if (neuf != null) {
				CompoundNBT n = contenu.copy();
				n.putInt("x", q.getX());
				n.putInt("y", q.getY());
				n.putInt("z", q.getZ());
				neuf.read(s, n);
				neuf.markDirty();
				w.notifyBlockUpdate(q, s, s, 2);
			}
		}
		for (; t.relier && t.j < f.ou.size(); t.j++) {
			if (reste-- <= 0)
				return 0;
			BlockPos q = f.ou.get(t.j);
			BlockState s = w.getBlockState(q);
			if (s.getBlock() instanceof FourWayBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairsBlock) {
				BlockState r = Block.getValidBlockForPosition(s, w, q);
				if (r != s && r.getBlock() == s.getBlock())
					w.setBlockState(q, r, SANS_BRUIT);
			}
		}
		return Math.max(1, reste);
	}

	private static void finir(Travail t, Carnet c, ServerPlayerEntity p) {
		int n = t.retour.ou.size();
		if (n > 0) {
			Deque<Edition> pile = t.annulation ? c.refaire : c.annuler;
			pile.push(t.retour);
			int total = 0, k = 0;
			for (Iterator<Edition> it = pile.iterator(); it.hasNext();) {
				total += it.next().ou.size();
				if (++k > RETOURS || total > MEMOIRE && k > 1)
					it.remove();
			}
		}
		if (t.refus)
			Batisseur.dire(p, TextFormatting.RED, "Une partie est sur le territoire d'un autre joueur : elle n'a pas changé.");
		else
			Batisseur.dire(p, TextFormatting.GOLD, String.format(java.util.Locale.FRANCE, "%,d", n).replace('\u202F', ' ').replace('\u00A0', ' ')
					+ (n > 1 ? " blocs changés" : " bloc changé") + (t.annulation ? " (annulé)." : "."));
	}

	@SubscribeEvent
	public static void arret(FMLServerStoppedEvent e) {
		CARNETS.clear();
		Architecte.PLANS.clear();
	}
}
