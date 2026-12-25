package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.agriculture.RucheTE;
import net.mcreator.lemopemod.agriculture.InsecteItem;
import net.mcreator.lemopemod.agriculture.Insecte;
import net.mcreator.lemopemod.agriculture.Fleurs;
import net.mcreator.lemopemod.agriculture.Apiculture;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre de la ruche : colonie, cadres, produits, et un tableau de bord de ce qui va et ne va pas. */
@OnlyIn(Dist.CLIENT)
public class RucheScreen extends LemopeScreen<Apiculture.RucheMenu> {
	private static final int VERT = 0xFF7BD35A, ROUGE = 0xFFFF6A5A, JAUNE = 0xFFF2C84A;

	private final boolean vitre;

	public RucheScreen(Apiculture.RucheMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.HERBIER, title.getString(), 196, 210);
		vitre = "Insectarium".equals(title.getString());
		hint(RucheTE.REINE, vitre ? "Femelle : attrape-la au filet" : "Reine : attrape-la au filet");
		hint(RucheTE.MALE, "Mâle de la même famille");
		for (int i = 0; i < RucheTE.NB_CADRES; i++)
			hint(RucheTE.CADRE0 + i, "Cadre : + de production");
		highlight(RucheTE.REINE);
	}

	private int d(int i) {
		return container.data.get(i);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.small(ms, font, vitre ? "Femelle" : "Reine", vitre ? 5 : 9, 13, theme.muted);
		LemopeUI.small(ms, font, "Mâle", 11, 41, theme.muted);
		LemopeUI.small(ms, font, "Cadres", 32, 9, theme.muted);
		LemopeUI.small(ms, font, "Produits", 148, 9, theme.muted);
		// cadre d'information
		LemopeUI.rect(ms, 57, 17, 74, 72, 0x55000000);
		LemopeUI.outline(ms, 57, 17, 74, 72, theme.slotEdge);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		ItemStack reine = container.reine();
		Insecte e = InsecteItem.espece(reine);
		RucheTE.Etat etat = RucheTE.Etat.values()[Math.max(0, Math.min(RucheTE.Etat.values().length - 1, d(1)))];
		int x = 60, y = 20;
		LemopeUI.small(ms, font, e == null ? "Aucune colonie" : e.nom, x, y, e == null ? theme.muted : 0xFF000000 | e.couleur);
		y += 9;
		int couleurEtat = etat == RucheTE.Etat.TRAVAIL ? VERT : etat == RucheTE.Etat.NUIT || etat == RucheTE.Etat.JOUR || etat == RucheTE.Etat.PLUIE ? JAUNE : ROUGE;
		for (String l : LemopeUI.wrap(font, etat.nom, 92)) {
			LemopeUI.small(ms, font, l, x, y, couleurEtat);
			y += 8;
		}
		y = Math.max(y + 2, 47);
		if (e != null) {
			boolean assez = d(2) >= d(3);
			LemopeUI.small(ms, font, "Nourriture " + d(2) + "/" + d(3), x, y, assez ? VERT : ROUGE);
			LemopeUI.small(ms, font, "Diversité " + d(4), x, y + 8, theme.text);
			boolean okClimat = Math.abs(d(5) - e.climat) <= InsecteItem.tol(reine);
			boolean okHum = Math.abs(d(6) - e.humidite) <= InsecteItem.tol(reine);
			LemopeUI.small(ms, font, Insecte.CLIMATS[Math.min(3, d(5))] + ", " + Insecte.HUMIDITES[Math.min(2, d(6))].toLowerCase(), x, y + 16,
					okClimat && okHum ? VERT : ROUGE);
			LemopeUI.small(ms, font, "Production " + d(7) + " %", x, y + 24, d(7) > 0 ? JAUNE : theme.muted);
			if (d(8) > 0)
				LemopeUI.small(ms, font, d(8) + " maison(s) voisine(s)", x, y + 32, theme.muted);
		}
		// barres : travail en cours et vie de la reine
		LemopeUI.small(ms, font, "Travail", 8, 92, theme.muted);
		LemopeUI.bar(ms, 40, 93, 88, 4, d(0) / 100.0, 0xFFFFE08A, theme.accent, 0xFF9A7420, 0xFF1A140A);
		if (e != null && RucheTE.fecondee(reine)) {
			int vie = InsecteItem.dureeVie(reine);
			double reste = 1 - RucheTE.age(reine) / (double) vie;
			LemopeUI.small(ms, font, "Vie", 8, 101, theme.muted);
			LemopeUI.bar(ms, 40, 102, 88, 4, reste, 0xFFB8F59A, 0xFF6FBF4A, 0xFF35501C, 0xFF1A140A);
		}
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		if (isOver(mouseX, mouseY, 57, 17, 74, 72)) {
			RucheTE.Etat etat = RucheTE.Etat.values()[Math.max(0, Math.min(RucheTE.Etat.values().length - 1, d(1)))];
			List<ITextComponent> l = new ArrayList<>();
			l.add(new StringTextComponent("§e" + etat.nom));
			for (String s : LemopeUI.wrap(font, etat.aide, 180))
				l.add(new StringTextComponent("§7" + s));
			Insecte e = InsecteItem.espece(container.reine());
			if (e != null) {
				StringBuilder n = new StringBuilder();
				for (Fleurs.Famille f : e.nourriture)
					n.append(n.length() == 0 ? "" : ", ").append(f.nom.toLowerCase());
				l.add(new StringTextComponent("§aMange : " + n));
				l.add(new StringTextComponent("§aFleurs dominantes : " + Fleurs.Famille.values()[Math.min(Fleurs.Famille.values().length - 1, d(9))].nom));
				l.add(new StringTextComponent("§8Plus de fleurs différentes = plus de produits."));
				l.add(new StringTextComponent("§8Trop de ruches ou d'insectariums proches = concurrence."));
			}
			net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, mouseX, mouseY, width, height, 220, font);
		} else if (isOver(mouseX, mouseY, 40, 99, 88, 10) && InsecteItem.espece(container.reine()) != null) {
			ItemStack r = container.reine();
			int reste = Math.max(0, InsecteItem.dureeVie(r) - RucheTE.age(r));
			renderTooltip(ms, new StringTextComponent("Encore environ " + (reste * RucheTE.CYCLE / 20 / 60 + 1) + " min de travail"), mouseX, mouseY);
		}
	}
}
