package net.mcreator.lemopemod.compagnon.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.EcranCreature;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.compagnon.Mission;
import net.mcreator.lemopemod.compagnon.CompagnonModule;
import net.mcreator.lemopemod.compagnon.Compagnon;
import net.mcreator.lemopemod.compagnon.Cerveau;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Menu du collier Ligavox. Onglet « Ordres » : attitude, ce qu'il fait en ce moment, actions.
 * Onglet « Missions » : lancer une mission, la suivre, la mettre en pause. Onglet « Aptitudes » : les points a placer.
 * Le rouage : ses paroles, les contours de minerais et la reserve de pierre.
 */
@OnlyIn(Dist.CLIENT)
public class CompagnonMenu extends EcranCreature {
	private static final Decor.Icone[] IC_ORDRES = {Decor.Icone.BOUCLIER, Decor.Icone.EPEES, Decor.Icone.BOUSSOLE, Decor.Icone.FANION};
	private static final String[] MOTS = {"Prudente", "Équilibrée", "Autonome", "Tenir"};
	private static final Decor.Icone[] IC_APTITUDES = {Decor.Icone.COEUR, Decor.Icone.POING, Decor.Icone.BOUCLIER, Decor.Icone.ECLAIR};
	private static final int[] COULEURS_APTITUDES = {0xFFFF6A6A, 0xFFFFA84A, 0xFF7FB4FF, 0xFFFFE05A};
	/** Une icone par intention du cerveau (voir Cerveau.NOMS_INTENTION). */
	private static final Decor.Icone[] IC_INTENTION = {Decor.Icone.RESTER, Decor.Icone.BOTTE, Decor.Icone.EPEES, Decor.Icone.ROUAGE, Decor.Icone.ECLAIR,
			Decor.Icone.FANION, Decor.Icone.HACHE, Decor.Icone.PIOCHE, Decor.Icone.BLE, Decor.Icone.MAIN, Decor.Icone.COFFRE, Decor.Icone.SOLEIL,
			Decor.Icone.CUBE, Decor.Icone.CIBLE, Decor.Icone.BOUSSOLE};
	private final int entite;
	private CompoundNBT d;
	private static final int ORDRES = 0, MISSIONS = 1, APTITUDES = 2, REGLAGES = 3;
	private int page;
	/** La mission preparee (gardee d'une ouverture a l'autre). */
	private static int type, hauteur = 1, taille;
	private static final String[] AIDE_MISSIONS = {"Des galeries régulières vers tous les minerais du chunk.", "Coupe tous les arbres autour de toi et replante.",
			"Récolte ce qui est mûr autour de toi et replante."};
	private static final String[] MOTS_MISSIONS = {"Miner", "Couper", "Récolter"};
	private final BoutonDecor[] attitudes = new BoutonDecor[Compagnon.ORDRES.length];
	private int rafraichir;

	private CompagnonMenu(int entite, CompoundNBT d) {
		super(d.getString("nom"), Theme.COMPAGNON);
		this.entite = entite;
		this.d = d;
	}

	public static void recevoir(int entite, CompoundNBT d) {
		Minecraft mc = Minecraft.getInstance();
		if (d == null)
			return;
		if (mc.currentScreen instanceof CompagnonMenu && ((CompagnonMenu) mc.currentScreen).entite == entite) {
			CompagnonMenu m = (CompagnonMenu) mc.currentScreen;
			m.d = d;
			m.init(mc, m.width, m.height);
		} else {
			CompagnonMenu m = new CompagnonMenu(entite, d);
			m.page = mc.currentScreen instanceof CompagnonMenu ? ((CompagnonMenu) mc.currentScreen).page : ORDRES;
			mc.displayGuiScreen(m);
		}
	}

	private int rang(int i) {
		int[] a = d.getIntArray("aptitudes");
		return i < a.length ? a[i] : 0;
	}

	// ------------------------------------------------------------ creature

