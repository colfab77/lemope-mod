package net.mcreator.lemopemod.porcin;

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

/**
 * Rendu du clan porcin : deux configurations par troupe (modele et texture), 4 pelages chacune,
 * calque lumineux (yeux de braise, cristaux de givre). Les betes passent par le rendu des montures (selle, coffres).
 */
@OnlyIn(Dist.CLIENT)
public class PorcinRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final Modele modele;

	public PorcinRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), ombre);
	}

	private PorcinRendu(EntityRendererManager manager, Modele modele, float ombre) {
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

	static int config(RatTribuEntity e) {
		return e.getMarques() & 1;
	}

	static class Modele extends AnimatedGeoModel<RatTribuEntity> {
		private final ResourceLocation anim;
		final ResourceLocation[] geos = new ResourceLocation[2], lueurs = new ResourceLocation[2];
		final ResourceLocation[][] textures = new ResourceLocation[2][PorcinEntity.NB_PELAGES];

		Modele(String nom) {
			this.anim = new ResourceLocation("lemopemodv2", "animations/porcin_clan.animation.json");
			for (int c = 0; c < 2; c++) {
				String n = nom + (c == 0 ? "" : "_b");
				this.geos[c] = new ResourceLocation("lemopemodv2", "geo/" + n + ".geo.json");
				this.lueurs[c] = new ResourceLocation("lemopemodv2", "textures/entities/porcins/" + n + "_glow.png");
				for (int i = 0; i < PorcinEntity.NB_PELAGES; i++)
					this.textures[c][i] = new ResourceLocation("lemopemodv2", "textures/entities/porcins/" + n + "_" + i + ".png");
			}
		}

		@Override
		public ResourceLocation getModelLocation(RatTribuEntity e) {
			return geos[config(e)];
		}

		@Override
		public ResourceLocation getTextureLocation(RatTribuEntity e) {
			return textures[config(e)][Math.min(e.getVariante(), PorcinEntity.NB_PELAGES - 1)];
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
		private final PorcinRendu rendu;

		Lueur(PorcinRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, RatTribuEntity e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueurs[config(e)]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.fendeur, m -> new PorcinRendu(m, "porcin_fendeur", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.harponneur, m -> new PorcinRendu(m, "porcin_harponneur", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.chaman, m -> new PorcinRendu(m, "porcin_chaman", 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.sonneur, m -> new PorcinRendu(m, "porcin_sonneur", 0.8F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.general, m -> new PorcinRendu(m, "porcin_general", 1.0F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsClan.chef, m -> new PorcinRendu(m, "porcin_chef", 1.2F));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) PorcinsClan.sanglier,
					m -> new MontureRendu(m, "porcins", "sanglier_guerre", 4, 1.4F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) PorcinsClan.mastodonte,
					m -> new MontureRendu(m, "porcins", "mastodonte", 4, 2.4F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) PorcinsClan.traineau,
					m -> new MontureRendu(m, "porcins", "traineau_guerre", 4, 1.6F, 2));
			// v2 : les Hures, le verrat monstre, le mammouth de guerre
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.brute, m -> new PorcinRendu(m, "hure_brute", 1.0F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.traqueur, m -> new PorcinRendu(m, "hure_traqueur", 0.9F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.sorcier, m -> new PorcinRendu(m, "hure_sorcier", 0.9F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.tambour, m -> new PorcinRendu(m, "hure_tambour", 1.0F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.massacreur, m -> new PorcinRendu(m, "hure_massacreur", 1.2F));
			RenderingRegistry.registerEntityRenderingHandler(PorcinsV2.seigneur, m -> new PorcinRendu(m, "hure_seigneur", 1.4F));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) PorcinsV2.verrat,
					m -> new MontureRendu(m, "porcins", "verrat_monstre", 4, 1.6F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) PorcinsV2.mammouth,
					m -> new MontureRendu(m, "porcins", "mammouth_guerre", 4, 2.8F, 2));
		}
	}
}
