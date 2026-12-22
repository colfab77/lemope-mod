package net.mcreator.lemopemod.sort.forge.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.sort.forge.SortNecroEntity;
import net.mcreator.lemopemod.sort.forge.GlypheNecro;
import net.mcreator.lemopemod.magie.client.SortRendu;
import net.mcreator.lemopemod.magie.client.MagieRendus;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.Random;

/**
 * Le dessin des sorts de nécromancie : cercles runiques, pics d'os, chaînes, orbes à runes, rubans de sang.
 * Quelques faces texturées par sort et presque pas de particules (textures : outils/necromancie/fabriquer.py).
 */
@OnlyIn(Dist.CLIENT)
public class SortNecroRendu extends EntityRenderer<SortNecroEntity> {
	private static final int PLEIN = 0xF000F0;
	private static final ResourceLocation CERCLE = tex("necro/cercle"), ANNEAU = tex("necro/anneau"), OS = tex("necro/os"), CHAINE = tex("necro/chaine"),
			LUEUR = tex("magie/lueur"), COEUR = tex("magie/coeur"), BLANC = tex("magie/blanc");
	private static final ResourceLocation[] RUNES = new ResourceLocation[GlypheNecro.TOUS.length];
	static {
		for (GlypheNecro g : GlypheNecro.TOUS)
			RUNES[g.ordinal()] = tex("necro/rune_" + g.id);
	}

	private static ResourceLocation tex(String n) {
		return new ResourceLocation("lemopemodv2", "textures/entities/" + n + ".png");
	}

	public SortNecroRendu(EntityRendererManager m) {
		super(m);
		this.shadowSize = 0;
	}

	@Override
	public ResourceLocation getEntityTexture(SortNecroEntity e) {
		return CERCLE;
	}

	@Override
	public boolean shouldRender(SortNecroEntity e, net.minecraft.client.renderer.culling.ClippingHelper c, double x, double y, double z) {
		return true;
	}

