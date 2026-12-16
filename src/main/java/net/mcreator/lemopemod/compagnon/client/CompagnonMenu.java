package net.mcreator.lemopemod.compagnon.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.compagnon.CompagnonModule;
import net.mcreator.lemopemod.compagnon.Compagnon;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Menu du collier Ligavox : l'etat d'un compagnon, ses 4 attitudes (avec une ligne d'explication) et ses actions.
 */
@OnlyIn(Dist.CLIENT)
public class CompagnonMenu extends Screen {
	private final int entite;
	private int ordre, tenues;
	private boolean armure, tache;
	private String nom, infos;
	private final Button[] boutons = new Button[Compagnon.ORDRES.length];
	private Button tenue, retirer, annuler;
	private int rafraichir;

	private CompagnonMenu(int entite, int ordre, String nom, String infos, int tenues, boolean armure, boolean tache) {
		super(new StringTextComponent(nom));
		this.entite = entite;
		maj(ordre, nom, infos, tenues, armure, tache);
	}

	private void maj(int ordre, String nom, String infos, int tenues, boolean armure, boolean tache) {
		this.ordre = ordre;
		this.nom = nom;
		this.infos = infos;
		this.tenues = tenues;
		this.armure = armure;
		this.tache = tache;
	}

	public static void recevoir(int entite, int ordre, String nom, String infos, int tenues, boolean armure, boolean tache) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof CompagnonMenu && ((CompagnonMenu) mc.currentScreen).entite == entite) {
			CompagnonMenu m = (CompagnonMenu) mc.currentScreen;
			m.maj(ordre, nom, infos, tenues, armure, tache);
			m.textes();
		} else
			mc.displayGuiScreen(new CompagnonMenu(entite, ordre, nom, infos, tenues, armure, tache));
	}

	private int haut() {
		return this.height / 2 - 120;
	}

	@Override
	protected void init() {
		int x = this.width / 2;
		int y = haut() + 60;
		for (int i = 0; i < boutons.length; i++) {
			final int n = i;
			int col = i % 2, lig = i / 2;
			boutons[i] = this.addButton(new Button(x - 154 + col * 156, y + lig * 22, 152, 20, StringTextComponent.EMPTY,
					b -> CompagnonModule.ordonner(this.entite, n)));
		}
		int bas = y + 2 * 22 + 18;
		this.addButton(new Button(x - 154, bas, 152, 20, new StringTextComponent("Viens ici !"), b -> CompagnonModule.ordonner(this.entite, Compagnon.VIENS)));
		this.addButton(new Button(x + 2, bas, 152, 20, new StringTextComponent("Ouvrir son sac"), b -> CompagnonModule.ordonner(this.entite, Compagnon.SAC)));
		this.tenue = this.addButton(new Button(x - 154, bas + 22, 152, 20, new StringTextComponent("Changer de tenue"),
				b -> CompagnonModule.ordonner(this.entite, Compagnon.TENUE_SUIVANTE)));
		this.retirer = this.addButton(new Button(x + 2, bas + 22, 152, 20, new StringTextComponent("Retirer son armure"),
				b -> CompagnonModule.ordonner(this.entite, Compagnon.RETIRER_ARMURE)));
		this.annuler = this.addButton(new Button(x - 154, bas + 44, 152, 20, new StringTextComponent("Annuler la tâche"),
				b -> CompagnonModule.ordonner(this.entite, Compagnon.ANNULER_TACHE)));
		this.addButton(new Button(x + 2, bas + 44, 152, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
		textes();
	}

	private void textes() {
		for (int i = 0; i < boutons.length; i++)
			if (boutons[i] != null)
				boutons[i].setMessage(new StringTextComponent((i == this.ordre ? TextFormatting.GOLD + "> " : "") + Compagnon.ORDRES[i]));
		if (this.tenue != null)
			this.tenue.active = this.tenues > 1 && !this.armure;
		if (this.retirer != null)
			this.retirer.active = this.armure;
		if (this.annuler != null)
			this.annuler.active = this.tache;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		this.renderBackground(ms);
		int x = this.width / 2;
		int y = haut();
		drawCenteredString(ms, this.font, TextFormatting.GOLD + this.nom + TextFormatting.GRAY + " - Ligavox", x, y, 0xFFFFFF);
		String[] l = this.infos.split("\n");
		for (int i = 0; i < l.length && i < 4; i++)
			drawCenteredString(ms, this.font, l[i], x, y + 12 + i * 10, 0xD8D8D8);
		super.render(ms, mx, my, pt);
		// explication de l'attitude survolee (sinon de l'attitude en cours)
		int a = this.ordre;
		for (int i = 0; i < boutons.length; i++)
			if (boutons[i] != null && boutons[i].isHovered())
				a = i;
		if (a >= 0 && a < Compagnon.AIDE_ORDRES.length)
			drawCenteredString(ms, this.font, TextFormatting.YELLOW + Compagnon.AIDE_ORDRES[a], x, haut() + 60 + 2 * 22 + 4, 0xFFFFFF);
		drawCenteredString(ms, this.font, TextFormatting.DARK_GRAY + "Vise un arbre, un filon, un champ, un coffre ou une créature et fais clic droit.", x,
				haut() + 60 + 2 * 22 + 18 + 3 * 22 + 6, 0xFFFFFF);
	}

	@Override
	public void tick() {
		if (++this.rafraichir % 20 == 0)
			CompagnonModule.demander(this.entite);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
