package net.mcreator.lemopemod.fennec;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;

import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.MontureTribu;

/**
 * Les regles de chasse du clan des fennecs, pour tous leurs coups et leurs tirs :
 * les tirs du clan traversent les siens, les betes a capturer ne sont jamais achevees quand un trappeur est la,
 * et les fennecs, habitues a ces betes, en encaissent bien mieux les morsures.
 */
@Mod.EventBusSubscriber
public class ChasseFennecs {
	/** Marque des fleches, bolas, harpons et jarres tires par un fennec sauvage (meme si le tireur est mort depuis). */
	static final String TIR_DU_CLAN = "LemopeTirFennec";
	/** Part des degats d'une bete capturable qu'un fennec recoit. */
	private static final float HABITUDE = 0.35F;

	private ChasseFennecs() {
	}

	private static boolean duClan(Entity e) {
		if (e instanceof FennecEntity)
			return ((FennecEntity) e).sauvage();
		return e instanceof MontureTribu && ((MontureTribu) e).sauvage() && ((MontureTribu) e).aSelle()
				&& e.getClass().getName().startsWith("net.mcreator.lemopemod.fennec.");
	}

	@SubscribeEvent
	public static void traverser(ProjectileImpactEvent event) {
		if (event.getRayTraceResult() instanceof EntityRayTraceResult && event.getEntity().getPersistentData().getBoolean(TIR_DU_CLAN)
				&& duClan(((EntityRayTraceResult) event.getRayTraceResult()).getEntity()))
			event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void encaisser(LivingHurtEvent event) {
		LivingEntity victime = event.getEntityLiving();
		if (!victime.world.isRemote && victime instanceof FennecEntity && ((FennecEntity) victime).sauvage()
				&& FennecEntity.proie(event.getSource().getTrueSource()))
			event.setAmount(event.getAmount() * HABITUDE);
	}

	/** Le dernier coeur d'une bete est pour la cage : personne du clan ne l'acheve s'il y a un trappeur a 32 blocs. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void epargner(LivingDamageEvent event) {
		LivingEntity bete = event.getEntityLiving();
		Entity qui = event.getSource().getTrueSource();
		if (bete.world.isRemote || !(qui instanceof FennecEntity) || !((FennecEntity) qui).sauvage() || event.getAmount() < bete.getHealth() - 1F
				|| !FennecEntity.proie(bete))
			return;
		if (!bete.world.getEntitiesWithinAABB(FennecsClasses.Trappeur.class, bete.getBoundingBox().grow(32, 10, 32), t -> t.isAlive() && t.sauvage()).isEmpty())
			event.setAmount(Math.max(0F, bete.getHealth() - 1F));
	}
}
