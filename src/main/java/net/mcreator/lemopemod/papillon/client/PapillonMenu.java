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
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.papillon.PapillonOrdres;
import net.mcreator.lemopemod.papillon.PapillonGestion;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.ArrayList;
import java.util.List;

/** Menu d'un papillon (Bâton du Papillonnier), même style que celui du dragon. On passe d'un papillon à l'autre avec les flèches. */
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

	static class Ecran extends Screen {
		final LivingEntity cible;
		int mode;
		private final Button[] boutons = new Button[PapillonGestion.NOMS.length];

		Ecran(LivingEntity cible, int mode) {
			super(new StringTextComponent("Ton papillon"));
			this.cible = cible;
			this.mode = mode;
		}

		@Override
		protected void init() {
			int x = this.width / 2;
			int y = this.height / 2 - 92;
			for (int i = 0; i < boutons.length; i++) {
				final int n = i;
				boutons[i] = this.addButton(new Button(x - 110, y + 40 + i * 24, 220, 20, StringTextComponent.EMPTY, b -> {
					PapillonOrdres.ordonner(this.cible.getEntityId(), n);
					this.mode = n;
					textes();
				}));
			}
			int bas = y + 40 + boutons.length * 24 + 4;
			this.addButton(new Button(x - 110, bas, 220, 20, new StringTextComponent("Viens ici !"), b -> {
				PapillonOrdres.ordonner(this.cible.getEntityId(), PapillonGestion.RAPPEL);
				this.closeScreen();
			}));
			this.addButton(new Button(x - 110, bas + 24, 220, 20, new StringTextComponent("Ouvrir les sacoches"), b -> {
				PapillonOrdres.ordonner(this.cible.getEntityId(), PapillonGestion.SACOCHES);
				this.closeScreen();
			}));
			this.addButton(new Button(x - 110, bas + 48, 108, 20, new StringTextComponent("< Précédent"), b -> voisin(-1)));
			this.addButton(new Button(x + 2, bas + 48, 108, 20, new StringTextComponent("Suivant >"), b -> voisin(1)));
			this.addButton(new Button(x - 110, bas + 72, 220, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
			textes();
		}

		private void voisin(int sens) {
			List<LivingEntity> l = liste(this.minecraft);
			if (l.size() < 2)
				return;
			int i = l.indexOf(this.cible);
			PapillonOrdres.demander(l.get(Math.floorMod(i + sens, l.size())).getEntityId());
		}

		void textes() {
			for (int i = 0; i < boutons.length; i++)
				if (boutons[i] != null)
					boutons[i].setMessage(new StringTextComponent((i == mode ? TextFormatting.GOLD + "> " : "") + PapillonGestion.NOMS[i]));
		}

		@Override
		public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
			this.renderBackground(ms);
			int x = this.width / 2;
			int y = this.height / 2 - 92;
			List<LivingEntity> l = liste(this.minecraft);
			int rang = Math.max(0, l.indexOf(this.cible)) + 1;
			String nom = this.cible.hasCustomName() ? this.cible.getCustomName().getString() : this.cible.getType().getName().getString();
			drawCenteredString(ms, this.font, TextFormatting.GOLD + nom + TextFormatting.GRAY + "  (" + rang + " / " + Math.max(1, l.size()) + ")", x, y, 0xFFFFFF);
			drawCenteredString(ms, this.font, "Vie " + (int) this.cible.getHealth() + " / " + (int) this.cible.getMaxHealth() + "   -   à "
					+ (int) this.cible.getDistance(this.minecraft.player) + " blocs", x, y + 12, 0xCCCCCC);
			drawCenteredString(ms, this.font, TextFormatting.AQUA + "Déplacement", x, y + 28, 0xFFFFFF);
			super.render(ms, mouseX, mouseY, partialTicks);
		}

		@Override
		public void tick() {
			if (!this.cible.isAlive())
				this.closeScreen();
		}

		@Override
		public boolean isPauseScreen() {
			return false;
		}
	}
}
