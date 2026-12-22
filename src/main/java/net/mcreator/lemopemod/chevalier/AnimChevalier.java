package net.mcreator.lemopemod.chevalier;

import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.MobEntity;

/**
 * Les animations communes aux quatre chevaliers de l'Ordre du Serment Brise : repos, marche, course, coup, mort,
 * et les coups speciaux du boss (envoyes par le serveur avec setEntityState).
 */
public class AnimChevalier<T extends MobEntity & IAnimatable> {
	public static final byte CHARGE = 90, ECRASE = 91, GRIFFE = 92, RAGE = 93;
	/** La chute dure 2,2 secondes : le corps reste un instant a terre avant de disparaitre. */
	public static final int DUREE_MORT = 52;

	private final T e;
	private final int dureeCoup;
	private boolean frappe;
	private long debutFrappe;
	private String speciale = "", joue = "";
	private int specialeFin;

	/** dureeCoup : longueur de l'animation « attack », en ticks, une fois acceleree. */
	public AnimChevalier(T entite, int dureeCoup) {
		this.e = entite;
		this.dureeCoup = dureeCoup;
	}

	/** Cote client. Renvoie faux si le code n'est pas un des notres. */
	public boolean recoit(byte id) {
		switch (id) {
			case CHARGE :
				return lancer("charge", 20);
			case ECRASE :
				return lancer("slam", 32);
			case GRIFFE :
				return lancer("griffe", 18);
			case RAGE :
				return lancer("rage", 36);
			default :
				return false;
		}
	}

	private boolean lancer(String nom, int duree) {
		this.speciale = nom;
		this.joue = "";
		this.specialeFin = this.e.ticksExisted + duree;
		return true;
	}

	/** A appeler depuis onDeathUpdate : laisse le temps a l'animation de chute. */
	public void mourir() {
		++this.e.deathTime;
		if (this.e.deathTime < DUREE_MORT)
			return;
		this.e.remove();
		for (int i = 0; i < 20; ++i)
			this.e.world.addParticle(i % 2 == 0 ? ParticleTypes.PORTAL : ParticleTypes.LARGE_SMOKE, this.e.getPosXRandom(1.0D),
					this.e.getPosY() + this.e.getRNG().nextDouble() * 0.6, this.e.getPosZRandom(1.0D), 0, 0.05, 0);
	}

	private boolean mort() {
		return this.e.getHealth() <= 0;
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (mort())
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
		else if (event.isMoving())
			c.setAnimation(new AnimationBuilder().addAnimation(this.e.isAggressive() ? "sprint" : "walk", EDefaultLoopTypes.LOOP));
		else
			c.setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (mort() || this.e.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (this.e.getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.e.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + this.dureeCoup <= this.e.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (mort() || this.e.ticksExisted >= this.specialeFin) {
			this.joue = "";
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		if (!this.speciale.equals(this.joue)) {
			this.joue = this.speciale;
			event.getController().markNeedsReload();
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale,
				"charge".equals(this.speciale) ? EDefaultLoopTypes.LOOP : EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	public void controleurs(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this.e, "mouvement", 4, this::mouvement));
		AnimationController<T> coup = new AnimationController<>(this.e, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque);
		coup.setAnimationSpeed(1.5D);
		data.addAnimationController(coup);
		data.addAnimationController(new AnimationController<>(this.e, "special", 2, this::special));
	}
}
