package net.mcreator.lemopemod.ui.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le décor commun des roues de sorts : disque d'ombre, cercles de runes qui tournent, cases de métal et aiguille vers la case visée. */
@OnlyIn(Dist.CLIENT)
public final class RoueDecor {
	private static final Livre L = Livre.GRIMOIRE;

	private RoueDecor() {
	}

	/** L'ombre et les cercles, d'une couleur 0xRRGGBB. */
	public static void fond(MatrixStack ms, int cx, int cy, int rayon, int couleur) {
		disque(ms, cx, cy, rayon * 1.75F, 0xE8080512, 0x00080512);
		disque(ms, cx, cy, rayon * 1.1F, 0x50000000 | couleur & 0xFFFFFF, couleur & 0xFFFFFF);
		L.cercle(ms, cx, cy, (int) (rayon * 1.38F), Livre.tour(3), 0x60000000 | couleur & 0xFFFFFF);
		L.cercle(ms, cx, cy, (int) (rayon * 0.68F), Livre.tour(-8), 0xB0000000 | couleur & 0xFFFFFF);
	}

	/** Un disque qui passe d'une couleur au centre à une autre au bord. */
	public static void disque(MatrixStack ms, float cx, float cy, float rayon, int centre, int bord) {
		RenderSystem.disableTexture();
		RenderSystem.enableBlend();
		RenderSystem.disableAlphaTest();
		RenderSystem.defaultBlendFunc();
		RenderSystem.shadeModel(GL11.GL_SMOOTH);
		Matrix4f m = ms.getLast().getMatrix();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
		point(b, m, cx, cy, centre);
		for (int i = 0; i <= 48; i++) {
			// dans le sens inverse des aiguilles d'une montre, sinon la carte graphique le cache
			double a = -i * Math.PI * 2 / 48;
			point(b, m, cx + (float) Math.cos(a) * rayon, cy + (float) Math.sin(a) * rayon, bord);
		}
		Tessellator.getInstance().draw();
		RenderSystem.shadeModel(GL11.GL_FLAT);
		RenderSystem.enableAlphaTest();
		RenderSystem.enableTexture();
	}

	private static void point(BufferBuilder b, Matrix4f m, float x, float y, int c) {
		b.pos(m, x, y, 0).color((c >> 16) & 255, (c >> 8) & 255, c & 255, c >>> 24).endVertex();
	}

	/** Une case de métal centrée en x, y ; elle s'éclaire quand on la vise, et porte une étoile si c'est la case active. */
	public static void emplacement(MatrixStack ms, int x, int y, int taille, boolean vise, boolean actif, int couleur) {
		if (vise)
			disque(ms, x, y, taille * 1.05F, 0xF0000000 | couleur & 0xFFFFFF, couleur & 0xFFFFFF);
		L.caseMetal(ms, x - taille / 2, y - taille / 2, taille, vise || actif ? 0xFFFFFFFF : 0xFFB4AEBE);
		if (actif)
			L.petite(ms, Livre.ETOILE, x - 5, y - taille / 2 - 5, 10, 0xFFFFD84A);
	}

	/** L'aiguille, du médaillon vers la case visée (angle en radians, 0 = en haut, dans le sens des aiguilles d'une montre). */
	public static void aiguille(MatrixStack ms, int cx, int cy, int de, int a, double angle, int couleur) {
		ms.push();
		ms.translate(cx, cy, 0);
		ms.rotate(Vector3f.ZP.rotationDegrees((float) Math.toDegrees(angle)));
		LemopeUI.gradient(ms, -1, -a, 2, a - de, 0xFFFFF0C0, couleur & 0xFFFFFF | 0x40000000);
		L.gemme(ms, 2, -5, -a - 5, 10);
		ms.pop();
	}

	/** Le médaillon du milieu. */
	public static void centre(MatrixStack ms, int cx, int cy, int taille) {
		L.medaillon(ms, cx, cy, taille);
	}
}
