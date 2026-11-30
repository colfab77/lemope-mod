package net.mcreator.lemopemod.legendes;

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

import java.util.List;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu des dragons legendaires : selle visible seulement s'il en porte une (modele sans selle sinon), cou et tete qui suivent le regard, lueurs. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DragonLegendeRendu {
	@SubscribeEvent
	public static void enregistrer(FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_feu, m -> new Rendu<DragonFeu>(m, "dragon_feu", 4.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_glace, m -> new Rendu<DragonGlace>(m, "dragon_glace", 4.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_acier, m -> new Rendu<DragonAcier>(m, "dragon_acier", 2.2F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_jungle, m -> new Rendu<DragonJungle>(m, "dragon_jungle", 1.6F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_sable, m -> new Rendu<DragonSable>(m, "dragon_sable", 2.5F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_dore, m -> new Rendu<DragonDore>(m, "dragon_dore", 2.5F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_simoun, m -> new Rendu<DragonSimoun>(m, "dragon_simoun", 2.2F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_eau, m -> new Rendu<DragonEau>(m, "dragon_eau", 5.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_vouivre, m -> new Rendu<DragonVouivre>(m, "dragon_vouivre", 2.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_wyverne, m -> new Rendu<DragonWyverne>(m, "dragon_wyverne", 2.2F));
	}

	@OnlyIn(Dist.CLIENT)
	public static class Modele<T extends DragonLegendaire> extends AnimatedGeoModel<T> {
		private final ResourceLocation geo, geoSauvage, texture, anim;

		public Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			// sans selle : GeckoLib ne cache pas un os a la volee en jeu, on change donc de modele
			this.geoSauvage = new ResourceLocation("lemopemodv2", "geo/" + nom + "_sauvage.geo.json");
			this.texture = new ResourceLocation("lemopemodv2", "textures/entities/dragons/" + nom + ".png");
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + nom + ".animation.json");
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return e.estSelle() ? geo : geoSauvage;
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return texture;
		}

		@Override
		public ResourceLocation getAnimationFileLocation(T e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(T e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			IBone selle = this.getAnimationProcessor().getBone("selle");
			if (selle != null)
				selle.setHidden(!e.estSelle());
			if (e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			if (extra.isEmpty())
				return;
			float yaw = extra.get(0).netHeadYaw * ((float) Math.PI / 180F);
			float pitch = extra.get(0).headPitch * ((float) Math.PI / 180F);
			// le regard se repartit sur le cou et la tete
			String[] os = {"cou2", "cou3", "tete"};
			for (String n : os) {
				IBone b = this.getAnimationProcessor().getBone(n);
				if (b != null) {
					b.setRotationY(b.getRotationY() + yaw / 3F);
					b.setRotationX(b.getRotationX() + pitch / 3F);
				}
			}
		}
	}

	@OnlyIn(Dist.CLIENT)
	public static class Rendu<T extends DragonLegendaire> extends GeoEntityRenderer<T> {
		private final ResourceLocation texture;

		public Rendu(EntityRendererManager m, String nom, float ombre) {
			super(m, new Modele<T>(nom));
			this.texture = new ResourceLocation("lemopemodv2", "textures/entities/dragons/" + nom + ".png");
			this.shadowSize = ombre;
			this.addLayer(new Lueur<T>(this, new ResourceLocation("lemopemodv2", "textures/entities/dragons/" + nom + "_glow.png")));
		}

		@Override
		public ResourceLocation getEntityTexture(T e) {
			return texture;
		}

		@Override
		public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, IVertexBuilder vb,
				int light, ResourceLocation tex) {
			// membranes et plumes sont des plans : visibles des deux cotes
			return RenderType.getEntityCutoutNoCull(tex);
		}
	}

	@OnlyIn(Dist.CLIENT)
	private static class Lueur<T extends DragonLegendaire> extends GeoLayerRenderer<T> {
		private final ResourceLocation texture;

		Lueur(Rendu<T> r, ResourceLocation texture) {
			super(r);
			this.texture = texture;
		}

		@Override
		public void render(MatrixStack ms, IRenderTypeBuffer buffers, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = RenderType.getEyes(this.texture);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, ms, buffers,
					buffers.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