	@Override
	protected LivingEntity cible() {
		Entity e = this.minecraft == null || this.minecraft.world == null ? null : this.minecraft.world.getEntityByID(this.entite);
		return e instanceof LivingEntity ? (LivingEntity) e : null;
	}

	@Override
	protected List<LivingEntity> toutes() {
		List<LivingEntity> l = new ArrayList<>();
		for (Entity e : this.minecraft.world.getAllEntities())
			if (e instanceof Compagnon && e.isAlive() && ((Compagnon) e).isTamed() && ((Compagnon) e).isOwner(this.minecraft.player))
				l.add((LivingEntity) e);
		l.sort((a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));
		return l;
	}

	@Override
	protected void ouvrirAutre(LivingEntity e) {
		CompagnonModule.demander(e.getEntityId());
	}

	@Override
	protected String conseil() {
		return "Ligavox : clic droit sur un arbre, un filon, un champ ou un coffre.";
	}

	// ------------------------------------------------------------ boutons

	private void onglet(int bx, int w, Decor.Icone ic, String mot, int page) {
		BoutonDecor b = action(bx, 15, w, ic, mot, "", false, () -> {
			this.page = page;
			this.init(this.minecraft, this.width, this.height);
		});
		b.choisie = this.page == page;
	}

	private void rafraichirPage() {
		this.init(this.minecraft, this.width, this.height);
	}

	private void ordonner(int action) {
		CompagnonModule.ordonner(this.entite, action);
	}

	@Override
	protected void boutons() {
		int points = d.getInt("points");
		onglet(DX, 54, Decor.Icone.FANION, "Ordres", ORDRES);
		onglet(DX + 56, 62, Decor.Icone.PIOCHE, "Missions", MISSIONS);
		onglet(DX + 120, 82, Decor.Icone.ETOILE, points > 0 ? "Aptitudes " + points : "Aptitudes", APTITUDES);
		onglet(DX + 204, 18, Decor.Icone.ROUAGE, "", REGLAGES);
		if (this.page == MISSIONS) {
			boutonsMissions();
			return;
		}
		if (this.page == REGLAGES) {
			int paroles = Math.max(0, Math.min(Compagnon.PAROLES.length - 1, d.getInt("paroles")));
			action(DX, 44, DW, Decor.Icone.COR, "Ses remarques : " + Compagnon.PAROLES[paroles],
					"Dangers, sac plein, outil cassé et fin de mission sont toujours dits.", false, () -> ordonner(Compagnon.REGLE_PAROLES));
			action(DX, 68, DW, Decor.Icone.OEIL, "Contour des minerais vus : " + (d.getBoolean("marqueurs") ? "oui" : "non"),
					"Seulement ce que vous avez vu, elle ou toi, jamais un minerai caché.", false, () -> ordonner(Compagnon.REGLE_MARQUEURS));
			action(DX, 92, DW, Decor.Icone.CUBE, "Me débarrasser de ma pierre : " + (d.getBoolean("prendPierre") ? "oui" : "non"),
					"À moins de 8 blocs. Jamais celle de ta barre rapide.", false, () -> ordonner(Compagnon.REGLE_PIERRE));
			action(DX, 116, DW, Decor.Icone.MAIN, "Prendre une pile de pierre (" + d.getInt("pierre") + ")",
					"Sa réserve : 4 096 blocs, sans prendre de place dans son sac.", false, () -> ordonner(Compagnon.PIERRE_PILE)).active = d.getInt("pierre") > 0;
			return;
		}
		if (this.page == APTITUDES) {
			for (int i = 0; i < Compagnon.APTITUDES.length; i++) {
				final int n = i;
				BoutonDecor b = action(DX + DW - 27, 60 + i * 31, 20, Decor.Icone.PLUS, "", "", points > 0, () -> ordonner(Compagnon.APTITUDE + n));
				b.active = points > 0 && rang(i) < Compagnon.RANG_MAX;
			}
			return;
		}
		for (int i = 0; i < attitudes.length; i++) {
			final int n = i;
			attitudes[i] = carte(DX + i * 61, 38, 57, IC_ORDRES[i], MOTS[i], Compagnon.AIDE_ORDRES[i] + ".", t.accent, () -> ordonner(n));
			attitudes[i].choisie = i == d.getInt("ordre");
		}
		if (d.contains("tache"))
			action(DX + DW - 70, 114, 64, Decor.Icone.CROIX, "Annuler", "Annule sa tâche et celles en attente.", false, () -> ordonner(Compagnon.ANNULER_TACHE));
		action(DX, 143, 118, Decor.Icone.COR, "Viens ici !", "Revient tout de suite près de toi.", true, () -> ordonner(Compagnon.VIENS));
		action(DX + 122, 143, 118, Decor.Icone.SAC, "Son sac", "Ouvre son sac (rempli à " + d.getInt("sac") + " %).", false, () -> ordonner(Compagnon.SAC));
		boolean armure = d.getBoolean("armure");
		action(DX, 164, 118, Decor.Icone.TENUE, "Autre tenue", armure ? "Retire d'abord son armure pour changer de tenue." : "Porte : " + d.getString("tenue") + ".",
				false, () -> ordonner(Compagnon.TENUE_SUIVANTE)).active = d.getInt("tenues") > 1 && !armure;
		action(DX + 122, 164, 118, Decor.Icone.PLASTRON, "Ôter l'armure", armure ? "Te rend l'armure portée." : "Aucune armure portée.", false,
				() -> ordonner(Compagnon.RETIRER_ARMURE)).active = armure;
	}

