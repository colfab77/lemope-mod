package net.mcreator.lemopemod.chevalier.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.JSONUtils;
import net.minecraft.resources.IResource;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

import java.nio.charset.StandardCharsets;

import java.io.InputStreamReader;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;

/**
 * Une arme ou une armure dessinee face par face (fichiers « pieces », ecrits par outils/chevaliers/fabriquer.py).
 * Contrairement aux modeles d'objets de Minecraft, les cubes peuvent tourner librement et une partie de la texture
 * brille dans le noir : la moitie basse de l'image contient la lueur.
 */
@OnlyIn(Dist.CLIENT)
public final class Pieces {
	private static final Map<String, Pieces> CACHE = new HashMap<>();
	private static final int PLEIN_JOUR = 15728880, PAR_FACE = 24;

	public final ResourceLocation texture;
	private final Map<String, Os> os = new HashMap<>();

	static class Os {
		final String nom;
		float[] faces = new float[0];
		float px, py, pz, rx, ry, rz;
		final List<Os> enfants = new ArrayList<>();

		Os(String nom) {
			this.nom = nom;
		}
	}

	/** Un petit mouvement en plus (cape, pan de tissu), en radians autour de X. */
	public interface Souple {
		float angle(String os);
	}

	private Pieces(ResourceLocation texture) {
		this.texture = texture;
	}

	public static Pieces get(String nom) {
		return CACHE.computeIfAbsent(nom, Pieces::lire);
	}

	private static Pieces lire(String nom) {
		Pieces p = new Pieces(new ResourceLocation("lemopemodv2", "textures/pieces/" + nom + ".png"));
		try (IResource r = Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation("lemopemodv2", "pieces/" + nom + ".json"));
				InputStreamReader in = new InputStreamReader(r.getInputStream(), StandardCharsets.UTF_8)) {
			JsonObject tous = JSONUtils.fromJson(in).getAsJsonObject("os");
			for (Map.Entry<String, JsonElement> e : tous.entrySet())
				p.os.put(e.getKey(), new Os(e.getKey()));
			for (Map.Entry<String, JsonElement> e : tous.entrySet()) {
				JsonObject o = e.getValue().getAsJsonObject();
				Os os = p.os.get(e.getKey());
				JsonArray quads = o.getAsJsonArray("quads");
				os.faces = new float[quads.size() * PAR_FACE];
				int k = 0;
				for (JsonElement q : quads)
					for (JsonElement v : q.getAsJsonArray())
						os.faces[k++] = v.getAsFloat();
				if (o.has("parent")) {
					JsonArray pv = o.getAsJsonArray("pivot"), ro = o.getAsJsonArray("rotation");
					os.px = pv.get(0).getAsFloat();
					os.py = pv.get(1).getAsFloat();
					os.pz = pv.get(2).getAsFloat();
					os.rx = ro.get(0).getAsFloat();
					os.ry = ro.get(1).getAsFloat();
					os.rz = ro.get(2).getAsFloat();
					p.os.get(o.get("parent").getAsString()).enfants.add(os);
				}
			}
		} catch (Exception ex) {
			Lemopemodv2Mod.LOGGER.error("Piece illisible : " + nom, ex);
		}
		return p;
	}

	/** Dessine un os et ses enfants. L'echelle de la pile doit etre en pixels (1/16 de bloc). */
	public void dessiner(String nom, MatrixStack pile, IVertexBuilder b, int lumiere, int voile, float r, float v, float bl, float a, Souple souple) {
		Os o = this.os.get(nom);
		if (o != null)
			dessiner(o, pile, b, lumiere, voile, r, v, bl, a, souple);
	}

	private static void dessiner(Os o, MatrixStack pile, IVertexBuilder b, int lumiere, int voile, float r, float v, float bl, float a, Souple souple) {
		Matrix4f m = pile.getLast().getMatrix();
		Matrix3f n = pile.getLast().getNormal();
		float[] f = o.faces;
		for (int i = 0; i < f.length; i += PAR_FACE) {
			face(f, i, 0F, 0F, m, n, b, lumiere, voile, r, v, bl, a);
			if (f[i] > 0)
				face(f, i, 0.04F, 0.5F, m, n, b, PLEIN_JOUR, voile, r, v, bl, a);
		}
		for (Os e : o.enfants) {
			pile.push();
			pile.translate(e.px, e.py, e.pz);
			pile.rotate(Vector3f.ZP.rotationDegrees(e.rz));
			pile.rotate(Vector3f.YP.rotationDegrees(e.ry));
			pile.rotate(Vector3f.XP.rotationDegrees(e.rx));
			if (souple != null)
				pile.rotate(Vector3f.XP.rotation(souple.angle(e.nom)));
			dessiner(e, pile, b, lumiere, voile, r, v, bl, a, souple);
			pile.pop();
		}
	}

	private static void face(float[] f, int i, float ecart, float bas, Matrix4f m, Matrix3f n, IVertexBuilder b, int lumiere, int voile, float r, float v,
			float bl, float a) {
		float nx = f[i + 1], ny = f[i + 2], nz = f[i + 3];
		for (int s = 0; s < 4; s++) {
			int k = i + 4 + s * 5;
			b.pos(m, f[k] + nx * ecart, f[k + 1] + ny * ecart, f[k + 2] + nz * ecart).color(r, v, bl, a).tex(f[k + 3], f[k + 4] + bas).overlay(voile)
					.lightmap(lumiere).normal(n, nx, ny, nz).endVertex();
		}
	}
}
