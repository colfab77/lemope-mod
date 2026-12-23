package net.mcreator.lemopemod.noel;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

/** Rendu commun du clan de Noel : un modele par creature, une texture (teintes des lutins) et un calque lumineux. */
@OnlyIn(Dist.CLIENT)
public class NoelRendu<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final Modele<T> modele;

	public NoelRendu(EntityRendererManager manager, String nom, String animation, Function<T, String> texture, float ombre) {
		this(manager, new Modele<T>(nom, animation, texture), ombre);
	}

	private NoelRendu(EntityRendererManager manager, Modele<T> modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur<T>(this));
	}

	@Override
	public ResourceLocation getEntityTexture(T entity) {
		return modele.getTextureLocation(entity);
	}

	@Override
	public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
		private static final String[] CACHES = {"face", "crocs", "meche", "patte_av_l", "patte_av_r", "patte_ar_l", "patte_ar_r"};
		private final ResourceLocation geo, anim;
		private final Function<T, String> nomTexture;

		Modele(String nom, String animation, Function<T, String> texture) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/noel_" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/noel_" + animation + ".animation.json");
			this.nomTexture = texture;
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return new ResourceLocation("lemopemodv2", "textures/entities/noel/noel_" + nomTexture.apply(e) + ".png");
		}

		ResourceLocation lueur(T e) {
			return new ResourceLocation("lemopemodv2", "textures/entities/noel/noel_" + nomTexture.apply(e) + "_glow.png");
		}

		@Override
		public ResourceLocation getAnimationFileLocation(T e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(T e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (e instanceof CadeauPiege) {
				// endormi, rien ne le distingue d'un vrai cadeau
				boolean dodo = ((CadeauPiege) e).getEtat() == CadeauPiege.DODO;
				for (String n : CACHES) {
					IBone b = this.getAnimationProcessor().getBone(n);
					if (b != null)
						b.setHidden(dodo);
				}
				return;
			}
			if (!(e instanceof NoelEntity) || e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone tete = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || tete == null)
				return;
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * 0.6F);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * 0.5F);
		}
	}

	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		private final NoelRendu<T> rendu;

		Lueur(NoelRendu<T> r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueur(e));
			rendu.render(rendu.modele.getModel(rendu.modele.getModelLocation(e)), e, partialTicks, type, stack, buffer, buffer.getBuffer(type), 15728640,
					OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			clan(ClanNoel.pere, "pere", "pere", 0.8F);
			clan(ClanNoel.mere, "mere", "mere", 0.6F);
			clan(ClanNoel.fouettard, "fouettard", "fouettard", 0.6F);
			clan(ClanNoel.garde, "garde", "lutin", 0.35F);
			clan(ClanNoel.artificier, "artificier", "lutin", 0.35F);
			clan(ClanNoel.archer, "archer", "lutin", 0.35F);
			RenderingRegistry.registerEntityRenderingHandler(ClanNoel.cadeauPiege, m -> new NoelRendu<CadeauPiege>(m, "cadeau", "cadeau", e -> "cadeau", 0.4F));
			RenderingRegistry.registerEntityRenderingHandler(ClanNoel.traineau, m -> new NoelRendu<Traineau>(m, "traineau", "traineau", e -> "traineau", 1.3F));
		}

		private static void clan(EntityType<NoelEntity> t, String modele, String animation, float ombre) {
			RenderingRegistry.registerEntityRenderingHandler(t, m -> new NoelRendu<NoelEntity>(m, modele, animation, NoelEntity::texture, ombre));
		}
	}
}
