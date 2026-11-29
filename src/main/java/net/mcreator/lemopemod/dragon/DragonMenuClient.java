package net.mcreator.lemopemod.dragon;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.entity.projectile.ProjectileHelper;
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
				mc.player.getBoundingBox().grow(96), e -> e instanceof DragonroyalmontureEntity.Monture
						&& ((DragonroyalmontureEntity.Monture) e).isOwner(mc.player));
		if (vise != null) {
			ouvrir((DragonroyalmontureEntity.Monture) vise.getEntity());
			return;
		}
		List<DragonroyalmontureEntity.Monture> l = mc.world.getEntitiesWithinAABB(DragonroyalmontureEntity.Monture.class,
				new AxisAlignedBB(mc.player.getPosition()).grow(128), d -> d.isOwner(mc.player));
		DragonroyalmontureEntity.Monture proche = null;
		for (DragonroyalmontureEntity.Monture d : l)
			if (proche == null || d.getDistanceSq(mc.player) < proche.getDistanceSq(mc.player))
				proche = d;
		if (proche != null)
			ouvrir(proche);
		else
			mc.player.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Aucun de tes dragons n'est assez près."), true);
	}

	public static void ouvrir(DragonroyalmontureEntity.Monture d) {
		Minecraft.getInstance().displayGuiScreen(new Ecran(d));
	}

	static class Ecran extends Screen {
		private static final String[] MODES = {"Me suivre au sol", "Me suivre en volant", "Rester ici (couché)", "Se promener"};
		private static final String[] COMBATS = {"Passif", "Me défendre et attaquer ma cible", "Attaquer les monstres", "Attaquer tout (sauf moi)"};
		private final DragonroyalmontureEntity.Monture dragon;
		private final Button[] boutonsMode = new Button[4];
		private final Button[] boutonsCombat = new Button[4];
		private int mode, combat;

		Ecran(DragonroyalmontureEntity.Monture d) {
			super(new StringTextComponent("Ton dragon"));
			this.dragon = d;
			this.mode = d.getMode();
			this.combat = d.getCombat();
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
				this.mode = DragonroyalmontureEntity.Monture.SUIVRE;
				this.closeScreen();
			}));
			this.addButton(new Button(x - 100, y + 172, 200, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
			textes();
		}

		private void textes() {
			for (int i = 0; i < 4; i++) {
				boutonsMode[i].setMessage(new StringTextComponent((i == mode ? TextFormatting.GOLD + "> " : "") + MODES[i]));
				boutonsCombat[i].setMessage(new StringTextComponent((i == combat ? TextFormatting.GOLD + "> " : "") + COMBATS[i]));
			}
		}

		private void envoyer(int action) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new DragonOrdres.Ordre(this.dragon.getEntityId(), action));
		}

		@Override
		public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
			this.renderBackground(ms);
			int x = this.width / 2;
			int y = this.height / 2 - 92;
			String nom = this.dragon.hasCustomName() ? this.dragon.getCustomName().getString() : "Ton dragon";
			drawCenteredString(ms, this.font, TextFormatting.GOLD + nom, x, y, 0xFFFFFF);
			drawCenteredString(ms, this.font,
					"Croissance " + (int) (this.dragon.croissance() * 100) + " %   -   Vie " + (int) this.dragon.getHealth() + " / "
							+ (int) this.dragon.getMaxHealth() + "   -   à " + (int) this.dragon.getDistance(this.minecraft.player) + " blocs",
					x, y + 12, 0xCCCCCC);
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
