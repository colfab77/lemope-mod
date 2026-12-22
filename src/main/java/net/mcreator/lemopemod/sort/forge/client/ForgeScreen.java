package net.mcreator.lemopemod.sort.forge.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.sort.forge.Recette;
import net.mcreator.lemopemod.sort.forge.GlypheNecro;
import net.mcreator.lemopemod.sort.forge.ForgeObjets;
import net.mcreator.lemopemod.sort.forge.ForgeGui;
import net.mcreator.lemopemod.sort.client.RoueSortsClient;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;
import java.util.ArrayList;

/**
 * L'écran de la forge : à gauche les glyphes (clic = ajouter), en dessous la formule de 5 cases (clic = retirer),
 * à droite ce que fait le sort, son prix et sa recharge, puis le livre et le bouton Forger.
 */
@OnlyIn(Dist.CLIENT)
public class ForgeScreen extends LemopeScreen<ForgeGui.Menu> {
	private static final GlypheNecro.Type[] LIGNES = {GlypheNecro.Type.FORME, GlypheNecro.Type.EFFET, GlypheNecro.Type.RITE};
	private static final String[] TITRES = {"Forme", "Effets (1 ou 2)", "Rites"};
	private static final int GX = 9, GY = 15, PAS_Y = 27, CASE = 19, FX = 9, FY = 91, DX = 127, DL = 114;

	private int formule = 0;
	private String message = "";
	private long messageFin;
	private TextFieldWidget nom;
	private LemopeButton forger;
	private ItemStack vu = ItemStack.EMPTY;

	public ForgeScreen(ForgeGui.Menu menu, PlayerInventory inv, ITextComponent titre) {
		super(menu, inv, titre, Theme.NECROMANCIE, "Forge des sorts", 250, 214);
		hint(ForgeGui.LIVRE, "Un livre vierge, ou un Grimoire forgé à regraver");
		highlight(ForgeGui.LIVRE);
	}

	@Override
	protected void addWidgets() {
		String texte = nom == null ? "" : nom.getText();
		nom = new TextFieldWidget(font, guiLeft + DX, guiTop + 74, DL, 13, new StringTextComponent("Nom du sort"));
		nom.setMaxStringLength(Recette.NOM_MAX);
		nom.setText(texte);
		this.children.add(nom);
		forger = new LemopeButton(guiLeft + DX + 23, guiTop + 91, DL - 23, 16, "Forger", LemopeButton.Style.PRINCIPAL, theme, b -> valider());
		this.addButton(forger);
		button(ForgeGui.BOUTON_ROUE, 6, 118, 31, "Roue", LemopeButton.Style.PRINCIPAL).tooltip = "Revenir à la roue des sorts";
	}

	private void valider() {
		String erreur = Recette.erreur(formule);
		if (erreur == null && container.stackIn(ForgeGui.LIVRE).isEmpty())
			erreur = "Pose un livre vierge.";
		if (erreur != null)
			dire(erreur);
		else
			ForgeObjets.envoyer(container.windowId, formule, nom.getText());
	}

	private void dire(String m) {
		message = m;
		messageFin = System.currentTimeMillis() + 2500;
	}

	@Override
	public void tick() {
		super.tick();
		nom.tick();
		// un Grimoire forgé posé dans la case : on relit sa formule pour la modifier
		ItemStack s = container.stackIn(ForgeGui.LIVRE);
		if (s != vu) {
			vu = s;
			Recette r = ForgeObjets.recette(s);
			if (r != null) {
				formule = r.glyphes;
				nom.setText(r.nom);
			}
		}
	}

	// ------------------------------------------------------------ souris et clavier

	private static List<GlypheNecro> ligne(int l) {
		List<GlypheNecro> r = new ArrayList<>();
		for (GlypheNecro g : GlypheNecro.TOUS)
			if (g.type == LIGNES[l])
				r.add(g);
		return r;
	}

	/** Le glyphe sous la souris, dans la palette. */
	private GlypheNecro palette(int mx, int my) {
		for (int l = 0; l < 3; l++) {
			List<GlypheNecro> g = ligne(l);
			for (int i = 0; i < g.size(); i++)
				if (isOver(mx, my, GX + i * CASE, GY + l * PAS_Y, 18, 18))
					return g.get(i);
		}
		return null;
	}

