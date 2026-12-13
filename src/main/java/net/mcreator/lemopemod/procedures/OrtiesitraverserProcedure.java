package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.potion.EffectortiePotionEffect;

import java.util.Map;

/**
 * Traverser des orties : ca pique. Un joueur qui marche dedans recoit l'effet « Ortie » (5 s)
 * et prend 1 point de degat ; pas de nouvelle piqure tant que l'effet dure (avant : un degat a chaque tick).
 */
public class OrtiesitraverserProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof PlayerEntity) || entity.world.isRemote)
			return; // seulement les joueurs (les betes des enclos ne doivent pas en mourir)
		PlayerEntity v = (PlayerEntity) entity;
		if (v.isCreative() || v.isSpectator())
			return;
		if (EffectortiePotionEffect.potion == null || v.isPotionActive(EffectortiePotionEffect.potion))
			return;
		v.addPotionEffect(new EffectInstance(EffectortiePotionEffect.potion, 100, 0));
		v.attackEntityFrom(net.minecraft.util.DamageSource.CACTUS, 1F);
	}
}
