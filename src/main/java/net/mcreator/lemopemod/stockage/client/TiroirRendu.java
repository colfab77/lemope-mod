package net.mcreator.lemopemod.stockage.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.stockage.TiroirTE;
import net.mcreator.lemopemod.stockage.TiroirBlock;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Face avant des tiroirs : l'objet de chaque case et son nombre. */
@OnlyIn(Dist.CLIENT)
public class TiroirRendu extends TileEntityRenderer<TiroirTE> {
	public TiroirRendu(TileEntityRendererDispatcher d) {
		super(d);
	}

	private static double[] place(int cases, int c) {
		if (cases == 1)
			return new double[]{0, 0.05};
		if (cases == 2)
			return new double[]{0, c == 0 ? 0.27 : -0.22};
		return new double[]{c % 2 == 0 ? -0.25 : 0.25, c < 2 ? 0.27 : -0.22};
	}

	private static String nombre(int n) {
		if (n >= 10000)
			return (n / 1000) + "k";
		return String.valueOf(n);
	}

	@Override
	public void render(TiroirTE te, float partialTicks, MatrixStack ms, IRenderTypeBuffer buf, int lumiere, int overlay) {
		if (te.getWorld() == null)
			return;
		BlockState st = te.getBlockState();
		if (!(st.getBlock() instanceof TiroirBlock))
			return;
		Direction f = st.get(TiroirBlock.FACING);
		int lum = WorldRenderer.getCombinedLight(te.getWorld(), te.getPos().offset(f));
		float angle = f == Direction.SOUTH ? 0 : f == Direction.NORTH ? 180 : f == Direction.EAST ? 90 : -90;
		FontRenderer font = Minecraft.getInstance().fontRenderer;
		float taille = te.cases == 1 ? 0.5f : 0.3f;
		ms.push();
		ms.translate(0.5, 0.5, 0.5);
		ms.rotate(Vector3f.YP.rotationDegrees(angle));
		for (int c = 0; c < te.cases; c++) {
			ItemStack s = te.type[c];
			if (s.isEmpty())
				continue;
			double[] p = place(te.cases, c);
			ms.push();
			ms.translate(p[0], p[1], 0.505);
			ms.scale(taille, taille, 0.02f);
			Minecraft.getInstance().getItemRenderer().renderItem(s, ItemCameraTransforms.TransformType.GUI, lum, overlay, ms, buf);
			ms.pop();
			String t = nombre(te.nombre[c]);
			ms.push();
			ms.translate(p[0], p[1] - taille * 0.62, 0.507);
			float e = te.cases == 1 ? 0.012f : 0.008f;
			ms.scale(e, -e, e);
			font.drawString(ms, t, -font.getStringWidth(t) / 2f, 0, te.nombre[c] > 0 ? 0xFFFFFFFF : 0xFF888888);
			ms.pop();
		}
		ms.pop();
	}
}
