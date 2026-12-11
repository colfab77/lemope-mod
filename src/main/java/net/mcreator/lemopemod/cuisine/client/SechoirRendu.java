package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.cuisine.Presentoir;
import net.minecraft.tileentity.TileEntity;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Affiche les 4 objets couches sur le sechoir ou l'etagere d'affinage. */
@OnlyIn(Dist.CLIENT)
public class SechoirRendu<T extends TileEntity & Presentoir> extends TileEntityRenderer<T> {
	public SechoirRendu(TileEntityRendererDispatcher d) {
		super(d);
	}

	@Override
	public void render(T te, float partialTicks, MatrixStack ms, IRenderTypeBuffer buf, int lumiere, int overlay) {
		ItemRenderer ir = Minecraft.getInstance().getItemRenderer();
		for (int i = 0; i < 4; i++) {
			ItemStack s = te.objets().getStackInSlot(i);
			if (s.isEmpty())
				continue;
			ms.push();
			ms.translate(0.28 + (i % 2) * 0.44, te.hauteur(), 0.28 + (i / 2) * 0.44);
			ms.rotate(Vector3f.YP.rotationDegrees(i * 37));
			ms.rotate(Vector3f.XP.rotationDegrees(90));
			ms.scale(0.38f, 0.38f, 0.38f);
			ir.renderItem(s, ItemCameraTransforms.TransformType.FIXED, lumiere, overlay, ms, buf);
			ms.pop();
		}
	}
}
