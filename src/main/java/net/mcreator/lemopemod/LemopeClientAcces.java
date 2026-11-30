package net.mcreator.lemopemod;

import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

/** Acces au joueur local, dans une classe a part : elle n'est chargee que cote client (jamais sur un serveur dedie). */
public class LemopeClientAcces {
	public static Entity joueur() {
		return Minecraft.getInstance().player;
	}
}
