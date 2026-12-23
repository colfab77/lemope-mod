package net.mcreator.lemopemod.compagnon;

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

import net.mcreator.lemopemod.entity.AetheriaEntity;

import java.util.List;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Rendu d'Aetheria : une texture par tenue + son calque lumineux (iris d'or, coeur de mana, runes).
 * Hors combat les rapieres sont au fourreau ; en combat elles passent en main. Hors service, plus aucune lueur.
 */
@OnlyIn(Dist.CLIENT)
public class AetheriaRendu extends GeoEntityRenderer<Aetheria> implements net.mcreator.lemopemod.client.RenduLeger<Aetheria> {
	private static final ResourceLocation[] TEXTURES = new ResourceLocation[3];
	private static final ResourceLocation[] LUEURS = new ResourceLocation[3];
	private static final String[] ARMURE = {"armure_torse", "armure_bras_l", "armure_bras_r", "armure_avbras_l", "armure_avbras_r",
			"armure_bassin", "armure_tibia_l", "armure_tibia_r", "armure_pied_l", "armure_pied_r"};
	static {
		for (int i = 0; i < 3; i++) {
			TEXTURES[i] = new ResourceLocation("lemopemodv2", "textures/entities/aetheria/aetheria_" + i + ".png");
			LUEURS[i] = new ResourceLocation("lemopemodv2", "textures/entities/aetheria/aetheria_" + i + "_glow.png");
		}
	}

	public AetheriaRendu(EntityRendererManager manager) {
		super(manager, new Modele());
		this.shadowSize = 0.5F;
		this.addLayer(new Lueur(this));
	}

	/** En voyage (repliee dans le Ligavox), elle n'est pas dessinee. */
	@Override
	public void render(Aetheria e, float yaw, float pt, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		if (e.enVoyage())
			return;
		super.render(e, yaw, pt, stack, buffer, light);
		net.mcreator.lemopemod.compagnon.client.IntentionRendu.dessiner(e, stack, buffer, this.renderManager);
	}

	/** 0 et 1 : tenues de tissu ; 2 : avec l'armure de dame de cuivre. */
	static int texture(Aetheria e) {
		return e.armure() ? 2 : e.tenue();
	}

	@Override
	public ResourceLocation getEntityTexture(Aetheria e) {
		return TEXTURES[texture(e)];
	}

	@Override
	public RenderType getRenderType(Aetheria animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<Aetheria> {
		private static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/aetheria.geo.json");
		private static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/aetheria.animation.json");

		@Override
		public ResourceLocation getModelLocation(Aetheria e) {
			return GEO;
		}

		@Override
		public ResourceLocation getTextureLocation(Aetheria e) {
			return TEXTURES[texture(e)];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(Aetheria e) {
			return ANIM;
		}

		private void cacher(String os, boolean c) {
			IBone b = this.getAnimationProcessor().getBone(os);
			if (b != null)
				b.setHidden(c);
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(Aetheria e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			boolean armee = e.armesSorties();
			cacher("arme", !armee);
			cacher("arme_g", !armee);
			cacher("poignees", armee);
			boolean armure = e.armure();
			for (String os : ARMURE)
				cacher(os, !armure);
			if (e.inerte() || e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone tete = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || tete == null)
				return;
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * 0.6F);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * 0.5F);
		}
	}

	private static class Lueur extends GeoLayerRenderer<Aetheria> {
		private final AetheriaRendu rendu;

		Lueur(AetheriaRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, Aetheria e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			if (e.inerte() || e.enVoyage())
				return;
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(LUEURS[texture(e)]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler((net.minecraft.entity.EntityType) AetheriaEntity.entity, m -> new AetheriaRendu(m));
		}
	}
}
