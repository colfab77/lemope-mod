package net.mcreator.lemopemod.nord;

import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

/** Une animation courte (coup, repas...) jouee par-dessus le mouvement, relancee proprement a chaque fois. */
public final class ActionAnimee {
	private String nom;
	private int fin;
	private boolean nouveau;

	public void lancer(String nom, int duree, int tick) {
		this.nom = nom;
		this.fin = tick + duree;
		this.nouveau = true;
	}

	public <E extends IAnimatable> PlayState jouer(AnimationEvent<E> event, int tick) {
		if (this.nom == null || tick >= this.fin) {
			this.nom = null;
			return PlayState.STOP;
		}
		if (this.nouveau) {
			event.getController().markNeedsReload();
			this.nouveau = false;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.nom, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}
}
