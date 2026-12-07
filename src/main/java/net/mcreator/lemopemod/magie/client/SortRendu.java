package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.magie.SortEntity;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.Random;

/**
 * Le dessin des sorts, sans modèle 3D externe : des images lumineuses (cercles runiques de chaque élément, halos, flux),
 * des colonnes et rayons faits de quelques faces, et des créatures construites avec les vrais blocs du monde
 * (le golem est fait du sol où il se lève, l'ent de bois et de feuilles, la sentinelle de neige et de glace).
 */
@OnlyIn(Dist.CLIENT)
public class SortRendu extends EntityRenderer<SortEntity> {
	private static final String D = "textures/entities/magie/";
	private static final ResourceLocation LUEUR = new ResourceLocation("lemopemodv2", D + "lueur.png");
	private static final ResourceLocation FLUX = new ResourceLocation("lemopemodv2", D + "flux.png");
	private static final ResourceLocation BULLE = new ResourceLocation("lemopemodv2", D + "bulle.png");
	private static final ResourceLocation BLANC = new ResourceLocation("lemopemodv2", D + "blanc.png");
	private static final ResourceLocation AILE = new ResourceLocation("lemopemodv2", D + "aile.png");
	private static final ResourceLocation COEUR = new ResourceLocation("lemopemodv2", D + "coeur.png");
	private static final ResourceLocation[] CERCLES = new ResourceLocation[9];
	static {
		for (Element e : Element.values())
			CERCLES[e.ordinal()] = new ResourceLocation("lemopemodv2", D + "cercle_" + e.id + ".png");
	}
	private static final int PLEIN = 0xF000F0;

	public SortRendu(EntityRendererManager m) {
		super(m);
		this.shadowSize = 0;
	}

	@Override
	public ResourceLocation getEntityTexture(SortEntity e) {
		return LUEUR;
	}

	@Override
	public boolean shouldRender(SortEntity e, net.minecraft.client.renderer.culling.ClippingHelper c, double x, double y, double z) {
		return true;
	}

	// ------------------------------------------------------------------ outils

	private static void v(IVertexBuilder b, Matrix4f m, float x, float y, float z, float u, float vv, float r, float g, float bl, float a, int lum) {
		b.pos(m, x, y, z).color(r, g, bl, a).tex(u, vv).overlay(OverlayTexture.NO_OVERLAY).lightmap(lum).normal(0, 1, 0).endVertex();
	}

