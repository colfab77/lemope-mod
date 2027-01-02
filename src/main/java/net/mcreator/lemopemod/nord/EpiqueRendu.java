package net.mcreator.lemopemod.nord;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.grue.CigognePhenix;
import net.mcreator.lemopemod.entity.VolfEntity;
import net.mcreator.lemopemod.entity.PolarpuffleEntity;
import net.mcreator.lemopemod.entity.LouplicornEntity;
import net.mcreator.lemopemod.entity.HippodesableEntity;
import net.mcreator.lemopemod.entity.EscargotpolaireEntity;
import net.mcreator.lemopemod.entity.AbominotouffepetEntity;
import net.mcreator.lemopemod.entity.AbominotouffebEntity;
import net.mcreator.lemopemod.entity.AbominotouffeaEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.function.Function;
import java.util.List;

/**
 * Rendu des grandes betes epiques (outils/epique) : texture, calque lumineux, et tete qui suit le regard.
 * Le suffixe choisit une variante du modele (l'escargot : nu, selle, selle et coffre).
 */
@OnlyIn(Dist.CLIENT)
public class EpiqueRendu<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final Modele<T> modele;

	public EpiqueRendu(EntityRendererManager manager, String nom, float ombre, float regard, Function<T, String> suffixe) {
		this(manager, nom, ombre, regard, suffixe, e -> "");
	}

	/** robe : suffixe de la texture (pelages), le modele ne change pas. */
	public EpiqueRendu(EntityRendererManager manager, String nom, float ombre, float regard, Function<T, String> suffixe, Function<T, String> robe) {
		this(manager, new Modele<>(nom, regard, suffixe, robe), ombre);
	}

	private EpiqueRendu(EntityRendererManager manager, Modele<T> modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur<>(this));
	}

	/** Un petit est la meme bete, moitie moins grande (l'agrandissement vaut aussi pour le calque lumineux). */
	@Override
	public void render(T e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		stack.push();
		if (e.isChild())
			stack.scale(0.5F, 0.5F, 0.5F);
		super.render(e, yaw, partialTicks, stack, buffer, light);
		stack.pop();
	}

	@Override
	protected void applyRotations(T bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, 1F);
	}

	@Override
	public ResourceLocation getEntityTexture(T e) {
		return modele.getTextureLocation(e);
	}

	@Override
	public RenderType getRenderType(T e, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	/** L'animation « death » couche la bete toute seule. */
	@Override
	protected float getDeathMaxRotation(T e) {
		return 0.0F;
	}

	static class Modele<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
		private final String nom;
		private final float regard;
		private final Function<T, String> suffixe, robe;
		private final java.util.Map<String, ResourceLocation> geos = new java.util.HashMap<>();
		private final ResourceLocation anim;
		private final java.util.Map<String, ResourceLocation> textures = new java.util.HashMap<>(), lueurs = new java.util.HashMap<>();

		Modele(String nom, float regard, Function<T, String> suffixe, Function<T, String> robe) {
			this.nom = nom;
			this.regard = regard;
			this.suffixe = suffixe;
			this.robe = robe;
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + nom + ".animation.json");
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return geos.computeIfAbsent(suffixe.apply(e), s -> new ResourceLocation("lemopemodv2", "geo/" + nom + s + ".geo.json"));
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return textures.computeIfAbsent(robe.apply(e), r -> new ResourceLocation("lemopemodv2", "textures/entities/texture_" + nom + r + ".png"));
		}

		ResourceLocation lueur(T e) {
			return lueurs.computeIfAbsent(robe.apply(e), r -> new ResourceLocation("lemopemodv2", "textures/entities/texture_" + nom + r + "_glow.png"));
		}

		@Override
		public ResourceLocation getAnimationFileLocation(T e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(T e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (regard <= 0 || e.getHealth() <= 0 || e.isSneaking())
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone tete = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || tete == null)
				return;
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * regard);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * regard * 0.8F);
		}
	}

	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		private final EpiqueRendu<T> rendu;

		Lueur(EpiqueRendu<T> r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueur(e));
			rendu.render(rendu.modele.getModel(rendu.modele.getModelLocation(e)), e, partialTicks, type, stack, buffer, buffer.getBuffer(type),
					15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(PolarpuffleEntity.entity,
					m -> new EpiqueRendu<PolarpuffleEntity.CustomEntity>(m, "polar_puffle", 1.0F, 0.5F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(EscargotpolaireEntity.entity,
					m -> new EpiqueRendu<EscargotpolaireEntity.CustomEntity>(m, "escargot_polaire", 1.5F, 0.4F,
							e -> e.aCoffre() ? "_selle_coffre" : e.aSelle() ? "_selle" : ""));
			RenderingRegistry.registerEntityRenderingHandler(CigognePhenix.cigogne,
					m -> new EpiqueRendu<CigognePhenix.Cigogne>(m, "cigogne_phenix", 0.0F, 0.0F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(LouplicornEntity.entity,
					m -> new EpiqueRendu<LouplicornEntity.CustomEntity>(m, "loup_licorn", 1.2F, 0.5F, e -> "", Robes::suffixe));
			RenderingRegistry.registerEntityRenderingHandler(VolfEntity.entity,
					m -> new EpiqueRendu<VolfEntity.CustomEntity>(m, "volf", 2.0F, 0.4F, e -> "", Robes::suffixe));
			RenderingRegistry.registerEntityRenderingHandler(YetisCorne.yeti_corne,
					m -> new EpiqueRendu<YetiCorneEntity>(m, "yeti_corne", 1.3F, 0.6F, e -> "", Robes::yeti));
			RenderingRegistry.registerEntityRenderingHandler(Yacks.yack,
					m -> new EpiqueRendu<YackEntity>(m, "yack_givre", 1.6F, 0.4F, e -> e.estTondu() ? "_tondu" : "", e -> e.estTondu() ? "_tondu" : ""));
			RenderingRegistry.registerEntityRenderingHandler(HippodesableEntity.entity,
					m -> new EpiqueRendu<HippodesableEntity.CustomEntity>(m, "hippodesable", 2.2F, 0.25F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(AbominotouffeaEntity.entity,
					m -> new EpiqueRendu<AbominotouffeaEntity.CustomEntity>(m, "abominotouffe_tondu", 1.3F, 0.0F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(AbominotouffebEntity.entity,
					m -> new EpiqueRendu<AbominotouffebEntity.CustomEntity>(m, "abominotouffe", 1.4F, 0.0F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(AbominotouffepetEntity.entity,
					m -> new EpiqueRendu<AbominotouffepetEntity.CustomEntity>(m, "abominotouffepet", 0.6F, 0.0F, e -> ""));
		}
	}
}