	/** Essai visuel : presse le bouton qui porte ce mot (vide : le rouage). */
	void essai(String mot) {
		for (net.minecraft.client.gui.widget.Widget w : new ArrayList<>(this.buttons))
			if (w instanceof BoutonDecor && (mot.isEmpty() ? ((BoutonDecor) w).icone == Decor.Icone.ROUAGE : w.getMessage().getString().equals(mot))) {
				((BoutonDecor) w).onPress();
				return;
			}
	}

	private void boutonsMissions() {
		if (d.contains("mission")) {
			boolean pause = d.getCompound("mission").getBoolean("pause");
			action(DX, 134, 118, pause ? Decor.Icone.DROITE : Decor.Icone.RESTER, pause ? "Reprendre" : "Pause",
					pause ? "Elle reprend exactement où elle en était." : "Elle s'arrête. Rien n'est perdu.", pause,
					() -> ordonner(pause ? Compagnon.MISSION_REPRENDRE : Compagnon.MISSION_PAUSE));
			action(DX + 122, 134, 118, Decor.Icone.COR, "Rappeler", "Met la mission en pause et revient près de toi.", false, () -> ordonner(Compagnon.VIENS));
			action(DX, 155, 118, Decor.Icone.CROIX, "Abandonner", "Oublie cette mission pour de bon.", false, () -> ordonner(Compagnon.MISSION_ABANDON));
			action(DX + 122, 155, 118, Decor.Icone.SAC, "Son sac", "Ouvre son sac (rempli à " + d.getInt("sac") + " %).", false, () -> ordonner(Compagnon.SAC));
			return;
		}
		for (int i = 0; i < Mission.NOMS.length; i++) {
			final int n = i;
			carte(DX + i * 81, 38, 78, MissionClient.ICONES[i], MOTS_MISSIONS[i], AIDE_MISSIONS[i], t.accent, () -> {
				type = n;
				rafraichirPage();
			}).choisie = i == type;
		}
		boolean mine = type == Mission.CHUNK;
		action(DX, 110, mine ? 96 : DW, Decor.Icone.BOUSSOLE, "Zone : " + (mine ? Mission.TAILLES_MINE : Mission.TAILLES_ZONE)[taille],
				mine ? "Autour du chunk où tu te tiens." : "En blocs, autour de toi.", false, () -> {
					taille = (taille + 1) % 3;
					rafraichirPage();
				});
		if (mine)
			action(DX + 99, 110, DW - 99, Decor.Icone.CIBLE, Mission.HAUTEURS[hauteur], "À quelle hauteur creuser.", false, () -> {
				hauteur = (hauteur + 1) % Mission.HAUTEURS.length;
				rafraichirPage();
			});
		action(DX, 164, DW, Decor.Icone.COCHE, "Démarrer", "Elle continue même si tu pars, et s'arrête quand tu la rappelles.", true,
				() -> ordonner(Mission.ORDRE + type * 100 + (mine ? hauteur : 0) * 10 + taille));
	}

