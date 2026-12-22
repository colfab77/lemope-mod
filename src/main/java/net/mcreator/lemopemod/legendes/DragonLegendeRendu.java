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
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_acier, m -> new Rendu<DragonAcier>(m, "dragon_acier", 1.8F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_jungle, m -> new Rendu<DragonJungle>(m, "dragon_jungle", 1.6F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_sable, m -> new Rendu<DragonSable>(m, "dragon_sable", 2.5F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_dore, m -> new Rendu<DragonDore>(m, "dragon_dore", 2.5F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_simoun, m -> new Rendu<DragonSimoun>(m, "dragon_simoun", 2.2F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_eau, m -> new Rendu<DragonEau>(m, "dragon_eau", 5.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_vouivre, m -> new Rendu<DragonVouivre>(m, "dragon_vouivre", 2.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_wyverne, m -> new Rendu<DragonWyverne>(m, "dragon_wyverne", 2.2F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_nocturn, m -> new Rendu<DragonNocturn>(m, "dragon_nocturn", 2.8F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_sombrevol, m -> new Rendu<DragonSombrevol>(m, "dragon_sombrevol", 2.0F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.chuchoteur_ombres, m -> new Rendu<DragonChuchoteur>(m, "chuchoteur_ombres", 1.3F));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_terre, m -> new Rendu<DragonTerre>(m, "dragon_terre", 2.6F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_lumiere, m -> new Rendu<DragonLumiere>(m, "dragon_lumiere", 2.4F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_fleur, m -> new Rendu<DragonFleur>(m, "dragon_fleur", 2.4F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.tarasque, m -> new Rendu<Tarasque>(m, "tarasque", 2.6F, 1));
	}

	/** Textures des pelages : nom.png (d'origine) puis nom_p1.png ... (variantes de couleurs). */
	static ResourceLocation[] textures(String nom, String suffixe, int pelages) {
		ResourceLocation[] t = new ResourceLocation[pelages];
		for (int i = 0; i < t.length; i++)
			t[i] = new ResourceLocation("lemopemodv2", "textures/entities/dragons/" + nom + (i == 0 ? "" : "_p" + i) + suffixe + ".png");
		return t;
	}

	@OnlyIn(Dist.CLIENT)
	public static class Modele<T extends DragonLegendaire> extends AnimatedGeoModel<T> {
		private final ResourceLocation geo, geoSauvage, anim;
		private final ResourceLocation[] textures;

		public Modele(String nom, int pelages) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			// sans selle : GeckoLib ne cache pas un os a la volee en jeu, on change donc de modele
			this.geoSauvage = new ResourceLocation("lemopemodv2", "geo/" + nom + "_sauvage.geo.json");
			this.textures = textures(nom, "", pelages);
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + nom + ".animation.json");
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return e.estSelle() ? geo : geoSauvage;
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return textures[Math.floorMod(e.getPelage(), textures.length)];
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
			// le corps suit la pente du terrain (nez vers le haut en montee)
			IBone root = this.getAnimationProcessor().getBone("root");
			if (root != null && e.suitPente())
				root.setRotationX(root.getRotationX() - (float) Math.toRadians(e.getPente(event.getPartialTick())));
			// montee, la Tarasque deroule sa queue vers l'arriere : enroulee, elle boucherait la vue du cavalier
			if (e instanceof Tarasque && e.isBeingRidden())
				for (int i = 1; i <= 8; i++) {
					IBone q = this.getAnimationProcessor().getBone("queue" + i);
					if (q != null)
						q.setRotationX(q.getRotationX() - q.getInitialSnapshot().rotationValueX * 0.65F);
				}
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
		private final ResourceLocation[] textures;
		private final float ombre;

		public Rendu(EntityRendererManager m, String nom, float ombre) {
			this(m, nom, ombre, DragonLegendaire.PELAGES);
		}

		public Rendu(EntityRendererManager m, String nom, float ombre, int pelages) {
			super(m, new Modele<T>(nom, pelages));
			this.textures = textures(nom, "", pelages);
			this.ombre = ombre;
			this.shadowSize = ombre;
			this.addLayer(new Lueur<T>(this, textures(nom, "_glow", pelages)));
		}

		/** Les dragons a pattes s'affaissent dans leur animation : pas de bascule sur le cote. */
		@Override
		protected float getDeathMaxRotation(T e) {
			return e instanceof DragonPattes ? 0.0F : super.getDeathMaxRotation(e);
		}

		/** Bebe et jeune dragons (sortis d'un oeuf) : tout le modele a leur taille. */
		@Override
		public void render(T e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
			float s = e.taille();
			this.shadowSize = this.ombre * s;
			stack.push();
			stack.scale(s, s, s);
			super.render(e, yaw, partialTicks, stack, buffers, light);
			stack.pop();
		}

		@Override
		public ResourceLocation getEntityTexture(T e) {
			return textures[Math.floorMod(e.getPelage(), textures.length)];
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
		private final ResourceLocation[] textures;

		Lueur(Rendu<T> r, ResourceLocation[] textures) {
			super(r);
			this.textures = textures;
		}

		@Override
		public void render(MatrixStack ms, IRenderTypeBuffer buffers, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = RenderType.getEyes(this.textures[Math.floorMod(e.getPelage(), this.textures.length)]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, ms, buffers,
					buffers.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
