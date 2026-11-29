package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.outils.BlocsTemporaires;
import net.mcreator.lemopemod.block.ProtectStoneBlock3Block;
import net.mcreator.lemopemod.block.ProtectStoneBlock2Block;
import net.mcreator.lemopemod.block.ProtectStoneBlockBlock;

/**
 * Pierre de protection, reecrite : une coque de pierre se forme autour du joueur (sol, murs, plafond) pendant 12 s,
 * se fissure peu a peu puis disparait, et tout redevient EXACTEMENT comme avant.
 * Avant : le terrain autour etait ecrase, le sol devenait de la pierre et des minuteurs s'empilaient.
 * Elle ne remplace que l'air, l'herbe haute, la neige fine... jamais le vrai terrain. Bonus : Resistance II.
 */
public class ProtectStoneLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {
	private static final int DUREE = 240;

	public static void executeProcedure(Map<String, Object> dependencies) {
		Object e = dependencies.get("entity");
		if (!(e instanceof PlayerEntity) || !(((Entity) e).world instanceof ServerWorld))
			return;
		PlayerEntity p = (PlayerEntity) e;
		ServerWorld sw = (ServerWorld) p.world;
		BlockPos base = p.getPosition();
		BlockState[] etapes = {ProtectStoneBlockBlock.block.getDefaultState(), ProtectStoneBlock2Block.block.getDefaultState(),
				ProtectStoneBlock3Block.block.getDefaultState()};
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++)
				for (int dy = -1; dy <= 2; dy++) {
					boolean interieur = dx == 0 && dz == 0 && (dy == 0 || dy == 1);
					if (interieur)
						continue;
					BlockPos q = base.add(dx, dy, dz);
					BlocsTemporaires.poser(sw, q, DUREE, s -> s.isAir() || s.getMaterial().isReplaceable(), etapes);
				}
		p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, DUREE, 1));
		sw.spawnParticle(ParticleTypes.ENCHANT, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 40, 0.8, 1, 0.8, 0.5);
		sw.playSound(null, base, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.PLAYERS, 1f, 0.6f);
		Object o = dependencies.get("itemstack");
		if (o instanceof ItemStack && !p.isCreative())
			p.getCooldownTracker().setCooldown(((ItemStack) o).getItem(), 1200);
	}
}
