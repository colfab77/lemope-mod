package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.HopperTileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.IAngerable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import java.util.List;
import java.util.EnumSet;

/**
 * Le « cerveau » des compagnons : chaque comportement est un petit but (Goal) independant.
 * Priorites (voir {@link Compagnon#registerGoals}) : nager > se replier blesse > combattre > deposer le butin >
 * ramasser > travailler > suivre / tenir le poste > se promener > regarder.
 */
final class IA {
	private IA() {
	}

	/** Est-ce un peuple du mod (elfes, nains, felins, grues, kobolds, fennecs...) qu'on ne doit pas agresser ? */
	static boolean peuple(LivingEntity e) {
		return e instanceof RatTribuEntity;
	}

	/** Un allie du maitre : lui-meme, un compagnon ou un animal apprivoise a lui. */
	static boolean allie(Compagnon c, LivingEntity e) {
		LivingEntity maitre = c.getOwner();
		if (e == null || maitre == null)
			return false;
		if (e == maitre || e == c)
			return true;
		return e instanceof TameableEntity && ((TameableEntity) e).isTamed() && ((TameableEntity) e).getOwner() == maitre;
	}

	/**
	 * Faut-il attaquer ce monstre de soi-meme (sans qu'il nous menace) ?
	 * - les monstres de Minecraft (zombies, squelettes...) : oui, sauf les neutres calmes (endermen, piglins zombifies) ;
	 * - les creatures du mod (tortues, felins, kobolds, peuples...) : seulement s'ils sont deja en train d'attaquer
	 *   un joueur ou un allie. Une tortue qui se promene n'est pas une ennemie.
	 */
	static boolean hostile(MobEntity m) {
		if (!(m instanceof IMob) || peuple(m))
			return false;
		LivingEntity sa = m.getAttackTarget();
		boolean vanilla = m.getClass().getName().startsWith("net.minecraft.");
		if (vanilla)
			return !(m instanceof IAngerable) || sa instanceof PlayerEntity;
		return sa instanceof PlayerEntity || sa instanceof TameableEntity && ((TameableEntity) sa).isTamed();
	}

	// ====================================================================== cibles
	/**
	 * Choix de cible, toutes les demi-secondes :
	 * 1) tout ce qui attaque son maitre ou elle-meme (boss, peuples hostiles compris), sans besoin de le voir ;
	 * 1 bis) tout ce qui attaque un de ses allies (animaux apprivoises du maitre, autres compagnons) ;
 * 2) sinon les monstres visibles autour (voir {@link #hostile}) : jamais une creature calme du mod
 *    (tortues, felins...), jamais un neutre calme, jamais un creeper pres du maitre.
	 * Si le maitre est archer (appris), elle reste garde du corps : seulement ce qui approche du maitre.
	 */
	static class Menace extends Goal {
		private final Compagnon c;
		private LivingEntity choix;
		private int attente;

