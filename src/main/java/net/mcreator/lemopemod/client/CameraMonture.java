package net.mcreator.lemopemod.client;

import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.Minecraft;

import java.lang.reflect.Method;

/**
 * Camera sur les grandes montures (dragons, grand vautour, papillons geants, mammouths...) :
 * - en vue a la 3e personne (F5), elle recule selon la taille de la bete, pour la voir en entier ;
 * - en 1re personne, elle monte un peu au-dessus du cavalier pour voir par-dessus la tete de la bete
 *   (le modele du joueur ne bouge pas).
 * Les blocs arretent la camera comme d'habitude (elle ne traverse pas les murs).
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public class CameraMonture {
	private static Method deplacer, distance;
	private static boolean pret, casse;

	private static boolean preparer() {
		if (!pret && !casse) {
			try {
				deplacer = ObfuscationReflectionHelper.findMethod(ActiveRenderInfo.class, "func_216782_a", double.class, double.class, double.class);
				distance = ObfuscationReflectionHelper.findMethod(ActiveRenderInfo.class, "func_216779_a", double.class);
				pret = true;
			} catch (Throwable t) {
				casse = true;
			}
		}
		return pret;
	}

	/** Recul supplementaire (blocs) en 3e personne pour une monture de cette taille. */
	static double recul(Entity monture) {
		// char a voile : petite boite (2 x 1,2) mais un mat de presque 4 blocs ; on recule assez pour voir par-dessus la voile
		if (monture instanceof net.mcreator.lemopemod.fennec.DesertBetes.CharAVoile)
			return 4.5;
		// tigre aux ailes de feu : ses ailes depassent largement de sa boite
		if (monture instanceof net.mcreator.lemopemod.panda.TigreFeu)
			return 4.5;
		double taille = Math.max(monture.getWidth(), monture.getHeight() * 0.8);
		if (taille < 1.6)
			return 0;
		return Math.min(14.0, (taille - 1.2) * 1.6);
	}

	/** Hauteur ajoutee (blocs) en 1re personne. */
	static double hauteur(Entity monture) {
		// les tigres des pandas : grosse tete et criniere dressee juste devant le cavalier
		if (monture instanceof net.mcreator.lemopemod.panda.TigreBlanc)
			return 1.25;
		return Math.max(0, Math.min(1.8, (monture.getHeight() - 1.8) * 0.35));
	}

	@SubscribeEvent
	public static void camera(EntityViewRenderEvent.CameraSetup event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.getRidingEntity() == null || event.getInfo().getRenderViewEntity() != mc.player || !preparer())
			return;
		Entity monture = mc.player.getRidingEntity();
		ActiveRenderInfo info = event.getInfo();
		try {
			if (info.isThirdPerson()) {
				double r = recul(monture);
				if (r > 0) {
					// la vraie distance libre derriere la camera (les murs l'arretent)
					double d = (double) distance.invoke(info, r);
					deplacer.invoke(info, -d, 0.0, 0.0);
				}
				// char a voile : la camera monte aussi, pour regarder la route par-dessus la voile
				if (monture instanceof net.mcreator.lemopemod.fennec.DesertBetes.CharAVoile)
					deplacer.invoke(info, 0.0, 1.5, 0.0);
			} else {
				double h = hauteur(monture);
				if (h > 0)
					deplacer.invoke(info, 0.0, h, 0.0);
			}
		} catch (Throwable t) {
			casse = true;
			pret = false;
		}
	}
}
