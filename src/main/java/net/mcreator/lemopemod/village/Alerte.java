package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IAngerable;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.LemopeBossIA;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Les dangers qui ne sont pas un raid : monstres, geants et boss entres dans la cite. Chaque seconde, la cite compte la force de ce
 * qu'elle voit et celle de ses defenseurs. Une petite menace revient au garde de service. Au-dela, c'est l'alerte generale : le joueur est
 * prevenu, les gardes et les aventuriers se rassemblent puis attaquent ensemble, les autres s'abritent. Les habitants braves ne prennent
 * une arme qu'en dernier recours. Rien n'est sauvegarde : au retour, on regarde de nouveau.
 */
public final class Alerte {
	/** Ce qui n'attaque personne, meme si le jeu le range parmi les monstres (sorts, montures, œufs, bêtes apprivoisees). */
	private static final Set<String> PAISIBLES = new HashSet<>(Arrays.asList("oeufpapillon", "cadopet", "tortuegeant", "squelettepacifie", "champi"));
	/** Montures, élémentaires et squelettes tranquilles : inoffensifs tant qu'ils ne s'en prennent à personne. */
	private static final Set<String> NEUTRES = new HashSet<>(Arrays.asList("char_wylkroms", "charsquelettique", "chevalier_dromaxe", "chevalier_wylkroms",
			"dromaxe", "dromaxe_squelettique", "wylkroms", "wylkroms_squelettique", "monturesquelettiquenonsquelettique", "monturesquelletique",
			"elementairedair", "elementairedebois", "elementairedemort", "elementairedetemps", "elementairedetenebre", "elementairedeterre",
			"elemetaireacier", "elementaireeau", "elementairedespectresecondversion", "empereurdessquelettespassif", "minisquelettefermier"));
	/** Temps pour se rassembler ; au-dela de LONG, on arrete de se cacher ; entre deux grands messages. */
	private static final int RASSEMBLER = 200, LONG = 4800, SILENCE = 1200;
	/** En dessous de cette force, le garde de service suffit. */
	private static final double PETITE = 25;

	private final Map<UUID, String> vus = new LinkedHashMap<>();
	private final Map<UUID, Long> ignores = new HashMap<>();
	private List<LivingEntity> ennemis = Collections.emptyList();
	private boolean generale, secours;
	private long debut, dernierCri, calme, rodeur;
	private int vaincus, partis, pertes;
	private String chef = "";
	private double danger, defense;

	/** Toute la cite est-elle sur le pied de guerre ? */
	public boolean generale() {
		return generale;
	}

	/** Les defenseurs ne suffisent pas : les braves s'en melent. */
	boolean secours() {
		return generale && secours;
	}

	public List<LivingEntity> ennemis() {
		return ennemis;
	}

	public String bilan() {
		return "alerte " + generale + " secours " + secours + " ennemis " + ennemis.size() + " danger " + Math.round(danger) + " defense " + Math.round(defense) + " vaincus " + vaincus + " partis " + partis + " pertes " + pertes;
	}

	void perte() {
		if (generale)
			pertes++;
	}

	/** Un volontaire : brave, et sans autre role dans le combat. */
	static boolean volontaire(Territoires.Cite c, Habitant h, long heure) {
		return c.registre.alerte.secours() && h.caractere == Habitant.Caractere.BRAVE && h.aventure == null && h.soins <= 0 && !Raids.defend(c, h, heure);
	}

	/** Dangereux pour la cite ? */
	public static boolean menace(LivingEntity m) {
		if (!(m instanceof MobEntity) || !m.isAlive() || m instanceof HabitantEntity || m.getType().getRegistryName() == null)
			return false;
		LivingEntity cible = ((MobEntity) m).getAttackTarget();
		boolean vise = cible instanceof HabitantEntity || cible instanceof PlayerEntity;
		String n = m.getType().getRegistryName().getPath();
		if (m instanceof TameableEntity)
			return !((TameableEntity) m).isTamed() && vise;
		if (Invocations.AMIS.contains(n) || PAISIBLES.contains(n) || n.startsWith("sort") || n.startsWith("zone") || m.getControllingPassenger() instanceof PlayerEntity)
			return false;
		if (LemopeBossIA.estBoss(m) || !m.isNonBoss())
			return true;
		if (m instanceof RatTribuEntity || m instanceof IAngerable || NEUTRES.contains(n) || n.contains("tortue")) // un peuple ou une bete paisible tant qu'on ne l'enerve pas
			return vise;
		return m instanceof IMob || cible instanceof HabitantEntity;
	}

