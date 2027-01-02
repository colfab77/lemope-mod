package net.mcreator.lemopemod.ui.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.potion.EffectInstance;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.Minecraft;

import java.util.Properties;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Reader;
import java.io.Writer;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La place de chaque HUD du mod à l'écran, que le joueur peut changer dans l'écran « Disposition du HUD »
 * (touche H par défaut, ou le bouton « HUD Lemope » du menu pause).
 *
 * Pour un nouveau HUD : déclarer ici un {@link Element} (nom, taille, place par défaut), puis dans son dessin :
 *
 * <pre>
 * if (!HudPlace.debut(ms, HudPlace.MON_HUD, largeurEcran, hauteurEcran))
 * 	return;
 * ... dessiner en partant de (0, 0) ...
 * HudPlace.fin(ms);
 * </pre>
 *
 * Les places sont gardées dans config/lemopemodv2-hud.properties, en part de l'écran : elles suivent les changements
 * de taille de fenêtre.
 */
@OnlyIn(Dist.CLIENT)
public final class HudPlace {
	/** La place par défaut d'un HUD : coin haut-gauche, selon la taille de l'écran. */
	public interface Defaut {
		int[] place(int largeur, int hauteur);
	}

	public static final class Element {
		public final String id, nom;
		public final int w, h;
		final Defaut defaut;
		/** Place choisie par le joueur (part de l'espace libre, 0 à 1), ou -1 si c'est la place par défaut. */
		float fx = -1, fy = -1;
		float taille = 1;
		boolean cache;

		Element(String id, String nom, int w, int h, Defaut defaut) {
			this.id = id;
			this.nom = nom;
			this.w = w;
			this.h = h;
			this.defaut = defaut;
		}

		public boolean deplace() {
			return fx >= 0;
		}

		public int largeur() {
			return Math.round(w * taille);
		}

		public int hauteur() {
			return Math.round(h * taille);
		}

		/** Coin haut-gauche actuel, à l'écran. */
		public int[] place(int lw, int lh) {
			if (fx < 0) {
				int[] d = defaut.place(lw, lh);
				return new int[]{borne(d[0], lw - largeur()), borne(d[1], lh - hauteur())};
			}
			return new int[]{Math.round(fx * Math.max(0, lw - largeur())), Math.round(fy * Math.max(0, lh - hauteur()))};
		}

		void placer(int x, int y, int lw, int lh) {
			int lx = Math.max(1, lw - largeur()), ly = Math.max(1, lh - hauteur());
			fx = Math.max(0, Math.min(1, x / (float) lx));
			fy = Math.max(0, Math.min(1, y / (float) ly));
		}

		void reinitialiser() {
			fx = fy = -1;
			taille = 1;
			cache = false;
		}

		private static int borne(int v, int max) {
			return Math.max(0, Math.min(Math.max(0, max), v));
		}
	}

	public static final List<Element> TOUS = new ArrayList<>();

	/** Magie élémentaire : à gauche de la barre d'objets (ou au-dessus si la fenêtre est étroite). */
	public static final Element MAGIE = ajouter("magie", "Magie élémentaire", 92, 30, (lw, lh) -> {
		int x = lw / 2 - 91 - 6 - 92, y = lh - 30 - 2;
		return x < 2 ? new int[]{2, lh - 30 - 40} : new int[]{x, y};
	});
	/** Nécromancie : à droite de la barre d'objets (ou au-dessus de la faim si la fenêtre est étroite). */
	public static final Element NECRO = ajouter("necro", "Nécromancie (mana)", 78, 54, (lw, lh) -> {
		int x = lw / 2 + 98, y = lh - 54 - 2;
		return x + 78 > lw - 2 ? new int[]{lw - 78 - 2, lh - 52 - 54} : new int[]{x, y};
	});
	/** Compteur de la dague de sacrifice : sous le viseur. */
	public static final Element SACRIFICES = ajouter("sacrifices", "Sacrifices (dague)", 90, 9,
			(lw, lh) -> new int[]{lw / 2 - 45, lh / 2 + 9});
	/** Anneau de sève de l'Arc de la Sylve : à droite de la barre d'objets. */
	public static final Element SEVE = ajouter("seve", "Sève de l'arc", 11, 11, (lw, lh) -> new int[]{lw / 2 + 91 + 28, lh - 16});
	/** Boussole de quête : au-dessus de la barre d'objets. */
	public static final Element BOUSSOLE = ajouter("boussole", "Boussole de quête", 160, 13, (lw, lh) -> new int[]{lw / 2 - 80, lh - 74});

	/** Fleur qui veille du samourai des tortues : juste a droite de la barre d'objets. */
	public static final Element LOTUS = ajouter("lotus", "Lotus du samouraï", 18, 18, (lw, lh) -> new int[]{lw / 2 + 91 + 8, lh - 20});

	/** Boussole vers la tombe : juste au-dessus de celle des quetes. */
	public static final Element TOMBE = ajouter("tombe", "Boussole de la tombe", 160, 13, (lw, lh) -> new int[]{lw / 2 - 80, lh - 89});

	/** Nom du biome ou l'on entre (decouverte/) : en haut, au milieu. */
	public static final Element LIEUX = ajouter("lieux", "Nom des lieux", 260, 84, (lw, lh) -> new int[]{(lw - 260) / 2, Math.max(16, lh * 11 / 100)});

	/** Outil de construction tenu (batisseur/) : a gauche, au milieu. */
	public static final Element OUTIL = ajouter("outil", "Outil de construction", 118, 46, (lw, lh) -> new int[]{4, lh / 2 - 23});