	// ------------------------------------------------------------ dessin

	private static String duree(int s) {
		return s < 90 ? "moins de 2 min" : s < 5400 ? "environ " + Math.round(s / 60F) + " min" : "environ " + s / 3600 + " h " + s % 3600 / 60;
	}

	private void missions(MatrixStack ms) {
		if (!d.contains("mission")) {
			if (type == Mission.CHUNK) {
				int n = new int[]{650, 650, 1300, 4500}[hauteur] * (taille + 1) * (taille + 1);
				explication(ms, 80, "Des galeries vers tous les minerais.", "≈ " + n + " blocs : " + (n + 249) / 250 + " pioches en fer, ou " + (n + 1560) / 1561 + " en diamant");
			} else
				explication(ms, 80, LemopeUI.wrap(font, AIDE_MISSIONS[type], DW - 14).toArray(new String[0]));
			boolean pioche = d.contains("pioche");
			String o = type != Mission.CHUNK ? "Aucun outil obligatoire" : pioche ? d.getString("pioche") : "Il lui faut une pioche dans son sac";
			Decor.encart(ms, x + DX, y + 132, DW, 28, t);
			font.drawStringWithShadow(ms, LemopeUI.couper(font, o, DW - 14), x + DX + 7, y + 137, type == Mission.CHUNK && !pioche ? 0xFFFF8A6A : t.text);
			font.drawStringWithShadow(ms, d.getBoolean("coffre") ? "Son sac ira dans ton coffre" : "Pas de coffre : montre-lui-en un", x + DX + 7, y + 148,
					t.muted);
			return;
		}
		CompoundNBT m = d.getCompound("mission");
		boolean pause = m.getBoolean("pause");
		int k = Math.max(0, Math.min(2, m.getInt("type"))), part = m.getInt("part");
		Decor.encart(ms, x + DX, y + 40, DW, 62, t);
		Decor.iconeOmbre(ms, MissionClient.ICONES[k], x + DX + 7, y + 46, 16, t.accent);
		font.drawStringWithShadow(ms, m.getString("nom"), x + DX + 29, y + 50, 0xFFFFFFFF);
		Decor.jauge(ms, font, x + DX + 7, y + 67, DW - 14, part / 1000.0, pause ? 0xFFB0702A : 0xFF2E9A78, part / 10 + " %");
		String s = pause ? "En pause : " + m.getString("motif") : m.getInt("reste") <= 0 ? "Elle repère la zone" : "Encore " + duree(m.getInt("reste"));
		font.drawStringWithShadow(ms, LemopeUI.couper(font, s, DW - 14), x + DX + 7, y + 86, pause ? 0xFFFFC07A : t.text);
		explication(ms, 105, LemopeUI.wrap(font, m.getString("bilan"), DW - 14).toArray(new String[0]));
	}

