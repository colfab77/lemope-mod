package net.mcreator.lemopemod.chevalier.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Dessine les armes et l'ecu de l'Ordre dans la main, au sol, dans l'inventaire. Les poses sont dans models/item. */
@OnlyIn(Dist.CLIENT)
public class RenduPiece extends ItemStackTileEntityRenderer {
	/** L'arc du Geant : 0 au repos, puis de 1 a 5 selon la tension de la corde. */
	private static int tension(ItemStack arc) {
		if (Minecraft.getInstance().world != null)
			for (PlayerEntity j : Minecraft.getInstance().world.getPlayers())
				if (j.isHandActive() && j.getActiveItemStack() == arc)
					return Math.max(1, Math.min(5, Math.round(j.getItemInUseMaxCount() / 4F)));
		return 0;
	}

	@Override
	public void func_239207_a_(ItemStack objet, ItemCameraTransforms.TransformType vue, MatrixStack pile, IRenderTypeBuffer buffer, int lumiere,
			int voile) {
		ResourceLocation id = objet.getItem().getRegistryName();
		if (id == null)
			return;
		int tension = "arc_os".equals(id.getPath()) ? tension(objet) : 0;
		Pieces p = Pieces.get(tension > 0 ? id.getPath() + "_" + tension : id.getPath());
		pile.push();
		pile.translate(0.5, 0.5, 0.5);
		pile.scale(1 / 16F, 1 / 16F, 1 / 16F);
		p.dessiner("ecu_serment".equals(id.getPath()) ? "ecu" : "arme", pile,
				ItemRenderer.getBuffer(buffer, RenderType.getEntityCutoutNoCull(p.texture), true, objet.hasEffect()), lumiere, voile, 1F, 1F, 1F, 1F, null);
		pile.pop();
	}
}
