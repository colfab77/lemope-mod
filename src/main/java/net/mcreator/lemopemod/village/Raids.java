package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.Path;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.gobelin.Gobelins;
import net.mcreator.lemopemod.gobelin.Gobelin;

import java.util.UUID;
import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Les raids des gobelins de la Main Rouge sur une cite. Ils arrivent par vagues d'un cote du territoire, cherchent une porte ou cognent sur
 * le mur, prennent ce qu'ils peuvent dans l'entrepot et le tresor, puis s'enfuient. Ils ne cassent aucun batiment. Un raid ne commence que
 * si le proprietaire est chez lui, et il peut les refuser. L'exercice est le meme combat, sans perte ni gain.
 */
@Mod.EventBusSubscriber
public final class Raids {
	private static final Random HASARD = new Random();
	private static final String MARQUE = "lemope_raid", FAUX = "lemope_exercice", GRIMPE = "lemope_grimpe";
	/** Heures du jour : la bande est vue, puis elle attaque. */
	/** Secondes pour fouiller l'entrepot avant de se servir. */
	private static final int FOUILLE = 15;
	private static final int VUE = 11000, ASSAUT = 12600, FIN = 6000;
	private static final int CALME = 0, ANNONCE = 1, COMBAT = 2;

	/** Un assaillant. */
	private static final class Pillard {
		final UUID id;
		ItemStack sac = ItemStack.EMPTY;
		int pieces;
		boolean fuit;
		/** Pas sauvegarde : ou il etait, depuis combien de secondes il n'avance pas, est absent, ou fouille. */
		BlockPos avant;
		int arret, absent, fouille, fuite, grimpe;

		Pillard(UUID id) {
			this.id = id;
		}
	}

	public boolean actifs = true;
	private int etat = CALME;
	private boolean exercice;
	private double angle;
	/** Le jour du prochain raid (-1 : pas encore de date). */
	private long prochain = -1;
	private int vague, vagues, force, debut, tombes, enfuis;
	/** Le moment ou le combat a commence, et ou la derniere vague est arrivee (heure du monde). */
	private long commence, derniere;
	/** Le dedans et le dehors des murs, relu a chaque vague. Et la derniere fois qu'on a crie au voleur. */
	private Murs.Enceinte murs;
	private long crie;
	private final Map<UUID, Pillard> bande = new LinkedHashMap<>();
	public int gagnes, perdus;
	private String dernier = "";

