package net.mcreator.lemopemod.vampire;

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

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des nobles vampires : un modele et une texture par noble, plus un calque lumineux (yeux, rubis). */
@OnlyIn(Dist.CLIENT)
public class VampireRendu extends GeoEntityRenderer<VampireNoble> implements net.mcreator.lemopemod.client.RenduLeger<VampireNoble> {
	private final Modele modele;

	public VampireRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), ombre);
	}

	/** La nouvelle cour : arkhangrad_<nom> (modele, animations et texture a part). */
	static VampireRendu neuf(EntityRendererManager manager, String nom, float ombre) {
		return new VampireRendu(manager, new Modele("geo/arkhangrad_" + nom + ".geo.json", "animations/arkhangrad_" + nom + ".animation.json",
				"textures/entities/vampires/arkhangrad_" + nom), ombre);
	}

	private VampireRendu(EntityRendererManager manager, Modele modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur(this));
	}

	@Override
	public ResourceLocation getEntityTexture(VampireNoble entity) {
		return modele.texture;
	}

	@Override
	public RenderType getRenderType(VampireNoble animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder,
			int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<VampireNoble> {
		private final ResourceLocation geo, anim, texture, lueur;

		Modele(String nom) {
			this("geo/vampire_" + nom + ".geo.json", "animations/vampire.animation.json", "textures/entities/vampires/vampire_" + nom);
		}

		Modele(String geo, String anim, String texture) {
			this.geo = new ResourceLocation("lemopemodv2", geo);
			this.anim = new ResourceLocation("lemopemodv2", anim);
			this.texture = new ResourceLocation("lemopemodv2", texture + ".png");
			this.lueur = new ResourceLocation("lemopemodv2", texture + "_glow.png");
		}

		@Override
		public ResourceLocation getModelLocation(VampireNoble e) {
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(VampireNoble e) {
			return texture;
		}

		@Override
		public ResourceLocation getAnimationFileLocation(VampireNoble e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(VampireNoble e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone tete = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || tete == null)
				return;
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * 0.6F);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * 0.5F);
		}
	}

	private static class Lueur extends GeoLayerRenderer<VampireNoble> {
		private final VampireRendu rendu;

		Lueur(VampireRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, VampireNoble e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueur);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.lilispera, m -> new VampireRendu(m, "lilispera", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.lyssandra, m -> new VampireRendu(m, "lyssandra", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.vermilia, m -> new VampireRendu(m, "vermilia", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.sanguina, m -> new VampireRendu(m, "sanguina", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.mordred, m -> new VampireRendu(m, "mordred", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.ravena, m -> new VampireRendu(m, "ravena", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.maximilien, m -> new VampireRendu(m, "maximilien", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.vladislav, m -> new VampireRendu(m, "vladislav", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.varlock, m -> new VampireRendu(m, "varlock", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.sanguina2, m -> neuf(m, "sanguina", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.maximilien2, m -> neuf(m, "maximilien", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.vermilia2, m -> neuf(m, "vermilia", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.lyssandra2, m -> neuf(m, "lyssandra", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.mordred2, m -> neuf(m, "mordred", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.ravena2, m -> neuf(m, "ravena", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.lilispera2, m -> neuf(m, "lilispera", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.vladislav2, m -> neuf(m, "vladislav", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(CourVampire.varlock2, m -> neuf(m, "varlock", 0.7F));
		}
	}
}
