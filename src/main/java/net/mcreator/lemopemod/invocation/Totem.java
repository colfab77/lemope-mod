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
import net.minecraft.block.Blocks;

import javax.annotation.Nullable;

import java.util.UUID;

/**
 * Le lien entre le squelette fermier et son totem (un crâne fantôme qui flotte au centre du champ, voir TotemEntity).
 * Le fermier vit autour de son totem et y travaille. Un joueur peut avoir 3 fermiers au plus.
 * Les anciens totems (pilier d'os + crâne posés en blocs) sont remplacés tout seuls par le nouveau.
 */
public final class Totem {
	public static final int MAX_FERMIERS = 3;
	/** Ancien totem en blocs (position du crâne). */
	static final String TOTEM = "lemope_totem";
	/** Le totem fantôme du fermier. */
	public static final String TOTEM_ID = "lemope_totem_id";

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
		UUID maitre = joueur != null ? joueur.getUniqueID()
				: fermier.getPersistentData().hasUniqueId(Invocations.MAITRE) ? fermier.getPersistentData().getUniqueId(Invocations.MAITRE) : null;
		TotemEntity t = TotemEntity.creer(w, pos, maitre);
		t.fermier = fermier.getUniqueID();
		w.addEntity(t);
		fermier.getPersistentData().putUniqueId(TOTEM_ID, t.getUniqueID());
		w.playSound(null, pos, SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.NEUTRAL, 1.5F, 0.7F);
		((ServerWorld) w).spawnParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + TotemEntity.HAUTEUR, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3,
				0.02);
		if (joueur != null)
			Invocations.dire(joueur, TextFormatting.GOLD + "Squelette fermier : " + TextFormatting.WHITE
					+ "clic droit sur son totem = plan du champ ; accroupi + clic droit = réserve (outils, tuteurs, graines).");
		return true;
	}

	/** Le totem fantôme de ce fermier (s'il est chargé). */
	@Nullable
	static TotemEntity de(Entity fermier) {
		if (!(fermier.world instanceof ServerWorld) || !fermier.getPersistentData().hasUniqueId(TOTEM_ID))
			return null;
		Entity e = ((ServerWorld) fermier.world).getEntityByUuid(fermier.getPersistentData().getUniqueId(TOTEM_ID));
		return e instanceof TotemEntity && e.isAlive() ? (TotemEntity) e : null;
	}

	/** L'ancien totem en blocs disparaît (pilier d'os + crâne). */
	private static void retirerBlocs(Entity fermier) {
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

	/** Le fermier n'a plus de champ : son totem s'en va (sa réserve tombe par terre). */
	static void retirer(Entity fermier) {
		retirerBlocs(fermier);
		TotemEntity t = de(fermier);
		if (t != null)
			t.detruire();
		fermier.getPersistentData().remove(TOTEM_ID);
	}

	static void deplacer(MobEntity fermier, BlockPos pos) {
		retirerBlocs(fermier);
		TotemEntity t = de(fermier);
		if (t != null) {
			fermier.getPersistentData().putLong(Invocations.ZONE, pos.toLong());
			t.deplacer(pos);
		} else
			poser(fermier, null, pos);
	}

	/** Un fermier d'avant les totems fantômes : son pilier d'os devient un totem fantôme. */
	static void migrer(MobEntity fermier) {
		if (fermier.getPersistentData().hasUniqueId(TOTEM_ID) || !fermier.getPersistentData().contains(Invocations.ZONE))
			return;
		retirerBlocs(fermier);
		poser(fermier, null, BlockPos.fromLong(fermier.getPersistentData().getLong(Invocations.ZONE)));
	}
}
