package net.mcreator.lemopemod.lezard;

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

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.rat.MontureRendu;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.function.ToIntFunction;
import java.util.List;

/** Rendu des hommes-lezards, de l'hydre, des gobelins et des pandas : une texture et une lueur par robe, la tete suit le regard. */
@OnlyIn(Dist.CLIENT)
public class LezardRendu<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final Modele<T> modele;

	public LezardRendu(EntityRendererManager manager, String nom, String anim, int robes, ToIntFunction<T> robe, float ombre, String... regard) {
		this(manager, "lezards", nom, anim, robes, robe, ombre, regard);
	}

	/** dossier : celui des textures ; regard : les os qui suivent le regard (ils se partagent l'angle). */
	public LezardRendu(EntityRendererManager manager, String dossier, String nom, String anim, int robes, ToIntFunction<T> robe, float ombre,
			String[] regard) {
		this(manager, new Modele<>(dossier, nom, anim, robes, robe, regard), ombre);
	}

	/** Un seul os, « tete », suit le regard ; textures et animations d'un autre peuple (dossier de textures/entities). */
	public static <E extends LivingEntity & IAnimatable> LezardRendu<E> dePeuple(EntityRendererManager manager, String dossier, String nom, float ombre) {
		return new LezardRendu<E>(manager, new Modele<E>(dossier, nom, nom, 1, e -> 0, new String[]{"tete"}), ombre);
	}

	private LezardRendu(EntityRendererManager manager, Modele<T> modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur<>(this));
	}

	@Override
	protected void applyRotations(T bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, 1F);
	}

	@Override
	public ResourceLocation getEntityTexture(T e) {
		return this.modele.getTextureLocation(e);
	}

	@Override
	public RenderType getRenderType(T e, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	/** L'animation « death » le couche toute seule. */
	@Override
	protected float getDeathMaxRotation(T e) {
		return 0.0F;
	}

	private static class Modele<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
		private final ResourceLocation geo, anim;
		private final ResourceLocation[] textures, lueurs;
		private final ToIntFunction<T> robe;
		private final String[] regard;

		Modele(String dossier, String nom, String anim, int robes, ToIntFunction<T> robe, String[] regard) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/" + anim + ".animation.json");
			this.robe = robe;
			this.regard = regard;
			this.textures = new ResourceLocation[robes];
			this.lueurs = new ResourceLocation[robes];
			for (int i = 0; i < robes; i++) {
				this.textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + dossier + "/" + nom + "_" + i + ".png");
				this.lueurs[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + dossier + "/" + nom + "_" + i + "_glow.png");
			}
		}

		private int indice(T e) {
			return Math.floorMod(this.robe.applyAsInt(e), this.textures.length);
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return this.geo;
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return this.textures[indice(e)];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(T e) {
			return this.anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(T e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			if (extra.isEmpty())
				return;
			float k = ((float) Math.PI / 180F) * 0.6F / this.regard.length;
			float lacet = MathHelper.clamp(extra.get(0).netHeadYaw, -70F, 70F) * k, tangage = MathHelper.clamp(extra.get(0).headPitch, -40F, 40F) * k;
			for (String n : this.regard) {
				IBone b = this.getAnimationProcessor().getBone(n);
				if (b != null) {
					b.setRotationY(b.getRotationY() + lacet);
					b.setRotationX(b.getRotationX() + tangage);
				}
			}
		}
	}

	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		private final LezardRendu<T> rendu;

		Lueur(LezardRendu<T> r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(this.rendu.modele.lueurs[this.rendu.modele.indice(e)]);
			this.rendu.render(this.rendu.modele.getModel(this.rendu.modele.getModelLocation(e)), e, partialTicks, type, stack, buffer, buffer.getBuffer(type),
					15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		private static <E extends HommeLezard> void homme(EntityType<E> t, String nom, float ombre) {
			RenderingRegistry.registerEntityRenderingHandler(t,
					m -> new LezardRendu<E>(m, nom, "lezards_tribu", HommeLezard.NB_ROBES, HommeLezard::getVariante, ombre, "tete"));
		}

		@SubscribeEvent
		@SuppressWarnings({"unchecked", "rawtypes"})
		public static void rendus(final FMLClientSetupEvent event) {
			homme(LezardsPeuple.eclaireur, "lezard_eclaireur", 0.45F);
			homme(LezardsPeuple.jaguar, "lezard_jaguar", 0.5F);
			homme(LezardsPeuple.aigle, "lezard_aigle", 0.5F);
			homme(LezardsPeuple.gardien, "lezard_gardien", 0.8F);
			homme(LezardsPeuple.pretre, "lezard_pretre", 0.5F);
			homme(LezardsPeuple.empereur, "lezard_empereur", 0.7F);
			RenderingRegistry.registerEntityRenderingHandler((EntityType) LezardsPeuple.lezardDeGuerre,
					m -> new MontureRendu(m, "lezards", "lezard_de_guerre", MontureLezard.NB_ROBES, 0.9F, 2));
			RenderingRegistry.registerEntityRenderingHandler((EntityType) LezardsPeuple.crapaud,
					m -> new MontureRendu(m, "lezards", "crapaud_tonnerre", MontureLezard.NB_ROBES, 1.3F, 2));
			RenderingRegistry.registerEntityRenderingHandler(LezardsPeuple.hydre, m -> new LezardRendu<HydreMarais>(m, "hydre_du_marais", "hydre_du_marais",
					HydreMarais.NB_ROBES, HydreMarais::getRobe, 3.2F, "cou2_2", "cou3_2", "cou4_2"));
		}
	}
}