	/** Boss, ou bete trop grosse pour un garde tout seul. */
	static boolean geant(LivingEntity m) {
		return m.getMaxHealth() > 60 || !m.isNonBoss() || LemopeBossIA.estBoss(m);
	}

	private static double force(double vie, double degats) {
		return Math.sqrt(Math.max(1, vie) * Math.max(1, degats));
	}

	private static double force(LivingEntity m) {
		return force(m.getHealth(), m.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 4 : m.getAttributeValue(Attributes.ATTACK_DAMAGE));
	}

	private static double force(Territoires.Cite c, Habitant h) {
		if (h.aventure != null)
			return force(h.vie, 2 + Aventurier.degats(h.aventure.arme, h.aventure.classe) * 0.5 + h.aventure.stat(h.aventure.classe.principale) * 0.35);
		Chantier ch = Metiers.poste(c, h);
		int tour = ch == null ? 1 : ch.niveauUtile();
		if (h.garde != null && ch != null && ch.bat == Batiment.GARDE) // un point d'armure allonge la vie d'environ 4 %
			return force(h.vie * (1 + 0.04 * Math.min(25, h.garde.armure(tour))), h.garde.degats(tour));
		return force(h.vie, 3 + 3 * tour);
	}

	/** Pres d'un batiment, et pas sous terre. */
	private static boolean dedans(ServerWorld w, Territoires.Cite c, LivingEntity m) {
		int x = MathHelper.floor(m.getPosX()), z = MathHelper.floor(m.getPosZ());
		boolean pres = Math.abs(x - c.pos.getX()) < 24 && Math.abs(z - c.pos.getZ()) < 24, dans = false;
		for (Chantier ch : c.chantiers) {
			int dx = Math.max(0, Math.max(ch.coin.getX() - x, x - ch.coin.getX() - ch.largeur() + 1)), dz = Math.max(0, Math.max(ch.coin.getZ() - z, z - ch.coin.getZ() - ch.profondeur() + 1));
			pres |= dx < 20 && dz < 20;
			dans |= dx == 0 && dz == 0 && m.getPosY() >= ch.coin.getY() - 1 && m.getPosY() < ch.coin.getY() + 24;
		}
		return pres && (dans || w.canSeeSky(m.getPosition()) || m.getPosY() >= Terrain.sol(w, x, z) - 2);
	}

	// ---------------------------------------------------------------- chaque seconde