	/** Un carré face à la caméra. */
	private void face(MatrixStack ms, IVertexBuilder b, float s, float angle, GlypheNecro c, float lum, float a) {
		ms.push();
		ms.rotate(renderManager.getCameraOrientation());
		ms.rotate(Vector3f.ZP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		float r = c.r() * lum, g = c.v() * lum, bl = c.b() * lum;
		SortRendu.v(b, m, -s, -s, 0, 1, 1, r, g, bl, a, PLEIN);
		SortRendu.v(b, m, s, -s, 0, 0, 1, r, g, bl, a, PLEIN);
		SortRendu.v(b, m, s, s, 0, 0, 0, r, g, bl, a, PLEIN);
		SortRendu.v(b, m, -s, s, 0, 1, 0, r, g, bl, a, PLEIN);
		ms.pop();
	}

	private static void sol(MatrixStack ms, IVertexBuilder b, float rayon, float angle, GlypheNecro c, float lum, float a) {
		SortRendu.sol(ms, b, rayon, angle, c.r() * lum, c.v() * lum, c.b() * lum, a);
	}

	@Override
	public void render(SortNecroEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int light) {
		float t = e.ticksExisted + pt, taille = e.taille();
		float a = Math.min(1F, t / 5F) * MathHelper.clamp((e.vie() - t) / 10F, 0F, 1F);
		GlypheNecro c1 = e.couleur(0), c2 = e.couleur(1);
		Entity suivi = e.suivi();
		ms.push();
		if (suivi != null && (e.forme() == SortNecroEntity.AURA || e.forme() == SortNecroEntity.CHAINES)) {
			Vector3d d = entre(suivi, pt).subtract(entre(e, pt));
			ms.translate(d.x, d.y, d.z);
		}
		switch (e.forme()) {
			case SortNecroEntity.ORBE :
				orbe(e, ms, buf, t, taille, c1, c2, light);
				break;
			case SortNecroEntity.CERCLE :
				cercle(e, ms, buf, t, taille, c1, c2, a);
				break;
			case SortNecroEntity.PICS :
				pics(e, ms, buf, t, taille, light);
				break;
			case SortNecroEntity.CHAINES :
				chaines(ms, buf, t, taille, suivi, light, a);
				break;
			case SortNecroEntity.AURA :
				aura(e, ms, buf, t, taille, c1, c2, a, light, suivi);
				break;
			case SortNecroEntity.ECLAT :
				eclat(e, ms, buf, t, taille, c1, c2);
				break;
			case SortNecroEntity.RUBAN :
				if (suivi != null)
					ruban(ms, buf, t, e.vie(), taille, entre(suivi, pt).add(0, suivi.getHeight() * 0.55, 0).subtract(entre(e, pt)),
							SortRendu.premierePersonne(suivi));
				break;
			default :
				break;
		}
		ms.pop();
		super.render(e, yaw, pt, ms, buf, light);
	}

	private static Vector3d entre(Entity e, float pt) {
		return new Vector3d(MathHelper.lerp(pt, e.prevPosX, e.getPosX()), MathHelper.lerp(pt, e.prevPosY, e.getPosY()),
				MathHelper.lerp(pt, e.prevPosZ, e.getPosZ()));
	}

	// ------------------------------------------------------------------ orbe

	private void orbe(SortNecroEntity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float k, GlypheNecro c1, GlypheNecro c2, int light) {
		Vector3d m = e.getMotion();
		// il grossit en partant : sinon il remplit l'écran du lanceur
		k *= MathHelper.clamp((t - 0.5F) / 4F, 0.05F, 1F);
		// la traîne : des orbes de plus en plus petits et pâles derrière
		for (int i = 5; i > 0; i--) {
			ms.push();
			ms.translate(-m.x * i * 0.28, -m.y * i * 0.28, -m.z * i * 0.28);
			face(ms, buf.getBuffer(MagieRendus.voile(COEUR)), k * (0.75F - i * 0.1F), 0, c1, 0.55F, 0.5F - i * 0.07F);
			ms.pop();
		}
		// un cœur noir cerclé de la couleur de l'effet : il se voit de jour comme de nuit
		face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), k * 2.6F, 0, c1, 1F, 1F);
		face(ms, buf.getBuffer(MagieRendus.voile(COEUR)), k * 1.05F, 0, c1, 1F, 1F);
		face(ms, buf.getBuffer(MagieRendus.voile(COEUR)), k * 0.75F, 0, c1, 0.12F, 1F);
		face(ms, buf.getBuffer(MagieRendus.voile(ANNEAU)), k * 1.9F, t * 9, c2, 1F, 1F);
		face(ms, buf.getBuffer(MagieRendus.voile(RUNES[c1.ordinal()])), k * 0.62F, 0, c1, 1F, 1F);
		// deux éclats d'os en orbite
		IVertexBuilder os = buf.getBuffer(RenderType.getEntityCutoutNoCull(OS));
		for (int i = 0; i < 2; i++) {
			ms.push();
			ms.rotate(Vector3f.YP.rotationDegrees(t * 22 + i * 180));
			ms.rotate(Vector3f.ZP.rotationDegrees(25));
			ms.translate(k * 1.5F, -0.12, 0);
			pic(ms, os, 0.05F, 0.3F, 0, PLEIN);
			ms.pop();
		}
	}

	// ------------------------------------------------------------------ cercle runique

	private void cercle(SortNecroEntity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float R, GlypheNecro c1, GlypheNecro c2, float a) {
		float ouvre = MathHelper.sin(Math.min(1F, t / 9F) * (float) Math.PI / 2);
		// battement : le cercle s'illumine à chaque frappe (toutes les 20 ticks, à partir de 10)
		float coup = Math.max(0F, 1F - ((t + 10) % 20F) / 9F);
		ms.push();
		ms.translate(0, 0.02, 0);
		// une ombre sous le cercle, pour lire les runes sur l'herbe ou la neige
		sol(ms, buf.getBuffer(MagieRendus.voile(COEUR)), R * 1.08F * ouvre, 0, c1, 0.06F, 0.6F * a);
		ms.translate(0, 0.012, 0);
		sol(ms, buf.getBuffer(MagieRendus.voile(ANNEAU)), R * ouvre, t * 1.4F, c1, 1F, a);
		ms.translate(0, 0.012, 0);
		sol(ms, buf.getBuffer(MagieRendus.voile(CERCLE)), R * 0.72F * ouvre, -t * 2F, c2, 1F, a);
		ms.translate(0, 0.012, 0);
		sol(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), R * 1.3F * ouvre, 0, c1, 0.6F + 0.4F * coup, a);
		sol(ms, buf.getBuffer(MagieRendus.lueur(ANNEAU)), R * ouvre * (1 + 0.12F * (1 - coup)), t * 1.4F, c1, coup, a);
		ms.pop();
		// les runes des effets flottent au bord
		for (int i = 0; i < 6; i++) {
			GlypheNecro g = i % 2 == 0 ? c1 : c2;
			double ang = Math.toRadians(i * 60 + t * 1.4F);
			ms.push();
			ms.translate(Math.cos(ang) * R * ouvre, 0.65 + 0.12 * MathHelper.sin(t / 7F + i * 2), Math.sin(ang) * R * ouvre);
			face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), 0.45F, 0, g, 0.8F, a);
			face(ms, buf.getBuffer(MagieRendus.voile(RUNES[g.ordinal()])), 0.24F, 0, g, 1F, a);
			ms.pop();
		}
	}

	// ------------------------------------------------------------------ pics d'os

	private static void pics(SortNecroEntity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float R, int light) {
		IVertexBuilder b = buf.getBuffer(RenderType.getEntityCutoutNoCull(OS));
		Random rd = new Random(e.getEntityId() * 7919L);
		int n = R > 1.5F ? Math.min(34, (int) (R * R * 1.9F)) : 7;
		for (int i = 0; i < n; i++) {
			double ang = i * 2.39996 + rd.nextDouble() * 0.5, d = Math.sqrt((i + 0.4) / n) * R;
			float h = (R > 1.5F ? 0.75F : 1.15F) + rd.nextFloat() * 0.7F, retard = rd.nextFloat() * 3F;
			// il jaillit en 3 ticks, tient, puis rentre sous terre
			float monte = Math.min(MathHelper.clamp((t - retard) / 3F, 0F, 1F), MathHelper.clamp((e.vie() - t) / 5F, 0F, 1F));
			float penche = 8 + rd.nextFloat() * 20, large = 0.1F + rd.nextFloat() * 0.06F;
			if (monte <= 0)
				continue;
			ms.push();
			ms.translate(Math.cos(ang) * d, -h * (1 - monte) - 0.05, Math.sin(ang) * d);
			ms.rotate(Vector3f.YP.rotationDegrees((float) -Math.toDegrees(ang)));
			ms.rotate(Vector3f.ZP.rotationDegrees(-penche));
			pic(ms, b, large, h, 0.16F, light);
			ms.pop();
		}
	}

	/** Un pic : 3 tronçons carrés de plus en plus fins, un peu courbés, avec un côté à l'ombre. */
	private static void pic(MatrixStack ms, IVertexBuilder b, float l, float h, float courbe, int light) {
		Matrix4f m = ms.getLast().getMatrix();
		float[] larg = {l, l * 0.8F, l * 0.45F, 0.004F}, ombre = {1F, 0.82F, 0.62F, 0.78F};
		for (int k = 0; k < 3; k++) {
			float y0 = h * k / 3, y1 = h * (k + 1) / 3, x0 = -courbe * h * k * k / 9, x1 = -courbe * h * (k + 1) * (k + 1) / 9, a = larg[k], c = larg[k + 1];
			float v0 = 1 - k / 3F, v1 = 1 - (k + 1) / 3F;
			float[][] coins = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
			for (int f = 0; f < 4; f++) {
				float[] p = coins[f], q = coins[(f + 1) % 4];
				float o = ombre[f];
				SortRendu.v(b, m, x0 + p[0] * a, y0, p[1] * a, 0, v0, o, o, o, 1, light);
				SortRendu.v(b, m, x0 + q[0] * a, y0, q[1] * a, 1, v0, o, o, o, 1, light);
				SortRendu.v(b, m, x1 + q[0] * c, y1, q[1] * c, 1, v1, o, o, o, 1, light);
				SortRendu.v(b, m, x1 + p[0] * c, y1, p[1] * c, 0, v1, o, o, o, 1, light);
			}
		}
	}

	// ------------------------------------------------------------------ chaînes

	private void chaines(MatrixStack ms, IRenderTypeBuffer buf, float t, float large, Entity suivi, int light, float a) {
		float h = suivi != null ? suivi.getHeight() : 1.8F, tendu = Math.min(1F, t / 6F) * Math.min(1F, a * 2);
		GlypheNecro or = GlypheNecro.CHAINES;
		ms.push();
		ms.translate(0, 0.04, 0);
		sol(ms, buf.getBuffer(MagieRendus.voile(ANNEAU)), large + 1.1F, t * 2, or, 1F, a);
		ms.pop();
		IVertexBuilder b = buf.getBuffer(RenderType.getEntityCutoutNoCull(CHAINE));
		float rayon = large * 0.5F + 0.12F;
		for (int i = 0; i < 4; i++) {
			double ang = Math.PI / 4 + i * Math.PI / 2;
			Vector3d sol = new Vector3d(Math.cos(ang) * (large + 0.95), 0, Math.sin(ang) * (large + 0.95));
			// la chaîne passe derrière le corps et s'accroche de l'autre côté
			Vector3d corps = new Vector3d(Math.cos(ang + 0.7) * rayon, h * (0.45 + 0.2 * (i % 2)), Math.sin(ang + 0.7) * rayon);
			chaine(ms, b, sol, sol.add(corps.subtract(sol).scale(tendu)), light);
		}
		if (tendu < 1)
			return;
		for (int e = 0; e < 2; e++) {
			float y = h * (0.42F + 0.24F * e);
			int n = 8;
			for (int i = 0; i < n; i++) {
				double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
				chaine(ms, b, new Vector3d(Math.cos(a0) * rayon, y, Math.sin(a0) * rayon), new Vector3d(Math.cos(a1) * rayon, y, Math.sin(a1) * rayon), light);
			}
		}
	}

	/** Une chaîne tendue entre deux points : deux bandes croisées, la texture se répète tous les 0,4 bloc. */
	private static void chaine(MatrixStack ms, IVertexBuilder b, Vector3d p0, Vector3d p1, int light) {
		Vector3d d = p1.subtract(p0);
		double l = d.length();
		if (l < 0.02)
			return;
		Vector3d dir = d.scale(1 / l), c1 = dir.crossProduct(new Vector3d(0, 1, 0));
		c1 = c1.lengthSquared() < 1e-4 ? new Vector3d(1, 0, 0) : c1.normalize();
		Vector3d c2 = dir.crossProduct(c1).normalize();
		Matrix4f m = ms.getLast().getMatrix();
		float rep = (float) (l / 0.4), w = 0.07F;
		for (int i = 0; i < 2; i++) {
			Vector3d o = (i == 0 ? c1 : c2).scale(w);
			// une demi-image par bande : les maillons sont décalés, comme une vraie chaîne
			float u0 = i * 0.5F, u1 = u0 + 0.5F, s = i == 0 ? 1F : 0.75F;
			SortRendu.v(b, m, (float) (p0.x - o.x), (float) (p0.y - o.y), (float) (p0.z - o.z), u0, 0, s, s, s, 1, light);
			SortRendu.v(b, m, (float) (p0.x + o.x), (float) (p0.y + o.y), (float) (p0.z + o.z), u1, 0, s, s, s, 1, light);
			SortRendu.v(b, m, (float) (p1.x + o.x), (float) (p1.y + o.y), (float) (p1.z + o.z), u1, rep, s, s, s, 1, light);
			SortRendu.v(b, m, (float) (p1.x - o.x), (float) (p1.y - o.y), (float) (p1.z - o.z), u0, rep, s, s, s, 1, light);
		}
	}

	// ------------------------------------------------------------------ aura, éclat, ruban

	private void aura(SortNecroEntity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float R, GlypheNecro c1, GlypheNecro c2, float a, int light,
			Entity suivi) {
		boolean moi = suivi != null && SortRendu.premierePersonne(suivi);
		ms.push();
		ms.translate(0, 0.04, 0);
		sol(ms, buf.getBuffer(MagieRendus.voile(ANNEAU)), R, t * 2, c1, 1F, a * 0.9F);
		sol(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), R * 1.4F, 0, c1, 0.7F, a);
		ms.pop();
		if (moi)
			return;
		boolean os = (e.glyphes() & GlypheNecro.OS.bit()) != 0;
		for (int i = 0; i < 4; i++) {
			ms.push();
			ms.rotate(Vector3f.YP.rotationDegrees(t * 4 + i * 90));
			ms.translate(R * 0.8, 0.75 + 0.15 * MathHelper.sin(t / 8F + i * 1.6F), 0);
			if (os && i % 2 == 0) {
				ms.scale(a, a, a);
				ms.rotate(Vector3f.ZP.rotationDegrees(8));
				pic(ms, buf.getBuffer(RenderType.getEntityCutoutNoCull(OS)), 0.1F, 0.95F, 0.12F, light);
			} else {
				GlypheNecro g = i % 2 == 0 ? c1 : c2;
				ms.translate(0, 0.35, 0);
				face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), 0.4F, 0, g, 0.8F, a);
				face(ms, buf.getBuffer(MagieRendus.voile(RUNES[g.ordinal()])), 0.2F, 0, g, 1F, a);
			}
			ms.pop();
		}
	}

	private void eclat(SortNecroEntity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float R, GlypheNecro c1, GlypheNecro c2) {
		float k = Math.min(1F, t / e.vie()), ouvre = 1 - (1 - k) * (1 - k), a = 1 - k * k;
		sol(ms, buf.getBuffer(MagieRendus.voile(ANNEAU)), R * ouvre, t * 6, c1, 1F, a);
		sol(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), R * 1.5F * ouvre, 0, c1, a, a);
		sol(ms, buf.getBuffer(MagieRendus.voile(CERCLE)), R * 0.6F * ouvre, -t * 8, c2, 1F, a);
		face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), R * (0.5F + 0.6F * k), 0, c1, a * a, a);
	}

	/** Le sang volé file de la victime vers le lanceur : une bande qui ondule, avec une goutte brillante en tête. */
	private void ruban(MatrixStack ms, IRenderTypeBuffer buf, float t, float vie, float large, Vector3d vers, boolean moi) {
		GlypheNecro c = GlypheNecro.SANG;
		int n = 18;
		float tete = Math.min(1F, t / (vie * 0.55F)), queue = Math.max(0F, (t - vie * 0.4F) / (vie * 0.6F));
		// vu par le lanceur, le ruban s'arrête avant ses yeux et brille moins
		if (moi) {
			vers = vers.scale(Math.max(0, 1 - 1.3 / Math.max(0.1, vers.length())));
			large *= 0.6F;
		}
		double l = vers.length();
		if (l < 0.3 || queue >= 1)
			return;
		Vector3d cote = vers.crossProduct(new Vector3d(0, 1, 0));
		cote = cote.lengthSquared() < 1e-4 ? new Vector3d(1, 0, 0) : cote.normalize();
		Vector3d haut = cote.crossProduct(vers.normalize());
		Matrix4f m = ms.getLast().getMatrix();
		IVertexBuilder b = buf.getBuffer(MagieRendus.voile(BLANC));
		Vector3d avant = null;
		float wa = 0;
		for (int i = 0; i <= n; i++) {
			float k = queue + (tete - queue) * i / n;
			double arc = Math.sin(k * Math.PI);
			Vector3d p = vers.scale(k).add(haut.scale(arc * (0.35 + 0.12 * Math.sin(k * 14 - t * 0.7)))).add(cote.scale(arc * 0.35 * Math.sin(k * 9 + t * 0.5)));
			float w = large * 0.5F * i / n;
			if (avant != null)
				for (Vector3d o : new Vector3d[]{cote, haut}) {
					float ombre = o == cote ? 0.75F : 1F;
					SortRendu.v(b, m, (float) (avant.x - o.x * wa), (float) (avant.y - o.y * wa), (float) (avant.z - o.z * wa), 0, 0, c.r() * ombre, c.v(), c.b(), 0.9F, PLEIN);
					SortRendu.v(b, m, (float) (avant.x + o.x * wa), (float) (avant.y + o.y * wa), (float) (avant.z + o.z * wa), 1, 0, c.r() * ombre, c.v(), c.b(), 0.9F, PLEIN);
					SortRendu.v(b, m, (float) (p.x + o.x * w), (float) (p.y + o.y * w), (float) (p.z + o.z * w), 1, 1, c.r() * ombre, c.v(), c.b(), 0.9F, PLEIN);
					SortRendu.v(b, m, (float) (p.x - o.x * w), (float) (p.y - o.y * w), (float) (p.z - o.z * w), 0, 1, c.r() * ombre, c.v(), c.b(), 0.9F, PLEIN);
				}
			avant = p;
			wa = w;
		}
		ms.push();
		ms.translate(avant.x, avant.y, avant.z);
		face(ms, buf.getBuffer(MagieRendus.voile(COEUR)), large * 0.9F, 0, c, 1F, 1F);
		face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), large * (moi ? 1.6F : 3F), 0, c, moi ? 0.6F : 1F, 1F);
		ms.pop();
	}
}