	/** Un carré face à la caméra. */
	private void face(MatrixStack ms, IVertexBuilder b, float taille, float angle, float r, float g, float bl, float a) {
		ms.push();
		ms.rotate(renderManager.getCameraOrientation());
		ms.rotate(Vector3f.ZP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		float s = taille;
		v(b, m, -s, -s, 0, 0, 1, r, g, bl, a, PLEIN);
		v(b, m, s, -s, 0, 1, 1, r, g, bl, a, PLEIN);
		v(b, m, s, s, 0, 1, 0, r, g, bl, a, PLEIN);
		v(b, m, -s, s, 0, 0, 0, r, g, bl, a, PLEIN);
		ms.pop();
	}

	/** Un disque à plat (cercle runique). */
	private static void sol(MatrixStack ms, IVertexBuilder b, float rayon, float angle, float r, float g, float bl, float a) {
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		v(b, m, -rayon, 0, -rayon, 0, 0, r, g, bl, a, PLEIN);
		v(b, m, -rayon, 0, rayon, 0, 1, r, g, bl, a, PLEIN);
		v(b, m, rayon, 0, rayon, 1, 1, r, g, bl, a, PLEIN);
		v(b, m, rayon, 0, -rayon, 1, 0, r, g, bl, a, PLEIN);
		ms.pop();
	}

	/** Un tube vertical (colonne, tornade) : rayon en bas et en haut, image qui défile. */
	private static void tube(MatrixStack ms, IVertexBuilder b, float r0, float r1, float h, float defile, float angle, float r, float g, float bl, float a) {
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		int n = 14;
		for (int i = 0; i < n; i++) {
			double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
			float x0 = (float) Math.cos(a0), z0 = (float) Math.sin(a0), x1 = (float) Math.cos(a1), z1 = (float) Math.sin(a1);
			float u0 = i / (float) n * 2, u1 = (i + 1) / (float) n * 2;
			v(b, m, x0 * r0, 0, z0 * r0, u0, defile + h / 4, r, g, bl, a * 0.3F, PLEIN);
			v(b, m, x1 * r0, 0, z1 * r0, u1, defile + h / 4, r, g, bl, a * 0.3F, PLEIN);
			v(b, m, x1 * r1, h, z1 * r1, u1, defile, r, g, bl, 0, PLEIN);
			v(b, m, x0 * r1, h, z0 * r1, u0, defile, r, g, bl, 0, PLEIN);
			// partie basse plus visible
			v(b, m, x0 * r0, 0, z0 * r0, u0, defile, r, g, bl, a, PLEIN);
			v(b, m, x1 * r0, 0, z1 * r0, u1, defile, r, g, bl, a, PLEIN);
			v(b, m, x1 * ((r0 + r1) / 2), h / 2, z1 * ((r0 + r1) / 2), u1, defile + h / 8, r, g, bl, a * 0.5F, PLEIN);
			v(b, m, x0 * ((r0 + r1) / 2), h / 2, z0 * ((r0 + r1) / 2), u0, defile + h / 8, r, g, bl, a * 0.5F, PLEIN);
		}
		ms.pop();
	}

	/** Une image du monde (eau, lave, feu...) prise dans l'atlas des blocs : elle est animée comme en jeu. */
	private static net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(String nom) {
		return Minecraft.getInstance().getAtlasSpriteGetter(net.minecraft.inventory.container.PlayerContainer.LOCATION_BLOCKS_TEXTURE)
				.apply(new ResourceLocation(nom));
	}

	/** Un quadrilatère quelconque (bas-gauche, bas-droite, haut-droite, haut-gauche) avec une image de l'atlas. */
	private static void quad(IVertexBuilder b, Matrix4f m, float[] p0, float[] p1, float[] p2, float[] p3,
			net.minecraft.client.renderer.texture.TextureAtlasSprite sp, float r, float g, float bl, float a0, float a1) {
		float u0 = sp.getMinU(), u1 = sp.getMaxU(), v0 = sp.getMinV(), v1 = sp.getMaxV();
		v(b, m, p0[0], p0[1], p0[2], u0, v1, r, g, bl, a0, PLEIN);
		v(b, m, p1[0], p1[1], p1[2], u1, v1, r, g, bl, a0, PLEIN);
		v(b, m, p2[0], p2[1], p2[2], u1, v0, r, g, bl, a1, PLEIN);
		v(b, m, p3[0], p3[1], p3[2], u0, v0, r, g, bl, a1, PLEIN);
	}

	/** Un bloc à une taille donnée : les créatures et les rochers sont faits de vrais blocs. */
	private static void bloc(MatrixStack ms, IRenderTypeBuffer buf, BlockState s, float x, float y, float z, float sx, float sy, float sz, int lum) {
		if (s == null || s.isAir())
			return;
		ms.push();
		ms.translate(x - sx / 2, y, z - sz / 2);
		ms.scale(sx, sy, sz);
		Minecraft.getInstance().getBlockRendererDispatcher().renderBlock(s, ms, buf, lum, OverlayTexture.NO_OVERLAY);
		ms.pop();
	}

	private static float fin(SortEntity e, float t) {
		return Math.max(0F, (e.vie() - t) / 12F);
	}

	private static Vector3d entre(Entity e, float pt) {
		return new Vector3d(MathHelper.lerp(pt, e.prevPosX, e.getPosX()), MathHelper.lerp(pt, e.prevPosY, e.getPosY()), MathHelper.lerp(pt, e.prevPosZ, e.getPosZ()));
	}

	private static boolean premierePersonne(Entity e) {
		Minecraft mc = Minecraft.getInstance();
		return e == mc.getRenderViewEntity() && mc.gameSettings.getPointOfView().func_243192_a();
	}

	// ------------------------------------------------------------------ dessin

	@Override
	public void render(SortEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int light) {
		Sort s = e.sort();
		Element el = s.element;
		float r = el.r(), g = el.g(), b = el.b();
		float t = e.ticksExisted + pt;
		float debut = Math.min(1F, t / 6F), fin = Math.min(1F, Math.max(0F, (e.vie() - t) / 10F));
		float a = Math.min(debut, fin);
		float taille = e.taille();
		Entity suivi = e.suivi();
		ms.push();
		// une forme qui suit quelqu'un est dessinée exactement sur lui
		if (suivi != null && e.forme() != SortEntity.RAYON && e.forme() != SortEntity.ORBE) {
			Vector3d d = entre(suivi, pt).subtract(entre(e, pt));
			ms.translate(d.x, d.y + (e.forme() == SortEntity.BULLE ? suivi.getHeight() / 2 : 0), d.z);
		}
		switch (e.forme()) {
			case SortEntity.ORBE :
				orbe(e, s, ms, buf, t, taille, r, g, b, a, light);
				break;
			case SortEntity.CERCLE :
				cercle(e, s, ms, buf, t, taille, r, g, b, a);
				break;
			case SortEntity.COLONNE :
				colonne(s, ms, buf, t, taille, r, g, b, a);
				break;
			case SortEntity.RAYON :
				rayon(e, s, ms, buf, t, pt, taille, r, g, b, a);
				break;
			case SortEntity.CREATURE :
				creature(e, s, ms, buf, t, pt, taille, light, a);
				break;
			case SortEntity.NAPPE :
				nappe(e, s, ms, buf, t, taille, r, g, b, a);
				break;
			case SortEntity.BULLE :
				bulle(e, s, ms, buf, t, taille, r, g, b, a, suivi);
				break;
			case SortEntity.AURA :
				aura(e, s, ms, buf, t, taille, r, g, b, a, light, suivi);
				break;
			case SortEntity.AILES :
				if (suivi != null && !premierePersonne(suivi))
					ailes(s, ms, buf, t, pt, taille, a, suivi);
				break;
			case SortEntity.SOUFFLE :
				souffle(e, s, ms, buf, t, pt, taille, r, g, b, a, suivi);
				break;
			default :
				break;
		}
		ms.pop();
		super.render(e, yaw, pt, ms, buf, light);
	}

	private void orbe(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a, int light) {
		BlockState bl = e.bloc();
		if (bl != null && !bl.isAir()) {
			// un rocher ou un éclat de glace qui tourne sur lui-même
			ms.push();
			ms.translate(0, taille / 2, 0);
			ms.rotate(Vector3f.YP.rotationDegrees(t * 25));
			ms.rotate(Vector3f.XP.rotationDegrees(t * 18));
			boolean pic = s == Sort.STALACTITES || s == Sort.ECLAT_GIVRE || s == Sort.SENTINELLE_GIVRE;
			if (pic)
				bloc(ms, buf, bl, 0, -taille, 0, taille * 0.45F, taille * 2F, taille * 0.45F, PLEIN);
			else
				bloc(ms, buf, bl, 0, -taille / 2, 0, taille, taille, taille, light);
			ms.pop();
			if (pic) {
				ms.translate(0, taille / 2, 0);
				face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), taille * 1.4F, 0, 0.6F, 0.9F, 1F, 0.6F * a);
			}
			return;
		}
		boolean feu = s == Sort.METEORE || s == Sort.COEUR_VOLCAN || s == Sort.TRAIT_FLAMME;
		float k = s == Sort.METEORE || s == Sort.COEUR_VOLCAN ? taille * 1.6F : taille;
		ms.translate(0, k / 2, 0);
		// une vraie flamme au cœur (avant de prendre les autres tampons : un tampon ne se garde pas d'un dessin à l'autre)
		if (s == Sort.TRAIT_FLAMME || s == Sort.METEORE) {
			ms.push();
			ms.rotate(Vector3f.YP.rotationDegrees(t * 30));
			bloc(ms, buf, Blocks.FIRE.getDefaultState(), 0, -k, 0, k * 2F, k * 2F, k * 2F, PLEIN);
			ms.pop();
		}
		IVertexBuilder coeur = buf.getBuffer(MagieRendus.voile(COEUR));
		if (s == Sort.LUEUR) {
			// le feu follet : un cœur doré bien visible, même en plein jour, et un halo qui palpite
			float p = 0.85F + 0.15F * MathHelper.sin(t / 5F);
			face(ms, coeur, 0.32F * p, 0, 1F, 0.85F, 0.35F, a);
			face(ms, coeur, 0.18F, 0, 1F, 1F, 0.9F, a);
			IVertexBuilder h = buf.getBuffer(MagieRendus.lueur(LUEUR));
			face(ms, h, 1.3F * p, 0, 1F, 0.8F, 0.4F, a);
			face(ms, h, 0.6F, t * 3, 1F, 1F, 0.8F, a);
			return;
		}
		if (feu) {
			face(ms, coeur, k * 0.75F, t * 4, 1F, 0.55F, 0.1F, a);
			face(ms, coeur, k * 0.45F, -t * 6, 1F, 0.95F, 0.6F, a);
		} else {
			face(ms, coeur, k * 0.7F, t * 4, r, g, b, a * 0.9F);
			face(ms, coeur, k * 0.4F, -t * 6, 1F, 1F, 1F, a);
		}
		IVertexBuilder glow = buf.getBuffer(MagieRendus.lueur(LUEUR));
		if (feu) {
			face(ms, glow, k * 2.4F, t * 4, 1F, 0.45F, 0.1F, a);
			face(ms, glow, k * 1.4F, -t * 6, 1F, 0.8F, 0.3F, a);
		} else {
			face(ms, glow, k * 2F, t * 4, r, g, b, a);
			face(ms, glow, k * 0.9F, -t * 6, 1F, 1F, 1F, a * 0.9F);
		}
		if (s == Sort.BOULE_FOUDRE)
			arcs(e, ms, buf, t, k * 1.6F, 7, r, g, b, a);
		// un anneau runique qui tourne autour du cœur
		face(ms, buf.getBuffer(MagieRendus.lueur(CERCLES[s.element.ordinal()])), k * 1.5F, t * 8, r, g, b, a * 0.8F);
	}

	/** Des arcs électriques qui crépitent autour d'un point (boule de foudre, champ statique). */
	private static void arcs(Entity e, MatrixStack ms, IRenderTypeBuffer buf, float t, float rayon, int n, float r, float g, float b, float a) {
		IVertexBuilder vb = buf.getBuffer(MagieRendus.lueur(BLANC));
		Matrix4f m = ms.getLast().getMatrix();
		Random rd = new Random(e.getEntityId() * 977L + (long) (t / 2));
		for (int i = 0; i < n; i++) {
			Vector3d dir = new Vector3d(rd.nextGaussian(), rd.nextGaussian(), rd.nextGaussian()).normalize();
			Vector3d p0 = Vector3d.ZERO;
			int seg = 4;
			for (int j = 1; j <= seg; j++) {
				Vector3d p1 = dir.scale(rayon * j / seg).add((rd.nextDouble() - 0.5) * 0.35 * rayon, (rd.nextDouble() - 0.5) * 0.35 * rayon,
						(rd.nextDouble() - 0.5) * 0.35 * rayon);
				float w = 0.06F * (1 - j / (float) (seg + 1));
				for (int c = 0; c < 2; c++) {
					float ox = c == 0 ? w : 0, oy = c == 0 ? 0 : w;
					v(vb, m, (float) p0.x - ox, (float) p0.y - oy, (float) p0.z, 0, 0, r, g, b, a, PLEIN);
					v(vb, m, (float) p0.x + ox, (float) p0.y + oy, (float) p0.z, 1, 0, 1F, 1F, 1F, a, PLEIN);
					v(vb, m, (float) p1.x + ox, (float) p1.y + oy, (float) p1.z, 1, 1, 1F, 1F, 1F, a, PLEIN);
					v(vb, m, (float) p1.x - ox, (float) p1.y - oy, (float) p1.z, 0, 1, r, g, b, a, PLEIN);
				}
				p0 = p1;
			}
		}
	}

	private void cercle(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a) {
		float ouvre = Math.min(1F, t / 10F);
		if (s == Sort.SEISME)
			ouvre = Math.min(1F, t / 22F);
		float souffle = 1F + 0.03F * MathHelper.sin(t / 6F);
		ResourceLocation tex = CERCLES[s.element.ordinal()];
		IVertexBuilder vb = buf.getBuffer(MagieRendus.voile(tex));
		ms.translate(0, 0.03, 0);
		sol(ms, vb, taille * ouvre * souffle, t * 1.2F, r, g, b, 0.9F * a);
		ms.translate(0, 0.01, 0);
		sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), taille * 0.62F * ouvre, -t * 2F, r, g, b, 0.75F * a);
		if (s == Sort.SABLES_MOUVANTS) {
			ms.translate(0, 0.01, 0);
			sol(ms, buf.getBuffer(MagieRendus.voile(FLUX)), taille * 0.9F, t * 6, 0.85F, 0.75F, 0.45F, 0.7F * a);
		}
		if (s == Sort.MAINS_OMBRE) {
			// des bras d'ombre qui sortent du sol, s'ouvrent et se referment
			BlockState noir = Blocks.BLACK_CONCRETE.getDefaultState(), veine = Blocks.CRYING_OBSIDIAN.getDefaultState();
			Random rd = new Random(e.getEntityId());
			int n = 10;
			for (int i = 0; i < n; i++) {
				double ang = rd.nextDouble() * Math.PI * 2, d = 0.6 + rd.nextDouble() * taille * 0.8;
				float monte = Math.min(1F, Math.max(0F, (t - i * 1.5F) / 12F)) * Math.min(1F, fin(e, t));
				if (monte <= 0)
					continue;
				float h = (1.1F + rd.nextFloat() * 0.9F) * monte;
				float serre = 0.5F + 0.5F * MathHelper.sin(t / 6F + i);
				ms.push();
				ms.translate(Math.cos(ang) * d, -0.4F * (1 - monte), Math.sin(ang) * d);
				ms.rotate(Vector3f.YP.rotationDegrees((float) Math.toDegrees(ang) + 90));
				ms.rotate(Vector3f.XP.rotationDegrees(MathHelper.sin(t / 9F + i * 1.3F) * 14));
				bloc(ms, buf, noir, 0, 0, 0, 0.3F, h, 0.3F, PLEIN);
				bloc(ms, buf, veine, 0, h * 0.3F, 0, 0.32F, 0.06F, 0.32F, PLEIN);
				ms.translate(0, h, 0);
				bloc(ms, buf, noir, 0, 0, 0, 0.42F, 0.22F, 0.2F, PLEIN);
				for (int f = -1; f <= 1; f++) {
					ms.push();
					ms.translate(f * 0.13F, 0.2F, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(25 + serre * 55));
					bloc(ms, buf, noir, 0, 0, 0, 0.09F, 0.38F, 0.09F, PLEIN);
					ms.pop();
				}
				ms.pop();
			}
		}
		if (s == Sort.APPEL_NUIT || s == Sort.APPEL_AUBE || s == Sort.TITAN || s == Sort.JUGEMENT || s == Sort.GRANDE_MAREE) {
			ms.translate(0, 1.2 + 0.1 * MathHelper.sin(t / 10F), 0);
			sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), taille * 0.4F * ouvre, t * 3, r, g, b, 0.6F * a);
		}
	}

	private void colonne(Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a) {
		if (s == Sort.BLIZZARD || s == Sort.ERE_GLACIAIRE)
			return; // la neige suffit
		float h;
		float r0 = taille, r1 = taille;
		boolean lumiere = false;
		switch (s) {
			case GEYSER :
				h = 7 * Math.min(1F, t / 5F);
				r1 = taille * 1.4F;
				break;
			case TOURBILLON :
				h = 6;
				r0 = taille * 0.3F;
				r1 = taille * 1.3F;
				break;
			case OURAGAN :
				h = 16;
				r0 = taille * 0.5F;
				r1 = taille * 1.3F;
				break;
			case COURANT_ASCENDANT :
				h = 22;
				break;
			case JUGEMENT :
				h = 64;
				lumiere = true;
				r0 = taille * Math.min(1F, t / 15F);
				r1 = r0;
				break;
			case SANCTUAIRE :
			case APPEL_AUBE :
				h = 9;
				lumiere = true;
				break;
			case APPEL_NUIT :
				h = 9;
				break;
			default :
				h = 10;
				break;
		}
		boolean eau = s == Sort.GEYSER || s == Sort.APPEL_PLUIE;
		if (eau) {
			r = 0.4F;
			g = 0.7F;
			b = 1F;
		}
		IVertexBuilder vb = buf.getBuffer(lumiere || s == Sort.OURAGAN || s == Sort.TOURBILLON ? MagieRendus.lueur(FLUX)
				: MagieRendus.voile(FLUX));
		float vit = s == Sort.TOURBILLON || s == Sort.OURAGAN ? 0.08F : 0.04F;
		tube(ms, vb, r0, r1, h, -t * vit, t * (s == Sort.TOURBILLON || s == Sort.OURAGAN ? 14 : 2), r, g, b, a * (s == Sort.APPEL_NUIT ? 0.9F : 0.8F));
		tube(ms, vb, r0 * 0.7F, r1 * 0.75F, h * 0.9F, -t * vit * 1.5F, -t * 9, r, g, b, a * 0.6F);
		if (lumiere)
			tube(ms, vb, r0 * 0.35F, r1 * 0.35F, h, -t * 0.1F, t * 4, 1F, 1F, 1F, a);
	}

	private void rayon(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float pt, float taille, float r, float g, float b, float a) {
		Vector3d depart = entre(e, pt);
		Vector3d d = e.fin().subtract(depart);
		double l = d.length();
		if (l < 0.1)
			return;
		IVertexBuilder vb = buf.getBuffer(MagieRendus.lueur(BLANC));
		boolean zigzag = s.element == Element.FOUDRE;
		boolean ondule = s == Sort.FOUET_EAU || s == Sort.DRAIN_OMBRE;
		if (s == Sort.DRAIN_OMBRE) {
			r = 0.55F;
			g = 0.05F;
			b = 0.25F;
		}
		int n = Math.max(2, (int) (l * (zigzag ? 1.5 : ondule ? 2 : 0.5)));
		Random rd = new Random(e.getEntityId() * 31L + (long) (t / 2));
		Vector3d dir = d.normalize();
		Vector3d c1 = dir.crossProduct(new Vector3d(0, 1, 0));
		if (c1.lengthSquared() < 1e-3)
			c1 = new Vector3d(1, 0, 0);
		c1 = c1.normalize();
		Vector3d c2 = dir.crossProduct(c1).normalize();
		Vector3d[] pts = new Vector3d[n + 1];
		for (int i = 0; i <= n; i++) {
			double k = i / (double) n;
			Vector3d p = d.scale(k);
			if (i > 0 && i < n) {
				if (zigzag)
					p = p.add(c1.scale((rd.nextDouble() - 0.5) * 0.8)).add(c2.scale((rd.nextDouble() - 0.5) * 0.8));
				else if (ondule)
					p = p.add(c2.scale(Math.sin(k * Math.PI * 3 + t * 0.6) * 0.25 * Math.sin(k * Math.PI)));
			}
			pts[i] = p;
		}
		Matrix4f m = ms.getLast().getMatrix();
		float w = taille;
		for (int passe = 0; passe < 2; passe++) {
			float lw = passe == 0 ? w : w * 0.35F;
			float cr = passe == 0 ? r : 1F, cg = passe == 0 ? g : 1F, cb = passe == 0 ? b : 1F;
			for (int i = 0; i < n; i++) {
				Vector3d p0 = pts[i], p1 = pts[i + 1];
				for (Vector3d c : new Vector3d[]{c1, c2}) {
					Vector3d o = c.scale(lw / 2);
					v(vb, m, (float) (p0.x - o.x), (float) (p0.y - o.y), (float) (p0.z - o.z), 0, 0, cr, cg, cb, a, PLEIN);
					v(vb, m, (float) (p0.x + o.x), (float) (p0.y + o.y), (float) (p0.z + o.z), 1, 0, cr, cg, cb, a, PLEIN);
					v(vb, m, (float) (p1.x + o.x), (float) (p1.y + o.y), (float) (p1.z + o.z), 1, 1, cr, cg, cb, a, PLEIN);
					v(vb, m, (float) (p1.x - o.x), (float) (p1.y - o.y), (float) (p1.z - o.z), 0, 1, cr, cg, cb, a, PLEIN);
				}
			}
		}
		// un éclat au bout
		ms.push();
		ms.translate(d.x, d.y, d.z);
		face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), taille * 2.5F, t * 10, r, g, b, a);
		ms.pop();
	}

	private void nappe(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a) {
		if (s == Sort.MUR_RONCES)
			return;
		boolean feu = s == Sort.MUR_FLAMMES;
		float h = s == Sort.BOURRASQUE ? 2.2F : feu ? 2.4F * Math.min(1F, t / 8F) : 2.6F;
		if (s == Sort.VAGUE || s == Sort.GRANDE_MAREE) {
			r = 0.3F;
			g = 0.6F;
			b = 1F;
		}
		ms.rotate(Vector3f.YP.rotationDegrees(-e.rotationYaw));
		if (s == Sort.VAGUE || s == Sort.GRANDE_MAREE) {
			vagueEau(ms, buf, t, taille, a, s == Sort.GRANDE_MAREE ? 3.4F : 2.6F);
			return;
		}
		if (feu) {
			// un vrai mur de feu : des flammes de blocs qui ondulent
			BlockState flamme = Blocks.FIRE.getDefaultState();
			float monte = Math.min(1F, t / 8F) * Math.min(1F, fin(e, t) * 1.5F);
			int n = (int) (taille / 0.7F);
			for (int i = 0; i <= n; i++) {
				float x = -taille / 2 + i * taille / n;
				float hh = (1.6F + 0.7F * MathHelper.sin(t * 0.35F + i * 1.7F)) * monte;
				bloc(ms, buf, flamme, x, 0, 0, 0.9F, hh, 0.9F, PLEIN);
				bloc(ms, buf, flamme, x + 0.35F, 0, 0.3F, 0.6F, hh * 0.7F, 0.6F, PLEIN);
			}
		}
		IVertexBuilder vb = buf.getBuffer(feu || s == Sort.BOURRASQUE ? MagieRendus.lueur(FLUX) : MagieRendus.voile(FLUX));
		Matrix4f m = ms.getLast().getMatrix();
		float l = taille / 2, def = -t * (feu ? 0.08F : 0.05F);
		int n = 8;
		for (int i = 0; i < n; i++) {
			float x0 = -l + taille * i / n, x1 = -l + taille * (i + 1) / n;
			float hb0 = h * (0.75F + 0.25F * MathHelper.sin(x0 * 2 + t * 0.3F)), hb1 = h * (0.75F + 0.25F * MathHelper.sin(x1 * 2 + t * 0.3F));
			// face principale
			v(vb, m, x0, 0, 0, x0 / 2, def + 1, r, g, b, a, PLEIN);
			v(vb, m, x1, 0, 0, x1 / 2, def + 1, r, g, b, a, PLEIN);
			v(vb, m, x1, hb1, 0.4F, x1 / 2, def, r, g, b, a * 0.2F, PLEIN);
			v(vb, m, x0, hb0, 0.4F, x0 / 2, def, r, g, b, a * 0.2F, PLEIN);
			if (!feu) {
				// la crête qui s'enroule vers l'avant
				v(vb, m, x0, hb0, 0.4F, x0 / 2, def, r, g, b, a * 0.6F, PLEIN);
				v(vb, m, x1, hb1, 0.4F, x1 / 2, def, r, g, b, a * 0.6F, PLEIN);
				v(vb, m, x1, hb1 * 0.8F, 1.3F, x1 / 2, def - 0.5F, 1F, 1F, 1F, a * 0.5F, PLEIN);
				v(vb, m, x0, hb0 * 0.8F, 1.3F, x0 / 2, def - 0.5F, 1F, 1F, 1F, a * 0.5F, PLEIN);
			}
		}
	}

	/** Une vague faite de la vraie eau animée : un mur qui se creuse et une crête qui s'enroule vers l'avant, avec de l'écume. */
	private void vagueEau(MatrixStack ms, IRenderTypeBuffer buf, float t, float largeur, float a, float H) {
		net.minecraft.client.renderer.texture.TextureAtlasSprite eau = sprite("block/water_still"), flot = sprite("block/water_flow");
		IVertexBuilder vb = buf.getBuffer(MagieRendus.voile(net.minecraft.inventory.container.PlayerContainer.LOCATION_BLOCKS_TEXTURE));
		Matrix4f m = ms.getLast().getMatrix();
		float R = 0.22F, G = 0.45F, B = 0.95F;
		int n = Math.max(4, (int) largeur);
		float l = largeur / 2;
		// le profil de la vague (y, z) du pied à la crête
		float[][] prof = {{0, -0.6F}, {H * 0.45F, -0.1F}, {H * 0.8F, 0.35F}, {H, 0.9F}, {H * 0.88F, 1.5F}, {H * 0.6F, 1.7F}};
		for (int i = 0; i < n; i++) {
			float x0 = -l + largeur * i / n, x1 = -l + largeur * (i + 1) / n;
			float o0 = 0.15F * MathHelper.sin(x0 * 1.3F + t * 0.25F), o1 = 0.15F * MathHelper.sin(x1 * 1.3F + t * 0.25F);
			for (int k = 0; k < prof.length - 1; k++) {
				float ya = prof[k][0] + o0, yb = prof[k + 1][0] + o0, yc = prof[k + 1][0] + o1, yd = prof[k][0] + o1;
				float za = prof[k][1], zb = prof[k + 1][1];
				float al = Math.min(1F, a * (k < 3 ? 1F : 0.92F));
				quad(vb, m, new float[]{x0, ya, za}, new float[]{x1, yd, za}, new float[]{x1, yc, zb}, new float[]{x0, yb, zb}, k < 2 ? flot : eau, R, G, B,
						al, al);
			}
		}
		// l'écume blanche sur la crête
		IVertexBuilder ec = buf.getBuffer(MagieRendus.voile(FLUX));
		float def = -t * 0.06F;
		for (int i = 0; i < n; i++) {
			float x0 = -l + largeur * i / n, x1 = -l + largeur * (i + 1) / n;
			v(ec, m, x0, H * 0.95F, 0.7F, x0 / 2, def, 1F, 1F, 1F, a * 0.9F, PLEIN);
			v(ec, m, x1, H * 0.95F, 0.7F, x1 / 2, def, 1F, 1F, 1F, a * 0.9F, PLEIN);
			v(ec, m, x1, H * 0.9F, 1.6F, x1 / 2, def + 0.5F, 1F, 1F, 1F, a * 0.5F, PLEIN);
			v(ec, m, x0, H * 0.9F, 1.6F, x0 / 2, def + 0.5F, 1F, 1F, 1F, a * 0.5F, PLEIN);
		}
	}

	private void bulle(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a,
			Entity suivi) {
		if (suivi != null && premierePersonne(suivi))
			return;
		if (s == Sort.LIANES) {
			// une cage de lianes et de feuilles autour du monstre
			BlockState f = Blocks.OAK_LEAVES.getDefaultState();
			float h = suivi != null ? suivi.getHeight() : 1.8F;
			ms.translate(0, -h / 2, 0);
			for (int i = 0; i < 6; i++) {
				double ang = i * Math.PI / 3 + t * 0.01;
				float x = (float) Math.cos(ang) * taille, z = (float) Math.sin(ang) * taille;
				bloc(ms, buf, f, x, 0, z, 0.18F, h * Math.min(1F, t / 8F), 0.18F, PLEIN);
			}
			for (int k = 0; k < 3; k++) {
				float y = h * (0.2F + k * 0.3F) * Math.min(1F, t / 8F);
				for (int i = 0; i < 12; i++) {
					double ang = i * Math.PI / 6;
					bloc(ms, buf, f, (float) Math.cos(ang) * taille, y, (float) Math.sin(ang) * taille, 0.3F, 0.14F, 0.3F, PLEIN);
				}
			}
			return;
		}
		float k = taille;
		float alpha = a;
		if (s == Sort.NUIT_NOIRE || s == Sort.ECLAT_AVEUGLANT) {
			float p = Math.min(1F, t / 12F);
			k = taille * p;
			alpha = a * (1 - p * 0.7F);
		}
		if (s == Sort.NUIT_NOIRE) {
			face(ms, buf.getBuffer(MagieRendus.voile(BULLE)), k, t, 0.05F, 0F, 0.1F, alpha * 0.8F);
			return;
		}
		if (s == Sort.ECLAT_AVEUGLANT) {
			face(ms, buf.getBuffer(MagieRendus.lueur(LUEUR)), k * 1.3F, 0, 1F, 1F, 0.9F, alpha);
			return;
		}
		if (s == Sort.VIDE_AIR) {
			face(ms, buf.getBuffer(MagieRendus.voile(BULLE)), k * (1 + 0.05F * MathHelper.sin(t)), t * 12, 0.85F, 0.9F, 1F, a * 0.7F);
			face(ms, buf.getBuffer(MagieRendus.lueur(FLUX)), k * 0.9F, -t * 20, 0.8F, 0.9F, 1F, a * 0.4F);
			return;
		}
		float vague = 1 + 0.04F * MathHelper.sin(t / 3F);
		face(ms, buf.getBuffer(MagieRendus.voile(BULLE)), k * vague, t, 0.55F, 0.8F, 1F, a * 0.85F);
	}

	private void aura(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float taille, float r, float g, float b, float a, int light,
			Entity suivi) {
		boolean moi = suivi != null && premierePersonne(suivi);
		ResourceLocation tex = CERCLES[s.element.ordinal()];
		if (s == Sort.PEAU_PIERRE || s == Sort.ARMURE_GIVRE) {
			// des éclats de pierre ou de glace qui tournent autour
			BlockState bl = e.bloc();
			for (int i = 0; i < 6; i++) {
				double ang = t * 0.08 + i * Math.PI / 3;
				float y = 0.4F + (i % 3) * 0.55F + 0.1F * MathHelper.sin(t / 6F + i);
				ms.push();
				ms.translate(Math.cos(ang) * taille, y, Math.sin(ang) * taille);
				ms.rotate(Vector3f.YP.rotationDegrees(t * 6 + i * 40));
				bloc(ms, buf, bl, 0, 0, 0, 0.28F, s == Sort.ARMURE_GIVRE ? 0.5F : 0.28F, 0.28F, s == Sort.ARMURE_GIVRE ? PLEIN : light);
				ms.pop();
			}
			return;
		}
		if (s == Sort.EGIDE) {
			if (!moi) {
				ms.translate(0, 1, 0);
				face(ms, buf.getBuffer(MagieRendus.lueur(BULLE)), taille * 1.1F, t, 1F, 0.85F, 0.35F, a * 0.6F);
				ms.translate(0, -1, 0);
			}
			sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), 1.2F, t * 2, 1F, 0.85F, 0.35F, a);
			return;
		}
		if (s == Sort.MANTEAU_VENT || s == Sort.CHAMP_STATIQUE || s == Sort.COURSE_ZEPHYR) {
			if (!moi)
				tube(ms, buf.getBuffer(MagieRendus.lueur(FLUX)), taille * 0.8F, taille, 2.2F, -t * 0.1F, t * 20, r, g, b, a * 0.5F);
			ms.translate(0, 0.05, 0);
			sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), taille, t * 4, r, g, b, a * 0.8F);
			return;
		}
		// les autres : deux anneaux runiques, aux pieds et à la taille
		ms.translate(0, 0.05, 0);
		sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), taille, t * 3, r, g, b, a * 0.8F);
		if (!moi) {
			ms.translate(0, 1.0 + 0.15 * MathHelper.sin(t / 8F), 0);
			sol(ms, buf.getBuffer(MagieRendus.lueur(tex)), taille * 0.7F, -t * 4, r, g, b, a * 0.6F);
		}
	}

	private void ailes(Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float pt, float taille, float a, Entity porteur) {
		float corps = porteur instanceof LivingEntity
				? MathHelper.interpolateAngle(pt, ((LivingEntity) porteur).prevRenderYawOffset, ((LivingEntity) porteur).renderYawOffset)
				: porteur.rotationYaw;
		float r = 1F, g = 1F, b = 1F;
		if (s == Sort.PHENIX) {
			g = 0.5F;
			b = 0.1F;
		} else if (s == Sort.AILES_LUMIERE) {
			g = 0.88F;
			b = 0.45F;
		} else {
			r = 0.85F;
			g = 0.97F;
			b = 1F;
		}
		// entre les omoplates, un peu derrière le dos
		ms.translate(0, porteur.getHeight() * 0.74, 0);
		ms.rotate(Vector3f.YP.rotationDegrees(-corps));
		ms.translate(0, 0, -0.22);
		float vitesse = s == Sort.AILES_VENT ? 0.22F : 0.35F;
		// battement : les ailes s'ouvrent (vers les côtés) et se replient (vers l'arrière)
		float ouvre = 30 + 20 * MathHelper.sin(t * vitesse);
		float L = taille * 1.5F, Hh = taille * 1.2F;
		for (int couche = 0; couche < 2; couche++) {
			IVertexBuilder vb = buf.getBuffer(couche == 0 ? MagieRendus.voile(AILE) : MagieRendus.lueur(AILE));
			float k = couche == 0 ? 1F : 1.08F, al = couche == 0 ? a * 0.95F : a * 0.45F;
			for (int cote = -1; cote <= 1; cote += 2) {
				ms.push();
				// pivote autour de l'axe vertical : la pointe part sur le côté puis vers l'arrière
				ms.rotate(Vector3f.YP.rotationDegrees(cote * ouvre));
				// légèrement relevée
				ms.rotate(Vector3f.ZP.rotationDegrees(cote * 10));
				Matrix4f m = ms.getLast().getMatrix();
				float x1 = cote * L * k;
				v(vb, m, 0, -Hh * 0.25F * k, 0, 0, 1, r, g, b, al, PLEIN);
				v(vb, m, x1, -Hh * 0.25F * k, 0, 1, 1, r, g, b, al, PLEIN);
				v(vb, m, x1, Hh * k, 0, 1, 0, r, g, b, al, PLEIN);
				v(vb, m, 0, Hh * k, 0, 0, 0, r, g, b, al, PLEIN);
				ms.pop();
			}
		}
	}

	private void souffle(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float pt, float taille, float r, float g, float b, float a,
			Entity porteur) {
		if (porteur == null)
			return;
		boolean moi = premierePersonne(porteur);
		float yawP = MathHelper.lerp(pt, porteur.prevRotationYaw, porteur.rotationYaw);
		float pitch = MathHelper.lerp(pt, porteur.prevRotationPitch, porteur.rotationPitch);
		ms.translate(0, porteur.getEyeHeight() - (moi ? 0.35 : 0.15), 0);
		ms.rotate(Vector3f.YP.rotationDegrees(-yawP));
		ms.rotate(Vector3f.XP.rotationDegrees(pitch + 90));
		ms.translate(0, moi ? 1.1 : 0.5, 0);
		if (s == Sort.SOUFFLE_DRAGON) {
			r = 1F;
			g = 0.5F;
			b = 0.1F;
			// un torrent de flammes : des feux qui s'élargissent et filent vers l'avant
			BlockState flamme = Blocks.FIRE.getDefaultState(), bleue = Blocks.SOUL_FIRE.getDefaultState();
			Random rd = new Random(e.getEntityId());
			for (int i = 0; i < 22; i++) {
				float k = (t * 0.9F + i * taille / 22F) % taille;
				float largeur = 0.3F + k * 0.32F;
				float ox = (rd.nextFloat() - 0.5F) * largeur, oz = (rd.nextFloat() - 0.5F) * largeur;
				float sz = 0.35F + k * 0.18F;
				ms.push();
				ms.translate(ox, k, oz);
				ms.rotate(Vector3f.XP.rotationDegrees(-90));
				bloc(ms, buf, i % 7 == 0 ? bleue : flamme, 0, -sz / 2, 0, sz, sz, sz, PLEIN);
				ms.pop();
			}
		}
		tube(ms, buf.getBuffer(MagieRendus.lueur(FLUX)), 0.15F, taille * 0.4F, taille, -t * 0.15F, t * 12, r, g, b, a * 0.8F);
	}

	// ------------------------------------------------------------------ créatures de blocs

	private void creature(SortEntity e, Sort s, MatrixStack ms, IRenderTypeBuffer buf, float t, float pt, float k, int light, float a) {
		BlockState mat = e.bloc();
		if (mat == null || mat.isAir())
			mat = Blocks.COBBLESTONE.getDefaultState();
		float yawC = MathHelper.lerp(pt, e.prevRotationYaw, e.rotationYaw);
		float coup = t - e.frappe();
		float elan = coup >= 0 && coup < 12 ? MathHelper.sin(coup / 12F * (float) Math.PI) : 0;
		float sortie = Math.min(1F, t / 16F); // la créature sort du sol
		float marche = MathHelper.sin(t * 0.25F);
		ms.translate(0, -(1 - sortie) * 2.5F * k, 0);
		ms.rotate(Vector3f.YP.rotationDegrees(-yawC));
		ms.scale(k, k, k);
		BlockState oeil = Blocks.SHROOMLIGHT.getDefaultState();
		switch (s) {
			case PLANTE_CARNIVORE : {
				BlockState tige = Blocks.OAK_LEAVES.getDefaultState(), machoire = Blocks.RED_MUSHROOM_BLOCK.getDefaultState();
				float bal = MathHelper.sin(t / 10F) * 8;
				bloc(ms, buf, Blocks.FERN.getDefaultState(), 0, 0, 0, 1.4F, 0.8F, 1.4F, light);
				ms.rotate(Vector3f.XP.rotationDegrees(bal - elan * 35));
				bloc(ms, buf, tige, 0, 0, 0, 0.32F, 1.7F, 0.32F, light);
				ms.translate(0, 1.7, 0);
				float ouvert = 12 + 30 * (1 - elan) * (0.6F + 0.4F * MathHelper.sin(t / 7F));
				ms.push();
				ms.rotate(Vector3f.XP.rotationDegrees(-ouvert));
				bloc(ms, buf, machoire, 0, 0, 0.35F, 1F, 0.38F, 1F, light);
				bloc(ms, buf, Blocks.WHITE_CONCRETE.getDefaultState(), 0, -0.08F, 0.75F, 0.8F, 0.1F, 0.1F, light);
				ms.pop();
				ms.push();
				ms.rotate(Vector3f.XP.rotationDegrees(ouvert * 0.3F));
				bloc(ms, buf, machoire, 0, -0.36F, 0.35F, 1F, 0.36F, 1F, light);
				bloc(ms, buf, Blocks.WHITE_CONCRETE.getDefaultState(), 0, 0, 0.75F, 0.8F, 0.1F, 0.1F, light);
				ms.pop();
				break;
			}
			case SENTINELLE_GIVRE : {
				BlockState neige = Blocks.SNOW_BLOCK.getDefaultState(), glace = Blocks.PACKED_ICE.getDefaultState();
				bloc(ms, buf, neige, 0, 0, 0, 1F, 1F, 1F, light);
				bloc(ms, buf, neige, 0, 1F, 0, 0.8F, 0.8F, 0.8F, light);
				ms.push();
				ms.translate(0, 1.8, 0);
				ms.rotate(Vector3f.XP.rotationDegrees(-elan * 20));
				bloc(ms, buf, Blocks.CARVED_PUMPKIN.getDefaultState(), 0, 0, 0, 0.62F, 0.62F, 0.62F, light);
				bloc(ms, buf, glace, 0, 0.62F, 0, 0.3F, 0.5F, 0.3F, PLEIN);
				ms.pop();
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.5, 1.5, 0);
					ms.rotate(Vector3f.ZP.rotationDegrees(c * (50 + 10 * marche)));
					ms.rotate(Vector3f.XP.rotationDegrees(-elan * 70));
					bloc(ms, buf, glace, 0, 0, 0, 0.18F, 0.9F, 0.18F, PLEIN);
					ms.pop();
				}
				break;
			}
			case DOUBLE_OMBRE : {
				BlockState n = Blocks.BLACK_CONCRETE.getDefaultState(), yeux = Blocks.PURPLE_CONCRETE_POWDER.getDefaultState();
				float bal = MathHelper.sin(t / 6F) * 6;
				for (int c = -1; c <= 1; c += 2)
					bloc(ms, buf, n, c * 0.12F, 0, 0, 0.24F, 0.72F, 0.24F, light);
				bloc(ms, buf, n, 0, 0.72F, 0, 0.5F, 0.72F, 0.26F, light);
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.36, 1.4, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(c * bal));
					bloc(ms, buf, n, 0, -0.68F, 0, 0.22F, 0.7F, 0.22F, light);
					ms.pop();
				}
				bloc(ms, buf, n, 0, 1.44F, 0, 0.46F, 0.46F, 0.46F, light);
				for (int c = -1; c <= 1; c += 2)
					bloc(ms, buf, yeux, c * 0.1F, 1.65F, 0.22F, 0.08F, 0.05F, 0.04F, PLEIN);
				break;
			}
			case EVEIL_FORET : {
				BlockState bois = Blocks.OAK_LOG.getDefaultState(), feuilles = Blocks.OAK_LEAVES.getDefaultState();
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.3, 1, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(c * marche * 20));
					bloc(ms, buf, bois, 0, -1, 0, 0.42F, 1F, 0.42F, light);
					ms.pop();
				}
				bloc(ms, buf, bois, 0, 1F, 0, 0.9F, 1.6F, 0.7F, light);
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.6, 2.4, 0);
					ms.rotate(Vector3f.ZP.rotationDegrees(c * 25));
					ms.rotate(Vector3f.XP.rotationDegrees(-elan * 110 - c * marche * 10));
					bloc(ms, buf, bois, 0, -1.3F, 0, 0.3F, 1.3F, 0.3F, light);
					bloc(ms, buf, feuilles, 0, -1.55F, 0, 0.5F, 0.35F, 0.5F, light);
					ms.pop();
				}
				bloc(ms, buf, feuilles, 0, 2.5F, 0, 2.2F, 1.3F, 2F, light);
				bloc(ms, buf, feuilles, 0, 3.6F, 0, 1.4F, 0.8F, 1.4F, light);
				for (int c = -1; c <= 1; c += 2)
					bloc(ms, buf, oeil, c * 0.2F, 2.05F, 0.36F, 0.14F, 0.14F, 0.04F, PLEIN);
				break;
			}
			case ERE_GLACIAIRE : {
				// l'esprit du Grand Yéti, en neige et en glace, qui frappe le sol des deux poings
				BlockState neige = Blocks.SNOW_BLOCK.getDefaultState(), glace = Blocks.PACKED_ICE.getDefaultState();
				for (int c = -1; c <= 1; c += 2)
					bloc(ms, buf, neige, c * 0.35F, 0, 0, 0.5F, 0.9F, 0.55F, light);
				bloc(ms, buf, neige, 0, 0.9F, 0, 1.3F, 1.3F, 0.9F, light);
				bloc(ms, buf, neige, 0, 2.2F, 0.1F, 0.7F, 0.6F, 0.7F, light);
				bloc(ms, buf, glace, 0, 2.05F, 0.42F, 0.5F, 0.18F, 0.1F, PLEIN);
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.85, 2.0, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(-160 * elan));
					bloc(ms, buf, neige, 0, -1.4F, 0, 0.45F, 1.4F, 0.45F, light);
					bloc(ms, buf, glace, 0, -1.75F, 0, 0.6F, 0.45F, 0.6F, PLEIN);
					ms.pop();
				}
				break;
			}
			default : {
				// golem (gardien de terre, titan) fait de la matière du sol
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.3, 1, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(c * marche * 25));
					bloc(ms, buf, mat, 0, -1, 0, 0.45F, 1F, 0.5F, light);
					ms.pop();
				}
				bloc(ms, buf, mat, 0, 1F, 0, 1.25F, 1.1F, 0.75F, light);
				bloc(ms, buf, mat, 0, 2.1F, -0.05F, 0.65F, 0.6F, 0.6F, light);
				for (int c = -1; c <= 1; c += 2)
					bloc(ms, buf, Blocks.MAGMA_BLOCK.getDefaultState(), c * 0.15F, 2.35F, 0.25F, 0.12F, 0.1F, 0.12F, PLEIN);
				for (int c = -1; c <= 1; c += 2) {
					ms.push();
					ms.translate(c * 0.78, 2.0, 0);
					ms.rotate(Vector3f.XP.rotationDegrees(-elan * 120 - c * marche * 15));
					bloc(ms, buf, mat, 0, -1.4F, 0, 0.42F, 1.4F, 0.42F, light);
					bloc(ms, buf, mat, 0, -1.6F, 0, 0.55F, 0.35F, 0.55F, light);
					ms.pop();
				}
				break;
			}
		}
	}
}
