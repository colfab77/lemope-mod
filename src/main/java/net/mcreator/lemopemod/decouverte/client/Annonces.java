package net.mcreator.lemopemod.decouverte.client;

import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Util;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.LocatableSound;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.decouverte.Lieu;
import net.mcreator.lemopemod.decouverte.Decouverte;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La file des annonces de lieux : une seule a la fois, jamais pendant un combat de boss ni derriere une fenetre.
 * La musique de fond baisse pendant les sons de decouverte, puis remonte ; celle du biome commence juste apres si rien ne joue.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class Annonces {
	private static final class Annonce {
		final int genre, n;
		final Lieu lieu;
		final long recue = Util.milliTime();

		Annonce(int genre, Lieu lieu, int n) {
			this.genre = genre;
			this.lieu = lieu;
			this.n = n;
		}

		float duree() {
			return genre == Decouverte.ARCANUM ? SceneArcanum.DUREE : genre == Decouverte.PREMIERE ? Bandeau.DUREE : Bandeau.DUREE_PASSAGE;
		}
	}

	private static final List<Annonce> FILE = new ArrayList<>();
	private static Annonce courante;
	private static long debut, dernierBoss;
	private static ISound son;
	private static boolean accroupi;

	/** Volume de la musique de fond : 1 = normal. */
	private static float musique = 1;
	private static boolean lancerMusique, reflexionCassee;

	private Annonces() {
	}

	public static void recevoir(int genre, int lieu, int n) {
		Lieu[] lieux = Lieu.values();
		if (lieu < 0 || lieu >= lieux.length)
			return;
		if (genre == Decouverte.PASSAGE)
			FILE.removeIf(a -> a.genre == Decouverte.PASSAGE);
		FILE.add(new Annonce(genre, lieux[lieu], n));
	}

	/** Pour l'essai : « genre lieu » de ce qui est a l'ecran, ou null. */
	public static String enCours() {
		return courante == null ? null : courante.genre == Decouverte.ARCANUM ? "arcanum" : courante.genre + " " + courante.lieu.id;
	}

	/** Pour l'essai : secondes depuis le debut de l'annonce. */
	public static float temps() {
		return (Util.milliTime() - debut) / 1000F;
	}

	/** Pour l'essai : l'etat de la musique de fond. */
	public static String etatMusique() {
		ISound s = morceau();
		return (s == null ? "rien" : s.getSoundLocation().getPath() + " joue " + Minecraft.getInstance().getSoundHandler().isPlaying(s) + " volume " + s.getVolume())
				+ " cible " + musique + (reflexionCassee ? " REFLEXION CASSEE" : "") + " son " + (son != null && Minecraft.getInstance().getSoundHandler().isPlaying(son));
	}

	private static boolean boss() {
		return Util.milliTime() - dernierBoss < 3000;
	}

	private static void avancer(Minecraft mc) {
		if (courante != null && temps() >= courante.duree()) {
			// apres la scene d'entree, c'est le premier biome qui lance sa musique
			if (courante.genre == Decouverte.PREMIERE)
				lancerMusique = courante.lieu.musique;
			courante = null;
			son = null;
		}
		if (courante != null || mc.currentScreen != null)
			return;
		long now = Util.milliTime();
		FILE.removeIf(a -> a.genre == Decouverte.PASSAGE && now - a.recue > 8000);
		if (FILE.isEmpty() || FILE.get(0).genre != Decouverte.ARCANUM && boss())
			return;
		courante = FILE.remove(0);
		debut = now;
		accroupi = true;
		if (courante.genre == Decouverte.PASSAGE || courante.genre == Decouverte.PREMIERE && HudPlace.cache(HudPlace.LIEUX))
			return;
		boolean arcanum = courante.genre == Decouverte.ARCANUM;
		son = new SimpleSound(new ResourceLocation("lemopemodv2", "lieu_" + (arcanum ? "arcanum" : courante.lieu.famille)), SoundCategory.AMBIENT,
				arcanum ? 0.8F : 0.5F, 1, false, 0, ISound.AttenuationType.NONE, 0, 0, 0, true);
		mc.getSoundHandler().play(son);
	}

	// ---------------------------------------------------------------- dessin
	/** Une barre de boss est affichee : les noms de lieux attendent la fin du combat. */
	@SubscribeEvent
	public static void barreDeBoss(RenderGameOverlayEvent.BossInfo e) {
		dernierBoss = Util.milliTime();
	}

	@SubscribeEvent
	public static void avant(RenderGameOverlayEvent.Pre e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		avancer(mc);
		if (courante == null || courante.genre != Decouverte.ARCANUM)
			return;
		boolean appuie = mc.gameSettings.keyBindSneak.isKeyDown();
		if (appuie && !accroupi && temps() < SceneArcanum.OUVERTURE) {
			// passer : on saute a l'ouverture de l'eclipse
			debut = Util.milliTime() - (long) (SceneArcanum.OUVERTURE * 1000);
			mc.getSoundHandler().stop(son);
		}
		accroupi = appuie;
		SceneArcanum.dessiner(e.getMatrixStack(), e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight(), temps());
		if (temps() < SceneArcanum.RETOUR_HUD)
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void apres(RenderGameOverlayEvent.Post e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || courante == null || courante.genre == Decouverte.ARCANUM
				|| Minecraft.getInstance().gameSettings.showDebugInfo)
			return;
		MatrixStack ms = e.getMatrixStack();
		if (!HudPlace.debut(ms, HudPlace.LIEUX, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		if (courante.genre == Decouverte.PREMIERE)
			Bandeau.decouverte(ms, courante.lieu, courante.n, temps());
		else
			Bandeau.passage(ms, courante.lieu, temps());
		HudPlace.fin(ms);
	}

	// ---------------------------------------------------------------- musique de fond
	/** Le morceau de fond en cours (MusicTicker.currentMusic), ou null. */
	private static ISound morceau() {
		if (reflexionCassee)
			return null;
		try {
			return ObfuscationReflectionHelper.getPrivateValue(MusicTicker.class, Minecraft.getInstance().getMusicTicker(), "field_147678_c");
		} catch (RuntimeException ex) {
			reflexionCassee = true;
			return null;
		}
	}

	@SubscribeEvent
	public static void tick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || reflexionCassee)
			return;
		float cible = son == null ? 1 : courante != null && courante.genre == Decouverte.ARCANUM ? 0.02F : 0.2F;
		if (musique == cible && !lancerMusique)
			return;
		Minecraft mc = Minecraft.getInstance();
		// baisse en une demi-seconde, remonte en deux secondes
		musique = musique > cible ? Math.max(cible, musique - 0.1F) : Math.min(cible, musique + 0.02F);
		ISound s = morceau();
		try {
			if (s instanceof LocatableSound) {
				ObfuscationReflectionHelper.setPrivateValue(LocatableSound.class, (LocatableSound) s, musique, "field_147662_b"); // volume
				mc.getSoundHandler().setSoundLevel(SoundCategory.MUSIC, mc.gameSettings.getSoundLevel(SoundCategory.MUSIC));
			}
			// la musique de l'ancien monde s'arrete la, une fois inaudible
			if (s != null && musique <= 0.02F)
				mc.getSoundHandler().stop(s);
			if (lancerMusique) {
				lancerMusique = false;
				if (s == null && !boss())
					ObfuscationReflectionHelper.setPrivateValue(MusicTicker.class, mc.getMusicTicker(), 30, "field_147676_d"); // attente avant le prochain morceau
			}
		} catch (RuntimeException ex) {
			reflexionCassee = true;
		}
	}

	@SubscribeEvent
	public static void quitter(ClientPlayerNetworkEvent.LoggedOutEvent e) {
		FILE.clear();
		courante = null;
		son = null;
		lancerMusique = false;
	}
}
