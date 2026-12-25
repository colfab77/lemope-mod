package net.mcreator.lemopemod.guide;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Writer;
import java.io.Reader;

/**
 * Ce que le joueur a déjà vu du guide (config/lemope_guide_lu.properties) : pour chaque chapitre, son nombre de pages à la dernière lecture.
 * Un chapitre ajouté ou agrandi par une mise à jour est donc marqué « Nouveau » jusqu'à ce qu'on l'ouvre.
 * Dans le bestiaire, on compte les fiches découvertes : l'étoile dit qu'il y en a une de plus à lire.
 */
@OnlyIn(Dist.CLIENT)
final class GuideLu {
	private static Properties lu;

	private GuideLu() {
	}

	private static Path fichier() {
		return FMLPaths.CONFIGDIR.get().resolve("lemope_guide_lu.properties");
	}

	private static String cle(String livre, GuideData.Chapitre c) {
		return livre + "/" + c.id;
	}

	private static int taille(String livre, GuideData.Chapitre c) {
		return GuideScreen.BESTIAIRE.equals(livre) ? GuideData.fiches(c)[0] : c.pages.size();
	}

	/** À l'ouverture d'un livre ; la toute première fois, rien n'est « nouveau ». */
	static void ouvrir(String livre, GuideData data) {
		if (lu == null) {
			lu = new Properties();
			if (Files.exists(fichier()))
				try (Reader r = Files.newBufferedReader(fichier())) {
					lu.load(r);
				} catch (Exception ex) {
					Lemopemodv2Mod.LOGGER.warn("Guide : lecture impossible de " + fichier(), ex);
				}
		}
		for (Object o : lu.keySet())
			if (o.toString().startsWith(livre + "/"))
				return;
		for (GuideData.Chapitre c : data.chapitres)
			lu.setProperty(cle(livre, c), GuideScreen.BESTIAIRE.equals(livre) ? "0" : "" + c.pages.size());
		garder();
	}

	static boolean nouveau(String livre, GuideData.Chapitre c) {
		try {
			return Integer.parseInt(lu.getProperty(cle(livre, c), "0")) < taille(livre, c);
		} catch (NumberFormatException ex) {
			return false;
		}
	}

	static void lire(String livre, GuideData.Chapitre c) {
		String n = "" + taille(livre, c);
		if (!n.equals(lu.setProperty(cle(livre, c), n)))
			garder();
	}

	private static void garder() {
		try (Writer w = Files.newBufferedWriter(fichier())) {
			lu.store(w, "Chapitres du guide deja lus");
		} catch (Exception ex) {
			Lemopemodv2Mod.LOGGER.warn("Guide : ecriture impossible de " + fichier(), ex);
		}
	}
}
