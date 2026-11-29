package net.mcreator.lemopemod.outils;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.BlocpierredepassageBlock;

/**
 * Pierre de passage : tant qu'on maintient le clic droit, les blocs juste devant le regard (et ceux du corps)
 * deviennent traversables. On peut ainsi avancer, monter ou descendre en continu a travers la roche.
 * Les blocs d'origine reviennent a l'identique 6 secondes apres le passage.
 * Jamais : air, liquides, bedrock, blocs incassables, coffres et autres blocs a inventaire.
 */
public final class PierrePassage {
	private static final int DUREE = 120; // 6 s apres le dernier passage
	private static final double PORTEE = 2.5;

	private PierrePassage() {
	}

	private static boolean accepte(ServerWorld sw, BlockPos p, BlockState s) {
		return !s.isAir() && s.getBlock() != Blocks.BEDROCK && s.getFluidState().isEmpty() && !s.hasTileEntity()
				&& s.getBlockHardness(sw, p) >= 0;
	}

	/** Appele pendant que le joueur maintient le clic droit. */
	public static void creuser(LivingEntity joueur, int tick) {
		if (!(joueur.world instanceof ServerWorld) || tick % 2 != 0)
			return;
		ServerWorld sw = (ServerWorld) joueur.world;
		Vector3d oeil = joueur.getEyePosition(1f);
		Vector3d regard = joueur.getLook(1f);
		BlockState passage = BlocpierredepassageBlock.block.getDefaultState();
		boolean creuse = false;
		// le corps : tete et pieds la ou l'on se tient
		BlockPos pieds = joueur.getPosition();
		for (double d = 0; d <= PORTEE; d += 0.5) {
			Vector3d v = oeil.add(regard.scale(d));
			BlockPos tete = new BlockPos(v);
			BlockPos corps = new BlockPos(v.x, v.y - 1, v.z);
			for (BlockPos p : new BlockPos[]{tete, corps}) {
				// ne pas creuser sous les pieds quand on regarde droit devant (on tomberait)
				if (regard.y > -0.6 && p.getY() < pieds.getY())
					continue;
				BlockState s = sw.getBlockState(p);
				if (s.getBlock() != passage.getBlock() && !accepte(sw, p, s))
					continue;
				if (BlocsTemporaires.poser(sw, p, DUREE, st -> accepte(sw, p, st), passage) && s.getBlock() != passage.getBlock()) {
					creuse = true;
					sw.spawnParticle(ParticleTypes.PORTAL, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.05);
				}
			}
		}
		if (creuse && tick % 8 == 0)
			sw.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, SoundCategory.PLAYERS, 0.4f, 1.4f);
	}

	public static boolean connu(ServerWorld sw, BlockPos p) {
		return BlocsTemporaires.connu(sw, p);
	}
}
