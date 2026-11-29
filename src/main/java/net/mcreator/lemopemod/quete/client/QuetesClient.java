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
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraftforge.client.event.RenderLivingEvent;

import com.mojang.blaze3d.matrix.MatrixStack;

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
			offres = lireSet(data.getList("offres", 8));
			rendus = lireSet(data.getList("rendus", 8));
			if (mc.currentScreen instanceof JournalScreen)
				((JournalScreen) mc.currentScreen).actualiser();
		} else if (type == QuetesReseau.DIALOGUE) {
			mc.displayGuiScreen(new DialogueScreen(data));
		}
	}

	private static Set<String> lireSet(ListNBT l) {
		Set<String> s = new HashSet<>();
		for (int i = 0; i < l.size(); i++)
			s.add(l.getString(i));
		return s;
	}

	public static volatile Set<String> offres = new HashSet<>(), rendus = new HashSet<>();

	/** La marque doree qui flotte au-dessus des PNJ : "!" quete a prendre, "?" quete a rendre. */
	@SubscribeEvent
	public static void onRenderMob(RenderLivingEvent.Post<?, ?> e) {
		LivingEntity mob = e.getEntity();
		ResourceLocation r = mob.getType().getRegistryName();
		if (r == null)
			return;
		String id = r.toString();
		boolean rendu = rendus.contains(id);
		if (!rendu && !offres.contains(id))
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.getDistanceSq(mob) > 48 * 48)
			return;
		String txt = rendu ? "?" : "!";
		float t = (mob.ticksExisted + e.getPartialRenderTick()) / 10f;
		MatrixStack ms = e.getMatrixStack();
		ms.push();
		ms.translate(0, mob.getHeight() + 0.55 + Math.sin(t) * 0.08, 0);
		ms.rotate(mc.getRenderManager().getCameraOrientation());
		ms.scale(-0.06f, -0.06f, 0.06f);
		Matrix4f m = ms.getLast().getMatrix();
		FontRenderer font = mc.fontRenderer;
		float x = -font.getStringWidth(txt) / 2f;
		int couleur = rendu ? 0xFFFFE08A : 0xFFFFC21A;
		// contour sombre puis le signe, visible a travers rien (comme un nom)
		font.renderString(txt, x + 1, 1, 0xFF3A2400, false, m, e.getBuffers(), false, 0, 0xF000F0);
		font.renderString(txt, x, 0, couleur, false, m, e.getBuffers(), false, 0, 0xF000F0);
		ms.pop();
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
