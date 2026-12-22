package net.mcreator.lemopemod.dragon;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.EcranCreature;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Menu du dragon (Baton du Dompteur), cote client. */
@OnlyIn(Dist.CLIENT)
public class DragonMenuClient {
	/** Le dragon que tu vises, sinon ton dragon le plus proche (jusqu'a 128 blocs). */
	public static void ouvrirPourLeDragonLePlusProche() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null)
			return;
		Vector3d oeil = mc.player.getEyePosition(1.0F);
		Vector3d fin = oeil.add(mc.player.getLookVec().scale(96));
		EntityRayTraceResult vise = ProjectileHelper.rayTraceEntities(mc.world, mc.player, oeil, fin,
				mc.player.getBoundingBox().grow(96), e -> aMoi(e, mc.player));
		if (vise != null) {
			ouvrirFamilier((LivingEntity) vise.getEntity());
			return;
		}
		// d'abord le dragon le plus proche (comme avant), sinon l'autre familier le plus proche
		List<DragonroyalmontureEntity.Monture> l = mc.world.getEntitiesWithinAABB(DragonroyalmontureEntity.Monture.class,
				new AxisAlignedBB(mc.player.getPosition()).grow(128), d -> d.isOwner(mc.player));
		DragonroyalmontureEntity.Monture proche = null;
		for (DragonroyalmontureEntity.Monture d : l)
			if (proche == null || d.getDistanceSq(mc.player) < proche.getDistanceSq(mc.player))
				proche = d;
		if (proche != null) {
			ouvrir(proche);
			return;
		}
		LivingEntity autre = null;
		for (LivingEntity e : mc.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(mc.player.getPosition()).grow(128),
				e -> e instanceof FamilierGerable && ((FamilierGerable) e).estMaitre(mc.player)))
			if (autre == null || e.getDistanceSq(mc.player) < autre.getDistanceSq(mc.player))
				autre = e;
		if (autre != null)
			ouvrirFamilier(autre);
		else
			mc.player.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Aucun de tes familiers n'est assez près."), true);
	}

	public static void ouvrir(DragonroyalmontureEntity.Monture d) {
		Minecraft.getInstance().displayGuiScreen(new Ecran(d));
	}

	/** Tous tes familiers geres par le baton, dans un ordre stable. */
	static List<LivingEntity> mesFamiliers(Minecraft mc) {
		List<LivingEntity> l = new java.util.ArrayList<>();
		for (Entity e : mc.world.getAllEntities())
			if (e instanceof LivingEntity && e.isAlive() && e.getDistanceSq(mc.player) < 160 * 160 && aMoi(e, mc.player))
				l.add((LivingEntity) e);
		l.sort((a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));
		return l;
	}

	static boolean aMoi(net.minecraft.entity.Entity e, LivingEntity joueur) {
		return (e instanceof DragonroyalmontureEntity.Monture && ((DragonroyalmontureEntity.Monture) e).isOwner(joueur))
				|| (e instanceof FamilierGerable && ((FamilierGerable) e).estMaitre(joueur));
	}

	/** Le dragon, ou un autre familier (rat geant, vautour de guerre...). */
	public static void ouvrirFamilier(LivingEntity e) {
		if (e instanceof DragonroyalmontureEntity.Monture)
			ouvrir((DragonroyalmontureEntity.Monture) e);
		else if (e instanceof FamilierGerable)
			Minecraft.getInstance().displayGuiScreen(new Ecran(e));
	}

	/** Ce que montre la carte d'un ordre de deplacement, d'apres son nom (chaque creature a les siens). */
	private static Object[] deplacement(String nom) {
		if (nom.contains("volant"))
			return new Object[]{Decor.Icone.AILE, "En vol", "Te suit dans les airs."};
		if (nom.contains("de près"))
			return new Object[]{Decor.Icone.BOTTE, "De près", "Te suit en restant tout près de toi."};
		if (nom.startsWith("Rester"))
			return new Object[]{Decor.Icone.RESTER, "Rester", "Reste ici et t'attend, sans bouger."};
		if (nom.contains("promener"))
			return new Object[]{Decor.Icone.BOUSSOLE, "Libre", "Se promène librement."};
		if (nom.contains("au sol"))
			return new Object[]{Decor.Icone.BOTTE, "Au sol", "Te suit en marchant."};
		return new Object[]{Decor.Icone.BOTTE, nom.startsWith("Me suivre") ? "Suivre" : nom, nom + "."};
	}

	static class Ecran extends EcranCreature {
		private static final String[] MODES_DRAGON = {"Me suivre au sol", "Me suivre en volant", "Rester ici (couché)", "Se promener"};
		private static final Decor.Icone[] IC_COMBAT = {Decor.Icone.COLOMBE, Decor.Icone.BOUCLIER, Decor.Icone.EPEES, Decor.Icone.CRANE};
		private static final String[] COMBATS = {"Passif", "Défense", "Monstres", "Tout"};
		private static final String[] AIDE_COMBAT = {"N'attaque jamais.", "Te défend et attaque la même cible que toi.", "Attaque les monstres autour de lui.",
				"Attaque tout ce qui bouge, sauf toi. Attention à tes animaux !"};
		private static final int[] COULEURS_COMBAT = {0xFF7FD08A, 0xFF5FA8F0, 0xFFFF9A3C, 0xFFFF4A40};
		private final LivingEntity dragon;
		private final String[] modes;
		private final BoutonDecor[] cartesMode = new BoutonDecor[4], cartesCombat = new BoutonDecor[4];
		private int mode, combat;

		Ecran(DragonroyalmontureEntity.Monture d) {
			super("Ton dragon", Theme.DRAGON);
			this.dragon = d;
			this.modes = MODES_DRAGON;
			this.mode = d.getMode();
			this.combat = d.getCombat();
		}

		Ecran(LivingEntity e) {
			super(((FamilierGerable) e).nomFamilier(), Theme.DRAGON);
			this.dragon = e;
			this.modes = ((FamilierGerable) e).nomsModes();
			this.mode = ((FamilierGerable) e).getMode();
			this.combat = ((FamilierGerable) e).getCombat();
		}

		@Override
		protected LivingEntity cible() {
			return this.dragon;
		}

		@Override
		protected List<LivingEntity> toutes() {
			return mesFamiliers(this.minecraft);
		}

		@Override
		protected void ouvrirAutre(LivingEntity e) {
			ouvrirFamilier(e);
		}

		@Override
		protected float zoom(LivingEntity e) {
			return e instanceof net.mcreator.lemopemod.legendes.DragonLegendaire ? 0.6f : 1f;
		}

		@Override
		protected String conseil() {
			return "Tes autres montures et bêtes de guerre apparaîtront ici.";
		}

		@Override
		protected void boutons() {
			for (int i = 0; i < 4; i++) {
				final int n = i;
				Object[] m = deplacement(this.modes[i]);
				cartesMode[i] = carte(DX + i * 61, 32, 57, (Decor.Icone) m[0], (String) m[1], (String) m[2], t.accent, () -> {
					envoyer(n);
					this.mode = n;
					choix();
				});
				cartesCombat[i] = carte(DX + i * 61, 88, 57, IC_COMBAT[i], COMBATS[i], AIDE_COMBAT[i], COULEURS_COMBAT[i], () -> {
					envoyer(10 + n);
					this.combat = n;
					choix();
				});
			}
			action(DX, 161, DW, Decor.Icone.COR, "Viens ici !", "L'appelle tout de suite près de toi, même s'il est loin.", true, () -> {
				envoyer(DragonOrdres.RAPPEL);
				this.closeScreen();
			});
			choix();
		}

		private void choix() {
			for (int i = 0; i < 4; i++) {
				cartesMode[i].choisie = i == mode;
				cartesCombat[i].choisie = i == combat;
			}
		}

		private void envoyer(int action) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new DragonOrdres.Ordre(this.dragon.getEntityId(), action));
		}

		@Override
		protected void ordres(MatrixStack ms, int mx, int my) {
			Decor.rubrique(ms, font, Decor.Icone.BOUSSOLE, "Déplacement", x + DX, y + 19, DW - 24, t.frame);
			Decor.rubrique(ms, font, Decor.Icone.EPEES, "Combat", x + DX, y + 76, DW, t.frame);
			explication(ms, 131, cartesMode[Math.max(0, Math.min(3, mode))].aide, cartesCombat[Math.max(0, Math.min(3, combat))].aide);
		}

		@Override
		protected void etat(MatrixStack ms, int gx, int gy, int gw) {
			Decor.jauge(ms, font, gx, gy, gw, dragon.getHealth() / Math.max(1f, dragon.getMaxHealth()), 0xFFC22A2A,
					(int) dragon.getHealth() + " / " + (int) dragon.getMaxHealth() + " PV");
			int ly = gy + 15;
			float c = dragon instanceof DragonroyalmontureEntity.Monture ? ((DragonroyalmontureEntity.Monture) dragon).croissance()
					: dragon instanceof net.mcreator.lemopemod.legendes.DragonLegendaire ? ((net.mcreator.lemopemod.legendes.DragonLegendaire) dragon).croissance()
							: -1;
			if (c >= 1) {
				LemopeUI.textCentered(ms, font, "Adulte", gx + gw / 2, ly + 2, t.accent);
				ly += 14;
			} else if (c >= 0) {
				Decor.jauge(ms, font, gx, ly, gw, c, 0xFFB07A24, "Croissance " + (int) (c * 100) + " %");
				ly += 15;
			}
			LemopeUI.textCentered(ms, font, "À " + (int) dragon.getDistance(this.minecraft.player) + " blocs", gx + gw / 2, ly + 2, t.muted);
		}

		@Override
		public void tick() {
			if (!this.dragon.isAlive())
				this.closeScreen();
		}
	}
}
