package net.mcreator.lemopemod.monture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.serpent.GrandSerpentEntity;
import net.mcreator.lemopemod.rat.RatsClasses;
import net.mcreator.lemopemod.papillon.PapillonGestion;
import net.mcreator.lemopemod.panda.TigreFeu;
import net.mcreator.lemopemod.legendes.DragonLegendaire;
import net.mcreator.lemopemod.grenouille.MontureLibellule;
import net.mcreator.lemopemod.feuille.MontureFeuille;
import net.mcreator.lemopemod.feuille.Colibri;
import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.corbeau.Fumecorbeau;

import java.util.WeakHashMap;
import java.util.Map;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Les bêtes volantes penchent dans les virages. Dessin seulement (côté joueur) : le rendu de chaque bête appelle
 * {@link #appliquer} ; le penchant se calcule ici, d'après la vitesse à laquelle elle tourne.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class Inclinaison {
	private static final float MAX = 28F;
	/** Par bête : {lacet au tick d'avant, penchant, penchant d'avant}. */
	private static final Map<Entity, float[]> BETES = new WeakHashMap<>();

	private Inclinaison() {
	}

	private static boolean volante(LivingEntity e) {
		return e instanceof DragonLegendaire || e instanceof DragonroyalmontureEntity.Monture || e instanceof MontureFeuille.Moineau
				|| e instanceof MontureLibellule || e instanceof Colibri || e instanceof RatsClasses.Vautour || e instanceof Fumecorbeau
				|| e instanceof TigreFeu || e instanceof GrandSerpentEntity && ((GrandSerpentEntity) e).espece.vole || PapillonGestion.estGeant(e);
	}

	@SubscribeEvent
	public static void suivre(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (!e.world.isRemote || !volante(e))
			return;
		float[] p = BETES.computeIfAbsent(e, k -> new float[]{e.renderYawOffset, 0, 0});
		float tourne = MathHelper.wrapDegrees(e.renderYawOffset - p[0]);
		p[0] = e.renderYawOffset;
		boolean enVol = !e.isOnGround() && !e.isInWater() && e.isAlive();
		float voulu = enVol ? MathHelper.clamp(-tourne * 3.5F, -MAX, MAX) : 0F;
		p[2] = p[1];
		p[1] += (voulu - p[1]) * 0.15F;
	}

	/**
	 * A appeler dans applyRotations, apres la rotation ordinaire. On tourne autour de la selle, pour que le cavalier y reste assis.
	 *
	 * @param echelle agrandissement deja applique au modele par son rendu
	 */
	public static void appliquer(MatrixStack stack, LivingEntity e, float partialTicks, float echelle) {
		float[] p = BETES.get(e);
		if (p == null)
			return;
		float angle = p[2] + (p[1] - p[2]) * partialTicks;
		if (Math.abs(angle) < 0.5F)
			return;
		double selle = e.getMountedYOffset() / echelle;
		stack.translate(0, selle, 0);
		stack.rotate(Vector3f.ZP.rotationDegrees(angle));
		stack.translate(0, -selle, 0);
	}
}
