package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IAngerable;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Le cerveau des compagnons (socle commun a tous) : une « IA a notes » (utility AI), comme dans les Sims ou Guild Wars 2.
 *
 * Quatre fois par seconde :
 * 1. il choisit sa cible ({@link #cibler}) : ce qui menace son maitre ou lui, ce que son maitre frappe (assistance),
 *    puis les monstres alentour selon l'attitude. Chaque candidat recoit une note (menace, distance, vie restante...) ;
 * 2. il note chaque {@link Action} possible (combattre, suivre, travailler, ramasser, eclairer...) de 0 a 1 et fait la
 *    meilleure. L'action en cours a un petit bonus pour qu'il ne change pas d'avis sans arret.
 * Les reflexes (esquiver un creeper, se replier quand il est casse) ont les notes les plus hautes : ils passent avant tout.
 *
 * A chaque tick : l'action en cours, puis l'anti-coincement (saut, puis teleportation discrete pres du but ou du maitre).
 * L'action en cours est montree au-dessus de sa tete (icone d'intention).
 *
 * Un nouveau compagnon peut ajouter ses propres actions ({@link Compagnon#ajouterActions}) et regler son profil
 * (agressivite, cadence, attaque a distance).
 */
public class Cerveau extends Goal {
	// ------------------------------------------------------------------ intentions (montrees au-dessus de la tete)
	public static final byte I_REPOS = 0, I_SUIT = 1, I_COMBAT = 2, I_RECULE = 3, I_ESQUIVE = 4, I_GARDE = 5, I_BOIS = 6, I_MINE = 7,
			I_CHAMPS = 8, I_RAMASSE = 9, I_DEPOT = 10, I_ECLAIRE = 11, I_DONNE = 12, I_CHASSE = 13, I_FLANE = 14;
	public static final String[] NOMS_INTENTION = {"au repos", "vous suit", "combat", "se répare", "esquive", "monte la garde", "coupe du bois",
			"mine", "récolte", "ramasse", "range au coffre", "éclaire", "vous apporte des blocs", "chasse", "explore"};
	public static final String[] ICONES = {"•", "•", "⚔", "✚", "!", "⚑", "♣", "⛏", "❀", "✋", "▣",
			"☀", "♦", "➶", "?"};
	public static final int[] COULEURS = {0xBBBBBB, 0xBBBBBB, 0xFF5555, 0x77DDFF, 0xFFAA00, 0xFFD24A, 0x55DD55, 0xB0B0C8, 0xE8E060, 0xDDDDDD,
			0xC8925A, 0xFFE070, 0x66CCFF, 0xE07040, 0xBBBBBB};

	/** Une action possible. Le cerveau les note toutes et fait la meilleure. */
	public abstract static class Action {
		protected final Compagnon c;

		protected Action(Compagnon c) {
			this.c = c;
		}

		/** Note de 0 (impossible / inutile) a 1 (urgent). Appelee 4 fois par seconde : elle doit rester legere. */
		public abstract float note();

		public void debut() {
		}

		/** Un tick de l'action ; false = terminee (le cerveau en choisit une autre). */
		public abstract boolean tick();

		public void fin() {
		}

		public abstract byte intention();

		/** Bonus de constance quand c'est l'action en cours : plus elle est engagee, moins elle se laisse distraire. */
		public float engagement() {
			return 0F;
		}

		/** Ou elle essaie d'aller (pour l'anti-coincement) ; null = elle ne se deplace pas. */
		public BlockPos but() {
			return null;
		}
	}

	private final Compagnon c;
	private final List<Action> actions = new ArrayList<>();
	private Action courante;
	private int prochainChoix;
	private boolean interrompue;
	// anti-coincement
	private Vector3d ancienne = Vector3d.ZERO;
	private int immobile;

	public Cerveau(Compagnon c) {
		this.c = c;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		Actions.socle(c, this.actions);
		c.ajouterActions(this.actions);
	}

	boolean auTravail() {
		for (Action a : this.actions)
			if (a instanceof Actions.Travailler && ((Actions.Travailler) a).engage())
				return true;
		return false;
	}

	public Action courante() {
		return this.courante;
	}

	@Override
	public boolean shouldExecute() {
		return c.actif();
	}

	@Override
	public boolean shouldContinueExecuting() {
		return c.actif();
	}

	@Override
	public void resetTask() {
		if (this.courante != null)
			this.courante.fin();
		this.courante = null;
		c.intention(I_REPOS);
	}

	@Override
	public void tick() {
		if (--this.prochainChoix <= 0) {
			this.prochainChoix = 5;
			cibler();
			choisir();
		}
		if (this.courante != null && !this.courante.tick()) {
			this.courante.fin();
			this.courante = null;
			this.prochainChoix = 0;
			c.intention(I_REPOS);
		}
		if (c.ticksExisted % 20 == 0)
			coincement();
		if (this.courante != null && c.ticksExisted % 5 == 0)
			Terrain.aider(c, this.courante.but(), c.getNavigator().noPath() || this.immobile > 0);
	}

	private void choisir() {
		Action best = null;
		float bn = 0.01F;
		for (Action a : this.actions) {
			float n = a.note();
			if (n <= 0)
				continue;
			if (a == this.courante)
				n += 0.1F + a.engagement(); // constance : on ne change pas d'avis pour un rien
			if (n > bn) {
				bn = n;
				best = a;
			}
		}
		if (best != this.courante) {
			// elle reprend son travail apres une interruption (combat, esquive, reparation) : elle le dit
			if (best instanceof Actions.Travailler && ((Actions.Travailler) best).engage() && (this.courante instanceof Actions.Combattre
					|| this.courante instanceof Actions.Esquiver || this.courante instanceof Actions.Reculer || this.interrompue)) {
				c.dire("reprend");
				this.interrompue = false;
			}
			if (this.courante instanceof Actions.Travailler && best != null && !(best instanceof Actions.Travailler)
					&& ((Actions.Travailler) this.courante).engage() && best.intention() == I_COMBAT)
				this.interrompue = true;
			if (this.courante != null)
				this.courante.fin();
			this.courante = best;
			if (best != null)
				best.debut();
		}
		c.intention(this.courante == null ? I_REPOS : this.courante.intention());
	}

	// ====================================================================== anti-coincement
	/** Toutes les secondes : si elle veut avancer mais ne bouge plus, elle saute, puis se teleporte (triche discrete). */
	private void coincement() {
		Vector3d ici = c.getPositionVec();
		BlockPos but = this.courante == null ? null : this.courante.but();
		boolean veut = but != null && c.getDistanceSq(but.getX() + 0.5, but.getY(), but.getZ() + 0.5) > 3.0 * 3.0;
		if (veut && ici.squareDistanceTo(this.ancienne) < 0.3 * 0.3)
			this.immobile++;
		else
			this.immobile = 0;
		this.ancienne = ici;
		if (this.immobile == 2)
			c.getJumpController().setJumping();
		if (this.immobile >= 4) {
			this.immobile = 0;
			LivingEntity m = c.getOwner();
			boolean versMaitre = m != null && (this.courante instanceof Actions.Suivre || c.getDistanceSq(m) > (c.ordre() == Compagnon.AUTONOME ? 72 * 72 : 24 * 24) && c.ordre() != Compagnon.TENIR
					&& !c.aUneTache());
			if (versMaitre)
				c.teleporterPres(m.getPosition());
			else if (but != null)
				c.teleporterPres(but);
		}
	}

	// ====================================================================== choix de la cible
	/** Un allie du maitre : lui-meme, ce compagnon, un autre compagnon ou un animal apprivoise a lui. */
	static boolean allie(Compagnon c, LivingEntity e) {
		LivingEntity maitre = c.getOwner();
		if (e == null || maitre == null)
			return false;
		if (e == maitre || e == c)
			return true;
		return aLui(e, maitre);
	}

	/**
	 * Cette creature appartient-elle au maitre ? Tous les systemes du mod : animaux apprivoises de Minecraft, chevaux,
	 * familiers du mod (dromaxes, rats, dragons, elfes...) et invocations.
	 */
	static boolean aLui(LivingEntity e, LivingEntity maitre) {
		if (e == null || maitre == null)
			return false;
		if (e instanceof TameableEntity && ((TameableEntity) e).isTamed() && maitre.getUniqueID().equals(((TameableEntity) e).getOwnerId()))
			return true;
		if (e instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity && ((net.minecraft.entity.passive.horse.AbstractHorseEntity) e).isTame()
				&& maitre.getUniqueID().equals(((net.minecraft.entity.passive.horse.AbstractHorseEntity) e).getOwnerUniqueId()))
			return true;
		if (e instanceof net.mcreator.lemopemod.dragon.FamilierGerable && ((net.mcreator.lemopemod.dragon.FamilierGerable) e).estMaitre(maitre))
			return true;
		return maitre instanceof PlayerEntity && net.mcreator.lemopemod.invocation.Invocations.estMaitre(e, (PlayerEntity) maitre);
	}

	static boolean peuple(LivingEntity e) {
		return e instanceof RatTribuEntity;
	}

	/**
	 * Faut-il attaquer ce monstre de soi-meme (sans qu'il menace personne) ?
	 * - les monstres de Minecraft (zombies, squelettes...) : oui, sauf les neutres calmes (endermen, piglins zombifies) ;
	 * - les creatures du mod (tortues, felins, kobolds, peuples...) : seulement si elles attaquent deja un joueur ou un
	 *   animal apprivoise. Une tortue qui se promene n'est pas une ennemie.
	 */
	static boolean hostile(MobEntity m) {
		if (!(m instanceof IMob) || peuple(m))
			return false;
		LivingEntity sa = m.getAttackTarget();
		if (m.getClass().getName().startsWith("net.minecraft."))
			return !(m instanceof IAngerable) || sa instanceof PlayerEntity;
		return sa instanceof PlayerEntity || sa instanceof TameableEntity && ((TameableEntity) sa).isTamed();
	}

	/** On ne frappe jamais : les joueurs, les allies, les porte-armures, les villageois et golems (sauf s'ils attaquent). */
	private boolean interdit(LivingEntity e, LivingEntity maitre) {
		if (e == c || e == maitre || !e.isAlive() || e instanceof PlayerEntity || e instanceof ArmorStandEntity || allie(c, e))
			return true;
		if (e instanceof Compagnon && maitre != null && ((Compagnon) e).getOwner() == maitre)
			return true;
		return !c.canAttack(e);
	}

	/** Note d'une cible possible (0 = ne pas l'attaquer). */
	private double noter(LivingEntity e, LivingEntity maitre, LivingEntity assist, LivingEntity vengeance, LivingEntity agresseur) {
		if (interdit(e, maitre) || c.ignore(e))
			return 0;
		// en mission : un monstre enferme derriere la roche ne compte pas
		if (c.missionActive() && e != agresseur && e != c.cibleOrdonnee && !c.getEntitySenses().canSee(e))
			return 0;
		byte att = c.ordre();
		LivingEntity sa = e instanceof MobEntity ? ((MobEntity) e).getAttackTarget() : null;
		boolean menaceMaitre = maitre != null && (e == vengeance || sa == maitre);
		boolean menaceMoi = e == agresseur || sa == c;
		double s = 0;
		if (e == c.cibleOrdonnee)
			s = 9;
		if (menaceMaitre)
			s = Math.max(s, 6);
		// etape 3, proteger son dos : ce qui menace le maitre par derriere passe en premier
		if (maitre != null && (menaceMaitre || e instanceof MobEntity && hostile((MobEntity) e) && e.getDistanceSq(maitre) < 6 * 6) && derriere(maitre, e))
			s = Math.max(s, 7.5);
		// etape 3, couvrir sa fuite : maitre bien blesse, elle prend ce qui le poursuit
		if (maitre != null && sa == maitre && maitreEnDanger(maitre))
			s = Math.max(s, 8);
		if (e == assist)
			s = Math.max(s, 5 + c.agressivite());
		if (menaceMoi)
			s = Math.max(s, 4.5);
		if (sa != null && sa != c && sa != maitre && allie(c, sa))
			s = Math.max(s, 3);
		if (s == 0 && e == c.getAttackTarget() && gibier(e) && att == Compagnon.AUTONOME)
			s = 1; // la proie en cours de chasse
		// retour du 22 decembre : avec une tache ou un chantier, elle ne part plus chasser les monstres qui passent ;
		// elle ne lache son travail que pour ce qui l'attaque, toi ou elle, ou pour une cible que tu designes
		boolean auTravail = c.aUneTache() || c.engageeAuTravail();
		if (auTravail && s == 0 && e instanceof MobEntity && hostile((MobEntity) e)) {
			double dm = maitre == null ? 99 : Math.sqrt(e.getDistanceSq(maitre));
			if (dm > 4 && Math.sqrt(c.getDistanceSq(e)) > 4)
				return 0;
		}
		boolean calme = s == 0;
		if (calme && (e instanceof AbstractVillagerEntity || e instanceof IronGolemEntity))
			return 0;
		if (calme && att != Compagnon.PRUDENTE && e instanceof MobEntity && hostile((MobEntity) e) && c.getEntitySenses().canSee(e))
			s = 2;
		if (s == 0)
			return 0;
		// limites selon l'attitude et le maitre
		if (s < 9 && !c.dansSaZone(e))
			return 0;
		if (att == Compagnon.PRUDENTE && maitre != null && !menaceMoi && s < 5 && e.getDistanceSq(maitre) > 10 * 10)
			return 0;
		if (maitre != null && c.memoire.maitreArcher() && att != Compagnon.AUTONOME && s < 4 && e.getDistanceSq(maitre) > 12 * 12)
			return 0; // maitre archer : garde du corps
		if (e instanceof CreeperEntity && !c.attaqueADistance() && maitre != null && e.getDistanceSq(maitre) < 7 * 7)
			return 0; // pas de corps a corps avec un creeper pres du maitre
		double d = Math.sqrt(c.getDistanceSq(e));
		if (d > c.porteeDeGarde() + 10 && s < 4)
			return 0;
		s -= d * 0.08;
		s += (1 - e.getHealth() / Math.max(1F, e.getMaxHealth())) * 0.8; // achever ce qui est presque mort
		if (e == c.getAttackTarget())
			s += 1.2; // constance
		return Math.max(0.01, s);
	}

	/** L'ennemi arrive dans le dos du maitre (hors de son champ de vision). */
	static boolean derriere(LivingEntity maitre, LivingEntity e) {
		Vector3d regard = maitre.getLookVec();
		Vector3d vers = e.getPositionVec().subtract(maitre.getPositionVec());
		vers = new Vector3d(vers.x, 0, vers.z);
		if (vers.lengthSquared() < 0.01)
			return false;
		return new Vector3d(regard.x, 0, regard.z).normalize().dotProduct(vers.normalize()) < -0.3;
	}

	/** Le maitre est bien blesse (moins de 35 % de vie) : c'est le moment de couvrir sa retraite. */
	static boolean maitreEnDanger(LivingEntity maitre) {
		return maitre.getHealth() < maitre.getMaxHealth() * 0.35F;
	}

	private int prochaineProvocation, prochainDos;

	/**
	 * Etape 3 (tactique) : quand le maitre est en danger, elle provoque tout ce qui le poursuit pour qu'ils se
	 * retournent contre elle (triche assumee, voir la reponse du 16 decembre), au plus toutes les 2 secondes.
	 */
	private void couvrirLaFuite(LivingEntity maitre) {
		if (maitre == null || !maitreEnDanger(maitre) || c.ticksExisted < this.prochaineProvocation || c.horsService())
			return;
		boolean fait = false;
		for (MobEntity m : c.world.getEntitiesWithinAABB(MobEntity.class, maitre.getBoundingBox().grow(16, 6, 16),
				x -> x.isAlive() && x.getAttackTarget() == maitre && !(x instanceof CreeperEntity) && c.getDistanceSq(x) < 20 * 20)) {
			m.setAttackTarget(c);
			fait = true;
		}
		if (fait) {
			this.prochaineProvocation = c.ticksExisted + 40;
			c.dire("couvre");
		}
	}

	/** Choisit (ou lache) la cible. Pendant un repli, aucune. */
	void cibler() {
		if (c.cibleOrdonnee != null && !c.cibleOrdonnee.isAlive())
			c.cibleOrdonnee = null;
		if (c.enRepli()) {
			c.setAttackTarget(null);
			return;
		}
		LivingEntity maitre = c.getOwner();
		LivingEntity assist = null, vengeance = null, agresseur = null;
		if (maitre != null) {
			if (maitre.ticksExisted - maitre.getLastAttackedEntityTime() < 100)
				assist = maitre.getLastAttackedEntity();
			if (maitre.ticksExisted - maitre.getRevengeTimer() < 100)
				vengeance = maitre.getRevengeTarget();
		}
		if (c.ticksExisted - c.getRevengeTimer() < 100)
			agresseur = c.getRevengeTarget();
		List<LivingEntity> candidats = new ArrayList<>();
		double r = c.porteeDeGarde() + 6;
		candidats.addAll(c.world.getEntitiesWithinAABB(MobEntity.class, c.getBoundingBox().grow(r, 8, r), MobEntity::isAlive));
		if (maitre != null && c.getDistanceSq(maitre) > 8 * 8)
			for (MobEntity m : c.world.getEntitiesWithinAABB(MobEntity.class, maitre.getBoundingBox().grow(12, 6, 12), MobEntity::isAlive))
				if (!candidats.contains(m))
					candidats.add(m);
		LivingEntity[] speciaux = {assist, vengeance, agresseur, c.cibleOrdonnee, c.getAttackTarget()};
		for (LivingEntity e : speciaux)
			if (e != null && !candidats.contains(e) && c.getDistanceSq(e) < 40 * 40)
				candidats.add(e);
		LivingEntity best = null;
		double bs = 0;
		for (LivingEntity e : candidats) {
			double s = noter(e, maitre, assist, vengeance, agresseur);
			if (s > bs) {
				bs = s;
				best = e;
			}
		}
		if (best == null && c.ordre() == Compagnon.AUTONOME && c.memoire.favori() == Memoire.CHASSE && !c.sacPlein())
			best = proie(maitre != null ? maitre.getPosition() : c.getPosition());
		if (best != c.getAttackTarget()) {
			if (best != null && maitre != null && derriere(maitre, best) && c.ticksExisted >= this.prochainDos) {
				this.prochainDos = c.ticksExisted + 200;
				c.dire("dos");
			}
			c.setAttackTarget(best);
		}
		couvrirLaFuite(maitre);
	}

	static boolean gibier(LivingEntity e) {
		return e instanceof net.minecraft.entity.passive.CowEntity || e instanceof net.minecraft.entity.passive.PigEntity
				|| e instanceof net.minecraft.entity.passive.SheepEntity || e instanceof net.minecraft.entity.passive.ChickenEntity
				|| e instanceof net.minecraft.entity.passive.RabbitEntity;
	}

	/** Chasse : une bete adulte, jamais la derniere de son espece (il en laisse toujours deux). */
	private int prochaineChasse;

	private LivingEntity proie(BlockPos centre) {
		if (c.ticksExisted < this.prochaineChasse)
			return null;
		this.prochaineChasse = c.ticksExisted + 30;
		List<AnimalEntity> l = c.world.getEntitiesWithinAABB(AnimalEntity.class, new AxisAlignedBB(centre).grow(42, 8, 42),
				a -> a.isAlive() && gibier(a) && !a.isChild() && !a.hasCustomName() && !(a instanceof TameableEntity));
		AnimalEntity best = null;
		double bd = Double.MAX_VALUE;
		for (AnimalEntity a : l) {
			int meme = 0;
			for (AnimalEntity b : l)
				if (b.getClass() == a.getClass())
					meme++;
			if (meme < 3)
				continue;
			double d = c.getDistanceSq(a);
			if (d < bd) {
				bd = d;
				best = a;
			}
		}
		return best;
	}

	// ====================================================================== outils communs
	/** Un endroit ou se poser : sol solide (pas de lave), deux blocs d'air. */
	static boolean posable(Compagnon c, BlockPos p) {
		BlockState sol = c.world.getBlockState(p.down());
		return sol.isSolid() && !sol.getFluidState().isTagged(net.minecraft.tags.FluidTags.LAVA) && c.world.isAirBlock(p) && c.world.isAirBlock(p.up());
	}

	static void lueur(Compagnon c, double x, double y, double z) {
		if (c.world instanceof ServerWorld)
			((ServerWorld) c.world).spawnParticle(ParticleTypes.END_ROD, x, y + 1, z, 16, 0.3, 0.6, 0.3, 0.04);
	}
}
