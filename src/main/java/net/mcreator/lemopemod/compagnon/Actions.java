package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.HopperTileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.ArrayDeque;

/**
 * Les actions de base de tous les compagnons, notees par le {@link Cerveau}. Ordre de grandeur des notes :
 * reflexes 0,95-1 ; combat 0,6-0,9 ; tache ordonnee 0,7 ; suivre 0,4-0,6 ; travail, eclairer, apporter 0,4 ;
 * ramasser 0,35 ; garde 0,15-0,5 ; flaner, repos 0,03-0,05.
 */
public final class Actions {
	private Actions() {
	}

	static void socle(Compagnon c, List<Cerveau.Action> l) {
		l.add(new Esquiver(c));
		l.add(new Reculer(c));
		l.add(new Combattre(c));
		l.add(new Suivre(c));
		l.add(new Garder(c));
		l.add(new Deposer(c));
		l.add(new FaireMission(c));
		l.add(new Travailler(c));
		l.add(new Eclairer(c));
		l.add(new Apporter(c));
		l.add(new Ramasser(c));
		l.add(new Flaner(c));
		l.add(new Repos(c));
	}

	static void aller(Compagnon c, double x, double y, double z, double v) {
		c.getNavigator().tryMoveToXYZ(x, y, z, v);
	}

	// ====================================================================== reflexes
	/** Un creeper allume tout pres : on s'ecarte, quoi qu'on fasse. */
	static class Esquiver extends Cerveau.Action {
		private CreeperEntity danger;
		private int duree;

		Esquiver(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			if (this.danger != null && this.danger.isAlive() && this.duree < 40)
				return 1F;
			this.danger = null;
			for (CreeperEntity k : c.world.getEntitiesWithinAABB(CreeperEntity.class, c.getBoundingBox().grow(5, 3, 5), CreeperEntity::isAlive))
				if (k.getCreeperState() > 0) {
					this.danger = k;
					return 1F;
				}
			return 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
		}

		@Override
		public boolean tick() {
			if (this.danger == null || !this.danger.isAlive() || ++this.duree > 40)
				return false;
			if (this.duree % 8 == 1) {
				Vector3d v = c.getPositionVec().subtract(this.danger.getPositionVec());
				v = v.lengthSquared() < 0.01 ? new Vector3d(1, 0, 0) : v.normalize();
				aller(c, c.getPosX() + v.x * 7, c.getPosY(), c.getPosZ() + v.z * 7, 1.5);
			}
			return c.getDistanceSq(this.danger) < 7 * 7;
		}

		@Override
		public byte intention() {
			return Cerveau.I_ESQUIVE;
		}
	}

	/** Cassee (moins d'un quart de vie) : rompt le combat, revient derriere son maitre et s'auto-repare 10 s. */
	static class Reculer extends Cerveau.Action {
		private int duree, prochain;

		Reculer(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			if (c.enRepli())
				return 0.95F;
			LivingEntity m = c.getOwner();
			boolean combat = c.getAttackTarget() != null || c.ticksExisted - c.getRevengeTimer() < 60;
			return (m != null || c.missionActive()) && combat && c.ticksExisted >= this.prochain && c.getHealth() < c.getMaxHealth() * 0.25F ? 0.95F : 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
			c.repli(true);
			c.setAttackTarget(null);
			c.dire("repli");
		}

		@Override
		public boolean tick() {
			LivingEntity m = c.getOwner();
			if (m == null && !c.missionActive() || ++this.duree > 200 || c.getHealth() > c.getMaxHealth() * 0.6F)
				return false;
			// auto-reparation : 2 PV par seconde
			if (this.duree % 10 == 0) {
				c.heal(1.0F);
				if (c.world instanceof ServerWorld)
					((ServerWorld) c.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, c.getPosX(), c.getPosY() + 1.2, c.getPosZ(), 2, 0.3, 0.4, 0.3, 0);
			}
			if (c.missionActive())
				return true; // loin de toi : elle se repare sur place
			Vector3d v = m.getLookVec();
			if (this.duree % 10 == 1)
				aller(c, m.getPosX() - v.x * 2.5, m.getPosY(), m.getPosZ() - v.z * 2.5, 1.35);
			return true;
		}

		@Override
		public void fin() {
			c.repli(false);
			this.prochain = c.ticksExisted + 400;
		}

		@Override
		public byte intention() {
			return Cerveau.I_RECULE;
		}

		@Override
		public BlockPos but() {
			LivingEntity m = c.missionActive() ? null : c.getOwner();
			return m == null ? null : m.getPosition();
		}
	}

	// ====================================================================== combat
	/**
	 * Corps a corps. Si le maitre se bat deja contre la cible, elle la prend a revers (cote oppose) : les deux frappent
	 * sans se gener. Contre un creeper, elle garde ses distances (les compagnons a distance le tirent).
	 */
	static class Combattre extends Cerveau.Action {
		private int recharge, chemin;

		Combattre(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			LivingEntity t = c.getAttackTarget();
			return t != null && t.isAlive() ? 0.6F + 0.3F * c.agressivite() : 0;
		}

		@Override
		public void debut() {
			this.chemin = 0;
		}

