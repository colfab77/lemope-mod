package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.invocation.OrdresReseau;
import net.mcreator.lemopemod.invocation.Invocations;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Menu des ordres d'une invocation de nécromancien (même style que le menu du dragon) :
 * Maj + clic droit sur ton Mini Squelette ou ton loup. L'ordre actuel est marqué d'un « > » doré.
 */
@OnlyIn(Dist.CLIENT)
public class OrdresScreen extends Screen {
	private final Entity cible;
	private Button[] boutons;
	private int mode;

	public OrdresScreen(Entity cible) {
		super(new StringTextComponent("Ordres"));
		this.cible = cible;
		this.mode = cible.getPersistentData().getInt(Invocations.MODE);
	}

	public static void ouvrir(Entity cible) {
		Minecraft.getInstance().displayGuiScreen(new OrdresScreen(cible));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		int n = Invocations.NOMS_SOLDAT.length;
		int x = this.width / 2;
		int y = this.height / 2 - 100;
		boutons = new Button[n];
		for (int i = 0; i < n; i++) {
			final int m = i;
			boutons[i] = this.addButton(new Button(x - 100, y + 40 + i * 24, 200, 20, StringTextComponent.EMPTY, b -> {
				OrdresReseau.envoyer(this.cible.getEntityId(), m);
				this.mode = m;
				this.cible.getPersistentData().putInt(Invocations.MODE, m);
				textes();
			}));
		}
		int bas = y + 40 + n * 24 + 4;
		this.addButton(new Button(x - 100, bas, 98, 20, new StringTextComponent("Viens ici !"), b -> {
			OrdresReseau.envoyer(this.cible.getEntityId(), Invocations.RAPPEL);
			this.closeScreen();
		}));
		this.addButton(new Button(x + 2, bas, 98, 20, new StringTextComponent(TextFormatting.RED + "Renvoyer"), b -> {
			OrdresReseau.envoyer(this.cible.getEntityId(), Invocations.RENVOYER);
			this.closeScreen();
		}));
		this.addButton(new Button(x - 100, bas + 24, 200, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
		textes();
	}

	private void textes() {
		if (boutons == null)
			return;
		for (int i = 0; i < boutons.length; i++)
			boutons[i].setMessage(new StringTextComponent((i == mode ? TextFormatting.GOLD + "> " : "") + Invocations.NOMS_SOLDAT[i]));
	}

	@Override
	public void tick() {
		if (!this.cible.isAlive() || this.minecraft == null || this.minecraft.player == null
				|| this.minecraft.player.getDistanceSq(this.cible) > 64 * 64)
			this.closeScreen();
	}

	@Override
	public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(ms);
		int x = this.width / 2;
		int y = this.height / 2 - 100;
		String nom = this.cible.hasCustomName() ? this.cible.getCustomName().getString() : this.cible.getType().getName().getString();
		drawCenteredString(ms, this.font, TextFormatting.GOLD + nom, x, y, 0xFFFFFF);
		if (this.cible instanceof LivingEntity) {
			LivingEntity l = (LivingEntity) this.cible;
			drawCenteredString(ms, this.font, "Vie " + (int) Math.ceil(l.getHealth()) + " / " + (int) l.getMaxHealth(), x, y + 12, 0xCCCCCC);
		}
		drawCenteredString(ms, this.font, TextFormatting.AQUA + "Que doit-il faire ?", x, y + 28, 0xFFFFFF);
		int aide = this.mode;
		for (int i = 0; boutons != null && i < boutons.length; i++)
			if (boutons[i].isMouseOver(mouseX, mouseY))
				aide = i;
		if (aide >= 0 && aide < Invocations.AIDE_SOLDAT.length)
			drawCenteredString(ms, this.font, TextFormatting.GRAY + Invocations.AIDE_SOLDAT[aide], x, y + 40 + boutons.length * 24 + 52, 0xFFFFFF);
		super.render(ms, mouseX, mouseY, partialTicks);
	}
}
