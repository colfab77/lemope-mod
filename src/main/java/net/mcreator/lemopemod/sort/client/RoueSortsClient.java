package net.mcreator.lemopemod.sort.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.sort.forge.Recette;
import net.mcreator.lemopemod.sort.forge.GlypheNecro;
import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;

/** Maintenir R (bâton en main) : la roue des sorts s'ouvre ; on vise un sort à la souris et on relâche. */
@OnlyIn(Dist.CLIENT)
public final class RoueSortsClient {
	public static KeyBinding touche;
	public static int[] roue = new int[RoueSorts.TAILLE];
	public static int actif = 0;

	private RoueSortsClient() {
	}

	public static void init() {
		touche = new KeyBinding("key.lemopemodv2.roue_sorts", GLFW.GLFW_KEY_R, "key.categories.misc");
		ClientRegistry.registerKeyBinding(touche);
		MinecraftForge.EVENT_BUS.register(RoueSortsClient.class);
	}

	/** Les sorts forgés rangés dans la roue (null = pas un Grimoire forgé). */
	public static final Recette[] forges = new Recette[RoueSorts.TAILLE];
	public static int glyphes = GlypheNecro.DE_BASE;

	/** Le nom du sort de cet emplacement. */
	public static String nom(int place) {
		int i = Math.floorMod(place, RoueSorts.TAILLE);
		if (roue[i] >= RoueSorts.FORGE)
			return forges[i] == null ? "vide" : forges[i].nom;
		return RoueSorts.nom(roue[i]);
	}

	public static void recevoir(int[] r, int a, int connus, net.minecraft.nbt.CompoundNBT f) {
		glyphes = connus;
		for (int i = 0; i < RoueSorts.TAILLE; i++)
			forges[i] = Recette.lire(f == null ? null : f.getCompound("" + i));
		if (r.length == RoueSorts.TAILLE)
			roue = r;
		actif = a;
	}

	private static boolean avant, demande;

	/**
	 * On lit la touche directement (et pas via isPressed) : R sert aussi au souffle du dragon,
	 * et Minecraft ne donne une touche partagée qu'à une seule des deux. Ici, R ouvre la roue
	 * seulement bâton en main et hors monture ; sinon il reste au dragon.
	 */
	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || touche == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		boolean bas = !touche.isInvalid() && net.minecraft.client.util.InputMappings.isKeyDown(mc.getMainWindow().getHandle(),
				touche.getKey().getKeyCode());
		boolean appui = bas && !avant;
		// à la connexion : demander une fois le contenu de la roue (pour le HUD)
		if (mc.player == null)
			demande = false;
		else if (!demande) {
			demande = true;
			RoueSorts.envoyer(RoueSorts.DEMANDE);
		}
		avant = bas;
		while (touche.isPressed()) {
		}
		if (appui && mc.currentScreen == null && mc.player != null && !mc.player.isPassenger()
				&& (mc.player.getHeldItemMainhand().getItem() == Batonnecromancien1Item.block
						|| mc.player.getHeldItemOffhand().getItem() == Batonnecromancien1Item.block)) {
			RoueSorts.envoyer(RoueSorts.DEMANDE);
			mc.displayGuiScreen(new RoueSortsScreen());
		}
	}
}
