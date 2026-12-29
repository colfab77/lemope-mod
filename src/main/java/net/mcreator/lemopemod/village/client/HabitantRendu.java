package net.mcreator.lemopemod.village.client;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageModule;
import net.mcreator.lemopemod.village.HabitantEntity;
import net.mcreator.lemopemod.village.Apparence;
import net.mcreator.lemopemod.client.RenduLeger;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des habitants (les Aubains, un modele par Apparence) et de leurs bulles de parole. Modeles : outils/aubains/fabriquer.py */
@OnlyIn(Dist.CLIENT)
public class HabitantRendu extends GeoEntityRenderer<HabitantEntity> implements RenduLeger<HabitantEntity> {
	public HabitantRendu(EntityRendererManager m) {
		super(m, new Modele());
		this.shadowSize = 0.45F;
		this.addLayer(new Lueur(this));
	}

	private static ResourceLocation texture(HabitantEntity e, String suite) {
		return new ResourceLocation("lemopemodv2", "textures/entities/aubains/" + e.apparence().id() + suite + ".png");
	}

	@Override
	public ResourceLocation getEntityTexture(HabitantEntity e) {
		return texture(e, "");
	}

	@Override
	public RenderType getRenderType(HabitantEntity e, float pt, MatrixStack ms, IRenderTypeBuffer buf, IVertexBuilder b, int lumiere, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	/** De combien le nom et la bulle montent, pour ne pas toucher les cornes. */
	private static float monter(HabitantEntity e) {
		return e.isSleeping() ? 0 : Math.max(0, e.apparence().corps.haut - e.getHeight());
	}

	/** Le nom se lit seulement quand on vise l'habitant. */
	@Override
	protected boolean canRenderName(HabitantEntity e) {
		return e.hasCustomName() && e == this.renderManager.pointedEntity;
	}

	@Override
	protected void renderName(HabitantEntity e, ITextComponent nom, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		ms.push();
		ms.translate(0, monter(e), 0);
		super.renderName(e, nom, ms, buf, lumiere);
		ms.pop();
	}

	@Override
	public void render(HabitantEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		super.render(e, yaw, pt, ms, buf, lumiere);
		String t = e.bulle();
		Minecraft mc = Minecraft.getInstance();
		if (t.isEmpty() || mc.getRenderViewEntity() == null || mc.getRenderViewEntity().getDistanceSq(e) > 20 * 20)
			return;
		ms.push();
		ms.translate(0, e.getHeight() + 0.85 + monter(e), 0);
		ms.rotate(renderManager.getCameraOrientation());
		ms.scale(-0.022F, -0.022F, 0.022F);
		Matrix4f m = ms.getLast().getMatrix();
		FontRenderer f = mc.fontRenderer;
		f.renderString(t, -f.getStringWidth(t) / 2F, 0, 0xFFFFF4D8, false, m, buf, false, 0xB0201810, 0xF000F0);
		ms.pop();
	}

	private static class Modele extends AnimatedGeoModel<HabitantEntity> {
		private final ResourceLocation[] geos = new ResourceLocation[Apparence.nombre()], anims = new ResourceLocation[Apparence.Corps.values().length];

		Modele() {
			for (Apparence a : Apparence.values())
				geos[a.ordinal()] = new ResourceLocation("lemopemodv2", "geo/aubain_" + a.id() + ".geo.json");
			for (Apparence.Corps c : Apparence.Corps.values())
				anims[c.ordinal()] = new ResourceLocation("lemopemodv2", "animations/aubain_" + c.id() + ".animation.json");
		}

		@Override
		public ResourceLocation getModelLocation(HabitantEntity e) {
			return geos[e.apparence().ordinal()];
		}

		@Override
		public ResourceLocation getTextureLocation(HabitantEntity e) {
			return texture(e, "");
		}

		@Override
		public ResourceLocation getAnimationFileLocation(HabitantEntity e) {
			return anims[e.apparence().corps.ordinal()];
		}

		/** La tete suit le regard. */
		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(HabitantEntity e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (e.getHealth() <= 0 || e.isSleeping())
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone b = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || b == null)
				return;
			float k = (float) Math.PI / 180F * 0.7F;
			b.setRotationY(b.getRotationY() + MathHelper.clamp(extra.get(0).netHeadYaw, -70F, 70F) * k);
			b.setRotationX(b.getRotationX() + MathHelper.clamp(extra.get(0).headPitch, -40F, 40F) * k);
		}
	}

	private static class Lueur extends GeoLayerRenderer<HabitantEntity> {
		private final HabitantRendu rendu;

		Lueur(HabitantRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack ms, IRenderTypeBuffer buf, int lumiere, HabitantEntity e, float limbSwing, float limbSwingAmount, float pt, float age, float lacet,
				float tangage) {
			if (e.isInvisible())
				return;
			RenderType type = RenduLeger.lueur(texture(e, "_glow"));
			this.rendu.render(this.rendu.getGeoModelProvider().getModel(this.rendu.getGeoModelProvider().getModelLocation(e)), e, pt, type, ms, buf, buf.getBuffer(type), 15728640,
					OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(VillageModule.habitant, HabitantRendu::new);
		}
	}
}