	// ---------------------------------------------------------------- sauvegarde

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT();
		t.putBoolean("actifs", actifs);
		t.putInt("etat", etat);
		t.putBoolean("exercice", exercice);
		t.putDouble("angle", angle);
		t.putLong("prochain", prochain);
		t.putIntArray("vagues", new int[]{vague, vagues, force, debut, tombes, enfuis});
		t.putLong("commence", commence);
		t.putLong("derniere", derniere);
		t.putInt("gagnes", gagnes);
		t.putInt("perdus", perdus);
		t.putString("dernier", dernier);
		ListNBT l = new ListNBT();
		for (Pillard p : bande.values()) {
			CompoundNBT x = new CompoundNBT();
			x.putUniqueId("id", p.id);
			x.put("sac", p.sac.write(new CompoundNBT()));
			x.putInt("pieces", p.pieces);
			x.putBoolean("fuit", p.fuit);
			l.add(x);
		}
		t.put("bande", l);
		r.put("raids", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("raids"))
			return;
		CompoundNBT t = r.getCompound("raids");
		actifs = t.getBoolean("actifs");
		etat = t.getInt("etat");
		exercice = t.getBoolean("exercice");
		angle = t.getDouble("angle");
		prochain = t.getLong("prochain");
		int[] v = t.getIntArray("vagues");
		if (v.length == 6) {
			vague = v[0];
			vagues = v[1];
			force = v[2];
			debut = v[3];
			tombes = v[4];
			enfuis = v[5];
		}
		commence = t.getLong("commence");
		derniere = t.getLong("derniere");
		gagnes = t.getInt("gagnes");
		perdus = t.getInt("perdus");
		dernier = t.getString("dernier");
		ListNBT l = t.getList("bande", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT x = l.getCompound(i);
			Pillard p = new Pillard(x.getUniqueId("id"));
			p.sac = ItemStack.read(x.getCompound("sac"));
			p.pieces = x.getInt("pieces");
			p.fuit = x.getBoolean("fuit");
			bande.put(p.id, p);
		}
	}

	// ---------------------------------------------------------------- petites questions

	public boolean combat() {
		return etat == COMBAT;
	}

	/** Le combat en cours n'est-il qu'un exercice ? */
	boolean exercice() {
		return exercice;
	}

	/** Pour les essais. */
	public void pourCeSoir(ServerWorld w) {
		prochain = Economie.jour(w);
	}

	public List<LivingEntity> vus(ServerWorld w) {
		return ennemis(w);
	}

	public String bilan() {
		return "etat " + etat + " vague " + vague + "/" + vagues + " force " + force + " venus " + debut + " en vie " + bande.size() + " tombes " + tombes + " enfuis " + enfuis + " gagnes " + gagnes + " perdus " + perdus
				+ " prochain " + prochain + " : " + dernier;
	}

	private static String cote(double angle) {
		double x = Math.cos(angle), z = Math.sin(angle);
		return Math.abs(x) > Math.abs(z) ? x > 0 ? "à l'est" : "à l'ouest" : z > 0 ? "au sud" : "au nord";
	}

	/** Un defenseur va au combat, les autres se cachent. */
	static boolean defend(Territoires.Cite c, Habitant h, long heure) {
		Chantier ch = Metiers.poste(c, h);
		return h.soins <= 0 && ch != null && (ch.bat == Batiment.GARDE || ch.bat == Batiment.INFIRMERIE || ch.bat == Batiment.FUMOIR || h.aventure != null && h.aventure.mission == 0 && h.aventure.repos <= heure);
	}

	/** Ce que valent tous les defenseurs, en gardes debutants. */
	private static int defenseurs(Territoires.Cite c, long heure) {
		float n = 0;
		for (Habitant h : c.habitants) {
			Chantier ch = Metiers.poste(c, h);
			if (!defend(c, h, heure) || ch.bat == Batiment.INFIRMERIE && h.aventure == null)
				continue; // l'infirmier soigne, il ne se bat pas
			n += h.garde == null || ch.bat != Batiment.GARDE ? 1 : h.garde.valeur(ch.niveauUtile());
		}
		return Math.round(n);
	}

	/** La taille des bandes : l'age, la population, et les victoires passees. */
	private int force(Territoires.Cite c) {
		return 4 + 5 * (Math.max(2, c.niveau) - 2) + c.habitants.size() / 3 + Math.min(10, gagnes);
	}

	/** Pourquoi il n'y a pas de raid, ou null si la cite interesse les gobelins. */
	private String pasEncore(ServerWorld w, Territoires.Cite c) {
		if (!actifs)
			return "Tu as refusé les raids : personne n'attaquera.";
		if (w.getDifficulty() == Difficulty.PEACEFUL)
			return "Mode paisible : pas de raid.";
		if (c.niveau < 2 || c.habitants.size() < 5 || Habitants.trouver(c, Batiment.GARDE) == null)
			return "Trop petite pour les gobelins : ils viendront après le Village, 5 habitants et une tour de garde.";
		return null;
	}

	private static ServerPlayerEntity maitre(ServerWorld w, Territoires.Cite c) {
		return w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
	}

	private static void dire(ServerWorld w, Territoires.Cite c, String m) {
		ServerPlayerEntity p = maitre(w, c);
		if (p != null)
			p.sendMessage(new StringTextComponent(m), p.getUniqueID());
	}

	// ---------------------------------------------------------------- le joueur

	String demande(ServerWorld w, Territoires.Cite c, ServerPlayerEntity p, String op) {
		if (op.equals("choix")) {
			if (etat != CALME)
				return TextFormatting.RED + "Trop tard : ils arrivent !";
			actifs = !actifs;
			prochain = -1;
			return actifs ? TextFormatting.GOLD + "Les gobelins peuvent attaquer ta cité." : TextFormatting.GREEN + "Plus aucun raid sur ta cité.";
		}
		if (!op.equals("exercice"))
			return "";
		if (etat == COMBAT) {
			if (!exercice)
				return TextFormatting.RED + "Ce n'est pas un exercice !";
			finir(w, c, true);
			return TextFormatting.YELLOW + "Exercice arrêté.";
		}
		if (etat == ANNONCE)
			return TextFormatting.RED + "Une vraie bande arrive ce soir.";
		if (Habitants.trouver(c, Batiment.HOTEL_DE_VILLE) == null)
			return TextFormatting.RED + "Finis d'abord l'hôtel de ville.";
		exercice = true;
		angle = HASARD.nextDouble() * Math.PI * 2;
		return commencer(w, c) ? TextFormatting.GOLD + "Exercice : une fausse bande attaque " + cote(angle) + " !" : TextFormatting.RED + "Pas de place autour de la cité pour l'exercice.";
	}

	void resume(CompoundNBT t, Territoires.Cite c) {
		CompoundNBT x = new CompoundNBT();
		ServerWorld w = Chantiers.monde(net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer(), c.dim);
		if (w == null)
			return;
		String non = pasEncore(w, c);
		long jours = prochain - Economie.jour(w);
		x.putString("etat", etat == COMBAT ? (exercice ? "Exercice" : "Attaque") + " : " + bande.size() + (bande.size() > 1 ? " gobelins, vague " : " gobelin, vague ") + vague + " sur " + vagues + "." : etat == ANNONCE ? "Une bande arrive ce soir, " + cote(angle) + " !"
				: non != null ? non : prochain < 0 ? "Calme." : jours <= 1 ? "Calme. Ils pourraient venir demain." : "Calme. Pas d'attaque avant " + jours + " jours environ.");
		x.putInt("force", etat == CALME ? force(c) : force);
		x.putInt("defenseurs", defenseurs(c, w.getGameTime()));
		x.putInt("portes", Murs.portes(c).size());
		x.putBoolean("actifs", actifs);
		x.putBoolean("exercice", exercice && etat == COMBAT);
		x.putBoolean("alerte", etat != CALME);
		x.putInt("gagnes", gagnes);
		x.putInt("perdus", perdus);
		x.putString("dernier", dernier);
		t.put("raids", x);
	}

	// ---------------------------------------------------------------- chaque seconde

	void seconde(ServerWorld w, Territoires.Cite c) {
		if (etat == COMBAT) {
			combattre(w, c);
			return;
		}
		long jour = Economie.jour(w), heure = w.getDayTime() % 24000;
		if (pasEncore(w, c) != null) {
			etat = CALME;
			return;
		}
		if (prochain < 0 || prochain > jour + 12) // la date se fixe quand la cite devient interessante
			prochain = jour + 3;
		if (jour < prochain)
			return;
		if (jour > prochain + 1 && etat == ANNONCE)
			etat = CALME;
		if (etat == CALME) {
			// la Tour-lanterne voit loin : elle previent des le matin
			Chantier tour = Habitants.trouver(c, Batiment.TOUR_LANTERNE);
			boolean veille = tour != null && c.habitants.stream().anyMatch(h -> h.poste == tour.id);
			if (heure < (veille ? 1000 : VUE) || heure > ASSAUT || !chezLui(w, c))
				return;
			etat = ANNONCE;
			exercice = false;
			prochain = jour;
			angle = HASARD.nextDouble() * Math.PI * 2;
			force = force(c);
			dire(w, c, TextFormatting.RED + "⚔ " + (veille ? "Depuis la Tour-lanterne, on voit des gobelins " : "Des gobelins approchent ") + cote(angle) + " : ils attaqueront " + (veille ? "à la tombée du jour. " : "dans une minute environ. ")
					+ TextFormatting.GRAY + "(force " + force + ")");
			w.playSound(null, c.pos.up(8), SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 4, 0.8F);
		} else if (heure >= ASSAUT && heure < 18000) {
			if (!chezLui(w, c) || !commencer(w, c)) { // ils attendent que le proprietaire soit la
				etat = CALME;
				prochain = jour + 1;
			}
		}
	}

	private static boolean chezLui(ServerWorld w, Territoires.Cite c) {
		ServerPlayerEntity p = maitre(w, c);
		return p != null && p.world == w && c.contient(c.dim, p.getPosition(), 16);
	}

	private boolean commencer(ServerWorld w, Territoires.Cite c) {
		force = force(c);
		vagues = c.niveau >= 4 ? 3 : c.niveau >= 3 ? 2 : 1;
		vague = debut = tombes = enfuis = 0;
		bande.clear();
		etat = COMBAT;
		commence = w.getGameTime();
		if (!arriver(w, c)) {
			etat = CALME;
			exercice = false;
			return false;
		}
		Murs.herses(w, c, true);
		w.playSound(null, c.pos.up(8), SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE, 64, 0.8F);
		dire(w, c, TextFormatting.RED + "⚔ " + (exercice ? "Exercice" : "La Main Rouge attaque ta cité") + ", " + cote(angle) + " ! " + TextFormatting.GRAY + "Ceux qui ne se battent pas se mettent à l'abri.");
		return true;
	}

	/** Compose et pose une vague au bord du territoire. */
	private boolean arriver(ServerWorld w, Territoires.Cite c) {
		vague++;
		derniere = w.getGameTime();
		int reste = Math.max(3, force * (vague + 1) / (vagues * (vagues + 3) / 2)); // de plus en plus fortes
		List<EntityType<? extends MobEntity>> l = new ArrayList<>();
		if (vague == vagues && c.niveau >= 3 && reste >= 9) {
			l.add(Gobelins.capitaine);
			reste -= 7;
		}
		while (reste > 0 && l.size() < 14) {
			int n = HASARD.nextInt(10);
			if (n == 0 && c.niveau >= 4 && reste >= 6) {
				l.add(Gobelins.broyeur);
				reste -= 6;
			} else if (n < 3 && c.niveau >= 3 && reste >= 3) {
				l.add(n == 1 ? Gobelins.chamane : Gobelins.soldat);
				reste -= 3;
			} else if (n < 6 && reste >= 2) {
				l.add(n == 3 ? Gobelins.egorgeur : Gobelins.rodeur);
				reste -= 2;
			} else {
				l.add(Gobelins.larbin);
				reste--;
			}
		}
		BlockPos ou = null;
		murs = new Murs.Enceinte(c);
		// toujours dehors : au bord du territoire, et jamais derriere un mur
		boolean enceinte = Murs.fermes(c);
		for (int i = 0; i < 32 && ou == null; i++) { // pas de place de ce cote : le cote voisin ; d'abord a la hauteur de la cite, puis n'importe ou
			double a = angle + (i % 16 + 1) / 2 * (i % 2 == 0 ? 1 : -1) * Math.PI / 8;
			for (int r = enceinte ? c.rayon() + 10 : Math.min(c.rayon() + 6, 72); r >= 24 && ou == null; r -= 6)
				ou = place(w, c, a, r, i < 16 ? 14 : 400);
			if (ou != null)
				angle = a;
		}
		if (ou == null)
			return vague > 1;
		int n = 0;
		for (EntityType<? extends MobEntity> t : l) {
			BlockPos p = null;
			for (int i = 0; i < 12 && p == null; i++)
				p = debout(w, ou.getX() + HASARD.nextInt(9) - 4, ou.getZ() + HASARD.nextInt(9) - 4, ou.getY());
			if (p != null && !murs.dehors(p.getX(), p.getZ()))
				p = null;
			MobEntity m = t.create(w);
			if (m == null)
				continue;
			p = p == null ? ou : p;
			m.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, HASARD.nextFloat() * 360, 0);
			m.onInitialSpawn(w, w.getDifficultyForLocation(p), SpawnReason.EVENT, null, null);
			m.enablePersistence();
			m.getPersistentData().putBoolean(MARQUE, true);
			m.getPersistentData().putBoolean(FAUX, exercice);
			m.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48);
			bande.put(m.getUniqueID(), new Pillard(m.getUniqueID()));
			if (w.addEntity(m)) {
				n++;
				w.spawnParticle(ParticleTypes.POOF, m.getPosX(), m.getPosY() + 0.6, m.getPosZ(), 8, 0.3, 0.4, 0.3, 0.01);
			} else
				bande.remove(m.getUniqueID());
		}
		debut += n;
		if (vague > 1) {
			w.playSound(null, ou, SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE, 64, 0.9F);
			dire(w, c, TextFormatting.RED + "⚔ Vague " + vague + " sur " + vagues + " !");
		}
		return n > 0;
	}

	private BlockPos place(ServerWorld w, Territoires.Cite c, double angle, int r, int denivele) {
		for (int i = 0; i < 12; i++) {
			double a = angle + (HASARD.nextDouble() - 0.5) * 0.12 * i;
			int x = c.pos.getX() + (int) (Math.cos(a) * r), z = c.pos.getZ() + (int) (Math.sin(a) * r);
			if (murs.dehors(x, z) && c.chantiers.stream().noneMatch(ch -> ch.couvre(x, z))) {
				BlockPos p = debout(w, x, z, -1);
				if (p != null && Math.abs(p.getY() - c.pos.getY()) <= denivele)
					return p;
			}
		}
		return null;
	}

	private static BlockPos debout(ServerWorld w, int x, int z, int y) {
		if (!w.isAreaLoaded(new BlockPos(x, 64, z), 6))
			return null;
		BlockPos p = new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
		return p.getY() < 2 || y >= 0 && Math.abs(p.getY() - y) > 4 || !w.getFluidState(p.down()).isEmpty() || !w.getBlockState(p).getCollisionShape(w, p).isEmpty()
				|| !w.getBlockState(p.up()).getCollisionShape(w, p.up()).isEmpty() ? null : p;
	}

	// ---------------------------------------------------------------- le combat

	/** Les gobelins encore la, pour les defenseurs. */
	List<LivingEntity> ennemis(ServerWorld w) {
		List<LivingEntity> l = new ArrayList<>();
		for (Pillard p : bande.values()) {
			Entity e = w.getEntityByUuid(p.id);
			if (e instanceof LivingEntity && e.isAlive())
				l.add((LivingEntity) e);
		}
		return l;
	}

	/** A-t-il passe les murs ? */
	boolean entre(Territoires.Cite c, LivingEntity m) {
		BlockPos porte = null;
		for (BlockPos q : Murs.portes(c))
			if (porte == null || q.distanceSq(m.getPosition()) < porte.distanceSq(m.getPosition()))
				porte = q;
		return porte == null || c.pos.distanceSq(m.getPosition()) < c.pos.distanceSq(porte) - 40;
	}

	/** Ou les defenseurs attendent l'ennemi : derriere la porte que le plus proche va attaquer, ou devant la place. */
	BlockPos ralliement(ServerWorld w, Territoires.Cite c) {
		BlockPos loin = c.pos.add(Math.cos(angle) * 60, 0, Math.sin(angle) * 60), porte = null;
		double pres = Double.MAX_VALUE;
		for (LivingEntity m : ennemis(w))
			if (c.pos.distanceSq(m.getPosition()) < pres) {
				pres = c.pos.distanceSq(m.getPosition());
				loin = m.getPosition();
			}
		for (BlockPos p : Murs.portes(c))
			if (porte == null || p.distanceSq(loin) < porte.distanceSq(loin))
				porte = p;
		BlockPos vers = porte == null ? loin : porte;
		double dx = vers.getX() - c.pos.getX(), dz = vers.getZ() - c.pos.getZ(), n = Math.max(1, Math.sqrt(dx * dx + dz * dz)), d = porte == null ? Math.min(16, n) : Math.max(6, n - 5);
		int px = c.pos.getX() + (int) (dx / n * d), pz = c.pos.getZ() + (int) (dz / n * d);
		return new BlockPos(px, Terrain.sol(w, px, pz) + 1, pz);
	}

	/** Ce qu'ils visent : l'entrepot s'il y en a un, sinon l'hotel de ville. */
	static BlockPos cible(Territoires.Cite c) {
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		e = e == null ? Habitants.trouver(c, Batiment.HOTEL_DE_VILLE) : e;
		return e == null ? c.pos : e.devant();
	}

	private void combattre(ServerWorld w, Territoires.Cite c) {
		boolean tard = w.getGameTime() - commence > FIN || !actifs && !exercice;
		List<BlockPos> portes = Murs.portes(c);
		BlockPos but = cible(c);
		but = new BlockPos(but.getX(), Terrain.sol(w, but.getX(), but.getZ()) + 1, but.getZ());
		for (Iterator<Pillard> it = bande.values().iterator(); it.hasNext();) {
			Pillard p = it.next();
			Entity e = w.getEntityByUuid(p.id);
			if (!(e instanceof MobEntity) || !e.isAlive()) {
				if (e == null && ++p.absent < 30)
					continue; // la zone se charge peut-etre
				it.remove();
				if (e != null) {
					tombes++;
					rendre(w, c, p, e.getPosition());
				} else
					enfuis++;
				continue;
			}
			p.absent = 0;
			p.fuit |= tard;
			if (agir(w, c, p, (MobEntity) e, but, portes)) {
				it.remove();
				enfuis++;
			}
		}
		for (Chantier ch : c.chantiers)
			if (ch.bat == Batiment.GARDE && ch.sert() && w.getGameTime() / 20 % 2 == 0)
				tirer(w, c, ch);
		if (!tard && vague < vagues && (bande.size() <= Math.max(1, debut / 5) && w.getGameTime() - derniere > 400 || w.getGameTime() - derniere > 1500))
			arriver(w, c);
		else if (bande.isEmpty() && (tard || vague >= vagues))
			finir(w, c, false);
		ServerPlayerEntity j = maitre(w, c);
		if (etat == COMBAT && j != null && j.world == w)
			j.sendStatusMessage(new StringTextComponent(TextFormatting.RED + (exercice ? "Exercice" : "Raid") + " : " + bande.size() + (bande.size() > 1 ? " gobelins, vague " : " gobelin, vague ") + vague + " sur " + vagues), true);
	}

	/** Une seconde de la vie d'un pillard. Vrai quand il a quitte la cite. */
	private boolean agir(ServerWorld w, Territoires.Cite c, Pillard p, MobEntity m, BlockPos but, List<BlockPos> portes) {
		BlockPos ici = m.getPosition();
		if (m.getPersistentData().contains(GRIMPE)) { // en train de passer le mur
			p.arret = 0;
			return false;
		}
		if (murs == null)
			murs = new Murs.Enceinte(c);
		boolean bouge = p.avant == null || p.avant.distanceSq(ici) > 2.5;
		p.arret = bouge ? 0 : p.arret + 1;
		if (bouge)
			p.avant = ici;
		if (p.fuit) {
			m.setAttackTarget(null);
			boolean dehors = murs.dehors(ici.getX(), ici.getZ());
			p.fuite++;
			double dx = ici.getX() - c.pos.getX(), dz = ici.getZ() - c.pos.getZ(), d = Math.max(1, Math.sqrt(dx * dx + dz * dz));
			// il ne disparait que dehors ; enferme trop longtemps, il laisse son butin
			if (dehors && (d > Math.min(c.rayon(), 66) || p.fuite > 45) || p.fuite > 240) {
				if (!dehors)
					rendre(w, c, p, ici);
				w.spawnParticle(ParticleTypes.POOF, m.getPosX(), m.getPosY() + 0.6, m.getPosZ(), 12, 0.3, 0.4, 0.3, 0.01);
				m.remove();
				return true;
			}
			// enferme dans les murs : il ressort par une porte enfoncee
			if (!dehors) {
				BlockPos mur = Murs.devant(w, c, ici, 2, true);
				if (mur == null && p.arret >= 6)
					mur = Murs.devant(w, c, ici, 3, false);
				if (mur != null) { // plus d'issue : il cogne, ou il grimpe
					forcer(w, c, p, m, mur);
					return false;
				}
				BlockPos sortie = null;
				double mieux = Double.MAX_VALUE;
				for (BlockPos q : portes) {
					double n = Math.sqrt(q.distanceSq(ici)) + (Murs.ouverte(w, q) ? 0 : 30);
					if (n < mieux) {
						mieux = n;
						sortie = q;
					}
				}
				if (sortie != null && sortie.distanceSq(ici) > 6) {
					marcher(w, m, sortie, 1.2);
					return false;
				}
			}
			marcher(w, m, new BlockPos(c.pos.getX() + dx / d * (c.rayon() + 12), 0, c.pos.getZ() + dz / d * (c.rayon() + 12)), 1.2);
			return false;
		}
		if (Filature.pris(m)) { // empetre dans un filet : il ne cogne pas sur le mur
			p.arret = 0;
			return false;
		}
		LivingEntity t = m.getAttackTarget();
		if (t != null && (!t.isAlive() || t.getDistanceSq(m) > 16 * 16 || t instanceof HabitantEntity && ((HabitantEntity) t).isSleeping() || t instanceof PlayerEntity && ((PlayerEntity) t).isCreative()))
			m.setAttackTarget(t = null);
		if (t == null)
			for (HabitantEntity h : w.getEntitiesWithinAABB(HabitantEntity.class, new AxisAlignedBB(ici).grow(10, 4, 10), x -> x.isAlive() && !x.isSleeping() && !x.enVitrine() && m.canEntityBeSeen(x)))
				if (t == null || h.getDistanceSq(m) < t.getDistanceSq(m))
					t = h;
		if (t != null && t != m.getAttackTarget())
			m.setAttackTarget(t);
		if (t != null && m.canEntityBeSeen(t) && p.arret < 8)
			return false; // il se bat
		if (ici.distanceSq(but) < 20 && Math.abs(ici.getY() - but.getY()) < 5) {
			if (p.fouille == 0 && w.getGameTime() - crie > 400) {
				crie = w.getGameTime();
				dire(w, c, TextFormatting.RED + "Un gobelin fouille l'entrepôt : arrête-le avant qu'il ne se serve !");
			}
			m.swingArm(net.minecraft.util.Hand.MAIN_HAND);
			if (p.fouille % 3 == 0)
				w.playSound(null, ici, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.HOSTILE, 1, 0.7F);
			if (++p.fouille >= FOUILLE)
				piller(w, c, p, m);
			return false;
		}
		// un mur sur le chemin : il cogne
		BlockPos mur = Murs.devant(w, c, ici, 3, true);
		if (mur == null && p.arret >= 10)
			mur = Murs.devant(w, c, ici, 2, false);
		if (mur != null) {
			forcer(w, c, p, m, mur);
			return false;
		}
		if (p.arret > 25) { // coince dans un trou : il se retrouve un peu plus loin
			p.arret = 0;
			double dx = but.getX() - ici.getX(), dz = but.getZ() - ici.getZ(), d = Math.max(1, Math.sqrt(dx * dx + dz * dz));
			BlockPos q = Murs.fermes(c) ? null : debout(w, ici.getX() + (int) (dx / d * 6), ici.getZ() + (int) (dz / d * 6), ici.getY());
			if (q != null)
				m.setPositionAndUpdate(q.getX() + 0.5, q.getY(), q.getZ() + 0.5);
		}
		if (!m.getNavigator().noPath() && w.getGameTime() / 20 % 3 != 0)
			return false;
		// tout droit s'il y a un passage, sinon vers la porte la plus proche
		BlockPos vers = but;
		if (!portes.isEmpty() && ici.distanceSq(but) > 36) {
			Path tout = ici.distanceSq(but) < 40 * 40 ? m.getNavigator().getPathToPos(but, 2) : null;
			if (tout == null || !tout.reachesTarget()) {
				double mieux = Double.MAX_VALUE;
				for (BlockPos q : portes) {
					double n = Math.sqrt(q.distanceSq(ici)) + Math.sqrt(q.distanceSq(but));
					if (n < mieux && q.distanceSq(ici) > 9) {
						mieux = n;
						vers = q;
					}
				}
				if (Math.sqrt(vers.distanceSq(but)) > Math.sqrt(ici.distanceSq(but)) + 4)
					vers = but; // deja a l'interieur
			}
		}
		marcher(w, m, vers, 1.05);
		return false;
	}

	/** Devant un mur ou une porte fermee : les plus agiles grimpent, les autres cognent. */
	private static void forcer(ServerWorld w, Territoires.Cite c, Pillard p, MobEntity m, BlockPos mur) {
		BlockPos ici = m.getPosition();
		m.getLookController().setLookPosition(mur.getX() + 0.5, mur.getY() + 1, mur.getZ() + 0.5);
		m.swingArm(net.minecraft.util.Hand.MAIN_HAND);
		EntityType<?> t = m.getType();
		boolean agile = t == Gobelins.rodeur || t == Gobelins.egorgeur || t == Gobelins.larbin && (m.getUniqueID().getLeastSignificantBits() & 3) == 0;
		if (agile && ++p.grimpe >= 4) {
			p.grimpe = 0;
			int dx = mur.getX() - ici.getX(), dz = mur.getZ() - ici.getZ();
			boolean enX = Math.abs(dx) >= Math.abs(dz);
			CompoundNBT g = new CompoundNBT();
			g.putLong("fin", w.getGameTime() + 240);
			g.putInt("dx", enX ? Integer.signum(dx) : 0);
			g.putInt("dz", enX ? 0 : Integer.signum(dz));
			g.putDouble("x", m.getPosX());
			g.putDouble("y", m.getPosY());
			g.putDouble("z", m.getPosZ());
			if (dx != 0 || dz != 0)
				m.getPersistentData().put(GRIMPE, g);
			w.playSound(null, ici, SoundEvents.BLOCK_LADDER_STEP, SoundCategory.HOSTILE, 1.5F, 0.7F);
			return;
		}
		if (Murs.frapper(w, c, mur, 2 + (int) m.getAttributeValue(Attributes.ATTACK_DAMAGE) / 2))
			p.arret = 0;
	}

	/** Celui qui grimpe : il monte le long du mur, passe par-dessus et retombe de l'autre cote. */
	@SubscribeEvent
	public static void grimper(LivingEvent.LivingUpdateEvent e) {
		LivingEntity m = e.getEntityLiving();
		if (m.world.isRemote || !(m instanceof Gobelin) || !m.getPersistentData().contains(GRIMPE))
			return;
		CompoundNBT g = m.getPersistentData().getCompound(GRIMPE);
		int dx = g.getInt("dx"), dz = g.getInt("dz");
		double fait = (m.getPosX() - g.getDouble("x")) * dx + (m.getPosZ() - g.getDouble("z")) * dz;
		if (m.world.getGameTime() > g.getLong("fin") || fait > 2 && m.isOnGround() && m.getPosY() < g.getDouble("y") + 2.5) {
			m.getPersistentData().remove(GRIMPE);
			return;
		}
		((MobEntity) m).getNavigator().clearPath();
		m.fallDistance = 0;
		boolean mur = !m.world.hasNoCollisions(m, m.getBoundingBox().offset(dx * 0.35, 0, dz * 0.35));
		m.setMotion(dx * 0.16, mur ? 0.18 : Math.min(0, m.getMotion().y), dz * 0.16);
	}

	/** Avance vers la, par bouts de vingt blocs : un chemin plus long ne se calcule pas. */
	private static void marcher(ServerWorld w, MobEntity m, BlockPos vers, double vitesse) {
		double dx = vers.getX() + 0.5 - m.getPosX(), dz = vers.getZ() + 0.5 - m.getPosZ(), d = Math.sqrt(dx * dx + dz * dz);
		if (d > 24 || vers.getY() <= 0) {
			double k = Math.min(1, 20 / Math.max(1, d));
			int x = (int) Math.floor(m.getPosX() + dx * k), z = (int) Math.floor(m.getPosZ() + dz * k);
			if (!w.isBlockLoaded(new BlockPos(x, 64, z)))
				return;
			vers = new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
		}
		m.getNavigator().tryMoveToXYZ(vers.getX() + 0.5, vers.getY(), vers.getZ() + 0.5, vitesse);
	}

	/** Il se sert, et s'enfuit avec. */
	private void piller(ServerWorld w, Territoires.Cite c, Pillard p, MobEntity m) {
		p.fuit = true;
		p.arret = 0;
		if (!exercice) {
			Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
			List<ItemStack> l = e == null || !Terrain.charge(w, e) ? new ArrayList<>() : Metiers.prendre(w, e, s -> HASARD.nextInt(4) == 0, 24);
			if (l.isEmpty() && e != null && Terrain.charge(w, e))
				l = Metiers.prendre(w, e, s -> true, 24);
			if (!l.isEmpty())
				p.sac = l.get(0);
			for (int i = 1; i < l.size(); i++) { // il n'a qu'un sac : le reste retourne au coffre
				ItemStack s = Metiers.ranger(w, e, l.get(i));
				if (!s.isEmpty())
					net.minecraft.block.Block.spawnAsEntity(w, m.getPosition(), s);
			}
			p.pieces = Math.min(60, (c.registre.eco.tresor + 19) / 20);
			c.registre.eco.tresor -= p.pieces;
		}
		w.playSound(null, m.getPosition(), SoundEvents.ENTITY_WITCH_CELEBRATE, SoundCategory.HOSTILE, 1.5F, 1.4F);
		dire(w, c, TextFormatting.RED + "Un gobelin s'enfuit avec " + (p.sac.isEmpty() ? exercice ? "un faux butin" : "quelques pièces" : p.sac.getCount() + " " + p.sac.getDisplayName().getString()) + " : rattrape-le !");
	}

	/** Un pillard tombe : ce qu'il avait pris revient. */
	private static void rendre(ServerWorld w, Territoires.Cite c, Pillard p, BlockPos ou) {
		c.registre.eco.tresor += p.pieces;
		p.pieces = 0;
		if (!p.sac.isEmpty())
			net.minecraft.block.Block.spawnAsEntity(w, ou, p.sac);
		p.sac = ItemStack.EMPTY;
	}

	/** La tour de garde tire sur ce qu'elle voit. */
	private void tirer(ServerWorld w, Territoires.Cite c, Chantier ch) {
		if (c.habitants.stream().noneMatch(h -> h.poste == ch.id))
			return;
		double x = ch.coin.getX() + ch.largeur() / 2.0, z = ch.coin.getZ() + ch.profondeur() / 2.0;
		double y = w.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING, (int) x, (int) z) + 1.5, loin = 24 + 6 * ch.niveauUtile();
		LivingEntity t = null;
		for (LivingEntity e : ennemis(w))
			if (e.getDistanceSq(x, e.getPosY(), z) < loin * loin && (t == null || e.getDistanceSq(x, y, z) < t.getDistanceSq(x, y, z)))
				t = e;
		if (t != null)
			fleche(w, null, x, y, z, t, 2.5 + ch.niveauUtile());
	}

	static void fleche(ServerWorld w, LivingEntity tireur, double x, double y, double z, LivingEntity t, double degats) {
		ArrowEntity f = new ArrowEntity(w, x, y, z);
		f.setShooter(tireur);
		f.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
		double dx = t.getPosX() - x, dz = t.getPosZ() - z, d = Math.sqrt(dx * dx + dz * dz), dy = t.getPosYEye() - 0.3 - y + d * 0.06;
		f.shoot(dx, dy, dz, 2.4F, 1.5F);
		f.setDamage(degats / 2.4);
		w.addEntity(f);
		w.playSound(null, x, y, z, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.NEUTRAL, 1, 1);
	}

	private void finir(ServerWorld w, Territoires.Cite c, boolean arret) {
		for (Pillard p : bande.values()) {
			Entity e = w.getEntityByUuid(p.id);
			if (e != null)
				e.remove();
			rendre(w, c, p, c.pos.up());
		}
		bande.clear();
		etat = CALME;
		Murs.herses(w, c, false);
		boolean faux = exercice, gagne = enfuis * 4 <= debut;
		exercice = false;
		dernier = (faux ? "Exercice" : gagne ? "Victoire" : "Défaite") + " : " + tombes + (tombes > 1 ? " gobelins tombés, " : " gobelin tombé, ") + enfuis + (enfuis > 1 ? " enfuis." : " enfui.");
		if (arret)
			return;
		if (faux) {
			dire(w, c, TextFormatting.GOLD + "⚔ Fin de l'exercice. " + TextFormatting.WHITE + tombes + " tombés, " + enfuis + " passés sur " + debut + ". " + (gagne ? "Ta cité tiendrait bon." : "Renforce tes défenses : des gardes, des aventuriers, un mur."));
			return;
		}
		prochain = Economie.jour(w) + 5 + HASARD.nextInt(3);
		int prime = gagne ? 4 * force : 0;
		if (gagne)
			gagnes++;
		else
			perdus++;
		c.registre.eco.tresor += prime;
		if (gagne)
			Gardes.victoire(w, c, force);
		for (Habitant h : c.habitants)
			h.humeur(gagne ? 8 : -8);
		dire(w, c, (gagne ? TextFormatting.GREEN + "⚔ Ta cité a tenu bon ! " : TextFormatting.RED + "⚔ Ta cité a été pillée. ") + TextFormatting.WHITE + tombes + " gobelins tombés, " + enfuis + " enfuis."
				+ (prime > 0 ? " Prime du trésor : +" + Territoires.montant(prime) + "." : " Renforce tes défenses avant leur retour."));
		w.playSound(null, c.pos.up(4), gagne ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.NEUTRAL, 2, 1);
		Territoires.garder(w.getServer());
	}

	// ---------------------------------------------------------------- les gobelins des raids

	static boolean faux(Entity e) {
		return e != null && e.getPersistentData().getBoolean(FAUX);
	}

	/** Un gobelin oublie par un raid fini (zone dechargee, partie quittee) ne revient pas. */
	@SubscribeEvent
	public static void retour(EntityJoinWorldEvent e) {
		if (e.getWorld().isRemote || !e.getEntity().getPersistentData().getBoolean(MARQUE) || e.getWorld().getServer() == null)
			return;
		for (Territoires.Cite c : Territoires.cites(e.getWorld().getServer()))
			if (c.registre.raids.bande.containsKey(e.getEntity().getUniqueID()))
				return;
		e.setCanceled(true);
	}

	/** A l'exercice, on ne tue personne. */
	@SubscribeEvent
	public static void coup(LivingHurtEvent e) {
		if (faux(e.getSource().getTrueSource()) && e.getAmount() >= e.getEntityLiving().getHealth() - 1) {
			e.setAmount(Math.max(0, e.getEntityLiving().getHealth() - 1));
			if (e.getAmount() <= 0)
				e.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void butin(LivingDropsEvent e) {
		if (faux(e.getEntityLiving()))
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void experience(LivingExperienceDropEvent e) {
		if (faux(e.getEntityLiving()))
			e.setCanceled(true);
	}
}
