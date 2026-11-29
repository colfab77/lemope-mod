package net.mcreator.lemopemod;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.gui.toasts.SystemToast;
import net.minecraft.client.Minecraft;

/** Cote client : affiche la notification de boss en haut a droite, comme un succes. */
@OnlyIn(Dist.CLIENT)
public class LemopeToastClient {
	public static void montrer(String titre, String texte) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.getToastGui() == null)
			return;
		SystemToast.addOrUpdate(mc.getToastGui(), SystemToast.Type.NARRATOR_TOGGLE, new StringTextComponent(titre), new StringTextComponent(texte));
	}
}
