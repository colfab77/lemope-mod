package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.potion.EffectdelafleuredeloubliePotionEffect;

import java.util.Map;

/**
 * Marcher sur une Fleur de l'oubli : on perd ses reperes. L'effet « Oubli » (3 s) teleporte une seule fois a quelques blocs,
 * sur un sol sur (voir EffectdelafleuredeloublieQuandLeffetCommenceEstAppliqueProcedure). Pas de nouvel oubli tant que l'effet dure.
 */
public class FleurdeloublieQuandUneEntiteMarcheSurLeBlocProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof PlayerEntity) || entity.world.isRemote)
			return; // seulement les joueurs (les betes des enclos ne doivent pas en mourir)
		PlayerEntity v = (PlayerEntity) entity;
		if (v.isCreative() || v.isSpectator())
			return;
		if (EffectdelafleuredeloubliePotionEffect.potion == null || v.isPotionActive(EffectdelafleuredeloubliePotionEffect.potion))
			return;
		v.addPotionEffect(new EffectInstance(EffectdelafleuredeloubliePotionEffect.potion, 60, 0, false, true));
		v.addPotionEffect(new EffectInstance(Effects.NAUSEA, 100, 0, false, false));
	}
}
