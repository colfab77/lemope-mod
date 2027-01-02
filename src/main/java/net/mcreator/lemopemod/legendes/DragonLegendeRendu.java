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

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;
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
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_nuit, m -> new Rendu<DragonNuit>(m, "dragon_nuit", 1.6F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_long, m -> new Rendu<DragonLong>(m, "dragon_long", 2.2F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragon_lent, m -> new Rendu<DragonLent>(m, "dragon_lent", 1.7F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.phenix, m -> new Rendu<Phenix>(m, "phenix", 1.8F, 1));
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.dragonnet, RenduDragonnet::new);
		RenderingRegistry.registerEntityRenderingHandler(DragonsLegendaires.cocatrix, m -> new Rendu<Cocatrix>(m, "cocatrix", 0.6F, 1, 0.44F));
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
			// montee, la chouette se penche presque a plat : son dos porte la selle, la tete et les pattes restent droites
			if (e instanceof DragonChuchoteur && e.isBeingRidden())
				for (String n : new String[]{"corps", "tete", "patte_l", "patte_r"}) {
					IBone b = this.getAnimationProcessor().getBone(n);
					if (b != null)
						b.setRotationX(b.getRotationX() + b.getInitialSnapshot().rotationValueX * 0.9F);
				}
			// monte, le dragon long allonge son cou : dresse, sa criniere cacherait la route
			if (e instanceof DragonLong && e.isBeingRidden())
				for (int i = 1; i <= 6; i++) {
					IBone c = this.getAnimationProcessor().getBone("cou" + i);
					if (c != null)
						c.setRotationX(c.getRotationX() - c.getInitialSnapshot().rotationValueX * 0.65F);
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
	public static class Rendu<T extends DragonLegendaire> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
		private final ResourceLocation[] textures;
		private final float ombre, echelle;

		public Rendu(EntityRendererManager m, String nom, float ombre) {
			this(m, nom, ombre, DragonLegendaire.PELAGES, 1.0F);
		}

		public Rendu(EntityRendererManager m, String nom, float ombre, int pelages) {
			this(m, nom, ombre, pelages, 1.0F);
		}

		/** echelle : taille du modele en jeu par rapport au fichier (les petits sont construits plus grands, pour leurs details). */
		public Rendu(EntityRendererManager m, String nom, float ombre, int pelages, float echelle) {
			super(m, new Modele<T>(nom, pelages));
			this.textures = textures(nom, "", pelages);
			this.ombre = ombre;
			this.echelle = echelle;
			this.shadowSize = ombre;
			this.addLayer(new Lueur<T>(this, textures(nom, "_glow", pelages)));
		}

		/** Les dragons a pattes s'affaissent dans leur animation : pas de bascule sur le cote. */
		@Override
		protected float getDeathMaxRotation(T e) {
			return e instanceof DragonPattes || e instanceof DragonSombrevol ? 0.0F : super.getDeathMaxRotation(e);
		}

		/** Bebe et jeune dragons (sortis d'un oeuf) : tout le modele a leur taille. */
		@Override
		public void render(T e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
			float s = e.taille() * this.echelle;
			this.shadowSize = this.ombre * e.taille();
			stack.push();
			stack.scale(s, s, s);
			super.render(e, yaw, partialTicks, stack, buffers, light);
			stack.pop();
		}

		@Override
		protected void applyRotations(T bete, MatrixStack stack, float age, float yaw, float partialTicks) {
			super.applyRotations(bete, stack, age, yaw, partialTicks);
			net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, bete.taille() * this.echelle);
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

	/** Dragonnet : modele construit huit fois trop grand (ecailles fines) ; sur l'epaule, il suit exactement son maitre, sans retard. */
	@OnlyIn(Dist.CLIENT)
	public static class RenduDragonnet extends Rendu<Dragonnet> {
		public RenduDragonnet(EntityRendererManager m) {
			super(m, "dragonnet", 0.3F, 1, 0.125F);
		}

		@Override
		public void render(Dragonnet e, float yaw, float t, MatrixStack stack, IRenderTypeBuffer buffers, int light) {
			LivingEntity m = e.surEpaule() ? e.getOwner() : null;
			if (m == null) {
				super.render(e, yaw, t, stack, buffers, light);
				return;
			}
			Minecraft mc = Minecraft.getInstance();
			// en vue a la premiere personne, il cacherait l'ecran
			if (m == mc.getRenderViewEntity() && mc.gameSettings.getPointOfView() == PointOfView.FIRST_PERSON)
				return;
			e.prevRenderYawOffset = m.prevRenderYawOffset;
			e.renderYawOffset = m.renderYawOffset;
			e.prevRotationYawHead = m.prevRotationYawHead;
			e.rotationYawHead = m.rotationYawHead;
			float corps = MathHelper.interpolateAngle(t, m.prevRenderYawOffset, m.renderYawOffset);
			Vector3d p = Dragonnet.epaule(m, corps);
			stack.push();
			stack.translate(MathHelper.lerp(t, m.lastTickPosX, m.getPosX()) + p.x - MathHelper.lerp(t, e.lastTickPosX, e.getPosX()),
					MathHelper.lerp(t, m.lastTickPosY, m.getPosY()) + p.y - MathHelper.lerp(t, e.lastTickPosY, e.getPosY()),
					MathHelper.lerp(t, m.lastTickPosZ, m.getPosZ()) + p.z - MathHelper.lerp(t, e.lastTickPosZ, e.getPosZ()));
			super.render(e, corps, t, stack, buffers, light);
			stack.pop();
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
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(this.textures[Math.floorMod(e.getPelage(), this.textures.length)]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, ms, buffers,
					buffers.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
