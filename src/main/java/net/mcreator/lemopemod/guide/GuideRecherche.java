package net.mcreator.lemopemod.guide;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EntityType;

import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;
import java.text.Normalizer;

/** La recherche du guide : titres des pages, objets et créatures dont elles parlent, puis leur texte. Sans accents ni majuscules. */
@OnlyIn(Dist.CLIENT)
class GuideRecherche {
	static class Trouve {
		String titre, objet;
		int chapitre, page, note;
	}

	private static class Fiche {
		int chapitre, page;
		String titre, texte;
		/** nom affiché, nom sans accents, id de l'objet (null pour une créature) */
		final List<String[]> noms = new ArrayList<>();
	}

	private final List<Fiche> fiches = new ArrayList<>();

	GuideRecherche(GuideData data) {
		for (int c = 0; c < data.chapitres.size(); c++) {
			GuideData.Chapitre ch = data.chapitres.get(c);
			for (int n = 0; n < ch.pages.size(); n++) {
				GuideData.Page p = ch.pages.get(n);
				boolean vaincue = DecouvertesClient.vaincue(p);
				if (!DecouvertesClient.connue(p) || p.victoire && !vaincue)
					continue;
				Fiche f = new Fiche();
				f.chapitre = c;
				f.page = n;
				f.titre = p.titre != null ? p.titre : ch.titre;
				f.texte = simple((p.texte == null ? "" : p.texte) + " " + (p.apres == null ? "" : p.apres)
						+ " " + (p.faible == null || !vaincue ? "" : p.faible) + " " + (p.gain == null || !vaincue ? "" : p.gain));
				objet(f, p.craft);
				for (String o : p.ancres)
					objet(f, o);
				for (String o : p.objets)
					objet(f, o);
				if (vaincue)
					for (GuideData.Butin b : p.butin)
						objet(f, b.objet);
				for (List<String> l : p.recettes)
					for (String o : l)
						if (!o.equals("->"))
							objet(f, o);
				mob(f, p.mob);
				for (String m : p.galerie)
					mob(f, m);
				fiches.add(f);
			}
		}
	}

	private static void objet(Fiche f, String id) {
		ItemStack s = GuideData.pile(id);
		if (!s.isEmpty())
			f.noms.add(new String[]{s.getDisplayName().getString(), simple(s.getDisplayName().getString()), id});
	}

	private static void mob(Fiche f, String id) {
		EntityType<?> t = id == null ? null : ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
		if (t != null)
			f.noms.add(new String[]{t.getName().getString(), simple(t.getName().getString()), null});
	}

	private static String simple(String t) {
		return Normalizer.normalize(t.replaceAll("§.", ""), Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("œ", "oe").toLowerCase(java.util.Locale.ROOT);
	}

	/** Les pages trouvées, les plus proches d'abord (une seule fois chacune). */
	List<Trouve> chercher(String demande) {
		String q = simple(demande.trim());
		List<Trouve> l = new ArrayList<>();
		if (q.length() < 2)
			return l;
		for (Fiche f : fiches) {
			Trouve t = new Trouve();
			t.chapitre = f.chapitre;
			t.page = f.page;
			t.titre = f.titre;
			String titre = simple(f.titre);
			t.note = titre.startsWith(q) ? 0 : titre.contains(q) ? 1 : 9;
			for (String[] n : f.noms) {
				int note = n[1].startsWith(q) ? 2 : n[1].contains(q) ? 3 : 9;
				if (note < 9 && t.objet == null)
					t.objet = n[2];
				if (note < t.note) {
					t.note = note;
					t.titre = n[0];
				}
			}
			if (t.note == 9 && f.texte.contains(q))
				t.note = 4;
			if (t.note < 9)
				l.add(t);
		}
		l.sort(Comparator.comparingInt(t -> t.note));
		return l;
	}
}
