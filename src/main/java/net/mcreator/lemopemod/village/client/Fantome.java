package net.mcreator.lemopemod.village.client;

import net.minecraftforge.client.model.data.EmptyModelData;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.lighting.WorldLightManager;
import net.minecraft.world.LightType;
import net.minecraft.world.IBlockDisplayReader;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.FluidState;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockRenderType;

import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Chantier;

import org.lwjgl.opengl.GL11;

import java.util.Random;
import java.util.Map;
import java.util.HashMap;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le batiment transparent qui suit la souris. Calcule une fois, puis garde dans la carte graphique. */
@OnlyIn(Dist.CLIENT)
final class Fantome {
	private VertexBuffer tampon;
	private String cle = "";

	/** Le batiment en petit, dans une carte de l'interface. */
	void vignette(MatrixStack ms, Chantier c, int x, int y, int taille) {
		Modele m = c.modele();
		if (m == null)
			return;
		preparer(c, true);
		float k = taille / (float) Math.max(Math.hypot(c.largeur(), c.profondeur()), m.sy + Math.min(c.largeur(), c.profondeur()) * 0.6);
		ms.push();
		ms.translate(x + taille / 2F, y + taille / 2F, 150 - 2000); // le trace direct oublie le recul de 2000 de l'interface
		ms.scale(k, -k, k);
		ms.rotate(net.minecraft.util.math.vector.Vector3f.XP.rotationDegrees(30));
		ms.rotate(net.minecraft.util.math.vector.Vector3f.YP.rotationDegrees(215));
		ms.translate(-c.largeur() / 2F, m.sol - m.sy / 2F, -c.profondeur() / 2F);
		RenderSystem.enableDepthTest();
		tracer(ms);
		ms.pop();
	}

	void dessiner(MatrixStack ms, Vector3d cam, Chantier c, boolean bon) {
		preparer(c, bon);
		ms.push();
		ms.translate(c.coin.getX() - cam.x, c.coin.getY() - cam.y + 0.02, c.coin.getZ() - cam.z);
		tracer(ms);
		ms.pop();
	}

	private void preparer(Chantier c, boolean bon) {
		String k = c.bat.id + c.niveau + "/" + c.plan + c.tour + c.murs + c.toits + bon;
		if (!k.equals(cle) || tampon == null) {
			construire(c, bon);
			cle = k;
		}
	}

	private void tracer(MatrixStack ms) {
		if (tampon == null)
			return;
		RenderType t = RenderType.getTranslucent();
		t.setupRenderState();
		RenderSystem.enableAlphaTest();
		RenderSystem.defaultAlphaFunc();
		tampon.bindBuffer();
		DefaultVertexFormats.BLOCK.setupBufferState(0L);
		// d'abord la profondeur seule, puis les couleurs : on ne voit que l'exterieur, sans melange des faces cachees
		RenderSystem.colorMask(false, false, false, false);
		RenderSystem.depthMask(true);
		tampon.draw(ms.getLast().getMatrix(), GL11.GL_QUADS);
		RenderSystem.colorMask(true, true, true, true);
		tampon.draw(ms.getLast().getMatrix(), GL11.GL_QUADS);
		VertexBuffer.unbindBuffer();
		DefaultVertexFormats.BLOCK.clearBufferState();
		t.clearRenderState();
	}

	void vider() {
		if (tampon != null)
			tampon.close();
		tampon = null;
		cle = "";
	}

	private void construire(Chantier c, boolean bon) {
		vider();
		Modele m = c.modele();
		if (m == null)
			return;
		// le plan, pose a l'origine
		Chantier ici = new Chantier(c.bat, BlockPos.ZERO, c.tour);
		ici.perso = c.perso;
		ici.niveau = c.niveau;
		ici.ptx = c.ptx;
		ici.ptz = c.ptz;
		ici.murs = c.murs;
		ici.toits = c.toits;
		Map<BlockPos, BlockState> blocs = new HashMap<>();
		for (Modele.Bloc b : m.blocs)
			if (b.etat.getMaterial() != net.minecraft.block.material.Material.AIR)
				blocs.put(ici.monde(m, b.p), ici.etat(b.etat));
		Maquette monde = new Maquette(blocs);
		BufferBuilder bb = new BufferBuilder(1 << 20);
		bb.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
		IVertexBuilder teinte = new Teinte(bb, bon ? 215 : 190, bon);
		BlockRendererDispatcher rendu = Minecraft.getInstance().getBlockRendererDispatcher();
		MatrixStack ms = new MatrixStack();
		Random r = new Random();
		for (Map.Entry<BlockPos, BlockState> e : blocs.entrySet()) {
			BlockPos p = e.getKey();
			if (p.getY() < 0 && !c.bat.pilotis() || e.getValue().getRenderType() != BlockRenderType.MODEL)
				continue;
			ms.push();
			ms.translate(p.getX(), p.getY(), p.getZ());
			rendu.renderModel(e.getValue(), p, monde, ms, teinte, true, r, EmptyModelData.INSTANCE);
			ms.pop();
		}
		bb.finishDrawing();
		tampon = new VertexBuffer(DefaultVertexFormats.BLOCK);
		tampon.upload(bb);
	}

	/** Rend les sommets transparents, et rouges quand la place est refusee. */
	private static final class Teinte implements IVertexBuilder {
		private final IVertexBuilder v;
		private final int alpha;
		private final boolean bon;

		Teinte(IVertexBuilder v, int alpha, boolean bon) {
			this.v = v;
			this.alpha = alpha;
			this.bon = bon;
		}

		@Override
		public IVertexBuilder pos(double x, double y, double z) {
			v.pos(x, y, z);
			return this;
		}

		@Override
		public IVertexBuilder color(int r, int g, int b, int a) {
			if (bon)
				v.color(r, g, b, alpha);
			else
				v.color(Math.min(255, r + 60), g / 3, b / 3, alpha);
			return this;
		}

		@Override
		public IVertexBuilder tex(float u, float w) {
			v.tex(u, w);
			return this;
		}

		@Override
		public IVertexBuilder overlay(int u, int w) {
			return this; // ce format n'a pas de surcouche
		}

		@Override
		public IVertexBuilder lightmap(int u, int w) {
			v.lightmap(u, w);
			return this;
		}

		@Override
		public IVertexBuilder normal(float x, float y, float z) {
			v.normal(x, y, z);
			return this;
		}

		@Override
		public void endVertex() {
			v.endVertex();
		}
	}

	/** Un petit monde qui ne contient que le batiment, en pleine lumiere. */
	private static final class Maquette implements IBlockDisplayReader {
		private final Map<BlockPos, BlockState> blocs;

		Maquette(Map<BlockPos, BlockState> blocs) {
			this.blocs = blocs;
		}

		@Override
		public BlockState getBlockState(BlockPos p) {
			return blocs.getOrDefault(p, Blocks.AIR.getDefaultState());
		}

		@Override
		public FluidState getFluidState(BlockPos p) {
			return Fluids.EMPTY.getDefaultState();
		}

		@Override
		public TileEntity getTileEntity(BlockPos p) {
			return null;
		}

		@Override
		public float func_230487_a_(Direction d, boolean ombre) {
			return Minecraft.getInstance().world.func_230487_a_(d, ombre);
		}

		@Override
		public WorldLightManager getLightManager() {
			return Minecraft.getInstance().world.getLightManager();
		}

		@Override
		public int getLightFor(LightType t, BlockPos p) {
			return 15;
		}

		@Override
		public int getBlockColor(BlockPos p, ColorResolver c) {
			return 0x7FA05A;
		}
	}
}
