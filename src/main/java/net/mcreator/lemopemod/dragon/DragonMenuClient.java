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
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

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

	static class Ecran extends Screen {
		private static final String[] MODES_DRAGON = {"Me suivre au sol", "Me suivre en volant", "Rester ici (couché)", "Se promener"};
		private final String[] MODES;
		private static final String[] COMBATS = {"Passif", "Me défendre et attaquer ma cible", "Attaquer les monstres", "Attaquer tout (sauf moi)"};
		private final LivingEntity dragon;
		private final Button[] boutonsMode = new Button[4];
		private final Button[] boutonsCombat = new Button[4];
		private int mode, combat;

		Ecran(DragonroyalmontureEntity.Monture d) {
			super(new StringTextComponent("Ton dragon"));
			this.dragon = d;
			this.MODES = MODES_DRAGON;
			this.mode = d.getMode();
			this.combat = d.getCombat();
		}

		Ecran(LivingEntity e) {
			super(new StringTextComponent(((FamilierGerable) e).nomFamilier()));
			this.dragon = e;
			this.MODES = ((FamilierGerable) e).nomsModes();
			this.mode = ((FamilierGerable) e).getMode();
			this.combat = ((FamilierGerable) e).getCombat();
		}

		@Override
		protected void init() {
			int x = this.width / 2;
			int y = this.height / 2 - 92;
			for (int i = 0; i < 4; i++) {
				final int n = i;
				boutonsMode[i] = this.addButton(new Button(x - 205, y + 40 + i * 24, 200, 20, StringTextComponent.EMPTY, b -> {
					envoyer(n);
					this.mode = n;
					textes();
				}));
				boutonsCombat[i] = this.addButton(new Button(x + 5, y + 40 + i * 24, 200, 20, StringTextComponent.EMPTY, b -> {
					envoyer(10 + n);
					this.combat = n;
					textes();
				}));
			}
			this.addButton(new Button(x - 100, y + 146, 200, 20, new StringTextComponent("Viens ici !"), b -> {
				envoyer(DragonOrdres.RAPPEL);
				this.mode = 0;
				this.closeScreen();
			}));
			this.addButton(new Button(x - 100, y + 172, 200, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
			this.addButton(new Button(x - 205, y + 172, 100, 20, new StringTextComponent("< Précédent"), b -> changer(-1)));
			this.addButton(new Button(x + 105, y + 172, 100, 20, new StringTextComponent("Suivant >"), b -> changer(1)));
			textes();
		}

		private void textes() {
			for (int i = 0; i < 4; i++) {
				boutonsMode[i].setMessage(new StringTextComponent((i == mode ? TextFormatting.GOLD + "> " : "") + MODES[i]));
				boutonsCombat[i].setMessage(new StringTextComponent((i == combat ? TextFormatting.GOLD + "> " : "") + COMBATS[i]));
			}
		}

		/** Passe au familier precedent / suivant (dragon, rats, vautours...), sans quitter le menu. */
		private void changer(int sens) {
			List<LivingEntity> l = mesFamiliers(this.minecraft);
			if (l.size() < 2)
				return;
			int i = l.indexOf(this.dragon);
			ouvrirFamilier(l.get(Math.floorMod(i + sens, l.size())));
		}

		private void envoyer(int action) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new DragonOrdres.Ordre(this.dragon.getEntityId(), action));
		}

		@Override
		public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
			this.renderBackground(ms);
			int x = this.width / 2;
			int y = this.height / 2 - 92;
			String nom = this.dragon.hasCustomName() ? this.dragon.getCustomName().getString() : this.title.getString();
			drawCenteredString(ms, this.font, TextFormatting.GOLD + nom, x, y, 0xFFFFFF);
			String croissance = this.dragon instanceof DragonroyalmontureEntity.Monture
					? "Croissance " + (int) (((DragonroyalmontureEntity.Monture) this.dragon).croissance() * 100) + " %   -   "
					: "";
			drawCenteredString(ms, this.font,
					croissance + "Vie " + (int) this.dragon.getHealth() + " / " + (int) this.dragon.getMaxHealth() + "   -   à "
							+ (int) this.dragon.getDistance(this.minecraft.player) + " blocs",
					x, y + 12, 0xCCCCCC);
			List<LivingEntity> tous = mesFamiliers(this.minecraft);
			if (tous.size() > 1)
				drawCenteredString(ms, this.font, TextFormatting.GRAY + "Familier " + (tous.indexOf(this.dragon) + 1) + " sur " + tous.size(), x, y - 12, 0xFFFFFF);
			drawCenteredString(ms, this.font, TextFormatting.AQUA + "Déplacement", x - 105, y + 28, 0xFFFFFF);
			drawCenteredString(ms, this.font, TextFormatting.RED + "Combat", x + 105, y + 28, 0xFFFFFF);
			super.render(ms, mouseX, mouseY, partialTicks);
		}

		@Override
		public void tick() {
			if (!this.dragon.isAlive())
				this.closeScreen();
		}

		@Override
		public boolean isPauseScreen() {
			return false;
		}
	}
}
