package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.tortue.TortuesMetier;
import net.mcreator.lemopemod.tortue.TortueMetier;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu des tortues de metier : le corps de la tortue marchande, plus chapeau, col et outils (memes boites que outils/tortues/modele.py). */
@OnlyIn(Dist.CLIENT)
public class TortueMetierRendu extends MobRenderer<TortueMetier, TortueMetierRendu.Modele> {
	private final ResourceLocation texture;

	public TortueMetierRendu(EntityRendererManager manager, String metier) {
		super(manager, new Modele(metier), 0.5F);
		this.texture = new ResourceLocation("lemopemodv2", "textures/entities/" + metier + ".png");
	}

	public static void enregistrer() {
		enregistrer(TortuesMetier.JARDINIERE, "tortue_jardiniere");
		enregistrer(TortuesMetier.CHAMANE, "tortue_chamane");
		enregistrer(TortuesMetier.BERGERE, "tortue_bergere");
	}

	private static void enregistrer(EntityType<TortueMetier> type, String metier) {
		RenderingRegistry.registerEntityRenderingHandler(type, manager -> new TortueMetierRendu(manager, metier));
	}

	@Override
	public ResourceLocation getEntityTexture(TortueMetier e) {
		return texture;
	}

	public static class Modele extends EntityModel<TortueMetier> {
		private final ModelRenderer carapace, tete, bras_g, bras_d, main_g, main_d, jambe_d, jambe_g, corps;

		public Modele(String metier) {
			this.textureWidth = 64;
			this.textureHeight = 64;
			this.carapace = piece(0F, 24F, 0F, 0F);
			this.tete = piece(0F, 14F, 0F, 0F);
			this.bras_g = piece(3F, 16F, 0F, -30F);
			this.bras_d = piece(-3F, 16F, 0F, -30F);
			this.main_g = piece(3F, 16F, 0F, 0F);
			this.main_d = piece(-3F, 16F, 0F, 0F);
			this.jambe_d = piece(2F, 21F, 0F, 0F);
			this.jambe_g = piece(-2F, 21F, 0F, 0F);
			this.corps = piece(0F, 24F, 0F, 0F);
			carapace.setTextureOffset(0, 18).addBox(-3F, -9F, 3F, 6F, 6F, 1F);
			carapace.setTextureOffset(0, 9).addBox(-4F, -10F, 2F, 8F, 8F, 1F);
			tete.setTextureOffset(0, 0).addBox(-2F, -4F, -2F, 4F, 4F, 4F);
			tete.setTextureOffset(16, 0).addBox(-1F, -2F, -3F, 2F, 2F, 1F);
			tete.setTextureOffset(18, 10).addBox(-1F, -4F, 2F, 2F, 3F, 1F);
			tete.setTextureOffset(17, 5).addBox(-1F, -5F, -1F, 2F, 1F, 3F);
			bras_g.setTextureOffset(6, 28).addBox(0F, 0F, 0F, 1F, 4F, 2F);
			bras_d.setTextureOffset(29, 0).addBox(-1F, 0F, 0F, 1F, 4F, 2F);
			jambe_d.setTextureOffset(0, 25).addBox(-5F, 0F, -1F, 2F, 3F, 2F);
			jambe_g.setTextureOffset(23, 24).addBox(3F, 0F, -1F, 2F, 3F, 2F);
			corps.setTextureOffset(29, 6).addBox(-1F, -10F, 0F, 2F, 1F, 2F);
			corps.setTextureOffset(13, 24).addBox(-2F, -9F, -2F, 4F, 5F, 1F);
			corps.setTextureOffset(15, 15).addBox(-3F, -9F, -1F, 6F, 6F, 3F);
			switch (metier) {
				case "tortue_jardiniere" :
					tete.setTextureOffset(0, 36).addBox(-4F, -5F, -4F, 8F, 1F, 8F);
					tete.setTextureOffset(0, 46).addBox(-2F, -7F, -2F, 4F, 2F, 4F);
					tete.setTextureOffset(17, 46).addBox(2F, -7F, -3F, 2F, 2F, 2F);
					main_g.setTextureOffset(34, 36).addBox(0F, 3F, -4F, 3F, 2F, 4F);
					main_g.setTextureOffset(34, 43).addBox(0F, 1F, -4F, 3F, 2F, 4F);
					main_g.setTextureOffset(50, 36).addBox(1F, 0F, -3F, 1F, 4F, 1F);
					break;
				case "tortue_chamane" :
					tete.setTextureOffset(0, 36).addBox(-3F, -5F, -3F, 6F, 2F, 6F);
					tete.setTextureOffset(26, 36).addBox(-3F, -10F, 0F, 6F, 5F, 0F);
					main_d.setTextureOffset(40, 36).addBox(-1F, -6F, -3F, 1F, 13F, 1F);
					main_d.setTextureOffset(46, 36).addBox(-2F, -9F, -4F, 3F, 3F, 3F);
					corps.setTextureOffset(0, 46).addBox(-4F, -10F, -2F, 8F, 2F, 5F);
					break;
				case "tortue_bergere" :
					tete.setTextureOffset(0, 36).addBox(-3F, -6F, -3F, 6F, 2F, 6F);
					tete.setTextureOffset(26, 36).addBox(1F, -7F, -1F, 2F, 1F, 2F);
					corps.setTextureOffset(0, 46).addBox(-4F, -10F, -3F, 8F, 3F, 6F);
					main_d.setTextureOffset(40, 36).addBox(-1F, -8F, -3F, 1F, 15F, 1F);
					main_d.setTextureOffset(46, 36).addBox(-1F, -10F, -5F, 1F, 2F, 3F);
					main_d.setTextureOffset(46, 42).addBox(-1F, -8F, -6F, 1F, 2F, 1F);
					break;
				default :
			}
		}

		private ModelRenderer piece(float x, float y, float z, float angle) {
			ModelRenderer m = new ModelRenderer(this);
			m.setRotationPoint(x, y, z);
			m.rotateAngleX = (float) Math.toRadians(angle);
			return m;
		}

		@Override
		public void setRotationAngles(TortueMetier e, float marche, float force, float age, float lacet, float tangage) {
			this.tete.rotateAngleY = (float) Math.toRadians(lacet);
			this.tete.rotateAngleX = (float) Math.toRadians(tangage);
			this.jambe_d.rotateAngleX = MathHelper.cos(marche) * force;
			this.jambe_g.rotateAngleX = -this.jambe_d.rotateAngleX;
			float bras = MathHelper.cos(marche * 0.6662F) * force * 0.5F;
			this.bras_g.rotateAngleX = (float) Math.toRadians(-30) + bras;
			this.bras_d.rotateAngleX = (float) Math.toRadians(-30) - bras;
			// ce qu'elle tient bouge a peine : le baton touche presque le sol
			this.main_g.rotateAngleX = bras * 0.3F;
			this.main_d.rotateAngleX = -bras * 0.2F;
		}

		@Override
		public void render(MatrixStack pile, IVertexBuilder buffer, int lumiere, int calque, float r, float g, float b, float a) {
			for (ModelRenderer m : new ModelRenderer[]{carapace, tete, bras_g, bras_d, main_g, main_d, jambe_d, jambe_g, corps})
				m.render(pile, buffer, lumiere, calque, r, g, b, a);
		}
	}
}