		Menace(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.TARGET));
		}

		@Override
		public boolean shouldExecute() {
			if (!c.actif() || --this.attente > 0)
				return false;
			this.attente = 10;
			LivingEntity actuelle = c.getAttackTarget();
			LivingEntity maitre = c.getOwner();
			this.choix = null;
			double best = Double.MAX_VALUE;
			boolean urgent = false;
			double rayon = c.porteeDeGarde();
			for (MobEntity m : c.world.getEntitiesWithinAABB(MobEntity.class, c.getBoundingBox().grow(rayon + 6, 8, rayon + 6), MobEntity::isAlive)) {
				if (m == c || m instanceof Compagnon && ((Compagnon) m).getOwner() == maitre)
					continue;
				if (m instanceof TameableEntity && ((TameableEntity) m).isTamed() && ((TameableEntity) m).getOwner() == maitre)
					continue;
				LivingEntity sa = m.getAttackTarget();
				boolean menace = allie(c, sa);
				double d = c.getDistanceSq(m);
				if (menace) {
					if (!urgent || d < best) {
						urgent = true;
						best = d;
						this.choix = m;
					}
					continue;
				}
				if (urgent || !hostile(m) || d > rayon * rayon || !c.getEntitySenses().canSee(m))
					continue;
				if (m instanceof CreeperEntity && maitre != null && m.getDistanceSq(maitre) < 7 * 7)
					continue;
				if (maitre != null && c.memoire.maitreArcher() && m.getDistanceSq(maitre) > 9 * 9)
					continue;
				if (!c.dansSaZone(m))
					continue;
				if (d < best) {
					best = d;
					this.choix = m;
				}
			}
			if (this.choix == null || this.choix == actuelle)
				return false;
			// on ne lache une cible en cours que pour une menace directe
			return actuelle == null || !actuelle.isAlive() || urgent && !(actuelle instanceof MobEntity && ((MobEntity) actuelle).getAttackTarget() == maitre);
		}

		@Override
		public void startExecuting() {
			c.setAttackTarget(this.choix);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return false;
		}
	}

	/** Metier de chasseur : choisit une bete adulte, jamais la derniere de son espece (il en laisse toujours deux). */
	static class Chasse extends Goal {
		private final Compagnon c;
		private AnimalEntity proie;
		private int attente;

		Chasse(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.TARGET));
		}

		static boolean gibier(LivingEntity e) {
			return e instanceof CowEntity || e instanceof PigEntity || e instanceof SheepEntity || e instanceof ChickenEntity || e instanceof RabbitEntity;
		}

		@Override
		public boolean shouldExecute() {
			if (!c.actif() || c.getAttackTarget() != null || c.travailEnCours() != Memoire.CHASSE || --this.attente > 0)
				return false;
			this.attente = 30;
			BlockPos centre = c.centreDeTravail();
			AxisAlignedBB zone = new AxisAlignedBB(centre).grow(14, 6, 14);
			List<AnimalEntity> l = c.world.getEntitiesWithinAABB(AnimalEntity.class, zone,
					a -> a.isAlive() && gibier(a) && !a.isChild() && !a.hasCustomName() && !(a instanceof TameableEntity));
			this.proie = null;
			double best = Double.MAX_VALUE;
			for (AnimalEntity a : l) {
				int meme = 0;
				for (AnimalEntity b : l)
					if (b.getClass() == a.getClass())
						meme++;
				if (meme < 3)
					continue;
				double d = c.getDistanceSq(a);
				if (d < best) {
					best = d;
					this.proie = a;
				}
			}
			return this.proie != null;
		}

		@Override
		public void startExecuting() {
			c.setAttackTarget(this.proie);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return false;
		}
	}

	// ====================================================================== deplacement
	/** Blessee (moins d'un quart de vie) : rompt le combat et revient pres du maitre le temps de se reparer. */
	static class Reculer extends Goal {
		private final Compagnon c;

		Reculer(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity m = c.getOwner();
			return c.actif() && m != null && c.getAttackTarget() != null && c.getHealth() < c.getMaxHealth() * 0.25F && c.getDistanceSq(m) > 9;
		}

		@Override
		public void startExecuting() {
			c.setAttackTarget(null);
			LivingEntity m = c.getOwner();
			if (m != null)
				c.getNavigator().tryMoveToEntityLiving(m, 1.35);
		}

		@Override
		public boolean shouldContinueExecuting() {
			LivingEntity m = c.getOwner();
			return m != null && !c.getNavigator().noPath() && c.getDistanceSq(m) > 9;
		}
	}

	/** Retourne a son poste (ordre Tenir, ou centre d'un metier) quand elle s'en est trop eloignee. */
	static class Poste extends Goal {
		private final Compagnon c;

		Poste(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			BlockPos p = c.poste();
			if (p == null || !c.actif() || c.getAttackTarget() != null)
				return false;
			double lim = c.ordre() == Compagnon.TENIR ? 2.5 : 18;
			return c.getPosition().distanceSq(p) > lim * lim;
		}

		@Override
		public void startExecuting() {
			BlockPos p = c.poste();
			c.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return c.getAttackTarget() == null && !c.getNavigator().noPath();
		}
	}

	// ====================================================================== butin
	/** Ramasse le butin qui traine (hors combat) et le range dans son sac. */
	static class Ramasser extends Goal {
		private final Compagnon c;
		private ItemEntity vise;
		private int attente;

		Ramasser(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean bon(ItemEntity ie) {
			LivingEntity m = c.getOwner();
			return ie.isAlive() && ie.ticksExisted > 30 && !ie.getItem().isEmpty()
					&& (m == null || ie.getThrowerId() == null || !ie.getThrowerId().equals(m.getUniqueID()));
		}

		@Override
		public boolean shouldExecute() {
			if (!c.actif() || c.ordre() == Compagnon.TENIR || c.getAttackTarget() != null || c.sacPlein() || --this.attente > 0)
				return false;
			this.attente = 20;
			LivingEntity m = c.getOwner();
			if (m != null && c.travailEnCours() < 0 && c.getDistanceSq(m) > 14 * 14)
				return false;
			this.vise = null;
			double best = Double.MAX_VALUE;
			for (ItemEntity ie : c.world.getEntitiesWithinAABB(ItemEntity.class, c.getBoundingBox().grow(8, 3, 8), this::bon)) {
				double d = c.getDistanceSq(ie);
				if (d < best) {
					best = d;
					this.vise = ie;
				}
			}
			return this.vise != null;
		}

		@Override
		public void startExecuting() {
			c.getNavigator().tryMoveToEntityLiving(this.vise, 1.1);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.vise != null && this.vise.isAlive() && c.getAttackTarget() == null && c.getDistanceSq(this.vise) < 12 * 12;
		}

		@Override
		public void tick() {
			if (this.vise == null)
				return;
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
			} else if (c.getNavigator().noPath())
				c.getNavigator().tryMoveToEntityLiving(this.vise, 1.1);
		}
	}

	/** Pendant un metier : quand le sac est presque plein, va le vider dans le coffre (ou tonneau) le plus proche du poste. */
	static class Deposer extends Goal {
		private final Compagnon c;
		private BlockPos coffre;
		private int duree;

		Deposer(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		static boolean rangement(TileEntity te) {
			return te instanceof ChestTileEntity || te instanceof BarrelTileEntity;
		}

		@Override
		public boolean shouldExecute() {
			if (!c.actif() || c.travailEnCours() < 0 || c.getAttackTarget() != null || c.ticksExisted % 40 != 0 || c.remplissage() < 0.7F)
				return false;
			BlockPos centre = c.centreDeTravail();
			this.coffre = null;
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
			return this.coffre != null;
		}

		@Override
		public void startExecuting() {
			this.duree = 0;
			c.getNavigator().tryMoveToXYZ(coffre.getX() + 0.5, coffre.getY(), coffre.getZ() + 0.5, 1.1);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.coffre != null && this.duree < 300 && c.getAttackTarget() == null;
		}

		@Override
		public void tick() {
			this.duree++;
			if (c.getDistanceSq(coffre.getX() + 0.5, coffre.getY() + 0.5, coffre.getZ() + 0.5) < 2.6 * 2.6) {
				TileEntity te = c.world.getTileEntity(coffre);
				if (te instanceof IInventory) {
					for (int i = 0; i < c.sac.getSizeInventory(); i++) {
						ItemStack st = c.sac.getStackInSlot(i);
						if (!st.isEmpty())
							c.sac.setInventorySlotContents(i, HopperTileEntity.putStackInInventoryAllSlots(null, (IInventory) te, st, null));
					}
					c.swingArm(net.minecraft.util.Hand.MAIN_HAND);
					c.dire("depot");
				}
				this.coffre = null;
			} else if (c.getNavigator().noPath() && this.duree % 20 == 0)
				c.getNavigator().tryMoveToXYZ(coffre.getX() + 0.5, coffre.getY(), coffre.getZ() + 0.5, 1.1);
		}
	}

	// ====================================================================== metiers de blocs
	/** Bucheron, mineur, fermier : trouve un bloc, y va, le travaille (fissures visibles), range ce qu'il donne. */
	static class Travail extends Goal {
		private final Compagnon c;
		private BlockPos bloc;
		private Metier metier;
		private int progres, duree, temps, attente;
		private final java.util.ArrayDeque<BlockPos> rates = new java.util.ArrayDeque<>();

		Travail(Compagnon c) {
			this.c = c;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			if (!c.actif() || c.getAttackTarget() != null || c.sacPlein() || --this.attente > 0)
				return false;
			this.attente = 20;
			this.metier = Metier.de(c.travailEnCours());
			if (this.metier == null)
				return false;
			BlockPos centre = c.centreDeTravail();
			int y0 = (int) Math.floor(c.getPosY());
			this.bloc = null;
			double best = Double.MAX_VALUE;
			for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(centre.getX() - 10, y0 - 2, centre.getZ() - 10),
					new BlockPos(centre.getX() + 10, y0 + 4, centre.getZ() + 10))) {
				if (this.rates.contains(p))
					continue;
				BlockState s = c.world.getBlockState(p);
				if (s.isAir(c.world, p) || !this.metier.cible(c.world, p, s))
					continue;
				double d = c.getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) + (p.getY() - y0) * 4.0;
				if (d < best) {
					best = d;
					this.bloc = p.toImmutable();
				}
			}
			return this.bloc != null;
		}

		@Override
		public void startExecuting() {
			this.progres = 0;
			this.temps = 0;
			this.duree = this.metier.duree(c.world, this.bloc, c.world.getBlockState(this.bloc));
			c.getNavigator().tryMoveToXYZ(this.bloc.getX() + 0.5, this.bloc.getY(), this.bloc.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.bloc != null && c.actif() && c.getAttackTarget() == null && this.temps < 240
					&& this.metier.cible(c.world, this.bloc, c.world.getBlockState(this.bloc));
		}

		@Override
		public void resetTask() {
			if (this.bloc != null) {
				c.world.sendBlockBreakProgress(c.getEntityId(), this.bloc, -1);
				if (this.temps >= 240) {
					this.rates.addLast(this.bloc);
					if (this.rates.size() > 24)
						this.rates.removeFirst();
				}
			}
			this.bloc = null;
		}

		@Override
		public void tick() {
			this.temps++;
			BlockPos b = this.bloc;
			c.getLookController().setLookPosition(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 30F, 30F);
			double d = c.getDistanceSq(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5);
			if (d > 3.6 * 3.6) {
				if (c.getNavigator().noPath() && this.temps % 20 == 0)
					c.getNavigator().tryMoveToXYZ(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 1.0);
				return;
			}
			c.getNavigator().clearPath();
			this.progres++;
			if (this.progres % 6 == 0)
				c.swingArm(net.minecraft.util.Hand.MAIN_HAND);
			c.world.sendBlockBreakProgress(c.getEntityId(), b, Math.min(9, this.progres * 10 / Math.max(1, this.duree)));
			if (this.progres < this.duree)
				return;
			BlockState s = c.world.getBlockState(b);
			if (c.world instanceof ServerWorld) {
				for (ItemStack st : Block.getDrops(s, (ServerWorld) c.world, b, c.world.getTileEntity(b), c, this.metier.outil()))
					c.ranger(st, true);
			}
			c.world.sendBlockBreakProgress(c.getEntityId(), b, -1);
			c.world.destroyBlock(b, false, c);
			this.metier.apres(c, b, s);
			c.gagnerXp(1);
			this.bloc = null;
		}
	}
}
