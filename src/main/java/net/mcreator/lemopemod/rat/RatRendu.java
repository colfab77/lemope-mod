package net.mcreator.lemopemod.rat;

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
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des rats : une texture par variante (pelage x vetements) + calque lumineux (yeux rouges, cristaux). */
@OnlyIn(Dist.CLIENT)
public class RatRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final ResourceLocation lueur;
	private final ResourceLocation[] textures;

	public RatRendu(EntityRendererManager manager, String nom, String animations, float ombre) {
		this(manager, new Modele(nom, animations), nom, ombre);
	}

	/** Un modele different selon les marques de guerre (et la plateforme du grand vautour). */
	public RatRendu(EntityRendererManager manager, String nom, String animations, float ombre, int plateformes) {
		this(manager, new Modele(nom, animations).parMarques(nom, plateformes), nom, ombre);
	}

	private RatRendu(EntityRendererManager manager, Modele modele, String nom, float ombre) {
		super(manager, modele);
		this.textures = modele.textures;
		this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/rats/" + nom + "_glow.png");
		this.shadowSize = ombre;
		this.addLayer(new Lueur(this));
	}

	@Override
	protected void applyRotations(RatTribuEntity bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, 1F);
	}

	@Override
	public ResourceLocation getEntityTexture(RatTribuEntity entity) {
		return textures[entity.getVariante()];
	}

	/** L'assassin cache n'est pas dessine (on ne voit que sa petite fumee). */
	@Override
	public void render(RatTribuEntity entity, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		if (entity.isInvisible() && Minecraft.getInstance().player != null && entity.isInvisibleToPlayer(Minecraft.getInstance().player))
			return;
		super.render(entity, yaw, partialTicks, stack, buffer, light);
	}

	@Override
	public RenderType getRenderType(RatTribuEntity animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder,
			int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<RatTribuEntity> {
		private final ResourceLocation geo, anim;
		final ResourceLocation[] textures = new ResourceLocation[RatTribuEntity.NB_VARIANTES];

		Modele(String nom, String animations) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + animations + ".animation.json");
			for (int i = 0; i < textures.length; i++)
				textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/rats/" + nom + "_" + i + ".png");
		}

		/**
		 * Le general et le grand vautour ont un modele par combinaison (plateforme x marques de guerre) : chaque
		 * fichier ne contient que les os utiles (cacher des os a la volee ne marchait pas en jeu).
		 */
		private ResourceLocation[] geos;

		/** Le general : 4 modeles (marques). Le grand vautour : 2 par combinaison de nacelles (intact / balafre et borgne). */
		Modele parMarques(String nom, int combinaisons) {
			int m = combinaisons > 1 ? 2 : 4;
			this.geos = new ResourceLocation[combinaisons * m];
			for (int i = 0; i < this.geos.length; i++)
				this.geos[i] = new ResourceLocation("lemopemodv2", "geo/" + nom + (combinaisons > 1 ? "_c" + (i / m) : "") + "_m" + (i % m) + ".geo.json");
			return this;
		}

		@Override
		public ResourceLocation getModelLocation(RatTribuEntity e) {
			if (this.geos == null)
				return geo;
			if (e instanceof GrandVautour)
				return this.geos[Math.min(this.geos.length - 1, ((GrandVautour) e).getPlateforme() * 2 + (e.getMarques() != 0 ? 1 : 0))];
			return this.geos[Math.min(this.geos.length - 1, e.getMarques() & 3)];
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
		private final RatRendu rendu;

		Lueur(RatRendu r) {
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
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.soldat, m -> new RatRendu(m, "rat_soldat", "rat_tribu", 0.45F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.assassin, m -> new RatRendu(m, "rat_assassin", "rat_tribu", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.chaman, m -> new RatRendu(m, "rat_chaman", "rat_tribu", 0.45F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.chef, m -> new RatRendu(m, "rat_chef", "rat_tribu", 0.55F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.mousquetaire, m -> new RatRendu(m, "rat_mousquetaire", "rat_tribu", 0.45F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.monture, m -> new RatRendu(m, "rat_monture", "rat_monture", 0.9F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.vautour, m -> new RatRendu(m, "vautour_guerre", "vautour_guerre", 1.0F));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.general, m -> new RatRendu(m, "rat_general", "rat_tribu", 0.55F, 1));
			RenderingRegistry.registerEntityRenderingHandler(RatsTribu.grand_vautour, m -> new RatRendu(m, "grand_vautour", "grand_vautour", 1.8F, GrandVautour.COMBOS.length));
		}
	}
}
