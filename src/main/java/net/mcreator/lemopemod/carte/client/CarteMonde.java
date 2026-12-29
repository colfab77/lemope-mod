package net.mcreator.lemopemod.carte.client;

import net.minecraftforge.client.model.data.EmptyModelData;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.Minecraft;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.IdentityHashMap;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;

/**
 * Le terrain vu d'en haut, en couleurs : la vraie couleur moyenne de chaque bloc, avec l'ombre du relief.
 * Garde en memoire, pour la partie en cours, les morceaux de monde deja vus (rien n'est ecrit sur le disque).
 */
@OnlyIn(Dist.CLIENT)
final class CarteMonde {
	/** Environ 6 000 morceaux de monde : un carre de 1 200 blocs de cote, pour 6 Mo. */
	private static final int MAX = 6000;
	/** Couleurs ABGR de chaque colonne (x + z * 16). */
	private static final Long2ObjectLinkedOpenHashMap<int[]> MORCEAUX = new Long2ObjectLinkedOpenHashMap<>();
	/** { couleur ABGR du dessus, 1 si le biome la teinte }. */
	private static final Map<BlockState, int[]> COULEURS = new IdentityHashMap<>();
	private static ClientWorld monde;
	private static int tour;
	/** Change a chaque morceau redessine : les images savent qu'elles doivent se refaire. */
	static int version;

	private CarteMonde() {
	}

	/** A chaque tic : quelques morceaux autour du joueur, les plus proches plus souvent. */
	static void avancer(ClientWorld w, int cx, int cz) {
		if (w != monde) {
			monde = w;
			MORCEAUX.clear();
			tour = 0;
			version++;
		}
		int r = Math.min(10, Minecraft.getInstance().gameSettings.renderDistanceChunks), cote = 2 * r + 1, faits = 0;
		// un morceau du voisinage, pour voir vite ses propres constructions
		int pres = tour % 9;
		lire(w, cx + pres % 3 - 1, cz + pres / 3 - 1);
		for (int i = 0; i < 24 && faits < 2; i++) {
			tour++;
			int n = Math.floorMod(tour * 7, cote * cote); // eparpille : la carte se remplit partout a la fois
			int x = cx + n % cote - r, z = cz + n / cote - r;
			if (i >= 8 && MORCEAUX.containsKey(ChunkPos.asLong(x, z)))
				continue;
			if (lire(w, x, z))
				faits++;
		}
	}

	private static boolean lire(ClientWorld w, int cx, int cz) {
		Chunk c = w.getChunkProvider().getChunkNow(cx, cz);
		if (c == null)
			return false;
		long cle = ChunkPos.asLong(cx, cz);
		int[] t = new int[256];
		BlockPos.Mutable p = new BlockPos.Mutable();
		int[] avant = new int[16];
		Chunk nord = w.getChunkProvider().getChunkNow(cx, cz - 1);
		for (int x = 0; x < 16; x++)
			avant[x] = nord == null ? -1 : nord.getTopBlockY(Heightmap.Type.WORLD_SURFACE, x, 15);
		for (int z = 0; z < 16; z++)
			for (int x = 0; x < 16; x++) {
				int y = c.getTopBlockY(Heightmap.Type.WORLD_SURFACE, x, z), h = y;
				p.setPos((cx << 4) + x, y, (cz << 4) + z);
				BlockState s = c.getBlockState(p);
				while (y > 0 && herbe(s)) {
					p.setY(--y);
					s = c.getBlockState(p);
				}
				if (s.getMaterial() == Material.AIR) {
					avant[x] = h;
					continue; // le vide : reste transparent
				}
				float ombre = avant[x] < 0 || avant[x] == h ? 0.9F : avant[x] < h ? 1.06F : 0.74F;
				int coul;
				if (s.getMaterial() == Material.WATER) {
					int fond = y;
					while (fond > 0 && y - fond < 12 && c.getBlockState(p.setPos(p.getX(), fond, p.getZ())).getMaterial() == Material.WATER)
						fond--;
					ombre = 1.05F - (y - fond) * 0.045F;
					coul = 0xFFC8783C; // ABGR : bleu
				} else
					coul = couleur(w, s, p);
				t[x + z * 16] = ombrer(coul, ombre);
				avant[x] = h;
			}
		MORCEAUX.putAndMoveToLast(cle, t);
		while (MORCEAUX.size() > MAX)
			MORCEAUX.removeFirst();
		version++;
		return true;
	}

