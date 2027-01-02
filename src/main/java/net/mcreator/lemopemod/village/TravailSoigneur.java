package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.guilde.Territoires;

/** Veille sur les malades, leur donne des remedes, soigne les petites blessures en ville, et suit les defenseurs pendant les raids (voir Infirmerie). */
class TravailSoigneur extends Travail {
	private ItemStack remede = ItemStack.EMPTY;
	private Habitant malade;
	private LivingEntity blesse;
	private int visite;
	private final Combat combat = new Combat(this);

	TravailSoigneur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return c.registre.guerre() || super.auTravail(heure, nuit);
	}

	@Override
	void tic() {
		if (!c.registre.guerre()) {
			super.tic();
			return;
		}
		combat.tic(Combat.Art.SOIN, 2 * niveau());
	}

	/** Le remede pris et pas encore donne retourne avec le reste. */
	@Override
	void quitter() {
		if (!remede.isEmpty())
			Bibliotheque.deposer(w, c, ch, remede);
		remede = ItemStack.EMPTY;
		malade = null;
		blesse = null;
	}

	private void guerir(LivingEntity x, int coeurs) {
		w.spawnParticle(ParticleTypes.HEART, x.getPosX(), x.getPosY() + 1.2, x.getPosZ(), coeurs, 0.4, 0.3, 0.4, 0);
		w.playSound(null, x.getPosition(), SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.NEUTRAL, 0.5F, 1.4F);
	}

	@Override
	void pas() {
		if (malade != null) {
			visiter();
			return;
		}
		if (blesse != null) {
			panser();
			return;
		}
		for (Habitant o : c.habitants)
			if (o.soins > 0 && o.litSoin >= 0 && !o.remede) {
				remede = Infirmerie.prendre(w, c, ch);
				if (!remede.isEmpty()) {
					malade = o;
					return;
				}
				break; // plus rien a donner
			}
		if (e.ticksExisted % 40 < 10)
			for (LivingEntity x : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(ch.devant()).grow(40, 12, 40),
					x -> x != e && x.isAlive() && !x.isSleeping() && x.getHealth() < x.getMaxHealth() * 0.6F && (x instanceof HabitantEntity && !((HabitantEntity) x).enVitrine() || x instanceof ServerPlayerEntity && !((ServerPlayerEntity) x).isSpectator())))
				if (c.contient(c.dim, x.getPosition(), 0) && (blesse == null || e.getDistanceSq(x) < e.getDistanceSq(blesse)))
					blesse = x;
		if (blesse != null) {
			visite = e.ticksExisted + 600;
			return;
		}
		if (e.ticksExisted >= visite) { // un tour des lits
			visite = e.ticksExisted + 300;
			for (Habitant o : c.habitants)
				if (o.soins > 0 && o.litSoin >= 0 && (malade == null || r.nextBoolean()))
					malade = o;
			if (malade != null)
				return;
		}
		fait("Prépare des pansements");
		outil(Items.AIR);
		if (aller(Caravane.place(ch, 6, 1, 9), 1.8, 0.4)) {
			agir(40);
			attendre(60 + r.nextInt(80));
			if (c.habitants.stream().noneMatch(o -> o.soins > 0))
				repos = e.ticksExisted + 300 + r.nextInt(500);
		}
	}

	private void visiter() {
		BlockPos lit = malade.soins > 0 ? Infirmerie.lit(c, malade) : null;
		if (lit == null) {
			quitter();
			return;
		}
		fait(remede.isEmpty() ? "Veille sur " + malade.nom : "Apporte un remède à " + malade.nom);
		if (!ItemStack.areItemStacksEqual(e.getHeldItemMainhand(), remede))
			e.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, remede.copy());
		if (!aller(lit, 2.4, 0.45))
			return;
		regarder(lit);
		agir(30);
		LivingEntity x = w.getEntityByUuid(malade.corps) instanceof LivingEntity ? (LivingEntity) w.getEntityByUuid(malade.corps) : null;
		if (x != null)
			guerir(x, remede.isEmpty() ? 2 : 7);
		if (!remede.isEmpty()) {
			malade.remede = true;
			malade.soins = Math.max(1, malade.soins - Infirmerie.remede(remede));
			e.dire("Bois ça, doucement.", 60);
			remede = ItemStack.EMPTY;
			e.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY);
		} else if (r.nextInt(3) == 0)
			e.dire(r.nextBoolean() ? "Repose-toi, tout va bien." : "Plus de peur que de mal !", 60);
		malade = null;
	}

	private void panser() {
		if (!blesse.isAlive() || blesse.getHealth() >= blesse.getMaxHealth() || e.ticksExisted > visite || !c.contient(c.dim, blesse.getPosition(), 0)) {
			blesse = null;
			visite = 0;
			return;
		}
		fait("Soigne un blessé");
		if (e.getDistanceSq(blesse) > 7) {
			if (e.ticksExisted % 10 < 5)
				e.getNavigator().tryMoveToEntityLiving(blesse, 0.6);
			return;
		}
		e.getLookController().setLookPositionWithEntity(blesse, 60, 60);
		agir(20);
		attendre(30);
		blesse.heal(4 * niveau());
		guerir(blesse, 3);
	}

	@Override
	void abandonner(BlockPos p) {
		quitter();
		super.abandonner(p);
	}
}
