package net.mcreator.lemopemod.guide;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.toasts.SystemToast;
import net.minecraft.client.Minecraft;

import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

/** Côté joueur : la copie des créatures découvertes, et l'annonce en haut à droite quand une page se remplit. */
@OnlyIn(Dist.CLIENT)
public final class DecouvertesClient {
	private static CompoundNBT connues = new CompoundNBT();
	/** id -> la fiche qui en parle */
	private static Map<String, GuideData.Page> fiches;
	/** les créatures dont une page garde un secret */
	private static final Set<String> SECRETS = new HashSet<>();

	private DecouvertesClient() {
	}

	static boolean connue(GuideData.Page p) {
		for (String id : p.cles)
			if (connues.contains(id))
				return true;
		return p.cles.isEmpty();
	}

	/** Déjà battue une fois : ses points faibles et son butin se lisent. */
	static boolean vaincue(GuideData.Page p) {
		return p.cles.isEmpty() || valeur(p, "k") > 0 || valeur(p, "t") > 0;
	}

	/** La page garde quelque chose pour la première victoire. */
	static boolean secrets(GuideData.Page p) {
		return p.victoire || p.faible != null || p.gain != null || !p.butin.isEmpty();
	}

	/** Une valeur de la fiche (k : vaincues, v : vie, a : attaque, d : armure), la plus grande de ses variantes ; les victoires s'ajoutent. */
	static int valeur(GuideData.Page p, String quoi) {
		int n = 0;
		for (String id : p.cles) {
			int v = connues.getCompound(id).getInt(quoi);
			n = "k".equals(quoi) ? n + v : Math.max(n, v);
		}
		return n;
	}

	private static void annoncer(String quoi, GuideData.Page fiche) {
		Minecraft.getInstance().getToastGui()
				.add(new SystemToast(SystemToast.Type.TUTORIAL_HINT, new StringTextComponent(quoi), new StringTextComponent(fiche.titre)));
	}

	static void recevoir(boolean tout, boolean neuve, CompoundNBT mobs) {
		if (tout) {
			connues = mobs;
			return;
		}
		if (fiches == null) {
			fiches = new HashMap<>();
			for (GuideData.Chapitre c : GuideData.charger(GuideScreen.BESTIAIRE, true).chapitres)
				for (GuideData.Page p : c.pages) {
					// une suite peut s'ouvrir avec d'autres créatures : elle n'est la fiche de personne
					if (!p.suite)
						for (String id : p.cles)
							fiches.putIfAbsent(id, p);
					if (secrets(p))
						SECRETS.addAll(p.cles);
				}
		}
		for (String id : mobs.keySet()) {
			GuideData.Page fiche = fiches.get(id);
			// une variante d'une fiche déjà remplie ne s'annonce pas
			boolean deja = fiche == null || connue(fiche), battue = fiche == null || vaincue(fiche);
			connues.put(id, mobs.getCompound(id));
			if (neuve && !deja)
				annoncer("Bestiaire : découverte !", fiche);
			else if (!battue && vaincue(fiche) && SECRETS.contains(id))
				annoncer("Bestiaire : secrets dévoilés !", fiche);
		}
	}
}
