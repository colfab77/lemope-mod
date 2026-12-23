package net.mcreator.lemopemod.client;

import software.bernie.geckolib3.renderers.geo.IGeoRenderer;
import software.bernie.geckolib3.geo.render.built.GeoVertex;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector4f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import java.util.WeakHashMap;
import java.util.Set;
import java.util.Map;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Collections;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Dessin allege des creatures GeckoLib : chaque cube est recalcule a chaque image, et nos betes en ont des centaines.
 * - Le calque lumineux ne redessine que les cubes qui brillent vraiment (avant : toute la bete une deuxieme fois).
 * - De loin, les cubes trop petits pour se voir a l'ecran sont sautes.
 * Tout rendu GeckoLib du mod doit l'implementer, et demander son calque lumineux par lueur(texture) au lieu de RenderType.getEyes.
 */
@OnlyIn(Dist.CLIENT)
public interface RenduLeger<T> extends IGeoRenderer<T> {
	/** Le calque lumineux de cette texture : a demander juste avant de dessiner. */
	static RenderType lueur(ResourceLocation texture) {
		RenderType type = RenderType.getEyes(texture);
		Etat.texture = texture;
		Etat.type = type;
		return type;
	}

	@Override
	default void render(GeoModel model, T animatable, float partialTicks, RenderType type, MatrixStack stack, IRenderTypeBuffer buffer,
			IVertexBuilder builder, int light, int overlay, float red, float green, float blue, float alpha) {
		Etat.brillants = Etat.actif && Etat.texture != null && Etat.type == type ? Etat.brillants(model, Etat.texture) : null;
		Etat.texture = null;
		Etat.type = null;
		try {
			IGeoRenderer.super.render(model, animatable, partialTicks, type, stack, buffer, builder, light, overlay, red, green, blue, alpha);
		} finally {
			Etat.brillants = null;
		}
	}

	@Override
	default void renderCube(GeoCube cube, MatrixStack stack, IVertexBuilder builder, int light, int overlay, float red, float green, float blue,
			float alpha) {
		if (Etat.actif && (Etat.brillants != null && !Etat.brillants.contains(cube) || Etat.invisible(cube, stack)))
			return;
		Etat.dessines++;
		IGeoRenderer.super.renderCube(cube, stack, builder, light, overlay, red, green, blue, alpha);
	}

	/** Le dessin se fait sur un seul fil : un etat commun suffit. */
	final class Etat {
		private Etat() {
		}

		/** Coupe par l'essai « lag » pour comparer, et nombre de cubes dessines depuis le debut. */
		public static boolean actif = true;
		public static long dessines;

		private static ResourceLocation texture;
		private static RenderType type;
		private static Set<GeoCube> brillants;
		private static final Map<GeoModel, Map<ResourceLocation, Set<GeoCube>>> CONNUS = new WeakHashMap<>();
		private static final Map<GeoCube, Float> TAILLES = new WeakHashMap<>();
		private static final Vector4f A = new Vector4f(0, 0, 0, 1), B = new Vector4f(0, 0, 0, 1);

		/** Vrai si le cube ferait moins de deux points environ a l'ecran (sauf dans les menus, ou tout est agrandi). */
		private static boolean invisible(GeoCube cube, MatrixStack stack) {
			A.set(0, 0, 0, 1);
			A.transform(stack.getLast().getMatrix());
			float d2 = A.getX() * A.getX() + A.getY() * A.getY() + A.getZ() * A.getZ();
			if (d2 < 16 * 16)
				return false;
			B.set(0, 1, 0, 1);
			B.transform(stack.getLast().getMatrix());
			float x = B.getX() - A.getX(), y = B.getY() - A.getY(), z = B.getZ() - A.getZ();
			float echelle2 = x * x + y * y + z * z;
			if (echelle2 > 8 * 8)
				return false;
			Float t = TAILLES.get(cube);
			if (t == null)
				TAILLES.put(cube, t = taille(cube));
			return t * t * echelle2 * 450 * 450 < d2;
		}

		/** Le plus grand cote du cube, en blocs. */
		private static float taille(GeoCube cube) {
			float[] min = {1e9F, 1e9F, 1e9F}, max = {-1e9F, -1e9F, -1e9F};
			for (GeoQuad q : cube.quads)
				if (q != null)
					for (GeoVertex v : q.vertices) {
						float[] p = {v.position.getX(), v.position.getY(), v.position.getZ()};
						for (int i = 0; i < 3; i++) {
							min[i] = Math.min(min[i], p[i]);
							max[i] = Math.max(max[i], p[i]);
						}
					}
			return Math.max(max[0] - min[0], Math.max(max[1] - min[1], max[2] - min[2]));
		}

		/** Les cubes du modele qui portent au moins un point lumineux ; null si l'image est illisible (on dessine tout). */
		private static Set<GeoCube> brillants(GeoModel model, ResourceLocation texture) {
			Map<ResourceLocation, Set<GeoCube>> m = CONNUS.computeIfAbsent(model, k -> new HashMap<>());
			if (m.containsKey(texture))
				return m.get(texture);
			Set<GeoCube> s = Collections.newSetFromMap(new IdentityHashMap<>());
			try (NativeImage image = NativeImage.read(Minecraft.getInstance().getResourceManager().getResource(texture).getInputStream())) {
				for (GeoBone b : model.topLevelBones)
					chercher(b, image, s);
			} catch (Exception e) {
				s = null;
			}
			m.put(texture, s);
			return s;
		}

		private static void chercher(GeoBone bone, NativeImage image, Set<GeoCube> s) {
			for (GeoCube c : bone.childCubes)
				if (brille(c, image))
					s.add(c);
			for (GeoBone b : bone.childBones)
				chercher(b, image, s);
		}

		private static boolean brille(GeoCube cube, NativeImage image) {
			int l = image.getWidth(), h = image.getHeight();
			for (GeoQuad q : cube.quads) {
				if (q == null)
					continue;
				float u0 = 1, u1 = 0, v0 = 1, v1 = 0;
				for (GeoVertex v : q.vertices) {
					u0 = Math.min(u0, v.textureU);
					u1 = Math.max(u1, v.textureU);
					v0 = Math.min(v0, v.textureV);
					v1 = Math.max(v1, v.textureV);
				}
				// un peu plus large que la face : aucun point lumineux ne doit etre oublie
				int x1 = Math.min(l - 1, (int) Math.ceil(u1 * l)), y1 = Math.min(h - 1, (int) Math.ceil(v1 * h));
				for (int x = Math.max(0, (int) Math.floor(u0 * l)); x <= x1; x++)
					for (int y = Math.max(0, (int) Math.floor(v0 * h)); y <= y1; y++) {
						int p = image.getPixelRGBA(x, y);
						if (p >>> 24 != 0 && (p & 0xFFFFFF) != 0)
							return true;
					}
			}
			return false;
		}
	}
}
