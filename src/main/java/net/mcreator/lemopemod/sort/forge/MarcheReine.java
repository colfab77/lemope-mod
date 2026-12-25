package net.mcreator.lemopemod.sort.forge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.outils.Differe;
import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.LemopeBossIA;

import java.util.Set;
import java.util.HashSet;

/**
 * Clic droit de la Reine des Os : une rangée de pics d'os jaillit du sol et court devant le joueur.
 * Chaque ennemi touché une fois : dégâts, projeté en l'air, ralenti, et un cœur rendu au joueur (5 au plus).
 */
public final class MarcheReine {
	private MarcheReine() {
	}

	private static final int PAS = 7;
	private static final float DEGATS = 20F;

	/** Renvoie false s'il n'y a pas de sol devant. */
	public static boolean lancer(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld();
		double a = Math.toRadians(p.rotationYaw);
		Vector3d dir = new Vector3d(-Math.sin(a), 0, Math.cos(a));
		Recette r = new Recette(Recette.masque(GlypheNecro.CERCLE, GlypheNecro.OS), "Marche de la Reine");
		Set<Integer> touches = new HashSet<>();
		double y = p.getPosY();
		int poses = 0;
		for (int i = 0; i < PAS; i++) {
			Vector3d v = p.getPositionVec().add(dir.scale(1.8 + i * 1.8));
			double sol = sol(w, v.x, y, v.z);
			if (Double.isNaN(sol)) // un mur ou un trou : la vague s'arrête
				break;
			y = sol;
			poses++;
			Vector3d pied = new Vector3d(v.x, y + 0.02, v.z);
			float rayon = 1.1F + i * 0.12F;
			Differe.plusTard(w, 1 + i * 2, () -> {
				if (p.isAlive() && !p.hasDisconnected() && p.world == w)
					jaillir(p, w, r, pied, rayon, touches);
			});
		}
		if (poses == 0) {
			SortsNecro.dire(p, TextFormatting.GRAY + "Pas de place devant toi pour les os.");
			return false;
		}
		SortsNecro.son(w, p.getPositionVec(), SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 1F, 0.7F);
		return true;
	}

	private static void jaillir(ServerPlayerEntity p, ServerWorld w, Recette r, Vector3d pied, float rayon, Set<Integer> touches) {
		SortNecroEntity.poser(p, r, SortNecroEntity.PICS, pied, rayon, 18, null, Vector3d.ZERO);
		SortsNecro.son(w, pied, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 0.8F, 0.6F);
		for (LivingEntity x : SortsNecro.ennemis(p, pied, rayon + 3)) {
			double dx = x.getPosX() - pied.x, dz = x.getPosZ() - pied.z, d = rayon + 0.4 + x.getWidth() / 2;
			if (dx * dx + dz * dz > d * d || Math.abs(x.getPosY() - pied.y) > 2.5 || !touches.add(x.getEntityId()))
				continue;
			Ctx.blesser(p, x, DEGATS);
			if (!LemopeBossIA.estBoss(x)) {
				x.setMotion(x.getMotion().x * 0.3, 0.55, x.getMotion().z * 0.3);
				x.velocityChanged = true;
				x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 50, 1));
			}
			if (touches.size() <= 5)
				p.heal(2F);
		}
	}

	/** Le dessus du sol à cet endroit, au plus 2 blocs plus haut ou 3 plus bas, ou NaN. */
	private static double sol(ServerWorld w, double x, double y, double z) {
		for (int dy = 2; dy >= -3; dy--) {
			BlockPos q = new BlockPos(x, y + dy, z);
			if (w.getBlockState(q).getCollisionShape(w, q).isEmpty() && !w.getBlockState(q.down()).getCollisionShape(w, q.down()).isEmpty())
				return q.down().getY() + w.getBlockState(q.down()).getCollisionShape(w, q.down()).getEnd(net.minecraft.util.Direction.Axis.Y);
		}
		return Double.NaN;
	}
}
