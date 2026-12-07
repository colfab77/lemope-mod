package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.NonNullList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;

/**
 * Une reine (ou femelle) et un male d'insecte. L'espece et les caracteres sont dans le NBT :
 * espece, prod (productivite 1-3), vie (longevite 1-3), tol (tolerance au climat 0-2), pluie (travaille sous la pluie).
 */
public class InsecteItem extends Item {
	public final boolean reine;

	public InsecteItem(boolean reine, Item.Properties p) {
		super(p.maxStackSize(reine ? 1 : 16));
		this.reine = reine;
		setRegistryName(reine ? "insecte_reine" : "insecte_male");
	}

	public static Insecte espece(ItemStack s) {
		if (s.isEmpty() || !(s.getItem() instanceof InsecteItem) || s.getTag() == null)
			return null;
		return Insecte.parId(s.getTag().getString("espece"));
	}

	public static int prod(ItemStack s) {
		return s.getTag() == null ? 1 : Math.max(1, s.getTag().getInt("prod"));
	}

	public static int vie(ItemStack s) {
		return s.getTag() == null ? 1 : Math.max(1, s.getTag().getInt("vie"));
	}

	public static int tol(ItemStack s) {
		return s.getTag() == null ? 0 : s.getTag().getInt("tol");
	}

	public static boolean pluie(ItemStack s) {
		return s.getTag() != null && s.getTag().getBoolean("pluie");
	}

	/** Nombre de cycles de vie d'une reine (un cycle = 30 secondes de travail). */
	public static int dureeVie(ItemStack s) {
		return 12 + vie(s) * 12;
	}

	public static ItemStack creer(Item it, Insecte e) {
		ItemStack s = new ItemStack(it);
		CompoundNBT n = s.getOrCreateTag();
		n.putString("espece", e.id);
		n.putInt("prod", e.prod);
		n.putInt("vie", e.vie);
		n.putInt("tol", e.tolerance);
		n.putBoolean("pluie", e.pluie);
		return s;
	}

	/** Un enfant : chaque caractere vient d'un des deux parents, avec une petite chance de s'ameliorer. */
	public static ItemStack enfant(Item it, Insecte e, ItemStack mere, CompoundNBT pere, Random r) {
		ItemStack s = creer(it, e);
		CompoundNBT n = s.getOrCreateTag();
		CompoundNBT m = mere.getTag() == null ? new CompoundNBT() : mere.getTag();
		n.putInt("prod", trait(m.getInt("prod"), pere.getInt("prod"), 1, 3, r));
		n.putInt("vie", trait(m.getInt("vie"), pere.getInt("vie"), 1, 3, r));
		n.putInt("tol", trait(m.getInt("tol"), pere.getInt("tol"), 0, 2, r));
		n.putBoolean("pluie", r.nextBoolean() ? m.getBoolean("pluie") : pere.getBoolean("pluie"));
		n.putInt("gen", Math.max(m.getInt("gen"), pere.getInt("gen")) + 1);
		return s;
	}

	private static int trait(int a, int b, int min, int max, Random r) {
		int v = r.nextBoolean() ? a : b;
		if (r.nextFloat() < 0.08f)
			v++;
		return Math.max(min, Math.min(max, v));
	}

	@Override
	public ITextComponent getDisplayName(ItemStack s) {
		Insecte e = espece(s);
		if (e == null)
			return new StringTextComponent(reine ? "Reine d'insecte" : "Mâle d'insecte");
		return new StringTextComponent((reine ? e.type.femelle : e.type.male) + " · " + e.nom);
	}

	@Override
	public boolean hasEffect(ItemStack s) {
		return reine && s.getTag() != null && s.getTag().contains("pere");
	}

	@Override
	public void fillItemGroup(ItemGroup g, NonNullList<ItemStack> items) {
		if (isInGroup(g))
			for (Insecte e : Insecte.values())
				items.add(creer(this, e));
	}

	private static String etoiles(int n, int max) {
		StringBuilder b = new StringBuilder(TextFormatting.GOLD.toString());
		for (int i = 0; i < max; i++) {
			if (i == n)
				b.append(TextFormatting.DARK_GRAY);
			b.append('★');
		}
		return b.toString();
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		Insecte e = espece(s);
		if (e == null)
			return;
		t.add(new StringTextComponent(TextFormatting.GRAY + "Productivité " + etoiles(prod(s), 3) + TextFormatting.GRAY + "  Longévité " + etoiles(vie(s), 3)));
		t.add(new StringTextComponent(TextFormatting.GRAY + "Climat : " + TextFormatting.WHITE + Insecte.CLIMATS[e.climat] + ", " + Insecte.HUMIDITES[e.humidite]
				+ TextFormatting.GRAY + " (tolérance " + tol(s) + ")"));
		t.add(new StringTextComponent(TextFormatting.GRAY + "Travaille : " + TextFormatting.WHITE + e.activite.nom
				+ (pluie(s) ? TextFormatting.AQUA + ", même sous la pluie" : "")));
		if (s.getTag() != null && s.getTag().getInt("gen") > 0)
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Génération " + s.getTag().getInt("gen")));
		if (hasEffect(s))
			t.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Fécondée : prête à reprendre sa colonie"));
		t.add(new StringTextComponent(TextFormatting.DARK_GREEN + "Origine : " + e.origine));
	}
}
