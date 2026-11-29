package net.mcreator.lemopemod.invocation;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.Blocks;

import java.util.UUID;

/**
 * Le totem du squelette fermier : un crâne posé au centre de son champ.
 * Le fermier vit autour de son totem et y travaille. Casser le crâne libère le fermier de son champ.
 * Un joueur peut avoir 3 fermiers au plus.
 */
public final class Totem {
	public static final int MAX_FERMIERS = 3;
	static final String TOTEM = "lemope_totem";

	private Totem() {
	}

	/** Nombre de fermiers déjà au service de ce joueur (dans ce monde). */
	static int fermiersDe(ServerWorld w, UUID maitre, Entity sauf) {
		return w.getEntities(sauf.getType(), e -> e != sauf && e.isAlive() && e.getPersistentData().hasUniqueId(Invocations.MAITRE)
				&& e.getPersistentData().getUniqueId(Invocations.MAITRE).equals(maitre)).size();
	}

	/** Pose le totem et fixe le champ. Renvoie false si le joueur a déjà trop de fermiers. */
	static boolean poser(MobEntity fermier, PlayerEntity joueur, BlockPos pos) {
		World w = fermier.world;
		if (!(w instanceof ServerWorld))
			return true;
		if (joueur != null && fermiersDe((ServerWorld) w, joueur.getUniqueID(), fermier) >= MAX_FERMIERS) {
			Invocations.dire(joueur, TextFormatting.RED + "Tu as déjà " + MAX_FERMIERS + " squelettes fermiers. Le sort est rendu.");
			// le sort retire 80 de mana juste après : on les rend d'avance
			joueur.getPersistentData().putDouble("mana_necromancien", joueur.getPersistentData().getDouble("mana_necromancien") + 80);
			return false;
		}
		fermier.getPersistentData().putLong(Invocations.ZONE, pos.toLong());
		if (w.isAirBlock(pos) && w.isAirBlock(pos.up()) && w.getBlockState(pos.down()).isSolid()) {
			// le totem : un pilier d'os surmonté d'un crâne
			w.setBlockState(pos, Blocks.BONE_BLOCK.getDefaultState(), 3);
			pos = pos.up();
			w.setBlockState(pos, Blocks.SKELETON_SKULL.getDefaultState().with(SkullBlock.ROTATION, fermier.getRNG().nextInt(16)), 3);
			fermier.getPersistentData().putLong(TOTEM, pos.toLong());
			fermier.setPosition(pos.getX() + 1.5, pos.getY() - 1, pos.getZ() + 0.5);
			w.playSound(null, pos, SoundEvents.BLOCK_BONE_BLOCK_PLACE, SoundCategory.BLOCKS, 1F, 0.6F);
			((ServerWorld) w).spawnParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 15, 0.3, 0.3, 0.3, 0.02);
		}
		if (joueur != null)
			Invocations.dire(joueur, TextFormatting.GOLD + "Squelette fermier : " + TextFormatting.WHITE
					+ "il cultive autour de son totem. Clic droit = son sac (mets-y des graines et de la poudre d'os).");
		return true;
	}

	static void retirer(Entity fermier) {
		if (!fermier.getPersistentData().contains(TOTEM))
			return;
		BlockPos p = BlockPos.fromLong(fermier.getPersistentData().getLong(TOTEM));
		if (fermier.world.getBlockState(p).getBlock() == Blocks.SKELETON_SKULL) {
			fermier.world.removeBlock(p, false);
			if (fermier.world.getBlockState(p.down()).getBlock() == Blocks.BONE_BLOCK)
				fermier.world.removeBlock(p.down(), false);
		}
		fermier.getPersistentData().remove(TOTEM);
	}

	static void deplacer(MobEntity fermier, BlockPos pos) {
		retirer(fermier);
		poser(fermier, null, pos);
	}

	/** Le totem a-t-il été cassé ? Alors le fermier n'a plus de champ. */
	static boolean intact(Entity fermier) {
		if (!fermier.getPersistentData().contains(TOTEM))
			return true; // fermier d'avant les totems : champ sans crâne
		BlockPos p = BlockPos.fromLong(fermier.getPersistentData().getLong(TOTEM));
		if (!fermier.world.isBlockLoaded(p))
			return true;
		return fermier.world.getBlockState(p).getBlock() == Blocks.SKELETON_SKULL;
	}
}
