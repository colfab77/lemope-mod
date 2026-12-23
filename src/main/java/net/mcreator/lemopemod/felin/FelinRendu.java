package net.mcreator.lemopemod.felin;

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

import net.mcreator.lemopemod.rat.RatTribuEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des cours felines : une texture par pelage + calque lumineux (yeux, gemmes, braises, givre). */
@OnlyIn(Dist.CLIENT)
public class FelinRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final ResourceLocation lueur;
	private final Modele modele;

	public FelinRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), nom, ombre);
	}

	private FelinRendu(EntityRendererManager manager, Modele modele, String nom, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/felins/" + nom + "_glow.png");
		this.shadowSize = ombre;
		this.addLayer(new Lueur(this));
	}

	@Override
	public ResourceLocation getEntityTexture(RatTribuEntity entity) {
		return modele.getTextureLocation(entity);
	}

	@Override
	public RenderType getRenderType(RatTribuEntity animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder,
			int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<RatTribuEntity> {
		private final ResourceLocation geo, anim;
		final ResourceLocation[] textures = new ResourceLocation[FelinEntity.NB_PELAGES];

		Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			// la Lame du Serment rengaine : son fichier cache l'epee en main au repos et montre celle du fourreau
			this.anim = new ResourceLocation("lemopemodv2",
					"animations/" + ("felin_onyx_chevalier".equals(nom) ? "felin_degaine" : "felin_cour") + ".animation.json");
			for (int i = 0; i < textures.length; i++)
				textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/felins/" + nom + "_" + i + ".png");
		}

		@Override
		public ResourceLocation getModelLocation(RatTribuEntity e) {
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(RatTribuEntity e) {
			return textures[e.getVariante()];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(RatTribuEntity e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(RatTribuEntity e, int id, AnimationEvent event) {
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

	private static class Lueur extends GeoLayerRenderer<RatTribuEntity> {
		private final FelinRendu rendu;

		Lueur(FelinRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, RatTribuEntity e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.lueur);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.onyxGarde, m -> new FelinRendu(m, "felin_onyx_garde", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.onyxRodeuse, m -> new FelinRendu(m, "felin_onyx_rodeuse", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.onyxAugure, m -> new FelinRendu(m, "felin_onyx_augure", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.onyxChevalier, m -> new FelinRendu(m, "felin_onyx_chevalier", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.onyxRoi, m -> new FelinRendu(m, "felin_onyx_roi", 1.0F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.albatreHallebardier, m -> new FelinRendu(m, "felin_albatre_hallebardier", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.albatreArchere, m -> new FelinRendu(m, "felin_albatre_archere", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.albatreOracle, m -> new FelinRendu(m, "felin_albatre_oracle", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.albatrePaladin, m -> new FelinRendu(m, "felin_albatre_paladin", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(FelinsCours.albatreReine, m -> new FelinRendu(m, "felin_albatre_reine", 0.9F));
		}
	}
}
