package net.mcreator.lemopemod.oricron.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Item;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.oricron.PouvoirsOricron;
import net.mcreator.lemopemod.oricron.LanceJetee;
import net.mcreator.lemopemod.oricron.Croissant;
import net.mcreator.lemopemod.item.LanceoricronItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.lang.reflect.Method;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le croissant de lumiere (image : outils/oricron_pouvoirs) et la lance en vol ; pendant ce vol, la main du joueur est vide. */
@OnlyIn(Dist.CLIENT)
public final class OricronRendus {
	private OricronRendus() {
	}

	public static void enregistrer(FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(PouvoirsOricron.CROISSANT, RenduCroissant::new);
		RenderingRegistry.registerEntityRenderingHandler(PouvoirsOricron.LANCE, RenduLance::new);
		event.enqueueWork(() -> {
			IItemPropertyGetter jetee = (s, w, e) -> e instanceof PlayerEntity && ((PlayerEntity) e).getCooldownTracker().hasCooldown(s.getItem()) ? 1F : 0F;
			// lance armee (clic droit garde) : le modele bascule pour rester pointe devant en vue exterieure
			IItemPropertyGetter charge = (s, w, e) -> e != null && e.isHandActive() && e.getActiveItemStack() == s ? 1F : 0F;
			try {
				// registerProperty n'est pas public avec ces noms (voir ArcsSylve)
				Method poser = ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class, ResourceLocation.class,
						IItemPropertyGetter.class);
				poser.invoke(null, LanceoricronItem.block, new ResourceLocation("lemopemodv2", "jetee"), jetee);
				poser.invoke(null, LanceoricronItem.block, new ResourceLocation("lemopemodv2", "charge"), charge);
			} catch (Exception ex) {
				Lemopemodv2Mod.LOGGER.warn("Lance d'oricron : tenues non enregistrees", ex);
			}
		});
	}

	private static class RenduCroissant extends EntityRenderer<Croissant> {
		private static final ResourceLocation IMAGE = new ResourceLocation("lemopemodv2", "textures/entities/croissant_oricron.png");

		RenduCroissant(EntityRendererManager m) {
			super(m);
		}

		@Override
		public ResourceLocation getEntityTexture(Croissant e) {
			return IMAGE;
		}

		@Override
		public void render(Croissant e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
			float age = e.ticksExisted + pt, large = e.largeur() * Math.min(1, 0.4F + age * 0.2F) / 2, voile = MathHelper.clamp((Croissant.VIE - age) / 4F, 0, 1);
			ms.push();
			ms.translate(0, 0.4, 0);
			ms.rotate(Vector3f.YP.rotationDegrees(e.rotationYaw));
			ms.rotate(Vector3f.XP.rotationDegrees(-e.rotationPitch));
			ms.rotate(Vector3f.ZP.rotationDegrees(18));
			IVertexBuilder b = buf.getBuffer(RenderType.getEntityTranslucent(IMAGE));
			// trois lames un peu decalees : de cote aussi, on voit une epaisseur
			for (int k = -1; k <= 1; k++) {
				ms.push();
				ms.translate(0, k * 0.05, k == 0 ? 0.12 : 0);
				Matrix4f m = ms.getLast().getMatrix();
				Matrix3f n = ms.getLast().getNormal();
				int a = (int) (voile * (k == 0 ? 255 : 150));
				point(b, m, n, -large, large, 0, 0, a);
				point(b, m, n, large, large, 1, 0, a);
				point(b, m, n, large, 0, 1, 1, a);
				point(b, m, n, -large, 0, 0, 1, a);
				ms.pop();
			}
			ms.pop();
			super.render(e, yaw, pt, ms, buf, lumiere);
		}

		private static void point(IVertexBuilder b, Matrix4f m, Matrix3f n, float x, float z, float u, float v, int a) {
			b.pos(m, x, 0, z).color(255, 255, 255, a).tex(u, v).overlay(OverlayTexture.NO_OVERLAY).lightmap(15728880).normal(n, 0, 1, 0).endVertex();
		}
	}

	private static class RenduLance extends EntityRenderer<LanceJetee> {
		private ItemStack lance = ItemStack.EMPTY;

		RenduLance(EntityRendererManager m) {
			super(m);
		}

		@Override
		public ResourceLocation getEntityTexture(LanceJetee e) {
			return net.minecraft.client.renderer.texture.AtlasTexture.LOCATION_BLOCKS_TEXTURE;
		}

		@Override
		public void render(LanceJetee e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
			if (this.lance.isEmpty())
				this.lance = new ItemStack(LanceoricronItem.block);
			ms.push();
			ms.translate(0, 0.25, 0);
			ms.rotate(Vector3f.YP.rotationDegrees(e.rotationYaw));
			ms.rotate(Vector3f.XP.rotationDegrees(-e.rotationPitch));
			ms.rotate(Vector3f.YP.rotationDegrees(180)); // la pointe du modele regarde -z
			ms.rotate(Vector3f.ZP.rotationDegrees((e.ticksExisted + pt) * 24));
			ms.translate(-0.02, 7 / 16F, 0); // le fut du modele est au ras de son bloc : on le recentre
			Minecraft.getInstance().getItemRenderer().renderItem(this.lance, ItemCameraTransforms.TransformType.NONE, lumiere, OverlayTexture.NO_OVERLAY, ms, buf);
			ms.pop();
			super.render(e, yaw, pt, ms, buf, lumiere);
		}
	}
}
