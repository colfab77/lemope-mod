package net.mcreator.lemopemod.decouverte.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.portail.PortailArcanum;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.decouverte.Lieu;
import net.mcreator.lemopemod.decouverte.Decouverte;

import java.util.function.Consumer;
import java.util.Set;
import java.util.HashSet;

/**
 * Essai de la decouverte des lieux (-Dlemope.essai.sorts=decouverte, sur GitHub) : le vrai voyage par le portail, la scene, le premier biome,
 * puis chaque annonce. Les verifications s'ecrivent « DECOUVERTE ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiDecouverte {
	private static final float[] SCENE = {0.3F, 1.5F, 2.8F, 4.4F, 5.3F, 5.9F, 6.5F, 7.2F, 8.0F}, PREMIERE = {0.4F, 1.0F, 3.2F}, PASSAGE = {1.5F};
	private static final Set<String> VUES = new HashSet<>();
	private static int tic = -1, etape, attente;
	private static String avant;

	private EssaiDecouverte() {
	}

	private static void serveur(Consumer<ServerPlayerEntity> fait) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("DECOUVERTE " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	/** Une capture a chaque moment choisi de l'annonce a l'ecran. */
	private static void photos(Minecraft mc, String quoi) {
		float t = Annonces.temps();
		String type = quoi.startsWith("arcanum") ? "00_arcanum" : quoi.replace(' ', '_');
		float[] temps = quoi.startsWith("arcanum") ? SCENE : quoi.startsWith("1") ? PREMIERE : PASSAGE;
		for (int i = temps.length - 1; i >= 0; i--)
			if (t >= temps[i]) {
				// apres le premier biome, une seule image par annonce suffit
				if ((etape < 3 || i == temps.length - 1) && VUES.add(type + i)) {
					mc.getToastGui().clear();
					EssaiVisuel.capture(mc, type + "_" + i + "_a");
					EssaiVisuel.log(type + " a " + t + " s, musique : " + Annonces.etatMusique());
				}
				return;
			}
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		tic++;
		IntegratedServer s = mc.getIntegratedServer();
		String quoi = Annonces.enCours();
		if (quoi != null)
			photos(mc, quoi);
		if (quoi != null && !quoi.equals(avant))
			EssaiVisuel.log("a l'ecran : " + quoi);
		avant = quoi;
		attente++;
		if (etape == 0) {
			if (tic == 5)
				for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false",
						"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "time set 6000", "weather clear", "gamemode survival @a", "execute as @a run lieux vider"})
					EssaiVisuel.cmd(s, c);
			// trois secondes dans le portail
			if (tic > 60 && tic < 200)
				serveur(p -> {
					if (p.world.getDimensionKey() != PortailArcanum.ARCANUM)
						PortailArcanum.contact(p);
				});
			if (quoi != null) {
				verdict("la scene commence", quoi.equals("arcanum"), quoi);
				suite();
			}
		} else if (etape == 1 && quoi != null && !quoi.equals("arcanum")) {
			verdict("le biome suit la scene", quoi.equals("1 sanctuaire_verdoyant"), quoi);
			suite();
		} else if (etape == 2 && quoi == null) {
			serveur(p -> verdict("un lieu connu", Decouverte.connus(p) == 1, Decouverte.connus(p)));
			suite();
		} else if (etape == 3 && attente == 80) {
			EssaiVisuel.log("musique apres la decouverte : " + Annonces.etatMusique());
			// la meme arrivee ne rejoue rien
			serveur(p -> verdict("la scene ne revient pas", !Decouverte.arriver(p), ""));
			EssaiVisuel.cmd(s, "execute as @a run lieux voir sanctuaire_verdoyant");
		} else if (etape == 3 && attente == 130) {
			EssaiVisuel.log("musique pendant une decouverte : " + Annonces.etatMusique());
		} else if (etape == 3 && attente == 360) {
			EssaiVisuel.log("musique remontee : " + Annonces.etatMusique());
			for (Lieu l : Lieu.values())
				Annonces.recevoir(Decouverte.PREMIERE, l.ordinal(), l.ordinal() + 1);
			suite();
		} else if (etape == 4 && quoi == null && attente > 60) {
			EssaiVisuel.cmd(s, "execute as @a run lieux voir valse_macabre passage");
			suite();
		} else if (etape == 5 && attente == 120) {
			EssaiVisuel.cmd(s, "execute as @a run lieux voir le_desertde_braises_blanches passage");
			suite();
		} else if (etape == 6 && attente == 120) {
			// un boss : le nom attend la fin du combat
			EssaiVisuel.cmd(s, "bossbar add lemope:essai \"Boss\"");
			EssaiVisuel.cmd(s, "bossbar set lemope:essai players @a");
		} else if (etape == 6 && attente == 150) {
			Annonces.recevoir(Decouverte.PREMIERE, Lieu.GIVRELAME.ordinal(), 4);
		} else if (etape == 6 && attente == 200) {
			verdict("attend la fin du boss", quoi == null, quoi);
			EssaiVisuel.cmd(s, "bossbar remove lemope:essai");
		} else if (etape == 6 && attente == 300) {
			verdict("revient apres le boss", "1 givrelame".equals(quoi), quoi);
			suite();
		} else if (etape == 7 && attente == 40) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
		if (tic > 6000) {
			EssaiVisuel.log("trop long, etape " + etape);
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void suite() {
		etape++;
		attente = 0;
	}
}
