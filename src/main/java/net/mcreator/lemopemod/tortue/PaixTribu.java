package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Entity;

/**
 * Garantie de paix : une tortue (meme un garde hostile de nature, place dans un village)
 * ne vise ni ne blesse JAMAIS un membre de la tribu, sauf s'il l'a vraiment fachee (voir ComportementTortue).
 * Avant, un garde pouvait frapper un membre dans les instants ou il le visait encore.
 */
@Mod.EventBusSubscriber
public final class PaixTribu {
	private PaixTribu() {
	}

	private static boolean protege(Entity tortue, Entity joueur) {
		return joueur instanceof PlayerEntity && ComportementTortue.estTortue(tortue) && ComportementTortue.estMembre(joueur)
				&& !ComportementTortue.enColereContre(tortue, (PlayerEntity) joueur);
	}

	@SubscribeEvent
	public static void onTarget(LivingSetAttackTargetEvent event) {
		if (event.getEntityLiving().world.isRemote() || !(event.getEntityLiving() instanceof MobEntity))
			return;
		if (protege(event.getEntityLiving(), event.getTarget())) {
			MobEntity m = (MobEntity) event.getEntityLiving();
			m.setAttackTarget(null);
			m.setRevengeTarget(null);
		}
	}

	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		if (event.getEntityLiving().world.isRemote())
			return;
		Entity src = event.getSource().getTrueSource();
		if (src != null && protege(src, event.getEntityLiving())) {
			event.setCanceled(true);
			if (src instanceof MobEntity)
				((MobEntity) src).setAttackTarget(null);
		}
	}
}
