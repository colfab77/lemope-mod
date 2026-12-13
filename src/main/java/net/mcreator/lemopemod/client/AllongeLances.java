package net.mcreator.lemopemod.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.Minecraft;

/**
 * Lances et armes d'hast : plus d'allonge au corps a corps (5 blocs au lieu de 3).
 * Minecraft 1.16 limite l'attaque a 3 blocs cote client ; le serveur accepte jusqu'a 6.
 * Quand le clic gauche ne vise aucune creature, on cherche une creature plus loin sur la ligne de vue
 * et on l'attaque normalement (degats, recharge et enchantements de l'arme sont ceux de Minecraft).
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public class AllongeLances {
	private static final double PORTEE = 5.0;

	public static boolean estUneLance(ItemStack s) {
		if (s.isEmpty() || s.getItem().getRegistryName() == null)
			return false;
		ResourceLocation id = s.getItem().getRegistryName();
		if (!"lemopemodv2".equals(id.getNamespace()))
			return false;
		String n = id.getPath();
		return n.equals("lanceoricron") || n.equals("lancesquelettique") || n.equals("epeesqueletiquelegendaire") || n.equals("fauchard")
				|| ((n.startsWith("lance") || n.contains("_lance") || n.contains("hallebarde")) && !n.contains("lancer"));
	}

	@SubscribeEvent
	public static void clic(InputEvent.ClickInputEvent e) {
		if (!e.isAttack() || e.getHand() != Hand.MAIN_HAND)
			return;
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (p == null || mc.playerController == null || p.isSpectator() || mc.world == null)
			return;
		if (mc.objectMouseOver != null && mc.objectMouseOver.getType() == RayTraceResult.Type.ENTITY)
			return; // Minecraft s'en occupe deja
		if (!estUneLance(p.getHeldItemMainhand()))
			return;
		Vector3d oeil = p.getEyePosition(1F);
		Vector3d vue = p.getLook(1F);
		Vector3d fin = oeil.add(vue.x * PORTEE, vue.y * PORTEE, vue.z * PORTEE);
		double max = PORTEE * PORTEE;
		if (mc.objectMouseOver != null && mc.objectMouseOver.getType() == RayTraceResult.Type.BLOCK)
			max = Math.min(max, mc.objectMouseOver.getHitVec().squareDistanceTo(oeil)); // pas a travers les murs
		AxisAlignedBB zone = p.getBoundingBox().expand(vue.x * PORTEE, vue.y * PORTEE, vue.z * PORTEE).grow(1.0);
		EntityRayTraceResult r = ProjectileHelper.rayTraceEntities(p, oeil, fin, zone,
				x -> !x.isSpectator() && x.canBeCollidedWith() && x != p.getRidingEntity(), max);
		if (r == null || r.getEntity() == null)
			return;
		mc.playerController.attackEntity(p, r.getEntity());
		p.swingArm(Hand.MAIN_HAND);
		e.setSwingHand(false);
		e.setCanceled(true);
	}
}
