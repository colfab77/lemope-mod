package net.mcreator.lemopemod.fennec;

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

/** Rendu des fennecs : une texture par variante (pelage x tissu) + calque lumineux (yeux ambre, braises). */
@OnlyIn(Dist.CLIENT)
public class FennecRendu extends GeoEntityRenderer<RatTribuEntity> implements net.mcreator.lemopemod.client.RenduLeger<RatTribuEntity> {
	private final ResourceLocation lueur;
	private final Modele modele;

	public FennecRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele(nom), nom, ombre);
	}

	private FennecRendu(EntityRendererManager manager, Modele modele, String nom, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/fennecs/" + nom + "_glow.png");
		this.shadowSize = ombre;
		this.addLayer(new Lueur(this));
	}

	/** Tapi dans le sable : on l'enfonce, seules les oreilles (et les yeux qui brillent) depassent. */
	@Override
	public void render(RatTribuEntity e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		boolean cache = e instanceof FennecEntity && ((FennecEntity) e).estCache();
		if (cache) {
			stack.push();
			stack.translate(0, -1.12, 0);
		}
		super.render(e, yaw, partialTicks, stack, buffer, light);
		if (cache)
			stack.pop();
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
		final ResourceLocation[] textures = new ResourceLocation[FennecEntity.NB_VARIANTES_FENNEC];

		Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/fennec_tribu.animation.json");
			for (int i = 0; i < textures.length; i++)
				textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/fennecs/" + nom + "_" + i + ".png");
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
		private final FennecRendu rendu;

		Lueur(FennecRendu r) {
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
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.eclaireur, m -> new FennecRendu(m, "fennec_eclaireur", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.pisteur, m -> new FennecRendu(m, "fennec_pisteur", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.trappeur, m -> new FennecRendu(m, "fennec_trappeur", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.marchand, m -> new FennecRendu(m, "fennec_marchand", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.chef, m -> new FennecRendu(m, "fennec_chef", 0.5F));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.pirate, m -> new FennecRendu(m, "fennec_pirate", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.scorpion,
					m -> new MontureRendu(m, "scorpion", "scorpion_fennec", Scorpion.NB_SOUCHES, 1.1F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.scarabee,
					m -> new MontureRendu(m, "desert", "scarabee_bat", 4, 1.1F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.gerboise,
					m -> new MontureRendu(m, "desert", "gerboise_course", 4, 0.6F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.lezard,
					m -> new MontureRendu(m, "desert", "lezard_collerette", 4, 0.7F, 1));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.charVoile,
					m -> new MontureRendu(m, "desert", "char_a_voile", 4, 1.0F, 2));
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) FennecsClan.charPirate,
					m -> new MontureRendu(m, "desert", "char_pirate", 4, 1.0F, 2));
			RenderingRegistry.registerEntityRenderingHandler(FennecsClan.ver, VerRendu::new);
		}
	}
}
