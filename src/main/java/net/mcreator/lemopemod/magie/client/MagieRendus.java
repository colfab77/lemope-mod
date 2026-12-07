package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderState;

import org.lwjgl.opengl.GL11;

import java.util.Map;
import java.util.HashMap;

/**
 * Les façons de dessiner les sorts. Aucune n'écrit dans la profondeur : un voile transparent ne cache jamais
 * les créatures, l'eau ou les blocs qui sont derrière lui (c'était la cause des mobs et de l'eau invisibles).
 */
@OnlyIn(Dist.CLIENT)
public final class MagieRendus extends RenderType {
	private MagieRendus(String n, net.minecraft.client.renderer.vertex.VertexFormat f, int m, int t, boolean d, boolean s, Runnable a, Runnable b) {
		super(n, f, m, t, d, s, a, b);
	}

	private static final Map<ResourceLocation, RenderType> VOILES = new HashMap<>();
	private static final Map<ResourceLocation, RenderType> LUEURS = new HashMap<>();

	/** Transparent normal (eau, ombre, fumée), visible des deux côtés. */
	public static RenderType voile(ResourceLocation tex) {
		return VOILES.computeIfAbsent(tex, t -> makeType("lemope_magie_voile", DefaultVertexFormats.ENTITY, GL11.GL_QUADS, 256, true, true,
				RenderType.State.getBuilder().texture(new RenderState.TextureState(t, false, false)).transparency(TRANSLUCENT_TRANSPARENCY)
						.diffuseLighting(DIFFUSE_LIGHTING_DISABLED).alpha(DEFAULT_ALPHA).cull(CULL_DISABLED).lightmap(LIGHTMAP_ENABLED)
						.overlay(OVERLAY_ENABLED).writeMask(COLOR_WRITE).build(false)));
	}

	/** Lumineux (additif) : feu, foudre, lumière, runes. Visible des deux côtés, sans brouillard noir. */
	public static RenderType lueur(ResourceLocation tex) {
		return LUEURS.computeIfAbsent(tex, t -> makeType("lemope_magie_lueur", DefaultVertexFormats.ENTITY, GL11.GL_QUADS, 256, false, true,
				RenderType.State.getBuilder().texture(new RenderState.TextureState(t, false, false)).transparency(LIGHTNING_TRANSPARENCY)
						.cull(CULL_DISABLED).lightmap(LIGHTMAP_ENABLED).overlay(OVERLAY_ENABLED).writeMask(COLOR_WRITE).build(false)));
	}
}