	/** Mission du compagnon (compagnon/) : en haut a gauche. */
	public static final Element MISSION = ajouter("mission", "Mission du compagnon", 130, 24, (lw, lh) -> new int[]{4, 4});

	/** Mini-carte (carte/) : en haut a droite. */
	public static final Element CARTE = ajouter("carte", "Mini-carte", 86, 95, (lw, lh) -> {
		// les effets de potion s'affichent en haut a droite : la carte descend pour ne pas les cacher
		int y = 4;
		if (Minecraft.getInstance().player != null)
			for (EffectInstance e : Minecraft.getInstance().player.getActivePotionEffects())
				if (e.isShowIcon())
					y = Math.max(y, e.getPotion().isBeneficial() ? 28 : 54);
		return new int[]{lw - 90, y};
	});

	/** Chargement du mousquet de rat : juste sous le viseur. */
	public static final Element MOUSQUET = ajouter("mousquet", "Chargement du mousquet", 24, 7, (lw, lh) -> new int[]{lw / 2 - 12, lh / 2 + 11});

	/** Etat de la cite (village/client/RoyaumeHud) : en haut a gauche, seulement dans sa cite. */
	public static final Element ROYAUME = ajouter("royaume", "État de la cité", 170, 33, (lw, lh) -> new int[]{4, 4});

	public static KeyBinding touche;
	private static boolean charge;

	private HudPlace() {
	}

	private static Element ajouter(String id, String nom, int w, int h, Defaut d) {
		Element e = new Element(id, nom, w, h, d);
		TOUS.add(e);
		return e;
	}

	/** Vrai pendant que l'écran de disposition est ouvert (les vrais HUD laissent la place aux cadres à déplacer). */
	public static boolean enEdition() {
		return Minecraft.getInstance().currentScreen instanceof EcranHud;
	}

	/**
	 * Prépare le dessin d'un HUD à sa place et à sa taille : il se dessine ensuite en partant de (0, 0).
	 * Renvoie faux (et ne prépare rien) si le HUD est caché ou si on est en train de le déplacer.
	 */
	public static boolean debut(MatrixStack ms, Element e, int lw, int lh) {
		charger();
		if (e.cache || enEdition())
			return false;
		int[] p = e.place(lw, lh);
		ms.push();
		ms.translate(p[0], p[1], 0);
		ms.scale(e.taille, e.taille, 1);
		return true;
	}

	/** Vrai si le joueur a cache ce HUD. */
	public static boolean cache(Element e) {
		charger();
		return e.cache;
	}

	public static void fin(MatrixStack ms) {
		ms.pop();
	}

	// ------------------------------------------------------------ fichier de réglages

	private static Path fichier() {
		return FMLPaths.CONFIGDIR.get().resolve("lemopemodv2-hud.properties");
	}

	static void charger() {
		if (charge)
			return;
		charge = true;
		Path f = fichier();
		if (!Files.exists(f))
			return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(f)) {
			p.load(r);
		} catch (Exception ex) {
			return;
		}
		for (Element e : TOUS) {
			e.fx = lire(p, e.id + ".x", -1);
			e.fy = lire(p, e.id + ".y", -1);
			if (e.fx < 0 || e.fy < 0)
				e.fx = e.fy = -1;
			e.taille = Math.max(0.5F, Math.min(2F, lire(p, e.id + ".taille", 1)));
			e.cache = "true".equals(p.getProperty(e.id + ".cache"));
		}
	}

	private static float lire(Properties p, String cle, float defaut) {
		try {
			String v = p.getProperty(cle);
			return v == null ? defaut : Float.parseFloat(v);
		} catch (NumberFormatException ex) {
			return defaut;
		}
	}

	static void sauver() {
		Properties p = new Properties();
		for (Element e : TOUS) {
			if (e.deplace()) {
				p.setProperty(e.id + ".x", Float.toString(e.fx));
				p.setProperty(e.id + ".y", Float.toString(e.fy));
			}
			if (e.taille != 1)
				p.setProperty(e.id + ".taille", Float.toString(e.taille));
			if (e.cache)
				p.setProperty(e.id + ".cache", "true");
		}
		try (Writer w = Files.newBufferedWriter(fichier())) {
			p.store(w, "Lemope : place des HUD (se règle en jeu, touche H ou menu pause > HUD Lemope)");
		} catch (Exception ex) {
			// tant pis : les places restent pour cette partie
		}
	}

	// ------------------------------------------------------------ touche et bouton du menu pause

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			touche = new KeyBinding("key.lemopemodv2.disposition_hud", GLFW.GLFW_KEY_H, "key.categories.lemope");
			ClientRegistry.registerKeyBinding(touche);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static final class Evenements {
		@SubscribeEvent
		public static void tick(TickEvent.ClientTickEvent e) {
			if (e.phase != TickEvent.Phase.END || touche == null)
				return;
			Minecraft mc = Minecraft.getInstance();
			while (touche.isPressed())
				if (mc.player != null && mc.currentScreen == null)
					mc.displayGuiScreen(new EcranHud(null));
		}

		/** Un petit bouton en haut à gauche du menu pause, pour ceux qui ne connaissent pas la touche. */
		@SubscribeEvent
		public static void menuPause(GuiScreenEvent.InitGuiEvent.Post e) {
			if (!(e.getGui() instanceof IngameMenuScreen))
				return;
			final IngameMenuScreen pause = (IngameMenuScreen) e.getGui();
			e.addWidget(new LemopeButton(4, 4, 76, 16, "HUD Lemope", LemopeButton.Style.SECONDAIRE, Theme.ALCHIMIE,
					b -> Minecraft.getInstance().displayGuiScreen(new EcranHud(pause))));
		}
	}
}