		@Override
		public boolean tick() {
			LivingEntity t = c.getAttackTarget();
			if (t == null || !t.isAlive())
				return false;
			c.getLookController().setLookPositionWithEntity(t, 30F, 30F);
			if (this.recharge > 0)
				this.recharge--;
			double d = c.getDistanceSq(t);
			if (t instanceof CreeperEntity) {
				if (d < 6 * 6 && --this.chemin <= 0) {
					this.chemin = 10;
					Vector3d v = c.getPositionVec().subtract(t.getPositionVec()).normalize();
					aller(c, c.getPosX() + v.x * 5, c.getPosY(), c.getPosZ() + v.z * 5, 1.3);
				}
				return true;
			}
			double portee = 4.0 + t.getWidth() * t.getWidth() + c.porteeBonus();
			// prise a revers quand le maitre est deja au contact
			LivingEntity m = c.getOwner();
			Vector3d vise = t.getPositionVec();
			if (m != null && m.getDistanceSq(t) < 4 * 4) {
				Vector3d dir = t.getPositionVec().subtract(m.getPositionVec());
				dir = new Vector3d(dir.x, 0, dir.z);
				if (dir.lengthSquared() > 0.01)
					vise = vise.add(dir.normalize().scale(1.2 + t.getWidth() * 0.5));
			}
			boolean auContact = d <= portee * 0.8 && vise.squareDistanceTo(c.getPositionVec()) < 1.5 * 1.5;
			if (auContact)
				c.getNavigator().clearPath();
			else if (--this.chemin <= 0) {
				this.chemin = 8;
				if (!c.getNavigator().tryMoveToXYZ(vise.x, vise.y, vise.z, 1.3))
					c.getNavigator().tryMoveToEntityLiving(t, 1.3);
			}
			if (d <= portee && this.recharge <= 0 && c.getEntitySenses().canSee(t)) {
				c.swingArm(Hand.MAIN_HAND);
				c.attackEntityAsMob(t);
				this.recharge = c.cadenceEffective();
			}
			return true;
		}

		@Override
		public void fin() {
			c.getNavigator().clearPath();
		}

		@Override
		public byte intention() {
			LivingEntity t = c.getAttackTarget();
			return t != null && Cerveau.gibier(t) ? Cerveau.I_CHASSE : Cerveau.I_COMBAT;
		}

		@Override
		public BlockPos but() {
			LivingEntity t = c.getAttackTarget();
			return t == null ? null : t.getPosition();
		}
	}

	// ====================================================================== deplacements
	/** Suit son maitre a sa place : un peu en retrait, sur le cote (chaque compagnon de son cote). */
	static class Suivre extends Cerveau.Action {
		private int chemin;

		Suivre(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			LivingEntity m = c.getOwner();
			if (m == null || c.ordre() == Compagnon.TENIR || c.aUneTache() || c.missionActive())
				return 0;
			double d = Math.sqrt(c.getDistanceSq(m));
			switch (c.ordre()) {
				case Compagnon.PRUDENTE :
					return d > 3.0 ? 0.55F : 0;
				case Compagnon.AUTONOME :
					return d > Compagnon.RAYON_AUTONOME * 1.5 ? 0.8F : d > Compagnon.RAYON_AUTONOME ? 0.5F : 0;
				default :
					return d > 10 ? 0.6F : d > 4.5 ? 0.4F : 0;
			}
		}

		private Vector3d place(LivingEntity m) {
			Vector3d v = m.getLookVec();
			v = new Vector3d(v.x, 0, v.z);
			v = v.lengthSquared() < 0.01 ? new Vector3d(0, 0, 1) : v.normalize();
			double cote = (c.getEntityId() % 2 == 0 ? 1.8 : -1.8);
			return new Vector3d(m.getPosX() - v.x * 1.4 - v.z * cote, m.getPosY(), m.getPosZ() - v.z * 1.4 + v.x * cote);
		}

		@Override
		public void debut() {
			this.chemin = 0;
		}

		@Override
		public boolean tick() {
			LivingEntity m = c.getOwner();
			if (m == null)
				return false;
			double d = c.getDistanceSq(m);
			if (d > 22 * 22 && !m.isPassenger() && c.teleporterPres(m.getPosition()))
				return false;
			Vector3d p = place(m);
			if (c.getPositionVec().squareDistanceTo(p) < 1.2 * 1.2)
				return false;
			c.getLookController().setLookPositionWithEntity(m, 10F, 40F);
			if (--this.chemin <= 0) {
				this.chemin = 10;
				double v = d > 8 * 8 || m.isSprinting() ? 1.35 : 1.05;
				if (!c.getNavigator().tryMoveToXYZ(p.x, p.y, p.z, v))
					c.getNavigator().tryMoveToEntityLiving(m, v);
			}
			return true;
		}

		@Override
		public byte intention() {
			return Cerveau.I_SUIT;
		}

		@Override
		public BlockPos but() {
			LivingEntity m = c.getOwner();
			return m == null ? null : m.getPosition();
		}
	}

	/** Tenir la position : revient a son poste, lames au clair, et surveille. */
	static class Garder extends Cerveau.Action {
		Garder(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			BlockPos p = c.poste();
			if (c.ordre() != Compagnon.TENIR || p == null)
				return 0;
			return c.getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) > 1.6 * 1.6 ? 0.5F : 0.15F;
		}

