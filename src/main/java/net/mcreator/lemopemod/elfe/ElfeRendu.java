package net.mcreator.lemopemod.elfe;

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
import net.mcreator.lemopemod.rat.MontureRendu;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des elfes : une texture par saison + son calque lumineux (yeux, fleurs de lumiere, gemmes). La biche utilise le rendu des montures. */
@OnlyIn(Dist.CLIENT)
public class ElfeRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final Modele modele;

	public ElfeRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), ombre);
	}

	private ElfeRendu(EntityRendererManager manager, Modele modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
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
		final ResourceLocation[] textures = new ResourceLocation[ElfeEntity.NB_PELAGES];
		final ResourceLocation[] lueurs = new ResourceLocation[ElfeEntity.NB_PELAGES];

		Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/elfe_sylve.animation.json");
			for (int i = 0; i < textures.length; i++) {
				textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/elfes/" + nom + "_" + i + ".png");
				lueurs[i] = new ResourceLocation("lemopemodv2", "textures/entities/elfes/" + nom + "_" + i + "_glow.png");
			}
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
		private final ElfeRendu rendu;

		Lueur(ElfeRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, RatTribuEntity e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueurs[e.getVariante()]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElfesSylve.sentinelle, m -> new ElfeRendu(m, "elfe_sentinelle", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(ElfesSylve.gardien, m -> new ElfeRendu(m, "elfe_gardien", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(ElfesSylve.semeuse, m -> new ElfeRendu(m, "elfe_semeuse", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(ElfesSylve.chevalier, m -> new ElfeRendu(m, "elfe_chevalier", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(ElfesSylve.dame, m -> new ElfeRendu(m, "elfe_dame", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) ElfesSylve.biche,
					m -> new MontureRendu(m, "elfes", "biche_sylve", ElfeEntity.NB_PELAGES, 0.8F, 2));
		}
	}
}
