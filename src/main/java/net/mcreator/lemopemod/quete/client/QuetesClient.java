package net.mcreator.lemopemod.quete.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.quete.QuetesReseau;

import java.util.HashSet;
import java.util.Set;

/** Cote joueur : touche du journal (J), etat recu du serveur, ouverture des fenetres. */
@OnlyIn(Dist.CLIENT)
public final class QuetesClient {
	public static KeyBinding toucheJournal;
	/** Dernier etat du journal envoye par le serveur. */
	public static CompoundNBT etat = new CompoundNBT();

	private QuetesClient() {
	}

	public static void init() {
		toucheJournal = new KeyBinding("key.lemopemodv2.journal_quetes", GLFW.GLFW_KEY_J, "key.categories.misc");
		ClientRegistry.registerKeyBinding(toucheJournal);
		MinecraftForge.EVENT_BUS.register(QuetesClient.class);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || toucheJournal == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		while (toucheJournal.isPressed()) {
			if (mc.currentScreen == null && mc.player != null) {
				QuetesReseau.action("", QuetesReseau.ACTUALISER, -1);
				mc.displayGuiScreen(new JournalScreen());
			}
		}
	}

	public static void recevoir(int type, CompoundNBT data) {
		Minecraft mc = Minecraft.getInstance();
		if (type == QuetesReseau.ETAT) {
			etat = data;
			Set<String> p = new HashSet<>();
			ListNBT l = data.getList("pnjs", 8);
			for (int i = 0; i < l.size(); i++)
				p.add(l.getString(i));
			QuetesReseau.pnjsClient = p;
			if (mc.currentScreen instanceof JournalScreen)
				((JournalScreen) mc.currentScreen).actualiser();
		} else if (type == QuetesReseau.DIALOGUE) {
			mc.displayGuiScreen(new DialogueScreen(data));
		}
	}

	public static Theme theme(String faction) {
		if (faction == null)
			return Theme.TORTUES;
		switch (faction) {
			case "necromancie" :
			case "empereur" :
				return Theme.NECROMANCIE;
			case "alchimie" :
				return Theme.ALCHIMIE;
			case "vide" :
				return Theme.VIDE;
			default :
				return Theme.TORTUES;
		}
	}

	/** Nom a afficher pour le PNJ d'une quete. */
	public static String nomPnj(CompoundNBT q) {
		String nom = q.getString("nom");
		if (!nom.isEmpty())
			return nom;
		ResourceLocation r = ResourceLocation.tryCreate(q.getString("pnjId"));
		if (r == null)
			return "";
		return new TranslationTextComponent("entity." + r.getNamespace() + "." + r.getPath()).getString().trim();
	}
}
