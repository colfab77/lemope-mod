package net.mcreator.lemopemod.pratique.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.pratique.TenueLaine;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;

/**
 * Le berger change en mouton (voir TenueLaine) est dessine comme un mouton verdoyant qui marche et tourne la tete, pour lui comme pour
 * les autres joueurs. Sa vue passe derriere lui le temps de la metamorphose : sinon il ne se verrait pas.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class FauxMouton {
	private static LivingEntity mouton;
	private static boolean etait;
	/** La vue qu'il avait avant, ou null s'il n'y a rien a lui rendre. */
	private static PointOfView avant;

	private FauxMouton() {
	}

	@SubscribeEvent
	public static void vue(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null)
			return;
		boolean change = TenueLaine.mouton(mc.player);
		if (change == etait)
			return;
		etait = change;
		if (change && mc.gameSettings.getPointOfView() == PointOfView.FIRST_PERSON) {
			avant = PointOfView.FIRST_PERSON;
			mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
		} else if (!change && avant != null) {
			mc.gameSettings.setPointOfView(avant);
			avant = null;
		}
	}

	@SubscribeEvent
	public static void dessin(RenderPlayerEvent.Pre e) {
		PlayerEntity p = e.getPlayer();
		if (p.world == null || !TenueLaine.mouton(p))
			return;
		if (mouton == null || mouton.world != p.world) {
			Entity m = MoutonVerdoyantEntity.entity.create(p.world);
			if (!(m instanceof LivingEntity))
				return;
			mouton = (LivingEntity) m;
		}
		e.setCanceled(true);
		mouton.setPosition(p.getPosX(), p.getPosY(), p.getPosZ());
		mouton.prevPosX = mouton.lastTickPosX = p.getPosX();
		mouton.prevPosY = mouton.lastTickPosY = p.getPosY();
		mouton.prevPosZ = mouton.lastTickPosZ = p.getPosZ();
		mouton.renderYawOffset = p.renderYawOffset;
		mouton.prevRenderYawOffset = p.prevRenderYawOffset;
		mouton.rotationYawHead = p.rotationYawHead;
		mouton.prevRotationYawHead = p.prevRotationYawHead;
		mouton.rotationPitch = p.rotationPitch;
		mouton.prevRotationPitch = p.prevRotationPitch;
		mouton.limbSwing = p.limbSwing;
		mouton.limbSwingAmount = p.limbSwingAmount;
		mouton.prevLimbSwingAmount = p.prevLimbSwingAmount;
		mouton.setOnGround(p.isOnGround());
		mouton.rotationYaw = mouton.prevRotationYaw = p.renderYawOffset;
		mouton.ticksExisted = p.ticksExisted;
		Minecraft.getInstance().getRenderManager().getRenderer(mouton).render(mouton, p.renderYawOffset, e.getPartialRenderTick(), e.getMatrixStack(),
				e.getBuffers(), e.getLight());
	}
}