	private static boolean herbe(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.AIR || m == Material.PLANTS || m == Material.TALL_PLANTS || m == Material.FIRE || m == Material.MISCELLANEOUS || m == Material.GLASS;
	}

	private static int ombrer(int c, float k) {
		int r = Math.min(255, (int) ((c & 255) * k)), g = Math.min(255, (int) ((c >> 8 & 255) * k)), b = Math.min(255, (int) ((c >> 16 & 255) * k));
		return 0xFF000000 | b << 16 | g << 8 | r;
	}

	private static int couleur(ClientWorld w, BlockState s, BlockPos p) {
		int[] c = COULEURS.get(s);
		if (c == null)
			COULEURS.put(s, c = moyenne(s));
		if (c[1] == 0)
			return c[0];
		int t = Minecraft.getInstance().getBlockColors().getColor(s, w, p, 0);
		if (t == -1)
			return c[0];
		return 0xFF000000 | (c[0] >> 16 & 255) * (t & 255) / 255 << 16 | (c[0] >> 8 & 255) * (t >> 8 & 255) / 255 << 8 | (c[0] & 255) * (t >> 16 & 255) / 255;
	}

	/** La couleur moyenne de la face du dessus. */
	private static int[] moyenne(BlockState s) {
		int secours = 0xFF000000 | rgbVersAbgr(s.getMaterial().getColor().colorValue);
		try {
			IBakedModel m = Minecraft.getInstance().getBlockRendererDispatcher().getModelForState(s);
			TextureAtlasSprite image = m.getParticleTexture(EmptyModelData.INSTANCE);
			int teinte = 0;
			for (Direction d : new Direction[]{Direction.UP, null}) {
				List<BakedQuad> l = m.getQuads(s, d, new Random(0), EmptyModelData.INSTANCE);
				for (BakedQuad q : l)
					if (q.getFace() == Direction.UP) {
						image = q.getSprite();
						teinte = q.hasTintIndex() ? 1 : 0;
						break;
					}
				if (!l.isEmpty() && d != null)
					break;
			}
			long r = 0, g = 0, b = 0, n = 0;
			for (int x = 0; x < image.getWidth(); x++)
				for (int y = 0; y < image.getHeight(); y++) {
					int c = image.getPixelRGBA(0, x, y);
					if ((c >>> 24) < 128)
						continue;
					r += c & 255;
					g += c >> 8 & 255;
					b += c >> 16 & 255;
					n++;
				}
			return n == 0 ? new int[]{secours, 0} : new int[]{0xFF000000 | (int) (b / n) << 16 | (int) (g / n) << 8 | (int) (r / n), teinte};
		} catch (RuntimeException e) {
			return new int[]{secours, 0}; // un modele qui ne se laisse pas lire ne doit pas arreter le jeu
		}
	}

	static int rgbVersAbgr(int c) {
		return (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255;
	}

	/** Remplit l'image avec le terrain autour de ce point (un pixel par bloc) ; transparent la ou l'on n'est pas alle. */
	static void peindre(NativeImage im, int centreX, int centreZ) {
		int l = im.getWidth(), h = im.getHeight(), x0 = centreX - l / 2, z0 = centreZ - h / 2;
		for (int cz = z0 >> 4; cz <= z0 + h - 1 >> 4; cz++)
			for (int cx = x0 >> 4; cx <= x0 + l - 1 >> 4; cx++) {
				int[] t = MORCEAUX.get(ChunkPos.asLong(cx, cz));
				for (int z = Math.max(z0, cz << 4); z < Math.min(z0 + h, (cz << 4) + 16); z++)
					for (int x = Math.max(x0, cx << 4); x < Math.min(x0 + l, (cx << 4) + 16); x++)
						im.setPixelRGBA(x - x0, z - z0, t == null ? 0 : t[(x & 15) + (z & 15) * 16]);
			}
	}
}
