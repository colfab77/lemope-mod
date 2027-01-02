package net.mcreator.lemopemod.village.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.ui.client.Decor.Icone;
import net.mcreator.lemopemod.ui.client.Decor;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Dans la rue : cinq petites icones en haut de l'ecran, une alerte au plus, et la touche qui ouvre le menu du royaume. */
@OnlyIn(Dist.CLIENT)
public final class RoyaumeHud {
	public static KeyBinding touche;
	/** La cite du joueur, envoyee toutes les trois secondes avec la mini-carte (vide : il est ailleurs). */
	private static CompoundNBT cite = new CompoundNBT();
	/** Une fenetre ouverte depuis le menu : on y revient en la fermant. */
	private static int retour;
	private static boolean ouverte;

	private RoyaumeHud() {
	}

	public static void recevoir(CompoundNBT t) {
		cite = t;
	}

	static void revenir() {
		retour = 60;
		ouverte = false;
	}

	private static boolean dedans(Minecraft mc) {
		if (mc.player == null || mc.world == null || !cite.contains("pos") || !cite.getString("dim").equals(mc.world.getDimensionKey().getLocation().toString()))
			return false;
		BlockPos p = BlockPos.fromLong(cite.getLong("pos"));
		int r = cite.getInt("rayon");
		return Math.abs(mc.player.getPosX() - p.getX()) <= r && Math.abs(mc.player.getPosZ() - p.getZ()) <= r;
	}

	private static void dessiner(MatrixStack ms, FontRenderer f) {
		ListNBT l = cite.getList("habitants", 10);
		int gens = l.size(), lits = cite.getInt("lits"), oisifs = 0, civils = 0, repas = 0;
		for (int i = 0; i < gens; i++) {
			boolean a = l.getCompound(i).getBoolean("aventure");
			civils += a ? 0 : 1;
			oisifs += !a && l.getCompound(i).getInt("poste") == 0 ? 1 : 0;
		}
		for (int n : cite.getCompound("eco").getIntArray("table"))
			repas += n;
		CompoundNBT raids = cite.getCompound("raids");
		int jours = civils == 0 ? 0 : repas / civils, bonheur = cite.getCompound("eco").getInt("bonheur"), def = raids.getInt("defenseurs"), besoin = Math.max(1, (raids.getInt("force") + 3) / 4);
		Icone[] ic = {Icone.MAIN, Icone.HACHE, Icone.BLE, Icone.COEUR, Icone.BOUCLIER};
		String[] v = {gens + "/" + lits, oisifs == 0 ? "ok" : oisifs + " libre" + (oisifs > 1 ? "s" : ""), jours > 9 ? "9+ j" : jours + " j", bonheur + "%", def + "/" + besoin};
		int[] c = {gens > lits ? RoyaumeScreen.ORANGE : RoyaumeScreen.VERT, oisifs > 0 ? RoyaumeScreen.ORANGE : RoyaumeScreen.VERT, civils > 0 && jours < 1 ? RoyaumeScreen.ROUGE : civils > 0 && jours < 4 ? RoyaumeScreen.ORANGE : RoyaumeScreen.VERT,
				bonheur >= 60 || gens == 0 ? RoyaumeScreen.VERT : bonheur >= 35 ? RoyaumeScreen.ORANGE : RoyaumeScreen.ROUGE, def >= besoin ? RoyaumeScreen.VERT : def * 2 < besoin ? RoyaumeScreen.ROUGE : RoyaumeScreen.ORANGE};
		int w = 4;
		for (String s : v)
			w += 11 + f.getStringWidth(s) * 3 / 4 + 5;
		LemopeUI.rect(ms, 0, 0, w, 13, 0xB00C1424);
		LemopeUI.outline(ms, 0, 0, w, 13, 0x90D9A93A);
		int x = 4;
		for (int i = 0; i < v.length; i++) {
			Decor.icone(ms, ic[i], x, 2, 9, c[i]);
			LemopeUI.small(ms, f, v[i], x + 11, 4, 0xFFFFFFFF);
			x += 11 + f.getStringWidth(v[i]) * 3 / 4 + 5;
		}
		// une seule alerte a la fois
		boolean alerte = raids.getBoolean("alerte");
		String t = alerte ? raids.getString("etat") : "";
		ListNBT soucis = cite.getList("soucis", 10);
		for (int i = soucis.size() - 1; i >= 0 && !alerte; i--)
			if (!soucis.getCompound(i).getString("texte").contains("en route"))
				t = soucis.getCompound(i).getString("texte");
		if (t.isEmpty())
			return;
		String b = touche.func_238171_j_().getString().toUpperCase(java.util.Locale.ROOT) + " : ouvrir le royaume";
		LemopeUI.rect(ms, 0, 14, HudPlace.ROYAUME.w, 19, 0xB00C1424);
		LemopeUI.rect(ms, 0, 14, 2, 19, alerte ? RoyaumeScreen.ROUGE : RoyaumeScreen.ORANGE);
		LemopeUI.small(ms, f, LemopeUI.couper(f, t, (HudPlace.ROYAUME.w - 8) * 4 / 3), 5, 17, 0xFFFFFFFF);
		LemopeUI.small(ms, f, b, 5, 25, Theme.GUILDE.muted);
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent e) {
			touche = new KeyBinding("key.lemopemodv2.royaume", GLFW.GLFW_KEY_B, "key.categories.lemope");
			ClientRegistry.registerKeyBinding(touche);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static final class Evenements {
		@SubscribeEvent
		public static void tic(TickEvent.ClientTickEvent e) {
			Minecraft mc = Minecraft.getInstance();
			if (e.phase != TickEvent.Phase.END || touche == null)
				return;
			if (mc.world == null) {
				cite = new CompoundNBT();
				retour = 0;
				return;
			}
			while (touche.isPressed())
				if (mc.currentScreen == null)
					RoyaumeScreen.demander();
			if (retour == 0)
				return;
			Screen s = mc.currentScreen;
			if (s != null && !(s instanceof RoyaumeScreen))
				ouverte = true;
			else if (s == null && ouverte) {
				retour = 0;
				RoyaumeScreen.demander();
			} else if (!ouverte)
				retour--; // la fenetre ne s'est jamais ouverte
		}

		@SubscribeEvent
		public static void hud(RenderGameOverlayEvent.Post e) {
			Minecraft mc = Minecraft.getInstance();
			if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || touche == null || mc.gameSettings.showDebugInfo || mc.gameSettings.hideGUI || mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen) || !dedans(mc))
				return;
			MatrixStack ms = e.getMatrixStack();
			if (!HudPlace.debut(ms, HudPlace.ROYAUME, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
				return;
			dessiner(ms, mc.fontRenderer);
			HudPlace.fin(ms);
		}
	}
}