	/** Le glyphe sous la souris, dans la formule. */
	private GlypheNecro dansFormule(int mx, int my) {
		List<GlypheNecro> g = Recette.liste(formule);
		for (int i = 0; i < g.size(); i++)
			if (isOver(mx, my, FX + i * 22, FY, 18, 18))
				return g.get(i);
		return null;
	}

	private static boolean connu(GlypheNecro g) {
		return (RoueSortsClient.glyphes & g.bit()) != 0;
	}

	private void ajouter(GlypheNecro g) {
		if (!connu(g) && !minecraft.player.abilities.isCreativeMode) {
			dire("Glyphe inconnu.");
			return;
		}
		int f = formule;
		if ((f & g.bit()) != 0) {
			retirer(g);
			return;
		}
		int effets = 0;
		for (GlypheNecro x : Recette.liste(formule)) {
			if (x.type == GlypheNecro.Type.FORME && g.type == GlypheNecro.Type.FORME)
				f &= ~x.bit(); // une nouvelle forme remplace l'ancienne
			if (x.type == GlypheNecro.Type.EFFET)
				effets++;
		}
		f |= g.bit();
		if ((f & GlypheNecro.FOURCHE.bit()) != 0 && g != GlypheNecro.FOURCHE && g.type == GlypheNecro.Type.FORME && g != GlypheNecro.ORBE)
			f &= ~GlypheNecro.FOURCHE.bit();
		if (g.type == GlypheNecro.Type.EFFET && effets >= 2)
			dire("2 effets au plus.");
		else if (Recette.liste(f).size() > Recette.CASES)
			dire("La formule est pleine.");
		else if (g == GlypheNecro.FOURCHE && (f & GlypheNecro.ORBE.bit()) == 0)
			dire("Fourche va avec l'Orbe.");
		else
			formule = f;
		clic(1F);
	}

	private void retirer(GlypheNecro g) {
		formule &= ~g.bit();
		if (g == GlypheNecro.ORBE)
			formule &= ~GlypheNecro.FOURCHE.bit();
		clic(0.7F);
	}

