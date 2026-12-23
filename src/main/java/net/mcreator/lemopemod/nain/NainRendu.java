package net.mcreator.lemopemod.nain;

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

/** Rendu des nains : une texture par pelage + calque lumineux (runes, braises, lanterne, gemmes). */
@OnlyIn(Dist.CLIENT)
public class NainRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final ResourceLocation lueur;
	private final Modele modele;

	public NainRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), nom, ombre);
	}

	private NainRendu(EntityRendererManager manager, Modele modele, String nom, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/nains/" + nom + "_glow.png");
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
		private static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/nain_clan.animation.json");
		private final ResourceLocation geo;
		final ResourceLocation[] textures = new ResourceLocation[NainEntity.NB_PELAGES];

		Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			for (int i = 0; i < textures.length; i++)
				textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/nains/" + nom + "_" + i + ".png");
		}

		@Override
		public ResourceLocation getModelLocation(RatTribuEntity e) {
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(RatTribuEntity e) {
			return textures[Math.floorMod(e.getVariante(), textures.length)];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(RatTribuEntity e) {
			return ANIM;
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
		private final NainRendu rendu;

		Lueur(NainRendu r) {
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
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.mineur, m -> new NainRendu(m, "nain_mineur", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.gardien, m -> new NainRendu(m, "nain_gardien", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.arbaletrier, m -> new NainRendu(m, "nain_arbaletrier", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.runiste, m -> new NainRendu(m, "nain_runiste", 0.6F));
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.brasseur, m -> new NainRendu(m, "nain_brasseur", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(NainsClan.roi, m -> new NainRendu(m, "nain_roi", 0.8F));
		}
	}
}
