package net.mcreator.lemopemod.pratique.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.pratique.TenueLaine;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;

/** Le berger immobile (voir TenueLaine) est dessine comme un mouton verdoyant, pour lui comme pour les autres joueurs. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class FauxMouton {
	private static LivingEntity mouton;

	private FauxMouton() {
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
		mouton.renderYawOffset = mouton.prevRenderYawOffset = p.renderYawOffset;
		mouton.rotationYawHead = mouton.prevRotationYawHead = p.renderYawOffset;
		mouton.rotationYaw = mouton.prevRotationYaw = p.renderYawOffset;
		mouton.ticksExisted = p.ticksExisted;
		Minecraft.getInstance().getRenderManager().getRenderer(mouton).render(mouton, p.renderYawOffset, e.getPartialRenderTick(), e.getMatrixStack(),
				e.getBuffers(), e.getLight());
	}
}
