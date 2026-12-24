package net.mcreator.lemopemod.confort.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.confort.TombeTE;
import net.mcreator.lemopemod.confort.TombeBlock;

import com.mojang.blaze3d.matrix.MatrixStack;

/** L'inscription gravee sur la tombe : qui, ou, quel jour. */
@OnlyIn(Dist.CLIENT)
public class TombeRendu extends TileEntityRenderer<TombeTE> {
	public TombeRendu(TileEntityRendererDispatcher d) {
		super(d);
	}

	@Override
	public void render(TombeTE te, float partialTicks, MatrixStack ms, IRenderTypeBuffer buf, int lumiere, int overlay) {
		BlockState s = te.getBlockState();
		if (te.getWorld() == null || !(s.getBlock() instanceof TombeBlock))
			return;
		BlockPos p = te.getPos();
		ms.push();
		ms.translate(0.5, 0, 0.5);
		ms.rotate(Vector3f.YP.rotationDegrees(-s.get(TombeBlock.FACING).getHorizontalAngle()));
		// la face de la stele (voir le modele) : 2 pixels derriere le centre du bloc
		ms.translate(0, 0, -2 / 16.0 + 0.003);
		ligne(ms, buf, lumiere, "Ci-gît", 0.83, 0.0065f);
		ligne(ms, buf, lumiere, te.nom, 0.73, 0.0115f);
		ligne(ms, buf, lumiere, p.getX() + " / " + p.getY() + " / " + p.getZ(), 0.55, 0.0095f);
		ligne(ms, buf, lumiere, "Jour " + te.jour, 0.42, 0.0065f);
		ms.pop();
	}

	private static void ligne(MatrixStack ms, IRenderTypeBuffer buf, int lumiere, String t, double haut, float taille) {
		FontRenderer f = Minecraft.getInstance().fontRenderer;
		int l = Math.max(1, f.getStringWidth(t));
		float e = Math.min(taille, 0.66f / l);
		ms.push();
		ms.translate(0, haut, 0);
		ms.scale(e, -e, e);
		f.renderString(t, -l / 2f, 0, 0xFF26262C, false, ms.getLast().getMatrix(), buf, false, 0, lumiere);
		ms.pop();
	}
}
