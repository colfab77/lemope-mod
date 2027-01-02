package net.mcreator.lemopemod.serpent;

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
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import java.util.List;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu des grands serpents : le cou et la tete suivent le regard, yeux et joyaux luisent dans le noir. */
@OnlyIn(Dist.CLIENT)
public class GrandSerpentRendu extends GeoEntityRenderer<GrandSerpentEntity> implements net.mcreator.lemopemod.client.RenduLeger<GrandSerpentEntity> {
	public GrandSerpentRendu(EntityRendererManager m, Espece e) {
		super(m, new Modele(e));
		this.shadowSize = e.largeur * 0.8F;
		this.addLayer(new Lueur(this));
	}

	static ResourceLocation texture(GrandSerpentEntity e, String suffixe) {
		if (e.getEtat() == Monture.MUE)
			return new ResourceLocation("lemopemodv2", "textures/entities/serpents/basilic_mue.png");
		String variante = e.espece == Espece.GLACE && e.getVariante() == 1 ? "_rouge" : "";
		return new ResourceLocation("lemopemodv2", "textures/entities/serpents/" + e.espece.nom + variante + suffixe + ".png");
	}

	/** Les petits sortis d'un oeuf : tout le modele a leur taille. */
	@Override
	public void render(GrandSerpentEntity e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
		if (e.getEtat() == Monture.PLONGE) {
			this.shadowSize = 0;
			return;
		}
		float s = e.taille();
		this.shadowSize = e.espece.largeur * 0.5F * s;
		stack.push();
		stack.scale(s, s, s);
		super.render(e, yaw, partialTicks, stack, buffers, light);
		stack.pop();
	}

	@Override
	protected void applyRotations(GrandSerpentEntity bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, bete.taille());
	}

	@Override
	public ResourceLocation getEntityTexture(GrandSerpentEntity e) {
		return texture(e, "");
	}

	@Override
	public RenderType getRenderType(GrandSerpentEntity e, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, IVertexBuilder vb, int light,
			ResourceLocation tex) {
		return e.getEtat() == Monture.MUE ? RenderType.getEntityTranslucent(tex) : RenderType.getEntityCutoutNoCull(tex);
	}

	/** Le modele s'allonge deja au sol en mourant : pas de bascule sur le cote. */
	@Override
	protected float getDeathMaxRotation(GrandSerpentEntity e) {
		return 0.0F;
	}

	private static class Modele extends AnimatedGeoModel<GrandSerpentEntity> {
		private static final String[] REGARD = {"cou3", "cou4", "tete"};
		private final ResourceLocation geo, anim;

		Modele(Espece e) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + e.nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + e.nom + ".animation.json");
		}

		@Override
		public ResourceLocation getModelLocation(GrandSerpentEntity e) {
			return this.geo;
		}

		@Override
		public ResourceLocation getTextureLocation(GrandSerpentEntity e) {
			return texture(e, "");
		}

		@Override
		public ResourceLocation getAnimationFileLocation(GrandSerpentEntity e) {
			return this.anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(GrandSerpentEntity e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			IBone selle = this.getAnimationProcessor().getBone("selle");
			if (selle != null)
				selle.setHidden(!e.estSelle());
			if (e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			if (extra.isEmpty())
				return;
			float lacet = MathHelper.clamp(extra.get(0).netHeadYaw, -60F, 60F) * ((float) Math.PI / 180F) / REGARD.length;
			float tangage = MathHelper.clamp(extra.get(0).headPitch, -30F, 40F) * ((float) Math.PI / 180F) / REGARD.length;
			if (e.isBeingRidden()) {
				// le cou porte le cavalier : seule la tete suit son regard
				IBone t = this.getAnimationProcessor().getBone("tete");
				if (t != null)
					t.setRotationX(t.getRotationX() + tangage * REGARD.length * 0.5F + (parSesYeux(e) ? degager(e.espece) : 0.0F));
				return;
			}
			for (String n : REGARD) {
				IBone b = this.getAnimationProcessor().getBone(n);
				if (b != null) {
					b.setRotationY(b.getRotationY() + lacet);
					b.setRotationX(b.getRotationX() + tangage);
				}
			}
		}
	}

	/** Par les yeux du cavalier, la tete s'incline un peu plus pour que ses cornes ou sa crete ne cachent pas la route. */
	private static float degager(Espece e) {
		return e == Espece.SONNETTE || e == Espece.BASILIC ? -0.45F : e == Espece.PLUMES ? 0.35F : 0.0F;
	}

	private static boolean parSesYeux(GrandSerpentEntity e) {
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && mc.player.getRidingEntity() == e && mc.gameSettings.getPointOfView() == PointOfView.FIRST_PERSON;
	}

	private static class Lueur extends GeoLayerRenderer<GrandSerpentEntity> {
		Lueur(GrandSerpentRendu r) {
			super(r);
		}

		@Override
		public void render(MatrixStack ms, IRenderTypeBuffer buffers, int light, GrandSerpentEntity e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			if (e.getEtat() == Monture.MUE)
				return;
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(texture(e, "_glow"));
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, ms, buffers,
					buffers.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	/** Le cavalier disparait sous le sable avec son serpent. */
	@Mod.EventBusSubscriber(value = Dist.CLIENT)
	public static class CavalierCache {
		@SubscribeEvent
		public static void rendu(RenderPlayerEvent.Pre e) {
			if (e.getPlayer().getRidingEntity() instanceof GrandSerpentEntity && ((GrandSerpentEntity) e.getPlayer().getRidingEntity()).getEtat() == Monture.PLONGE)
				e.setCanceled(true);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(GrandsSerpents.sonnette, m -> new GrandSerpentRendu(m, Espece.SONNETTE));
			RenderingRegistry.registerEntityRenderingHandler(GrandsSerpents.plumes, m -> new GrandSerpentRendu(m, Espece.PLUMES));
			RenderingRegistry.registerEntityRenderingHandler(GrandsSerpents.basilic, m -> new GrandSerpentRendu(m, Espece.BASILIC));
			RenderingRegistry.registerEntityRenderingHandler(GrandsSerpents.glace, m -> new GrandSerpentRendu(m, Espece.GLACE));
			RenderingRegistry.registerEntityRenderingHandler(GrandsSerpents.collerette, m -> new GrandSerpentRendu(m, Espece.COLLERETTE));
		}
	}
}
