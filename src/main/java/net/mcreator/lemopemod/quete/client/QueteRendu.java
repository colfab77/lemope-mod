package net.mcreator.lemopemod.quete.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.gui.FontRenderer;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Dessin commun au dialogue et au journal : la liste des objectifs et la ligne des recompenses. */
@OnlyIn(Dist.CLIENT)
final class QueteRendu {
	/** Objet survole par la souris (pour l'info-bulle), remis a vide a chaque image. */
	static ItemStack survol = ItemStack.EMPTY;

	private QueteRendu() {
	}

	static ItemStack objet(String id, int n) {
		ResourceLocation r = ResourceLocation.tryCreate(id);
		Item it = r == null ? null : ForgeRegistries.ITEMS.getValue(r);
		return it == null ? ItemStack.EMPTY : new ItemStack(it, Math.max(1, n));
	}

	static int hauteurObjectifs(CompoundNBT q) {
		return q.getList("objs", 10).size() * 14;
	}

	/** Une ligne par objectif : case cochee, texte, barre et compteur. Renvoie la hauteur utilisee. */
	static int objectifs(MatrixStack ms, FontRenderer font, ItemRenderer items, CompoundNBT q, int x, int y, int w, Theme t, boolean progression,
			int mx, int my) {
		ListNBT l = q.getList("objs", 10);
		int yy = y;
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT o = l.getCompound(i);
			int c = o.getInt("c"), n = Math.max(1, o.getInt("n"));
			boolean fait = c >= n;
			boolean affiche = t == Theme.PARCHEMIN;
			int tx = x;
			if (!affiche) {
				// case
				LemopeUI.rect(ms, x, yy + 1, 8, 8, 0xFF000000);
				LemopeUI.rect(ms, x + 1, yy + 2, 6, 6, fait ? Theme.OR : t.slotBg);
				if (fait)
					LemopeUI.rect(ms, x + 2, yy + 3, 4, 4, Theme.OR_CLAIR);
				tx = x + 12;
			}
			ItemStack st = o.contains("objet") ? objet(o.getString("objet"), n) : ItemStack.EMPTY;
			if (!st.isEmpty()) {
				ms.push();
				// petite icone de l'objet a apporter
				items.renderItemAndEffectIntoGUI(st, tx - 1, yy - 4);
				ms.pop();
				if (mx >= tx - 1 && my >= yy - 4 && mx < tx + 15 && my < yy + 12)
					survol = st;
				tx += 17;
			}
			String compteur = c + "/" + n;
			int cw = font.getStringWidth(compteur);
			String texte = o.getString("t");
			// sur une affiche, l'icone dit deja « apporter » : on garde la place pour le nom
			if (affiche && !st.isEmpty())
				texte = texte.replaceFirst(" \\(.*\\)$", "");
			if (affiche && !st.isEmpty() && texte.startsWith("Apporter ")) {
				texte = texte.substring(9).replaceFirst("^(des |de la |du |de l'|un |une )", "");
				texte = texte.substring(0, 1).toUpperCase() + texte.substring(1);
			}
			int maxw = w - (tx - x) - cw - (progression ? 36 : 6);
			texte = LemopeUI.couper(font, texte, maxw);
			font.drawString(ms, texte, tx, yy + 1, fait ? t.muted : t.text);
			if (progression)
				LemopeUI.bar(ms, x + w - cw - 34, yy + 3, 28, 4, (double) c / n, Theme.OR_CLAIR, Theme.OR, Theme.OR_SOMBRE, t.slotBg);
			font.drawString(ms, compteur, x + w - cw, yy + 1, fait ? Theme.OR : t.muted);
			yy += 14;
		}
		return yy - y;
	}

	/** Un texte de couleur : clair et ombre sur fond sombre, fonce et net sur fond clair. */
	static void vif(MatrixStack ms, FontRenderer font, String s, int x, int y, int surSombre, int surClair, Theme t) {
		if (t == Theme.TORTUES || t == Theme.PARCHEMIN)
			font.drawString(ms, s, x, y, surClair);
		else
			font.drawStringWithShadow(ms, s, x, y, surSombre);
	}

	/** Icones des objets donnes, puis l'experience et la reputation. */
	static void recompenses(MatrixStack ms, FontRenderer font, ItemRenderer items, CompoundNBT q, int x, int y, Theme t, int mx, int my) {
		ListNBT l = q.getList("recomp", 10);
		int xx = x;
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT r = l.getCompound(i);
			ItemStack st = objet(r.getString("id"), r.getInt("n"));
			if (st.isEmpty())
				continue;
			LemopeUI.slot(ms, xx, y, t, false);
			items.renderItemAndEffectIntoGUI(st, xx + 1, y + 1);
			items.renderItemOverlayIntoGUI(font, st, xx + 1, y + 1, r.getInt("n") > 1 ? String.valueOf(r.getInt("n")) : null);
			if (mx >= xx && my >= y && mx < xx + 18 && my < y + 18)
				survol = st;
			xx += 20;
		}
		int ty = y + 5;
		if (q.getInt("xp") > 0) {
			String s = "+" + q.getInt("xp") + " XP";
			vif(ms, font, s, xx + 2, ty, 0xFF9CFF5A, 0xFF3A7A1C, t);
			xx += font.getStringWidth(s) + 8;
		}
		if (q.getDouble("rep") > 0) {
			String s = "+" + (long) q.getDouble("rep") + " réputation";
			vif(ms, font, s, xx + 2, ty, Theme.OR_CLAIR, 0xFF8A5A00, t);
		}
	}
}
