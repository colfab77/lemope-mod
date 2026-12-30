package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;
import net.mcreator.lemopemod.decouverte.Lieu;

import java.util.List;
import java.util.ArrayList;

/**
 * Le Relais de poste des Lievres. Dans la cite : les boites que le Lievre remplit et vide (voir BoiteRelais, TravailCoursier). Au loin :
 * les bornes de voyage que le proprietaire a posees, et les relais des autres cites. On ne voyage que d'une borne a une autre.
 */
public final class Relais {
	private static final class Borne {
		final BlockPos pos;
		final String dim, nom;

		Borne(BlockPos pos, String dim, String nom) {
			this.pos = pos.toImmutable();
			this.dim = dim;
			this.nom = nom;
		}
	}

	/** Les bornes posees par le proprietaire de la cite. */
	private final List<Borne> bornes = new ArrayList<>();
	/** Combien d'objets ont ete portes. */
	int livres;

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT();
		ListNBT l = new ListNBT();
		for (Borne b : bornes) {
			CompoundNBT n = new CompoundNBT();
			n.putLong("pos", b.pos.toLong());
			n.putString("dim", b.dim);
			n.putString("nom", b.nom);
			l.add(n);
		}
		t.put("bornes", l);
		t.putInt("livres", livres);
		r.put("relais", t);
	}

	void lire(CompoundNBT r) {
		CompoundNBT t = r.getCompound("relais");
		ListNBT l = t.getList("bornes", 10);
		for (int i = 0; i < l.size(); i++)
			bornes.add(new Borne(BlockPos.fromLong(l.getCompound(i).getLong("pos")), l.getCompound(i).getString("dim"), l.getCompound(i).getString("nom")));
		livres = t.getInt("livres");
	}

	// ---------------------------------------------------------------- les boites

	/** Les boites de la cite, la ou le monde est charge. */
	static List<BoiteRelais.TE> boites(ServerWorld w, Territoires.Cite c) {
		List<BoiteRelais.TE> l = new ArrayList<>();
		for (TileEntity t : w.loadedTileEntityList)
			if (t instanceof BoiteRelais.TE && !t.isRemoved() && c.contient(c.dim, t.getPos(), 0))
				l.add((BoiteRelais.TE) t);
		return l;
	}

	// ---------------------------------------------------------------- les bornes

	/** Combien de bornes le relais tient ouvertes. */
	static int maximum(int niveau) {
		return niveau >= 2 ? 8 : 3;
	}

	private static String dim(World w) {
		return w.getDimensionKey().getLocation().toString();
	}

	private static void dire(ServerPlayerEntity p, TextFormatting f, String t) {
		p.sendStatusMessage(new StringTextComponent(f + t), true);
	}

	/** Le relais de cette cite, s'il est fini et tenu par un Lievre. */
	private static Chantier tenu(Territoires.Cite c) {
		Chantier ch = c == null ? null : Habitants.trouver(c, Batiment.RELAIS);
		return ch != null && c.habitants.stream().anyMatch(h -> h.poste == ch.id) ? ch : null;
	}

	static void poser(ServerPlayerEntity p, ServerWorld w, BlockPos pos, String nom) {
		Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
		Chantier ch = c == null ? null : Habitants.trouver(c, Batiment.RELAIS);
		if (ch == null) {
			dire(p, TextFormatting.RED, "Il te faut un Relais de poste dans ta cité. Reprends la borne et repose-la ensuite.");
			return;
		}
		Relais r = c.registre.relais;
		int max = maximum(ch.niveauUtile());
		if (r.bornes.size() >= max) {
			dire(p, TextFormatting.RED, "Ton relais tient " + max + " bornes au plus : celle-ci ne sert pas.");
			return;
		}
		if (nom.isEmpty()) {
			ResourceLocation b = w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(w.getBiome(pos));
			Lieu l = b == null ? null : Lieu.de(b.getPath());
			nom = l == null ? "Borne " + (r.bornes.size() + 1) : l.titre;
		}
		r.bornes.add(new Borne(pos, dim(w), nom));
		Territoires.garder(p.getServer());
		dire(p, TextFormatting.GREEN, "« " + nom + " » est reliée à ton relais (" + r.bornes.size() + " sur " + max + ").");
	}

	static void oublier(ServerWorld w, BlockPos pos) {
		String d = dim(w);
		boolean change = false;
		for (Territoires.Cite c : Territoires.cites(w.getServer()))
			change |= c.registre.relais.bornes.removeIf(b -> b.pos.equals(pos) && b.dim.equals(d));
		if (change)
			Territoires.garder(w.getServer());
	}

	/** La borne posee devant le batiment par son plan. */
	private static BlockPos depart(Chantier ch) {
		return Caravane.place(ch, 10, 1, 2);
	}

	/** Ou ce joueur peut aller : son relais et ses bornes, puis les relais des autres cites. */
	private static List<Borne> arrets(ServerPlayerEntity p) {
		List<Borne> l = new ArrayList<>();
		Territoires.Cite moi = Territoires.citeDe(p.getServer(), p.getUniqueID());
		Chantier ch = tenu(moi);
		if (ch != null) {
			l.add(new Borne(depart(ch), moi.dim, "Ma cité"));
			l.addAll(moi.registre.relais.bornes);
		}
		for (Territoires.Cite c : Territoires.cites(p.getServer())) {
			Chantier x = c == moi ? null : tenu(c);
			if (x != null && l.size() < 24)
				l.add(new Borne(depart(x), c.dim, c.nom()));
		}
		return l;
	}

	/** Le prix de la course, en pieces de cuivre. */
	private static int prix(ServerPlayerEntity p, Borne b) {
		if (!b.dim.equals(dim(p.world)))
			return 12;
		return Math.max(1, Math.min(12, (int) Math.round(Math.sqrt(p.getPosition().distanceSq(b.pos)) / 250)));
	}

	/** Pres de quelle borne est-il ? */
	private static boolean pres(ServerPlayerEntity p, BlockPos pos) {
		return p.getPosition().distanceSq(pos) <= 100 && p.world.isBlockLoaded(pos) && p.world.getBlockState(pos).getBlock() instanceof BorneRelais;
	}

	static void ouvrir(ServerPlayerEntity p, BlockPos pos) {
		envoyer(p, pos, true, "");
	}

	/** D'un clic sur le Lievre : la fenetre de la borne du relais. */
	static boolean ouvrir(ServerPlayerEntity p, Territoires.Cite c) {
		Chantier ch = Habitants.trouver(c, Batiment.RELAIS);
		if (ch == null)
			return false;
		envoyer(p, depart(ch), true, "");
		return true;
	}

	static void demande(ServerPlayerEntity p, CompoundNBT t) {
		BlockPos de = BlockPos.fromLong(t.getLong("de"));
		if (t.getString("op").equals("ouvrir")) { // depuis la vue du dessus
			Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
			if (c != null)
				ouvrir(p, c);
			return;
		}
		if (!pres(p, de)) {
			envoyer(p, de, false, "Approche-toi d'une borne pour partir.");
			return;
		}
		BlockPos vers = BlockPos.fromLong(t.getLong("vers"));
		for (Borne b : arrets(p))
			if (b.pos.equals(vers) && b.dim.equals(t.getString("dim"))) {
				partir(p, de, b);
				return;
			}
		envoyer(p, de, false, "Cet arrêt n'existe plus.");
	}

	private static void partir(ServerPlayerEntity p, BlockPos de, Borne b) {
		MinecraftServer s = p.getServer();
		ServerWorld w = s.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation(b.dim)));
		if (w == null) {
			envoyer(p, de, false, "Ce monde est introuvable.");
			return;
		}
		if (!(w.getBlockState(b.pos).getBlock() instanceof BorneRelais)) { // charge l'endroit
			oublier(w, b.pos);
			envoyer(p, de, false, "Cette borne a disparu.");
			return;
		}
		BlockPos a = arrivee(w, b.pos);
		if (a == null) {
			envoyer(p, de, false, "Il n'y a pas de place autour de cette borne.");
			return;
		}
		int prix = p.isCreative() ? 0 : prix(p, b);
		if (prix > 0 && !Territoires.payer(p, prix)) {
			envoyer(p, de, false, "La course coûte " + Territoires.montant(prix) + ".");
			return;
		}
		p.closeScreen();
		p.getServerWorld().spawnParticle(ParticleTypes.CLOUD, p.getPosX(), p.getPosY() + 0.5, p.getPosZ(), 25, 0.4, 0.4, 0.4, 0.05);
		p.world.playSound(null, p.getPosition(), SoundEvents.ENTITY_RABBIT_JUMP, SoundCategory.PLAYERS, 1, 0.8F);
		p.stopRiding();
		p.teleport(w, a.getX() + 0.5, a.getY(), a.getZ() + 0.5, p.rotationYaw, 5);
		p.fallDistance = 0;
		w.spawnParticle(ParticleTypes.CLOUD, a.getX() + 0.5, a.getY() + 0.5, a.getZ() + 0.5, 25, 0.4, 0.4, 0.4, 0.05);
		w.playSound(null, a, SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.7F, 1.4F);
		dire(p, TextFormatting.GOLD, b.nom + (prix > 0 ? ", pour " + Territoires.montant(prix) : ""));
		GuildeReseau.envoyer(p, GuildeReseau.RELAIS, new CompoundNBT()); // ferme la fenetre
	}

	/** Un endroit ou tenir debout pres de la borne. */
	private static BlockPos arrivee(ServerWorld w, BlockPos p) {
		Direction f = w.getBlockState(p).get(BorneRelais.FACING);
		for (Direction d : new Direction[]{f, f.rotateY(), f.rotateYCCW(), f.getOpposite()})
			for (int y = 1; y >= -2; y--) {
				BlockPos q = p.offset(d).up(y);
				if (w.getBlockState(q.down()).isSolidSide(w, q.down(), Direction.UP) && libre(w, q) && libre(w, q.up()))
					return q;
			}
		return null;
	}

	private static boolean libre(ServerWorld w, BlockPos p) {
		return w.getBlockState(p).getCollisionShape(w, p).isEmpty() && w.getFluidState(p).isEmpty() && !w.getBlockState(p).getMaterial().equals(net.minecraft.block.material.Material.FIRE);
	}

	private static void envoyer(ServerPlayerEntity p, BlockPos de, boolean ouvre, String message) {
		CompoundNBT t = new CompoundNBT();
		Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
		Chantier ch = c == null ? null : Habitants.trouver(c, Batiment.RELAIS);
		ListNBT l = new ListNBT();
		for (Borne b : arrets(p)) {
			CompoundNBT n = new CompoundNBT();
			n.putString("nom", b.nom);
			n.putString("dim", b.dim);
			n.putLong("pos", b.pos.toLong());
			n.putInt("prix", prix(p, b));
			n.putBoolean("ici", b.pos.equals(de) && b.dim.equals(dim(p.world)));
			n.putBoolean("ailleurs", !b.dim.equals(dim(p.world)));
			n.putInt("loin", (int) Math.sqrt(p.getPosition().distanceSq(b.pos)));
			l.add(n);
		}
		t.putBoolean("ouvre", ouvre);
		t.put("arrets", l);
		t.putLong("de", de.toLong());
		t.putBoolean("pres", pres(p, de));
		t.putInt("bourse", Territoires.bourse(p));
		t.putString("message", message);
		String etat = "Un Relais de poste dans ta cité te donnerait tes propres arrêts.";
		if (ch != null) {
			etat = "Un Lièvre est en route : il arrive de jour, en une minute environ.";
			for (Habitant h : c.habitants)
				if (h.poste == ch.id)
					etat = h.nom + " : " + (h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
			t.putInt("bornes", c.registre.relais.bornes.size());
			t.putInt("max", maximum(ch.niveauUtile()));
			t.putInt("livres", c.registre.relais.livres);
			t.putInt("boites", p.world == p.getServer().getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation(c.dim))) ? boites(p.getServerWorld(), c).size() : 0);
		}
		t.putString("etat", etat);
		GuildeReseau.envoyer(p, GuildeReseau.RELAIS, t);
	}
}