	@Override
	protected void ordres(MatrixStack ms, int mx, int my) {
		if (this.page == APTITUDES) {
			aptitudes(ms);
			return;
		}
		if (this.page == MISSIONS) {
			missions(ms);
			return;
		}
		if (this.page == REGLAGES) {
			explication(ms, 142, "Ton confort avec elle.");
			return;
		}
		explication(ms, 80, Compagnon.AIDE_ORDRES[Math.max(0, Math.min(3, d.getInt("ordre")))] + ".");
		// ce qu'elle fait en ce moment
		int by = y + 109, i = Math.max(0, Math.min(IC_INTENTION.length - 1, d.getInt("intention")));
		boolean tache = d.contains("tache");
		Decor.encart(ms, x + DX, by, DW, 30, t);
		Decor.iconeOmbre(ms, IC_INTENTION[i], x + DX + 7, by + 7, 16, 0xFF000000 | Cerveau.COULEURS[i]);
		String fait = Cerveau.NOMS_INTENTION[i].replace("vous ", "te ");
		font.drawStringWithShadow(ms, "En ce moment : " + fait, x + DX + 29, by + (tache ? 5 : 11), t.text);
		if (tache) {
			String s = d.getString("tache");
			int n = d.getInt("attente");
			if (n > 0)
				s = "(+" + n + ") " + s;
			int max = DW - 29 - 76;
			font.drawStringWithShadow(ms, LemopeUI.couper(font, s, max), x + DX + 29, by + 17, t.accent);
		}
	}

	private void aptitudes(MatrixStack ms) {
		int points = d.getInt("points");
		String s = points > 0 ? points + (points > 1 ? " points à placer" : " point à placer") : "Gagne un niveau ou un noyau de boss";
		Decor.rubrique(ms, font, Decor.Icone.ETOILE, s, x + DX, y + 41, DW, points > 0 ? Theme.OR_CLAIR : t.muted);
		for (int i = 0; i < Compagnon.APTITUDES.length; i++) {
			int by = y + 55 + i * 31, r = rang(i), c = COULEURS_APTITUDES[i];
			Decor.encart(ms, x + DX, by, DW, 28, t);
			Decor.halo(ms, x + DX + 16, by + 14, 14, (c & 0x00FFFFFF) | 0x70000000);
			Decor.iconeOmbre(ms, IC_APTITUDES[i], x + DX + 8, by + 6, 16, c);
			font.drawStringWithShadow(ms, Compagnon.APTITUDES[i], x + DX + 32, by + 5, 0xFFFFFFFF);
			font.drawStringWithShadow(ms, Compagnon.AIDE_APTITUDES[i], x + DX + 32, by + 16, t.muted);
			for (int k = 0; k < Compagnon.RANG_MAX; k++) {
				int px = x + DX + 98 + k * 9;
				LemopeUI.rect(ms, px, by + 5, 7, 7, 0xFF000000);
				LemopeUI.rect(ms, px + 1, by + 6, 5, 5, k < r ? c : 0xFF24302E);
				if (k < r)
					LemopeUI.rect(ms, px + 1, by + 6, 5, 1, LemopeUI.mix(c, 0xFFFFFFFF, 0.5f));
			}
			LemopeUI.textRight(ms, font, r + "/" + Compagnon.RANG_MAX, x + DX + DW - 32, by + 16, t.muted);
		}
	}

	@Override
	protected void etat(MatrixStack ms, int gx, int gy, int gw) {
		Decor.jauge(ms, font, gx, gy, gw, d.getInt("vie") / (double) Math.max(1, d.getInt("vieMax")), 0xFFC22A2A,
				d.getInt("vie") + " / " + d.getInt("vieMax") + " PV");
		boolean max = !d.contains("xpMax");
		Decor.jauge(ms, font, gx, gy + 14, gw, max ? 1 : d.getInt("xp") / (double) Math.max(1, d.getInt("xpMax")), 0xFF2E9A78,
				"Niveau " + d.getInt("niveau") + (max ? " (max)" : ""));
		int ly = gy + 30;
		List<String> l = LemopeUI.wrap(font, "Observé : " + d.getString("observe"), gw);
		for (int i = 0; i < l.size() && i < 3; i++)
			font.drawStringWithShadow(ms, l.get(i), gx, ly + i * 10, t.muted);
	}

	@Override
	public void tick() {
		if (++this.rafraichir % 20 == 0)
			CompagnonModule.demander(this.entite);
	}
}
