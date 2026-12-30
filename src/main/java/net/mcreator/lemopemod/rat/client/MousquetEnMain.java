package net.mcreator.lemopemod.rat.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.HandSide;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.rat.ArmesRats;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Les gestes du mousquet : canon leve pendant qu'on tasse la poudre, a l'epaule une fois charge, et le recul du coup. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class MousquetEnMain {
	private static boolean etait;
	private static float tir = -100;

	private MousquetEnMain() {
	}

	private static float doux(float x) {
		x = MathHelper.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	@SubscribeEvent
	public static void main(RenderHandEvent e) {
		ItemStack s = e.getItemStack();
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (p == null || s.getItem() != ArmesRats.mousquet)
			return;
		e.setCanceled(true);
		float t = p.ticksExisted + e.getPartialTicks();
		boolean pret = ArmesRats.Mousquet.charge(s), droite = (e.getHand() == Hand.MAIN_HAND) == (p.getPrimaryHand() == HandSide.RIGHT);
		if (e.getHand() == Hand.MAIN_HAND) {
			if (etait && !pret && p.getCooldownTracker().hasCooldown(s.getItem()))
				tir = t;
			etait = pret;
		}
		int c = droite ? 1 : -1;
		MatrixStack ms = e.getMatrixStack();
		ms.push();
		ms.translate(c * 0.56, -0.52 - e.getEquipProgress() * 0.6, -0.72);
		if (p.isHandActive() && p.getActiveHand() == e.getHand()) {
			float u = s.getUseDuration() - (p.getItemInUseCount() - e.getPartialTicks() + 1), k = doux(u / 8);
			// canon vers le haut, ramene devant soi ; la baguette tasse a petits coups
			float tasse = u > 14 && u < 36 ? MathHelper.sin((u - 14) * 0.7F) * 0.05F : 0, fini = doux((u - 36) / 5);
			k *= 1 - 0.6F * fini;
			ms.translate(-c * 0.22 * k, -0.1 * k + tasse, 0.1 * k);
			ms.rotate(Vector3f.XP.rotationDegrees(52 * k));
			ms.rotate(Vector3f.ZP.rotationDegrees(c * 14 * k));
		} else if (pret) {
			ms.translate(-c * 0.16, 0.06, 0.08);
		}
		float r = t - tir;
		if (r >= 0 && r < 12) {
			float k = r < 1.5F ? r / 1.5F : 1 - doux((r - 1.5F) / 10.5F);
			ms.translate(0, 0.06 * k, 0.28 * k);
			ms.rotate(Vector3f.XP.rotationDegrees(24 * k));
		}
		mc.getFirstPersonRenderer().renderItemSide(p, s,
				droite ? ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !droite, ms,
				e.getBuffers(), e.getLight());
		ms.pop();
	}

	/** Vu de dehors, l'arme chargee est a l'epaule, tenue a deux mains comme une arbalete. */
	@SubscribeEvent
	public static void joueur(RenderPlayerEvent.Pre e) {
		PlayerEntity p = e.getPlayer();
		ItemStack s = p.getHeldItemMainhand();
		if (s.getItem() != ArmesRats.mousquet || !ArmesRats.Mousquet.charge(s) || p.isHandActive())
			return;
		if (p.getPrimaryHand() == HandSide.RIGHT)
			e.getRenderer().getEntityModel().rightArmPose = BipedModel.ArmPose.CROSSBOW_HOLD;
		else
			e.getRenderer().getEntityModel().leftArmPose = BipedModel.ArmPose.CROSSBOW_HOLD;
	}
}