	void seconde(ServerWorld w, Territoires.Cite c) {
		long t = w.getGameTime();
		if (c.habitants.isEmpty() || c.registre.raids.combat()) { // un raid a deja ses propres ordres
			ennemis = Collections.emptyList();
			vus.clear();
			generale = secours = false;
			return;
		}
		if (t % 200 < 20)
			ignores.values().removeIf(x -> x < t);
		int r = c.rayon() + 6;
		List<LivingEntity> l = new ArrayList<>();
		danger = 0;
		boolean gros = false;
		LivingEntity pire = null;
		for (LivingEntity m : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c.pos).grow(r, 48, r), Alerte::menace))
			if (!ignores.containsKey(m.getUniqueID()) && dedans(w, c, m)) {
				l.add(m);
				danger += force(m);
				gros |= geant(m);
				if (pire == null || force(m) > force(pire))
					pire = m;
			}
		ennemis = l;
		defense = 0;
		int gardes = 0, aventuriers = 0, autres = 0;
		for (Habitant h : c.habitants)
			if (Raids.defend(c, h, t)) {
				defense += force(c, h);
				if (h.aventure != null)
					aventuriers++;
				else if (Metiers.poste(c, h).bat == Batiment.GARDE)
					gardes++;
				else if (Metiers.poste(c, h).bat == Batiment.FUMOIR)
					autres++;
			}
		int n = gardes + aventuriers + autres;
		for (Map.Entry<UUID, String> x : new ArrayList<>(vus.entrySet()))
			if (l.stream().noneMatch(m -> m.getUniqueID().equals(x.getKey()))) {
				Entity e = w.getEntityByUuid(x.getKey());
				if (e instanceof LivingEntity && !e.isAlive() || morts.remove(x.getKey()))
					vaincus++;
				else if (e != null && dedans(w, c, (LivingEntity) e))
					continue;
				else
					partis++;
				vus.remove(x.getKey());
			}
		if (!generale) {
			if (pire == null)
				return;
			if (!gros && danger <= Math.max(PETITE, defense)) {
				if (t - rodeur > SILENCE * 2 || rodeur == 0) {
					rodeur = t;
					barre(w, c, TextFormatting.YELLOW + nom(pire) + " rôde " + cote(c.pos, pire.getPosition()) + (gardes > 0 ? " : un garde s'en occupe." : " : la cité n'a pas de garde."));
				}
				return;
			}
			generale = true;
			debut = t;
			vaincus = partis = pertes = 0;
			vus.clear();
			morts.clear();
			chef = nom(pire);
			secours = false;
			boolean fort = danger > defense;
			if (t - dernierCri > SILENCE || dernierCri == 0) {
				dernierCri = t;
				int d = (int) Math.sqrt(c.pos.distanceSq(pire.getPosition()));
				dire(w, c, TextFormatting.RED + "⚠ Alerte ! " + TextFormatting.WHITE + chef + (l.size() > 1 ? " et " + (l.size() - 1) + (l.size() > 2 ? " autres monstres sont" : " autre monstre sont") : " est") + " dans la cité, " + cote(c.pos, pire.getPosition()) + ", à " + d
						+ " blocs de l'hôtel de ville. " + TextFormatting.GRAY
						+ (n == 0 ? "Personne ne sait se battre ici : construis une tour de garde. Tout le monde s'abrite."
								: equipe(gardes, aventuriers, autres) + (n > 1 ? " se rassemblent" : " y va") + ", les autres s'abritent." + (fort ? TextFormatting.GOLD + " Il est plus fort qu'eux : viens les aider !" : "")));
			}
			for (int i = 0; i < 3; i++)
				w.playSound(null, c.pos.up(8), SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 4, 0.8F + i * 0.05F);
		}
		for (LivingEntity m : l)
			vus.put(m.getUniqueID(), nom(m));
		if (pire == null) {
			if (++calme >= 4)
				finir(w, c);
			return;
		}
		calme = 0;
		if (!secours && danger > defense && t - debut > 100) {
			secours = true;
			long braves = c.habitants.stream().filter(h -> volontaire(c, h, t)).count();
			if (braves > 0)
				dire(w, c, TextFormatting.GOLD + (braves > 1 ? braves + " habitants courageux prennent" : "Un habitant courageux prend") + " les armes pour aider.");
		}
		if (t - debut > LONG) {
			for (LivingEntity m : l)
				ignores.put(m.getUniqueID(), t + 6000);
			dire(w, c, TextFormatting.YELLOW + "L'alerte est levée, mais " + chef.toLowerCase(java.util.Locale.ROOT) + " rôde encore dans la cité.");
			generale = secours = false;
			vus.clear();
			return;
		}
		barre(w, c, TextFormatting.RED + "Alerte : " + nom(pire) + " " + (int) Math.ceil(pire.getHealth()) + " / " + (int) pire.getMaxHealth() + " PV" + (l.size() > 1 ? " (et " + (l.size() - 1) + ")" : "") + TextFormatting.GRAY + " · " + cote(c.pos, pire.getPosition())
				+ " · " + n + (n > 1 ? " défenseurs" : " défenseur"));
	}

	private void finir(ServerWorld w, Territoires.Cite c) {
		generale = secours = false;
		calme = 0;
		vus.clear();
		dire(w, c, TextFormatting.GREEN + "✔ Fin de l'alerte. " + TextFormatting.WHITE + (vaincus > 0 ? vaincus + (vaincus > 1 ? " monstres vaincus. " : " monstre vaincu. ") : "") + (partis > 0 ? partis + (partis > 1 ? " sont repartis. " : " est reparti. ") : "")
				+ (pertes > 0 ? TextFormatting.RED + "" + pertes + (pertes > 1 ? " habitants sont morts." : " habitant est mort.") : "Personne n'est mort."));
		w.playSound(null, c.pos.up(4), SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.BLOCKS, 2, 1.2F);
		if (vaincus > 0)
			for (Habitant h : c.habitants)
				h.humeur(2);
	}

	private final Set<UUID> morts = new HashSet<>();

	/** Un monstre vient de tomber dans une cite en alerte. */
	void tombe(Entity m) {
		if (vus.containsKey(m.getUniqueID()))
			morts.add(m.getUniqueID());
	}

	// ---------------------------------------------------------------- les ordres

	/** Faut-il encore attendre les autres avant d'attaquer ? Seulement contre plus gros que soi. */
	boolean rassemble(ServerWorld w, HabitantEntity e, LivingEntity m) {
		if (!generale || w.getGameTime() - debut > RASSEMBLER || !geant(m) || e.getDistanceSq(m) < 11 * 11)
			return false;
		for (HabitantEntity h : w.getEntitiesWithinAABB(HabitantEntity.class, m.getBoundingBox().grow(9, 4, 9), HabitantEntity::isAlive))
			if (!h.enVitrine())
				return false; // quelqu'un est en danger : on n'attend pas
		return true;
	}

	/** Entre l'ennemi et l'hotel de ville, a quinze pas de lui. */
	BlockPos ralliement(ServerWorld w, Territoires.Cite c) {
		LivingEntity m = null;
		for (LivingEntity x : ennemis)
			if (x.isAlive() && (m == null || c.pos.distanceSq(x.getPosition()) < c.pos.distanceSq(m.getPosition())))
				m = x;
		if (m == null)
			return c.pos;
		double dx = c.pos.getX() - m.getPosX(), dz = c.pos.getZ() - m.getPosZ(), n = Math.max(1, Math.sqrt(dx * dx + dz * dz)), d = Math.min(15, n);
		int x = MathHelper.floor(m.getPosX() + dx / n * d), z = MathHelper.floor(m.getPosZ() + dz / n * d);
		return new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
	}

	/** Cet endroit est-il trop pres d'un ennemi pour s'y cacher ? */
	boolean expose(BlockPos p) {
		for (LivingEntity m : ennemis)
			if (m.isAlive() && m.getPosition().distanceSq(p) < 12 * 12)
				return true;
		return false;
	}

	// ---------------------------------------------------------------- petites phrases

	private static String equipe(int g, int a, int f) {
		List<String> l = new ArrayList<>();
		if (g > 0)
			l.add(g + (g > 1 ? " gardes" : " garde"));
		if (a > 0)
			l.add(a + (a > 1 ? " aventuriers" : " aventurier"));
		if (f > 0)
			l.add(f + (f > 1 ? " Porcins" : " Porcin"));
		return String.join(", ", l);
	}

	private static String nom(LivingEntity m) {
		String n = TextFormatting.getTextWithoutFormattingCodes(m.getDisplayName().getString());
		return n == null || n.trim().isEmpty() ? "Un monstre" : n.trim();
	}

	static String cote(BlockPos a, BlockPos b) {
		int x = b.getX() - a.getX(), z = b.getZ() - a.getZ();
		return Math.abs(x) > Math.abs(z) ? x > 0 ? "à l'est" : "à l'ouest" : z > 0 ? "au sud" : "au nord";
	}

	private static ServerPlayerEntity maitre(ServerWorld w, Territoires.Cite c) {
		return w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
	}

	private static void dire(ServerWorld w, Territoires.Cite c, String m) {
		ServerPlayerEntity p = maitre(w, c);
		if (p != null)
			p.sendMessage(new StringTextComponent(m), p.getUniqueID());
	}

	private static void barre(ServerWorld w, Territoires.Cite c, String m) {
		ServerPlayerEntity p = maitre(w, c);
		if (p != null)
			p.sendStatusMessage(new StringTextComponent(m), true);
	}
}
