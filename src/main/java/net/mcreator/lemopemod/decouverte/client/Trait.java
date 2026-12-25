package net.mcreator.lemopemod.decouverte.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le dessin au quart de pixel des annonces : images, rectangles et lettres, avec de vraies transparences. */
@OnlyIn(Dist.CLIENT)
final class Trait {
	private Trait() {
	}

	static ResourceLocation image(String nom) {
		return new ResourceLocation("lemopemodv2", "textures/screens/lieux/" + nom + ".png");
	}

	/** 0 avant a, 1 apres b, en douceur. */
	static float lisse(float a, float b, float x) {
		float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
		return t * t * (3 - 2 * t);
	}

	/** Un nombre entre 0 et 1, toujours le meme pour les memes i et k. */
	static float hasard(int i, int k) {
		double v = Math.sin(i * 127.1 + k * 311.7) * 43758.5453;
		return (float) (v - Math.floor(v));
	}

	private static void preparer(boolean texture) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		// sinon Minecraft jette les pixels presque transparents : les degrades auraient un bord net
		RenderSystem.disableAlphaTest();
		RenderSystem.disableCull();
		if (texture)
			RenderSystem.enableTexture();
		else
			RenderSystem.disableTexture();
	}

	private static void finir() {
		RenderSystem.color4f(1, 1, 1, 1);
		RenderSystem.enableTexture();
		RenderSystem.enableCull();
		RenderSystem.enableAlphaTest();
	}

	private static void teinte(int rgb, float alpha) {
		RenderSystem.color4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, Math.max(0, Math.min(1, alpha)));
	}

	/** Un morceau d'image (u, v entre 0 et 1 ; u0 > u1 pour le retourner). */
	static void image(MatrixStack ms, ResourceLocation tex, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int rgb, float alpha) {
		if (alpha <= 0.004F || w <= 0 || h <= 0)
			return;
		Minecraft.getInstance().getTextureManager().bindTexture(tex);
		preparer(true);
		teinte(rgb, alpha);
		Matrix4f m = ms.getLast().getMatrix();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
		b.pos(m, x, y + h, 0).tex(u0, v1).endVertex();
		b.pos(m, x + w, y + h, 0).tex(u1, v1).endVertex();
		b.pos(m, x + w, y, 0).tex(u1, v0).endVertex();
		b.pos(m, x, y, 0).tex(u0, v0).endVertex();
		Tessellator.getInstance().draw();
		finir();
	}

	/** Une image carree centree en (0, 0), dont on ne montre qu'une part du tour (0 a 1), en partant du bas, des deux cotes a la fois. */
	static void eventail(MatrixStack ms, ResourceLocation tex, float cote, float part, int rgb, float alpha) {
		if (alpha <= 0.004F || part <= 0)
			return;
		Minecraft.getInstance().getTextureManager().bindTexture(tex);
		preparer(true);
		teinte(rgb, alpha);
		Matrix4f m = ms.getLast().getMatrix();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX);
		int n = 40;
		for (int s = -1; s <= 1; s += 2)
			for (int i = 0; i < n; i++) {
				b.pos(m, 0, 0, 0).tex(0.5F, 0.5F).endVertex();
				for (int k = 0; k < 2; k++) {
					double a = Math.PI * part * (i + k) / n;
					float dx = (float) (s * Math.sin(a)) * 0.5F, dy = (float) Math.cos(a) * 0.5F;
					b.pos(m, dx * cote, dy * cote, 0).tex(0.5F + dx, 0.5F + dy).endVertex();
				}
			}
		Tessellator.getInstance().draw();
		finir();
	}

	static void rect(MatrixStack ms, float x, float y, float w, float h, int rgb, float alpha) {
		if (alpha <= 0.004F || w <= 0 || h <= 0)
			return;
		preparer(false);
		teinte(rgb, alpha);
		Matrix4f m = ms.getLast().getMatrix();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
		b.pos(m, x, y + h, 0).endVertex();
		b.pos(m, x + w, y + h, 0).endVertex();
		b.pos(m, x + w, y, 0).endVertex();
		b.pos(m, x, y, 0).endVertex();
		Tessellator.getInstance().draw();
		finir();
	}

	/** Un texte centre en cx. */
	static void texte(MatrixStack ms, String s, float cx, float y, float echelle, int rgb, float alpha) {
		FontRenderer f = Minecraft.getInstance().fontRenderer;
		int a = Math.round(255 * Math.max(0, Math.min(1, alpha)));
		if (a < 8) // en dessous, la police de Minecraft redevient opaque
			return;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		ms.push();
		ms.translate(cx, y, 0);
		ms.scale(echelle, echelle, 1);
		f.drawStringWithShadow(ms, s, -f.getStringWidth(s) / 2F, 0, a << 24 | rgb);
		ms.pop();
	}
}
