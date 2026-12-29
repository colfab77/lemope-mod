package net.mcreator.lemopemod.batisseur.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.client.model.data.EmptyModelData;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.EmptyBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.inventory.container.PlayerContainer;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockRenderType;

import net.mcreator.lemopemod.batisseur.Plan;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le batiment copie, montre la ou il sera colle. Il est prepare une seule fois dans la carte graphique, puis redessine tel quel. */
@OnlyIn(Dist.CLIENT)
public final class Fantome {
	/** Au-dela, on ne montre que la boite. */
	private static final int MAX = 40000;
	public static Plan plan;
	private static VertexBuffer dessin;

	private Fantome() {
	}

	public static void recevoir(Plan p) {
		oublier();
		plan = p;
		BufferBuilder b = new BufferBuilder(1 << 18);
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.ENTITY);
		MatrixStack ms = new MatrixStack();
		int n = 0;
		for (int y = 0; y < p.sy; y++)
			for (int z = 0; z < p.sz; z++)
				for (int x = 0; x < p.sx; x++) {
					BlockState s = p.bloc(x, y, z);
					if (s.getRenderType() != BlockRenderType.MODEL || cache(p, x, y, z))
						continue;
					if (++n > MAX) {
						b.finishDrawing();
						return;
					}
					ms.push();
					ms.translate(x, y, z);
					Minecraft.getInstance().getBlockRendererDispatcher().renderBlock(s, ms, t -> b, 0xF000F0, OverlayTexture.NO_OVERLAY, EmptyModelData.INSTANCE);
					ms.pop();
				}
		b.finishDrawing();
		if (n == 0)
			return;
		dessin = new VertexBuffer(DefaultVertexFormats.ENTITY);
		dessin.upload(b);
	}

	/** Un bloc entoure de blocs pleins ne se voit pas. */
	private static boolean cache(Plan p, int x, int y, int z) {
		return plein(p.bloc(x + 1, y, z)) && plein(p.bloc(x - 1, y, z)) && plein(p.bloc(x, y + 1, z)) && plein(p.bloc(x, y - 1, z))
				&& plein(p.bloc(x, y, z + 1)) && plein(p.bloc(x, y, z - 1));
	}

	private static boolean plein(BlockState s) {
		return s.isOpaqueCube(EmptyBlockReader.INSTANCE, BlockPos.ZERO);
	}

	static void dessiner(MatrixStack ms) {
		if (dessin == null)
			return;
		RenderType t = RenderType.getEntityCutoutNoCull(PlayerContainer.LOCATION_BLOCKS_TEXTURE);
		t.setupRenderState();
		dessin.bindBuffer();
		DefaultVertexFormats.ENTITY.setupBufferState(0L);
		dessin.draw(ms.getLast().getMatrix(), GL11.GL_QUADS);
		VertexBuffer.unbindBuffer();
		DefaultVertexFormats.ENTITY.clearBufferState();
		t.clearRenderState();
	}

	static void oublier() {
		if (dessin != null)
			dessin.close();
		dessin = null;
		plan = null;
	}
}
