package net.mcreator.lemopemod.papillon.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.EcranCreature;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.papillon.PapillonPouvoirs;
import net.mcreator.lemopemod.papillon.PapillonOrdres;
import net.mcreator.lemopemod.papillon.PapillonGestion;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.ArrayList;
import java.util.List;

/** Menu d'un papillon (Bâton du Papillonnier), même présentation que celui du dragon. */
@OnlyIn(Dist.CLIENT)
public class PapillonMenu {
	/** Le papillon que tu vises ; sinon (id -1) le serveur choisit le plus proche. */
	public static void demander(int idVise) {
		PapillonOrdres.demander(idVise);
	}

	public static void ouvrirPourLePlusProche() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null)
			return;
		Vector3d oeil = mc.player.getEyePosition(1.0F);
		Vector3d fin = oeil.add(mc.player.getLookVec().scale(64));
		EntityRayTraceResult vise = ProjectileHelper.rayTraceEntities(mc.world, mc.player, oeil, fin, mc.player.getBoundingBox().grow(64),
				e -> PapillonGestion.estAMoi(e, mc.player));
		PapillonOrdres.demander(vise != null ? vise.getEntity().getEntityId() : -1);
	}

	/** Réponse du serveur : ouvre le menu, ou met à jour celui qui est ouvert. */
	public static void recevoir(int id, int mode) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.world == null || mc.player == null)
			return;
		Entity e = mc.world.getEntityByID(id);
		if (!(e instanceof LivingEntity))
			return;
		if (mc.currentScreen instanceof Ecran && ((Ecran) mc.currentScreen).cible == e) {
			((Ecran) mc.currentScreen).mode = mode;
			((Ecran) mc.currentScreen).textes();
		} else {
			mc.displayGuiScreen(new Ecran((LivingEntity) e, mode));
		}
	}

	/** Tous tes papillons géants proches, dans un ordre stable. */
	static List<LivingEntity> liste(Minecraft mc) {
		List<LivingEntity> l = new ArrayList<>();
		for (Entity e : mc.world.getAllEntities())
			if (e instanceof LivingEntity && e.getDistanceSq(mc.player) < 128 * 128 && PapillonGestion.estAMoi(e, mc.player))
				l.add((LivingEntity) e);
		l.sort((a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));
		return l;
	}

	static class Ecran extends EcranCreature {
		private static final Decor.Icone[] ICONES = {Decor.Icone.PAPILLON, Decor.Icone.RESTER, Decor.Icone.BOUSSOLE};
		private static final String[] MOTS = {"Me suivre", "Rester", "Libre"};
		private static final String[] AIDES = {"Vole près de toi et te rejoint si tu t'éloignes.", "Reste ici, en vol stationnaire.", "Se promène librement."};
		final LivingEntity cible;
		int mode;
		private final BoutonDecor[] ordres = new BoutonDecor[MOTS.length];

		Ecran(LivingEntity cible, int mode) {
			super("Ton papillon", Theme.PAPILLON);
			this.cible = cible;
			this.mode = mode;
		}

		/** Nom de l'espece, bienfait en vol, pouvoir (touche R). */
		private String[] espece() {
			String e = PapillonPouvoirs.espece(this.cible);
			if ("bleu".equals(e))
				return new String[]{"Morpho de givre", "Aura de givre", "Rafale de givre"};
			if ("vert".equals(e))
				return new String[]{"Luna des prairies", "Régénération", "Pollen de vie"};
			if ("violet".equals(e))
				return new String[]{"Paon arcanique", "Vision de nuit, chute lente", "Ruée arcanique"};
			return new String[]{"Sphinx de la nuit", "Force et résistance", "Nuée de cendres"};
		}

		@Override
		protected String nom() {
			return this.cible.hasCustomName() ? this.cible.getCustomName().getString() : espece()[0];
		}

		@Override
		protected LivingEntity cible() {
			return this.cible;
		}

		@Override
		protected List<LivingEntity> toutes() {
			return liste(this.minecraft);
		}

		@Override
		protected void ouvrirAutre(LivingEntity e) {
			PapillonOrdres.demander(e.getEntityId());
		}

		@Override
		protected String conseil() {
			return "Tes autres papillons apprivoisés apparaîtront ici.";
		}

		@Override
		protected void boutons() {
			for (int i = 0; i < MOTS.length; i++) {
				final int n = i;
				ordres[i] = carte(DX + i * 81, 32, 78, ICONES[i], MOTS[i], AIDES[i], t.accent, () -> {
					PapillonOrdres.ordonner(this.cible.getEntityId(), n);
					this.mode = n;
					textes();
				});
			}
			action(DX, 161, 118, Decor.Icone.COR, "Viens ici !", "L'appelle tout de suite près de toi, même s'il est loin.", true, () -> {
				PapillonOrdres.ordonner(this.cible.getEntityId(), PapillonGestion.RAPPEL);
				this.closeScreen();
			});
			boolean sacoches = PapillonGestion.aSacoches(this.cible);
			action(DX + 122, 161, 118, Decor.Icone.SAC, "Sacoches",
					sacoches ? "Ouvre les sacoches qu'il porte." : "Il n'en porte pas : selle-le, puis pose des sacoches sur lui.", false, () -> {
						PapillonOrdres.ordonner(this.cible.getEntityId(), PapillonGestion.SACOCHES);
						this.closeScreen();
					}).active = sacoches;
			textes();
		}

		void textes() {
			for (int i = 0; i < ordres.length; i++)
				if (ordres[i] != null)
					ordres[i].choisie = i == mode;
		}

		@Override
		protected void ordres(MatrixStack ms, int mx, int my) {
			Decor.rubrique(ms, font, Decor.Icone.BOUSSOLE, "Déplacement", x + DX, y + 19, DW - 24, t.frame);
			Decor.rubrique(ms, font, Decor.Icone.ETOILE, "Pouvoirs", x + DX, y + 76, DW, t.frame);
			String[] e = espece();
			Decor.encart(ms, x + DX, y + 88, DW, 38, t);
			Decor.iconeOmbre(ms, Decor.Icone.PLUME, x + DX + 7, y + 93, 12, t.accent);
			font.drawStringWithShadow(ms, "En selle : " + TextFormatting.WHITE + e[1], x + DX + 24, y + 95, t.muted);
			Decor.iconeOmbre(ms, Decor.Icone.ECLAIR, x + DX + 7, y + 109, 12, t.accent);
			font.drawStringWithShadow(ms, "Touche R : " + TextFormatting.WHITE + e[2], x + DX + 24, y + 111, t.muted);
			explication(ms, 131, AIDES[Math.max(0, Math.min(AIDES.length - 1, mode))]);
		}

		@Override
		protected void etat(MatrixStack ms, int gx, int gy, int gw) {
			Decor.jauge(ms, font, gx, gy, gw, cible.getHealth() / Math.max(1f, cible.getMaxHealth()), 0xFFC23A6A,
					(int) cible.getHealth() + " / " + (int) cible.getMaxHealth() + " PV");
			boolean selle = PapillonGestion.estSelle(this.cible);
			LemopeUI.textCentered(ms, font, selle ? "Sellé : tu peux le monter" : "Pas encore sellé", gx + gw / 2, gy + 17, selle ? t.accent : t.muted);
			LemopeUI.textCentered(ms, font, "À " + (int) cible.getDistance(this.minecraft.player) + " blocs", gx + gw / 2, gy + 30, t.muted);
		}

		@Override
		public void tick() {
			if (!this.cible.isAlive())
				this.closeScreen();
		}
	}
}
