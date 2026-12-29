package net.mcreator.lemopemod.village.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageModule;
import net.mcreator.lemopemod.village.HabitantEntity;
import net.mcreator.lemopemod.village.Habitant;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Modele provisoire des habitants (une silhouette encapuchonnee, 6 habits) et leurs bulles de parole. Textures : outils/village/habitants.py */
@OnlyIn(Dist.CLIENT)
public class HabitantRendu extends BipedRenderer<HabitantEntity, BipedModel<HabitantEntity>> {
	private static final ResourceLocation[] TEXTURES = new ResourceLocation[Habitant.VISAGES];
	static {
		for (int i = 0; i < TEXTURES.length; i++)
			TEXTURES[i] = new ResourceLocation("lemopemodv2", "textures/entities/village/habitant_" + i + ".png");
	}

	public HabitantRendu(EntityRendererManager m) {
		super(m, new BipedModel<>(0F), 0.4F);
	}

	@Override
	public ResourceLocation getEntityTexture(HabitantEntity e) {
		return TEXTURES[e.visage()];
	}

	@Override
	public void render(HabitantEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		super.render(e, yaw, pt, ms, buf, lumiere);
		String t = e.bulle();
		Minecraft mc = Minecraft.getInstance();
		if (t.isEmpty() || mc.getRenderViewEntity() == null || mc.getRenderViewEntity().getDistanceSq(e) > 20 * 20)
			return;
		ms.push();
		ms.translate(0, e.getHeight() + 0.85, 0);
		ms.rotate(renderManager.getCameraOrientation());
		ms.scale(-0.022F, -0.022F, 0.022F);
		Matrix4f m = ms.getLast().getMatrix();
		FontRenderer f = mc.fontRenderer;
		f.renderString(t, -f.getStringWidth(t) / 2F, 0, 0xFFFFF4D8, false, m, buf, false, 0xB0201810, 0xF000F0);
		ms.pop();
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(VillageModule.habitant, HabitantRendu::new);
		}
	}
}