	private void clic(float ton) {
		minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, ton));
	}

	/** Pour l'essai visuel : montrer une formule. */
	public void montrer(int glyphes, String n) {
		formule = glyphes;
		nom.setText(n);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		GlypheNecro g = palette((int) mx, (int) my);
		if (g != null) {
			ajouter(g);
			return true;
		}
		g = dansFormule((int) mx, (int) my);
		if (g != null) {
			retirer(g);
			return true;
		}
		nom.mouseClicked(mx, my, bouton);
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		// pendant qu'on écrit le nom, la touche d'inventaire ne ferme pas la fenêtre (Échap oui)
		if (key != 256 && nom.isFocused()) {
			nom.keyPressed(key, scan, mods);
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public boolean charTyped(char c, int mods) {
		return nom.isFocused() ? nom.charTyped(c, mods) : super.charTyped(c, mods);
	}

	// ------------------------------------------------------------ dessin

	private void image(MatrixStack ms, String tex, int x, int y, int t) {
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/" + tex + ".png"));
		blit(ms, x, y, 0, 0, t, t, t, t);
	}

	private void glyphe(MatrixStack ms, GlypheNecro g, int x, int y, boolean clair) {
		RenderSystem.color4f(1, 1, 1, 1);
		image(ms, "items/" + g.objet(), x, y, 16);
		if (!clair)
			LemopeUI.rect(ms, x, y, 16, 16, 0xC00A0303);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// le cercle runique du sort tourne derrière la description, à la couleur de son effet
		Recette r = new Recette(formule, "-");
		GlypheNecro c = r.effet(0) != null ? r.effet(0) : GlypheNecro.PUISSANCE;
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableAlphaTest();
		RenderSystem.alphaFunc(516, 0.01F);
		ms.push();
		ms.translate(DX + DL / 2F, 39, 0);
		ms.rotate(Vector3f.ZP.rotationDegrees((System.currentTimeMillis() % 36000L) / 100F));
		RenderSystem.color4f(c.r(), c.v(), c.b(), 0.22F);
		image(ms, "entities/necro/cercle", -31, -31, 62);
		ms.pop();
		RenderSystem.defaultAlphaFunc();
		RenderSystem.color4f(1, 1, 1, 1);

		GlypheNecro sous = palette(mouseX, mouseY);
		for (int l = 0; l < 3; l++) {
			List<GlypheNecro> g = ligne(l);
			for (int i = 0; i < g.size(); i++) {
				int x = GX + i * CASE, y = GY + l * PAS_Y;
				LemopeUI.slot(ms, x, y, theme, (formule & g.get(i).bit()) != 0 || g.get(i) == sous);
				glyphe(ms, g.get(i), x + 1, y + 1, connu(g.get(i)));
			}
		}
		List<GlypheNecro> f = Recette.liste(formule);
		for (int i = 0; i < Recette.CASES; i++) {
			int x = FX + i * 22;
			if (i > 0)
				LemopeUI.rect(ms, x - 4, FY + 8, 4, 2, i < f.size() ? theme.accent : theme.frameDark);
			LemopeUI.slot(ms, x, FY, theme, i < f.size());
			if (i < f.size())
				glyphe(ms, f.get(i), x + 1, FY + 1, true);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		for (int l = 0; l < 3; l++)
			LemopeUI.small(ms, font, TITRES[l], GX, GY - 7 + l * PAS_Y, theme.muted);
		GlypheNecro g = palette(mouseX, mouseY);
		if (g == null)
			g = dansFormule(mouseX, mouseY);
		if (g != null)
			fiche(ms, g);
		else
			resume(ms);
	}

	private int paragraphe(MatrixStack ms, String s, int y, int couleur) {
		for (String l : LemopeUI.wrap(font, s, (int) (DL / 0.75F))) {
			LemopeUI.small(ms, font, l, DX, y, couleur);
			y += 8;
		}
		return y + 1;
	}

	private void fiche(MatrixStack ms, GlypheNecro g) {
		LemopeUI.text(ms, font, g.nom, DX, 9, theme.accent);
		int y = paragraphe(ms, g.type == GlypheNecro.Type.RITE ? "Mana x" + String.valueOf(g.facteur).replace('.', ',') : g.mana + " mana", 20, theme.muted);
		y = paragraphe(ms, g.description, y, theme.text);
		if (!connu(g))
			paragraphe(ms, "Inconnu. " + g.source, y + 2, 0xFFE07070);
	}

	private void resume(MatrixStack ms) {
		String erreur = Recette.erreur(formule);
		if (System.currentTimeMillis() < messageFin)
			LemopeUI.small(ms, font, message, DX, 65, 0xFFE07070);
		if (erreur != null) {
			LemopeUI.text(ms, font, "Ta formule", DX, 9, theme.accent);
			paragraphe(ms, formule == 0 ? "Clique sur une forme, puis un effet. Ajoute des rites pour le renforcer." : erreur, 21, theme.text);
			return;
		}
		Recette r = new Recette(formule, "-");
		int mana = Recette.mana(formule), max = net.mcreator.lemopemod.procedures.MananecromancienProcedure.max(minecraft.player);
		LemopeUI.text(ms, font, mana + " mana", DX, 9, mana > max ? 0xFFE07070 : theme.accent);
		LemopeUI.textRight(ms, font, String.format(java.util.Locale.FRANCE, "%.1f s", Recette.recharge(formule) / 20F), DX + DL, 9, theme.muted);
		int y = 21;
		for (int i = 0; i < 2; i++)
			if (r.effet(i) != null)
				y = paragraphe(ms, Recette.phrase(r.forme(), r.effet(i)), y, theme.text);
		if (mana > max)
			paragraphe(ms, "Trop cher pour ta réserve (" + max + ").", y, 0xFFE07070);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		RenderSystem.disableDepthTest();
		nom.render(ms, mouseX, mouseY, 0);
		// le nom que le sort prendra si on n'écrit rien
		if (nom.getText().isEmpty() && !nom.isFocused())
			LemopeUI.small(ms, font, Recette.erreur(formule) == null ? Recette.nomAuto(formule) : "Nom du sort", guiLeft + DX + 4, guiTop + 78, theme.muted);
		RenderSystem.enableDepthTest();
	}
}
