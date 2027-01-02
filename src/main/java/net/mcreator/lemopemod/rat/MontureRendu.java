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

import net.mcreator.lemopemod.entity.MonturesquelettiquenonsquelettiqueEntity;
import net.mcreator.lemopemod.entity.DromaxeEntity;
import net.mcreator.lemopemod.entity.DromaxeSquelettiqueEntity;
import net.mcreator.lemopemod.entity.ChevalierDromaxeEntity;
import net.mcreator.lemopemod.entity.WylkromsEntity;
import net.mcreator.lemopemod.entity.WylkromsSquelettiqueEntity;
import net.mcreator.lemopemod.entity.ChevalierWylkromsEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/**
 * Rendu du Belbe et de ses variantes (monture squelettique, chevalier squelettique, tortue lanciere) :
 * un pelage par variante, les yeux qui brillent, la selle et les petits coffres visibles seulement s'ils sont poses.
 * Modeles faits par outils/belbe/fabriquer.py.
 */
@OnlyIn(Dist.CLIENT)
public class MontureRendu extends GeoEntityRenderer<MontureTribu> implements net.mcreator.lemopemod.client.RenduLeger<MontureTribu> {
	private final Modele modele;

	public MontureRendu(EntityRendererManager manager, String dossier, String nom, int pelages, float ombre) {
		this(manager, dossier, nom, pelages, ombre, 0);
	}

	/** equipement : 0 = un seul modele ; 1 = nu ou selle ; 2 = nu, selle, ou selle + coffres. */
	public MontureRendu(EntityRendererManager manager, String dossier, String nom, int pelages, float ombre, int equipement) {
		this(manager, new Modele(dossier, nom, pelages, equipement), ombre);
	}

	private MontureRendu(EntityRendererManager manager, Modele modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur(this));
	}

	@Override
	protected void applyRotations(MontureTribu bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, 1F);
	}

	@Override
	public ResourceLocation getEntityTexture(MontureTribu entity) {
		return modele.getTextureLocation(entity);
	}

	@Override
	public RenderType getRenderType(MontureTribu animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder,
			int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	/** L'animation « death » le couche toute seule : pas de bascule en plus. */
	@Override
	protected float getDeathMaxRotation(MontureTribu entity) {
		return 0.0F;
	}

	static class Modele extends AnimatedGeoModel<MontureTribu> {
		private final ResourceLocation geo, anim, geoSelle, geoSelleCoffre;
		private final String nom;
		private final java.util.Map<String, ResourceLocation> speciaux = new java.util.HashMap<>();
		final ResourceLocation[] textures, lueurs;

		/**
		 * GeckoLib ne cache pas les os a la volee en jeu : la selle et les coffres sont dans des modeles a part
		 * (nom_selle, nom_selle_coffre). Sans selle ni coffres (bete sauvage), le modele « nom » est nu.
		 */
		Modele(String dossier, String nom, int pelages, int equipement) {
			this.nom = nom;
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			this.geoSelle = equipement >= 1 ? new ResourceLocation("lemopemodv2", "geo/" + nom + "_selle.geo.json") : geo;
			this.geoSelleCoffre = equipement >= 2 ? new ResourceLocation("lemopemodv2", "geo/" + nom + "_selle_coffre.geo.json") : geoSelle;
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + nom + ".animation.json");
			this.textures = new ResourceLocation[pelages];
			this.lueurs = new ResourceLocation[pelages];
			for (int i = 0; i < pelages; i++) {
				this.textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + dossier + "/" + nom + "_" + i + ".png");
				this.lueurs[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + dossier + "/" + nom + "_" + i + "_glow.png");
			}
		}

		int indice(MontureTribu e) {
			return Math.min(e.getVariante(), textures.length - 1);
		}

		@Override
		public ResourceLocation getModelLocation(MontureTribu e) {
			String special = e.modeleSpecial();
			if (special != null)
				return speciaux.computeIfAbsent(special, k -> new ResourceLocation("lemopemodv2", "geo/" + nom + k + ".geo.json"));
			if (e.aSelle())
				return e.aCoffre() ? geoSelleCoffre : geoSelle;
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(MontureTribu e) {
			return textures[indice(e)];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(MontureTribu e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(MontureTribu e, int id, AnimationEvent event) {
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

	/** Les yeux (et les flammes d'ame) brillent dans le noir. */
	private static class Lueur extends GeoLayerRenderer<MontureTribu> {
		private final MontureRendu rendu;

		Lueur(MontureRendu r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, MontureTribu e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueurs[rendu.modele.indice(e)]);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(e)), e, partialTicks, type, stack, buffer,
					buffer.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			// le Belbe bleu d'origine (modele de l'auteur) et le Dromaxe (autre oiseau, coureur des dunes)
			RenderingRegistry.registerEntityRenderingHandler(MonturesquelettiquenonsquelettiqueEntity.entity,
					m -> new MontureRendu(m, "belbe", "belbe", 8, 0.7F));
			RenderingRegistry.registerEntityRenderingHandler(DromaxeEntity.entity, m -> new MontureRendu(m, "dromaxe", "dromaxe", 8, 0.8F, 1));
			RenderingRegistry.registerEntityRenderingHandler(DromaxeSquelettiqueEntity.entity,
					m -> new MontureRendu(m, "dromaxe", "dromaxe", 8, 0.8F, 1));
			RenderingRegistry.registerEntityRenderingHandler(ChevalierDromaxeEntity.entity,
					m -> new MontureRendu(m, "dromaxe", "chevalier_dromaxe", 1, 0.8F));
			// le Wylkroms (reptile quadrupede) et ses variantes
			RenderingRegistry.registerEntityRenderingHandler(WylkromsEntity.entity, m -> new MontureRendu(m, "wylkroms", "wylkroms", 8, 0.9F, 2));
			RenderingRegistry.registerEntityRenderingHandler(WylkromsSquelettiqueEntity.entity,
					m -> new MontureRendu(m, "wylkroms", "wylkroms", 8, 0.9F, 2));
			RenderingRegistry.registerEntityRenderingHandler(ChevalierWylkromsEntity.entity,
					m -> new MontureRendu(m, "wylkroms", "chevalier_wylkroms", 1, 0.9F));
		}
	}
}
