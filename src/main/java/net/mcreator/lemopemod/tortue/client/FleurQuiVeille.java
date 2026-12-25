package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.tortue.Samourai;
import net.mcreator.lemopemod.tortue.AbriLotus;
import net.mcreator.lemopemod.magie.Ctx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.WeakHashMap;
import java.util.Map;

/** La fleur qui veille : le cimier du samourai et le petit lotus de l'ecran se ferment quand un mort est proche, meme derriere un mur. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class FleurQuiVeille {
	private static final ResourceLocation ICONES = new ResourceLocation("lemopemodv2", "textures/screens/lotus_veille.png");
	private static final double PORTEE = 16;

	private static final class Etat {
		boolean danger;
		float ouverture = 1;
		int regard = -100, tic;
	}

	private static final Map<LivingEntity, Etat> ETATS = new WeakHashMap<>();

	private FleurQuiVeille() {
	}

	private static Etat etat(LivingEntity e) {
		Etat s = ETATS.computeIfAbsent(e, x -> new Etat());
		if (e.ticksExisted - s.regard >= 10 || e.ticksExisted < s.regard) {
			s.regard = e.ticksExisted;
			boolean avant = s.danger;
			s.danger = e instanceof PlayerEntity && Samourai.complete(e) && !e.world.getEntitiesWithinAABB(LivingEntity.class,
					e.getBoundingBox().grow(PORTEE, 10, PORTEE), x -> AbriLotus.mort(x) && Ctx.ennemi((PlayerEntity) e, x)).isEmpty();
			if (s.danger && !avant && e == Minecraft.getInstance().player)
				e.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, 0.35F, 0.6F);
		}
		int tics = Math.max(0, Math.min(20, e.ticksExisted - s.tic));
		s.tic = e.ticksExisted;
		s.ouverture = Math.max(0, Math.min(1, s.ouverture + (s.danger ? -0.12F : 0.06F) * tics));
		return s;
	}

	/** Le cimier : 1 grand ouvert, 0 ferme. */
	static float ouverture(LivingEntity e) {
		return etat(e).ouverture;
	}

	@SubscribeEvent
	public static void ecran(RenderGameOverlayEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR || p == null || p.isSpectator() || !Samourai.complete(p))
			return;
		MatrixStack ms = event.getMatrixStack();
		if (!HudPlace.debut(ms, HudPlace.LOTUS, event.getWindow().getScaledWidth(), event.getWindow().getScaledHeight()))
			return;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(ICONES);
		AbstractGui.blit(ms, 1, 1, etat(p).danger ? 16 : 0, 0, 16, 16, 32, 16);
		// le repos de l'abri : un voile sombre qui descend, comme sur un objet
		float repos = p.getCooldownTracker().getCooldown(Samourai.plastron, event.getPartialTicks());
		if (repos > 0)
			AbstractGui.fill(ms, 1, 1 + Math.round(16 * (1 - repos)), 17, 17, 0x90101418);
		RenderSystem.enableBlend();
		RenderSystem.color4f(1, 1, 1, 1);
		HudPlace.fin(ms);
	}
}