		@Override
		public boolean tick() {
			BlockPos p = c.poste();
			if (p == null)
				return false;
			if (c.getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) > 1.6 * 1.6) {
				if (c.getNavigator().noPath())
					aller(c, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 1.15);
			} else {
				c.getNavigator().clearPath();
				if (c.ticksExisted % 60 == 0)
					c.getLookController().setLookPosition(c.getPosX() + c.getRNG().nextGaussian() * 6, c.getPosYEye(), c.getPosZ() + c.getRNG().nextGaussian() * 6,
							10F, 30F);
			}
			return true;
		}

		@Override
		public byte intention() {
			return Cerveau.I_GARDE;
		}

		@Override
		public BlockPos but() {
			return c.poste();
		}
	}

	/** Mode autonome sans travail : fait un tour dans les environs (jamais loin du maitre). */
	static class Flaner extends Cerveau.Action {
		private int duree;

		Flaner(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			return c.ordre() == Compagnon.AUTONOME && !c.aUneTache() ? 0.05F : 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
			Vector3d v = RandomPositionGenerator.findRandomTarget(c, 10, 4);
			LivingEntity m = c.getOwner();
			if (v != null && (m == null || m.getDistanceSq(v.x, v.y, v.z) < Compagnon.RAYON_AUTONOME * Compagnon.RAYON_AUTONOME))
				aller(c, v.x, v.y, v.z, 0.9);
		}

		@Override
		public boolean tick() {
			return ++this.duree < 200 && !c.getNavigator().noPath();
		}

		@Override
		public byte intention() {
			return Cerveau.I_FLANE;
		}
	}

	/** Rien a faire : regarde son maitre (ou autour d'elle). */
	static class Repos extends Cerveau.Action {
		Repos(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			return 0.03F;
		}

		@Override
		public boolean tick() {
			LivingEntity m = c.getOwner();
			if (m != null && c.getDistanceSq(m) < 10 * 10)
				c.getLookController().setLookPositionWithEntity(m, 10F, 40F);
			return true;
		}

		@Override
		public byte intention() {
			return Cerveau.I_REPOS;
		}
	}

	// ====================================================================== butin et coffres
	/** Ramasse le butin qui traine et le range dans son sac (pas ce que le maitre a jete expres). */
	static class Ramasser extends Cerveau.Action {
		private ItemEntity vise;
		private int attente, duree;

		Ramasser(Compagnon c) {
			super(c);
		}

		private boolean bon(ItemEntity ie) {
			LivingEntity m = c.getOwner();
			return ie.isAlive() && ie.ticksExisted > 30 && !ie.getItem().isEmpty()
					&& (m == null || ie.getThrowerId() == null || !ie.getThrowerId().equals(m.getUniqueID()));
		}

		@Override
		public float note() {
			if (c.ordre() == Compagnon.TENIR || c.getAttackTarget() != null || c.sacPlein())
				return 0;
			if (this.vise != null && this.vise.isAlive())
				return 0.35F;
			if (--this.attente > 0)
				return 0;
			this.attente = 4;
			LivingEntity m = c.getOwner();
			double lim = c.ordre() == Compagnon.AUTONOME ? Compagnon.RAYON_AUTONOME : 14;
			if (m != null && !c.aUneTache() && c.getDistanceSq(m) > lim * lim)
				return 0;
			this.vise = null;
			double best = Double.MAX_VALUE;
			for (ItemEntity ie : c.world.getEntitiesWithinAABB(ItemEntity.class, c.getBoundingBox().grow(8, 3, 8), this::bon)) {
				double d = c.getDistanceSq(ie);
				if (d < best) {
					best = d;
					this.vise = ie;
				}
			}
			return this.vise != null ? 0.35F : 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
			if (this.vise != null)
				c.getNavigator().tryMoveToEntityLiving(this.vise, 1.15);
		}

		@Override
		public boolean tick() {
			if (this.vise == null || !this.vise.isAlive() || ++this.duree > 200)
				return false;
			if (c.getDistanceSq(this.vise) < 2.2 * 2.2) {
				for (ItemEntity ie : c.world.getEntitiesWithinAABB(ItemEntity.class, c.getBoundingBox().grow(2.2, 1.0, 2.2), this::bon)) {
					ItemStack reste = c.ranger(ie.getItem().copy(), false);
					if (reste.isEmpty())
						ie.remove();
					else
						ie.setItem(reste);
				}
				if (c.sacPlein())
					c.dire("plein");
				this.vise = null;
				return false;
			}
			if (c.getNavigator().noPath() && this.duree % 10 == 0)
				c.getNavigator().tryMoveToEntityLiving(this.vise, 1.15);
			return true;
		}

		@Override
		public byte intention() {
			return Cerveau.I_RAMASSE;
		}

		@Override
		public BlockPos but() {
			return this.vise == null ? null : this.vise.getPosition();
		}
	}

	static boolean rangement(TileEntity te) {
		return te instanceof ChestTileEntity || te instanceof BarrelTileEntity;
	}

	/**
	 * Vide son sac dans un coffre : celui qu'on lui a montre (tache « coffre »), sinon celui dont elle se souvient,
	 * sinon le plus proche de son travail. En travail, des que le sac est plein aux trois quarts.
	 */
	static class Deposer extends Cerveau.Action {
		private BlockPos coffre;
		private int duree, attente;

		Deposer(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			if (c.getAttackTarget() != null || c.sacVide() || c.missionActive())
				return 0;
			boolean ordonne = c.tache() == Compagnon.TACHE_COFFRE;
			if (!ordonne && !(c.remplissage() >= 0.7F && (c.aUneTache() || c.ordre() == Compagnon.AUTONOME)))
				return 0;
			if (this.coffre != null && rangement(c.world.getTileEntity(this.coffre)))
				return ordonne ? 0.75F : 0.6F;
			if (--this.attente > 0)
				return 0;
			this.attente = 8;
			this.coffre = ordonne ? c.lieuTache() : c.coffre();
			if (this.coffre != null && rangement(c.world.getTileEntity(this.coffre)))
				return ordonne ? 0.75F : 0.6F;
			this.coffre = null;
			BlockPos centre = c.aUneTache() ? c.lieuTache() : c.getPosition();
			double best = Double.MAX_VALUE;
			for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-12, -4, -12), centre.add(12, 4, 12))) {
				if (rangement(c.world.getTileEntity(p))) {
					double d = c.getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
					if (d < best) {
						best = d;
						this.coffre = p.toImmutable();
					}
				}
			}
			return this.coffre != null ? 0.6F : 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
			aller(c, coffre.getX() + 0.5, coffre.getY(), coffre.getZ() + 0.5, 1.15);
		}

		@Override
		public boolean tick() {
			if (this.coffre == null || ++this.duree > 400)
				return false;
			BlockPos k = this.coffre;
			if (c.getDistanceSq(k.getX() + 0.5, k.getY() + 0.5, k.getZ() + 0.5) < 2.6 * 2.6) {
				TileEntity te = c.world.getTileEntity(k);
				if (te instanceof IInventory) {
					IInventory entier = HopperTileEntity.getInventoryAtPosition(c.world, k); // un coffre double compte en entier
					vider(c, entier == null ? (IInventory) te : entier, true);
					c.swingArm(Hand.MAIN_HAND);
					c.world.playSound(null, k, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.NEUTRAL, 0.5F, 1.1F);
					c.memoriserCoffre(k);
					c.dire("depot");
					if (c.tache() == Compagnon.TACHE_COFFRE)
						c.finirTache(null);
				}
				return false;
			}
			if (c.getNavigator().noPath() && this.duree % 20 == 0)
				aller(c, k.getX() + 0.5, k.getY(), k.getZ() + 0.5, 1.15);
			return true;
		}

		@Override
		public byte intention() {
			return Cerveau.I_DEPOT;
		}

		@Override
		public BlockPos but() {
			return this.coffre;
		}
	}

	// ====================================================================== missions
	/** Suit le plan de sa {@link Mission}. Seuls les reflexes et le combat passent avant ; puis elle reprend au meme bloc. */
	static class FaireMission extends Cerveau.Action {
		FaireMission(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			return c.missionActive() && c.getAttackTarget() == null && c.maitrePartout() != null ? 0.8F : 0;
		}

		@Override
		public boolean tick() {
			if (!c.missionActive())
				return false;
			c.mission().tick(c);
			return c.missionActive();
		}

		@Override
		public void fin() {
			if (c.mission() != null)
				c.mission().lacher(c);
		}

		@Override
		public byte intention() {
			return c.mission() == null ? Cerveau.I_MINE : c.mission().intention();
		}
	}

	/** Vide le sac (hors reserve, outils et torches) dans un coffre. */
	static void vider(Compagnon c, IInventory coffre, boolean gardePont) {
		for (int i = Compagnon.RESERVE; i < c.sac.getSizeInventory(); i++) {
			ItemStack st = c.sac.getStackInSlot(i);
			if (gardePont && Terrain.blocDePont(st)) {
				gardePont = false; // elle garde un stack de blocs pour ses ponts
				continue;
			}
			if (!st.isEmpty() && !Compagnon.outilDeTravail(st))
				c.sac.setInventorySlotContents(i, HopperTileEntity.putStackInInventoryAllSlots(null, coffre, st, null));
		}
	}

	// ====================================================================== travail de blocs
	/**
	 * Bucheron, mineur, fermier. D'ou vient le travail :
	 * - une tache montree au Ligavox (cet arbre, ce filon, ce champ) : prioritaire ;
	 * - attitude equilibree : elle fait comme son maitre, a cote de lui (il coupe du bois : elle aussi) ;
	 * - attitude autonome : son activite favorite (apprise en le regardant), autour de lui.
	 */
	static class Travailler extends Cerveau.Action {
		private BlockPos bloc;
		private Metier metier;
		private int progres, duree, temps, attente, rien;
		private float noteTrouvee;
		private final ArrayDeque<BlockPos> rates = new ArrayDeque<>();
		/** Le dernier minerai casse : on finit la veine avant d'aller ailleurs (moins d'eparpillement). */
		private BlockPos dernier;
		/** La galerie en cours (voir {@link #prochainDeGalerie}). */
		private BlockPos galerieOrigine, galerieBloc;
		private net.minecraft.util.Direction galerieDir;
		/**
		 * Son chantier (retour du 22 decembre : « elle decroche tres vite, un peu TDAH ») : quand elle se met au travail
		 * parce que tu travailles, elle s'engage a finir la zone, meme si tu passes a autre chose. Le chantier dure 2
		 * minutes, prolonge a chaque bloc casse, et s'arrete quand la zone est vide ou que tu pars trop loin.
		 */
		private Metier chantierMetier;
		private BlockPos chantierCentre;
		private long chantierFin;

		Travailler(Compagnon c) {
			super(c);
		}

		/** Le metier voulu maintenant et sa note (0 si aucun). */
		private float vouloir() {
			if (c.missionActive())
				return 0;
			if (c.ordre() == Compagnon.TENIR && !c.aUneTache())
				return 0;
			int t = c.tache();
			if (t == Memoire.BOIS || t == Memoire.MINE || t == Memoire.CHAMPS) {
				this.metier = Metier.de(t);
				return 0.7F;
			}
			if (c.aUneTache())
				return 0;
			if (chantierActif()) {
				this.metier = this.chantierMetier;
				return 0.5F;
			}
			int a = c.activiteRecente();
			if (c.ordre() == Compagnon.EQUILIBREE && a >= 0 && Metier.de(a) != null) {
				this.metier = Metier.de(a);
				return 0.4F;
			}
			if (c.ordre() == Compagnon.AUTONOME) {
				int f = a >= 0 && Metier.de(a) != null ? a : c.memoire.favori();
				if (Metier.de(f) != null) {
					this.metier = Metier.de(f);
					return 0.4F;
				}
			}
			return 0;
		}

		private boolean chantierActif() {
			if (this.chantierMetier == null || c.world.getGameTime() > this.chantierFin || c.ordre() == Compagnon.TENIR)
				return false;
			LivingEntity m = c.getOwner();
			double lim = c.ordre() == Compagnon.AUTONOME ? Compagnon.RAYON_AUTONOME : 24;
			if (m != null && m.getDistanceSq(this.chantierCentre.getX(), this.chantierCentre.getY(), this.chantierCentre.getZ()) > lim * lim) {
				this.chantierMetier = null; // le maitre est parti : elle le suit
				return false;
			}
			return true;
		}

		/** Le chantier commence (ou se prolonge) la ou elle travaille. */
		private void engager() {
			if (c.aUneTache() || this.metier == null)
				return;
			if (this.chantierMetier != this.metier || !chantierActif()) {
				LivingEntity m = c.getOwner();
				this.chantierCentre = c.ordre() == Compagnon.AUTONOME || m == null ? c.getPosition() : m.getPosition();
				this.chantierMetier = this.metier;
				c.dire("chantier");
			}
			this.chantierFin = c.world.getGameTime() + 2400;
		}

		/** Une interruption (combat, coffre...) ne compte pas : le chantier reprend apres. */
		boolean engage() {
			return c.aUneTache() || chantierActif();
		}

		private BlockPos centre() {
			if (c.aUneTache())
				return c.lieuTache();
			if (chantierActif())
				return this.chantierCentre;
			LivingEntity m = c.getOwner();
			// autonome : elle cherche du travail autour d'elle, tant qu'elle reste a portee de son maitre
			if (c.ordre() == Compagnon.AUTONOME || m == null)
				return c.getPosition();
			return m.getPosition();
		}

		private boolean cible(BlockPos p, BlockState s) {
			if (this.metier.cible(c.world, p, s))
				return this.metier != Metier.MINEUR || c.saitRecolter(s);
			if (p.equals(this.galerieBloc) && Terrain.naturel(c.world, p, s))
				return true;
			// tache de bucheron : tout le tronc de l'arbre montre, meme loin des feuilles
			BlockPos t = c.lieuTache();
			return c.tache() == Memoire.BOIS && t != null && Math.abs(p.getX() - t.getX()) <= 1 && Math.abs(p.getZ() - t.getZ()) <= 1
					&& net.minecraft.tags.BlockTags.LOGS.contains(s.getBlock());
		}

		@Override
		public float note() {
			if (c.getAttackTarget() != null || c.sacPlein()) {
				if (c.sacPlein() && c.aUneTache() && c.ticksExisted % 200 == 0)
					c.dire("plein");
				return 0;
			}
			if (this.bloc != null)
				return this.noteTrouvee;
			if (--this.attente > 0)
				return 0;
			return chercher();
		}

		/** Cherche le prochain bloc a casser (et le garde dans {@link #bloc}) ; renvoie la note, 0 si rien. */
		private float chercher() {
			this.attente = 6;
			float n = vouloir();
			if (n <= 0)
				return 0;
			BlockPos centre = centre();
			int r = c.aUneTache() ? 10 : c.ordre() == Compagnon.AUTONOME ? 14 : 7;
			int y0 = c.aUneTache() ? centre.getY() : (int) Math.floor(c.getPosY());
			if (this.metier == Metier.MINEUR && this.galerieOrigine != null && galerieVoulue()
					&& c.getDistanceSq(this.galerieOrigine.getX(), this.galerieOrigine.getY(), this.galerieOrigine.getZ()) < 40 * 40) {
				// dans sa galerie : elle regarde les murs autour d'elle, a la hauteur de la galerie
				centre = c.getPosition();
				r = 7;
				y0 = this.galerieOrigine.getY();
			}
			BlockPos trouve = null;
			double best = Double.MAX_VALUE;
			boolean mineur = this.metier == Metier.MINEUR;
			this.galerieBloc = null;
			for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(centre.getX() - r, y0 - 3, centre.getZ() - r),
					new BlockPos(centre.getX() + r, y0 + 8, centre.getZ() + r))) {
				if (this.rates.contains(p))
					continue;
				BlockState s = c.world.getBlockState(p);
				if (s.isAir(c.world, p) || !cible(p, s))
					continue;
				double d = c.getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) + Math.abs(p.getY() - y0) * 4.0;
				if (mineur)
					d = -bareme(p, s, y0); // le meilleur score gagne (on garde « plus petit = mieux »)
				if (d < best) {
					best = d;
					trouve = p.toImmutable();
				}
			}
			if (trouve == null && mineur && galerieVoulue()) {
				trouve = prochainDeGalerie(y0);
				this.galerieBloc = trouve;
			}
			if (trouve == null) {
				// tache terminee : plus rien a faire depuis 20 s
				if (c.aUneTache() && ++this.rien >= 13) {
					BlockPos suite = c.remplirCoffre() ? suivant(centre) : null;
					if (suite != null) {
						this.rien = 0;
						c.deplacerTache(suite);
					} else
						c.finirTache("fini");
				}
				if (!c.aUneTache() && chantierActif() && ++this.rien >= 8) {
					this.chantierMetier = null;
					c.dire("chantierfini");
				}
				return 0;
			}
			this.rien = 0;
			this.bloc = trouve;
			this.noteTrouvee = n;
			return n;
		}

		/** Le prochain arbre ou filon, a moins de 24 blocs de l'ancien (le plus proche d'elle). */
		private BlockPos suivant(BlockPos centre) {
			BlockPos best = null;
			double bd = Double.MAX_VALUE;
			for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-24, -6, -24), centre.add(24, 10, 24))) {
				if (this.rates.contains(p))
					continue;
				BlockState s = c.world.getBlockState(p);
				if (s.isAir(c.world, p) || !this.metier.cible(c.world, p, s) || this.metier == Metier.MINEUR && !c.saitRecolter(s))
					continue;
				double d = c.getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
				if (d < bd) {
					bd = d;
					best = p.toImmutable();
				}
			}
			return best;
		}

		@Override
		public void debut() {
			this.progres = 0;
			this.temps = 0;
			if (this.bloc == null)
				return;
			this.duree = duree(this.bloc, c.world.getBlockState(this.bloc));
			aller(c, this.bloc.getX() + 0.5, this.bloc.getY(), this.bloc.getZ() + 0.5, 1.05);
		}

		/**
		 * Le score d'un minerai : sa valeur (Metier.valeurMinerai), moins 3 points par bloc de distance et 5 par bloc de
		 * hauteur a monter ou descendre, plus 40 s'il touche le dernier minerai casse (on finit la veine), plus 10 s'il
		 * est devant elle dans l'axe de la galerie.
		 */
		private double bareme(BlockPos p, BlockState s, int y0) {
			double v = Metier.valeurMinerai(s);
			v -= Math.sqrt(c.getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5)) * 3.0;
			v -= Math.abs(p.getY() - y0) * 5.0;
			if (this.dernier != null && Math.abs(this.dernier.getX() - p.getX()) + Math.abs(this.dernier.getY() - p.getY()) + Math.abs(this.dernier.getZ() - p.getZ()) <= 2)
				v += 40;
			if (this.galerieDir != null && this.galerieOrigine != null) {
				int ax = p.getX() - this.galerieOrigine.getX(), az = p.getZ() - this.galerieOrigine.getZ();
				if (ax * this.galerieDir.getXOffset() + az * this.galerieDir.getZOffset() > 0)
					v += 10;
			}
			return v;
		}

		/** Une galerie seulement pour un filon montre au Ligavox, ou en autonome sous terre ; jamais a la surface. */
		private boolean galerieVoulue() {
			if (c.tache() == Memoire.MINE)
				return true;
			return c.ordre() == Compagnon.AUTONOME && !c.world.canSeeSky(c.getPosition().up());
		}

		/**
		 * Minage en galerie propre (retour du 16 decembre : « elle s'eparpille »). Depuis l'endroit ou elle commence,
		 * elle creuse un couloir de 2 de haut et 20 de long dans la direction du maitre, puis 3 blocs plus loin sur le
		 * cote un couloir parallele, et ainsi de suite (4 couloirs relies par un passage). Les minerais qui
		 * apparaissent dans les murs sont pris au passage grace au bareme. Jamais pres de l'eau ou de la lave.
		 */
		private BlockPos prochainDeGalerie(int y0) {
			if (this.galerieOrigine == null || c.getDistanceSq(this.galerieOrigine.getX(), this.galerieOrigine.getY(), this.galerieOrigine.getZ()) > 40 * 40) {
				LivingEntity m = c.getOwner();
				this.galerieDir = m != null ? m.getHorizontalFacing() : c.getHorizontalFacing();
				this.galerieOrigine = new BlockPos(c.getPosX(), y0, c.getPosZ());
				c.dire("galerie");
			}
			net.minecraft.util.Direction cote = this.galerieDir.rotateY();
			for (int k = 0; k < 4; k++) {
				java.util.List<BlockPos> couloir = new java.util.ArrayList<>();
				if (k > 0)
					for (int j = 1; j <= 3; j++)
						couloir.add(this.galerieOrigine.offset(cote, 3 * (k - 1) + j));
				for (int i = 1; i <= 20; i++)
					couloir.add(this.galerieOrigine.offset(cote, 3 * k).offset(this.galerieDir, i));
				for (BlockPos p : couloir)
					for (int h = 0; h < 2; h++) {
						BlockPos q = p.up(h);
						BlockState s = c.world.getBlockState(q);
						if (s.isAir(c.world, q) || this.rates.contains(q))
							continue;
						if (!Terrain.naturel(c.world, q, s) && !this.metier.cible(c.world, q, s) || pasSur(q))
							return null; // une construction ou un danger : la galerie s'arrete la
						return q;
					}
			}
			return null;
		}

		/** De l'eau ou de la lave juste a cote : on ne creuse pas. */
		private boolean pasSur(BlockPos q) {
			for (net.minecraft.util.Direction d : net.minecraft.util.Direction.values())
				if (!c.world.getFluidState(q.offset(d)).isEmpty())
					return true;
			return false;
		}

		/** Comme un joueur : durete x 30 / vitesse de l'outil. Sans outil, ses mains d'automate valent un outil en bois. */
		private int duree(BlockPos p, BlockState s) {
			if (this.metier == Metier.FERMIER)
				return 10;
			ItemStack outil = c.outilPour(s);
			float v = outil.isEmpty() ? 2.5F : Math.max(2.5F, outil.getDestroySpeed(s));
			return Math.max(4, (int) Math.ceil(Math.max(0F, s.getBlockHardness(c.world, p)) * 30F / v));
		}

		@Override
		public void fin() {
			if (this.bloc != null) {
				c.world.sendBlockBreakProgress(c.getEntityId(), this.bloc, -1);
				if (this.temps >= 300) {
					this.rates.addLast(this.bloc);
					if (this.rates.size() > 32)
						this.rates.removeFirst();
				}
			}
			this.bloc = null;
		}

		@Override
		public boolean tick() {
			BlockPos b = this.bloc;
			if (b == null || this.metier == null || ++this.temps >= 300 || !cible(b, c.world.getBlockState(b)))
				return false;
			c.getLookController().setLookPosition(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 30F, 30F);
			double d = c.getDistanceSq(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5);
			if (d > 3.6 * 3.6) {
				if (c.getNavigator().noPath() && this.temps % 20 == 0)
					aller(c, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 1.05);
				return true;
			}
			c.getNavigator().clearPath();
			this.progres++;
			if (this.progres % 6 == 0)
				c.swingArm(Hand.MAIN_HAND);
			c.world.sendBlockBreakProgress(c.getEntityId(), b, Math.min(9, this.progres * 10 / Math.max(1, this.duree)));
			if (this.progres < this.duree)
				return true;
			BlockState s = c.world.getBlockState(b);
			ItemStack outil = c.outilPour(s);
			boolean galerie = b.equals(this.galerieBloc) && !this.metier.cible(c.world, b, s);
			if (c.world instanceof ServerWorld)
				for (ItemStack st : Block.getDrops(s, (ServerWorld) c.world, b, c.world.getTileEntity(b), c, outil.isEmpty() ? this.metier.outil() : outil))
					if (!galerie || compter(st.getItem()) < 64)
						c.ranger(st, !galerie); // la pierre des galeries : 64 au plus (pour ses ponts), le reste disparait
			if (this.metier == Metier.MINEUR && !galerie)
				this.dernier = b.toImmutable();
			c.user(outil);
			c.world.sendBlockBreakProgress(c.getEntityId(), b, -1);
			c.world.destroyBlock(b, false, c);
			this.metier.apres(c, b, s);
			c.gagnerXp(1);
			this.bloc = null;
			engager();
			// enchaine aussitot sur le bloc suivant, sans rendre la main (avant, elle repartait 1 seconde vers toi entre deux blocs)
			if (c.getAttackTarget() == null && !c.sacPlein() && chercher() > 0) {
				debut();
				return true;
			}
			return false;
		}

		private int compter(Item i) {
			int n = 0;
			for (int k = 0; k < c.sac.getSizeInventory(); k++)
				if (c.sac.getStackInSlot(k).getItem() == i)
					n += c.sac.getStackInSlot(k).getCount();
			return n;
		}

		@Override
		public float engagement() {
			return this.bloc == null ? 0F : this.progres > 0 ? 0.3F : engage() ? 0.2F : 0.1F;
		}

		@Override
		public byte intention() {
			if (this.metier == null)
				return Cerveau.I_MINE;
			return this.metier.habitude == Memoire.BOIS ? Cerveau.I_BOIS : this.metier.habitude == Memoire.CHAMPS ? Cerveau.I_CHAMPS : Cerveau.I_MINE;
		}

		@Override
		public BlockPos but() {
			return this.bloc;
		}
	}

	// ====================================================================== aide au maitre
	/**
	 * Le maitre est dans le noir (grotte, mine) : elle pose une torche a cote de lui. Si elle n'en a pas mais a du
	 * charbon et un baton dans son sac, elle en fabrique quatre.
	 */
	static class Eclairer extends Cerveau.Action {
		private int prochain, duree;

		Eclairer(Compagnon c) {
			super(c);
		}

		private boolean torche() {
			for (int i = 0; i < c.sac.getSizeInventory(); i++)
				if (c.sac.getStackInSlot(i).getItem() == Items.TORCH)
					return true;
			ItemStack charbon = c.prendreDuSac(st -> st.getItem() == Items.COAL || st.getItem() == Items.CHARCOAL);
			if (charbon.isEmpty())
				return false;
			ItemStack baton = c.prendreDuSac(st -> st.getItem() == Items.STICK);
			if (baton.isEmpty() && fabriquerBatons())
				baton = c.prendreDuSac(st -> st.getItem() == Items.STICK);
			if (baton.isEmpty()) {
				c.ranger(charbon, true);
				return false;
			}
			c.ranger(new ItemStack(Items.TORCH, 4), true);
			return true;
		}

		/** Recettes en chaine, comme a l'etabli : une buche donne 4 planches, 2 planches donnent 4 batons. */
		private boolean fabriquerBatons() {
			ItemStack planche = c.prendreDuSac(st -> st.getItem().isIn(net.minecraft.tags.ItemTags.PLANKS));
			if (planche.isEmpty()) {
				ItemStack buche = c.prendreDuSac(st -> st.getItem().isIn(net.minecraft.tags.ItemTags.LOGS));
				if (buche.isEmpty())
					return false;
				c.ranger(new ItemStack(Items.OAK_PLANKS, 4), true);
				planche = c.prendreDuSac(st -> st.getItem() == Items.OAK_PLANKS);
			}
			ItemStack deux = c.prendreDuSac(st -> st.getItem().isIn(net.minecraft.tags.ItemTags.PLANKS));
			if (deux.isEmpty()) {
				c.ranger(planche, true);
				return false;
			}
			c.ranger(new ItemStack(Items.STICK, 4), true);
			c.dire("fabrique");
			return true;
		}

		@Override
		public float note() {
			LivingEntity m = c.missionActive() ? null : c.getOwner();
			if (m == null || c.ordre() == Compagnon.TENIR || c.getAttackTarget() != null || c.ticksExisted < this.prochain || c.ticksExisted % 20 != 0)
				return this.duree > 0 ? 0.45F : 0;
			BlockPos p = m.getPosition();
			if (c.getDistanceSq(m) > 12 * 12 || c.world.canSeeSky(p) || c.world.getLight(p) >= 6)
				return 0;
			if (!torche()) {
				this.prochain = c.ticksExisted + 600;
				return 0;
			}
			return 0.45F;
		}

		@Override
		public void debut() {
			this.duree = 1;
		}

		@Override
		public boolean tick() {
			LivingEntity m = c.getOwner();
			if (m == null || ++this.duree > 120)
				return false;
			if (c.getDistanceSq(m) > 3 * 3) {
				if (this.duree % 10 == 2)
					c.getNavigator().tryMoveToEntityLiving(m, 1.15);
				return true;
			}
			c.getNavigator().clearPath();
			BlockPos ici = c.getPosition();
			for (BlockPos p : BlockPos.getAllInBoxMutable(ici.add(-2, -1, -2), ici.add(2, 1, 2))) {
				if (!c.world.isAirBlock(p) || p.equals(m.getPosition()) || p.equals(m.getPosition().up()))
					continue;
				BlockState t = Blocks.TORCH.getDefaultState();
				if (t.isValidPosition(c.world, p) && c.world.getLight(p) < 8) {
					ItemStack pris = c.prendreDuSac(st -> st.getItem() == Items.TORCH);
					if (pris.isEmpty())
						break;
					c.world.setBlockState(p.toImmutable(), t);
					c.swingArm(Hand.MAIN_HAND);
					c.world.playSound(null, p, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.8F, 1.0F);
					c.dire("eclaire");
					break;
				}
			}
			return false;
		}

		@Override
		public void fin() {
			this.duree = 0;
			this.prochain = c.ticksExisted + 100;
		}

		@Override
		public byte intention() {
			return Cerveau.I_ECLAIRE;
		}
	}

	/** Le maitre construit (attitude equilibree) : s'il pose un bloc qu'elle a dans son sac, elle le lui apporte. */
	static class Apporter extends Cerveau.Action {
		private Item quoi;
		private int prochain, duree;

		Apporter(Compagnon c) {
			super(c);
		}

		@Override
		public float note() {
			if (this.quoi != null)
				return 0.42F;
			LivingEntity m = c.getOwner();
			Item pose = c.blocPoseRecemment();
			if (!(m instanceof PlayerEntity) || pose == null || c.ordre() != Compagnon.EQUILIBREE || c.aUneTache() || c.getAttackTarget() != null
					|| c.ticksExisted < this.prochain || c.ticksExisted % 20 != 0)
				return 0;
			ItemStack main = ((PlayerEntity) m).getHeldItemMainhand();
			if (main.getItem() == pose && main.getCount() > 16)
				return 0;
			for (int i = 0; i < c.sac.getSizeInventory(); i++)
				if (c.sac.getStackInSlot(i).getItem() == pose) {
					this.quoi = pose;
					return 0.42F;
				}
			this.prochain = c.ticksExisted + 100;
			return 0;
		}

		@Override
		public void debut() {
			this.duree = 0;
		}

		@Override
		public boolean tick() {
			LivingEntity m = c.getOwner();
			if (!(m instanceof PlayerEntity) || this.quoi == null || ++this.duree > 200)
				return false;
			if (c.getDistanceSq(m) > 2.5 * 2.5) {
				if (this.duree % 10 == 1)
					c.getNavigator().tryMoveToEntityLiving(m, 1.2);
				return true;
			}
			PlayerEntity p = (PlayerEntity) m;
			for (int i = 0; i < c.sac.getSizeInventory(); i++) {
				ItemStack st = c.sac.getStackInSlot(i);
				if (st.getItem() == this.quoi && p.inventory.addItemStackToInventory(st))
					c.sac.setInventorySlotContents(i, ItemStack.EMPTY);
			}
			c.swingArm(Hand.MAIN_HAND);
			c.world.playSound(null, c.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.5F, 1.3F);
			c.dire("donne");
			return false;
		}

		@Override
		public void fin() {
			this.quoi = null;
			this.prochain = c.ticksExisted + 200;
		}

		@Override
		public byte intention() {
			return Cerveau.I_DONNE;
		}

		@Override
		public BlockPos but() {
			LivingEntity m = c.getOwner();
			return m == null ? null : m.getPosition();
		}
	}
}
