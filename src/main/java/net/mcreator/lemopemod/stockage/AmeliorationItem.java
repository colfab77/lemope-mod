package net.mcreator.lemopemod.stockage;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.List;

/** Amelioration de tiroir : capacite (x2 fer, x4 or, x8 diamant, x16 mithril), verrou ou vide-tout. Clic droit sur un tiroir. */
public class AmeliorationItem extends Item {
	public final int multiplicateur;
	public final boolean verrou;
	private final String info;

	public AmeliorationItem(String nom, int multiplicateur, boolean verrou, String info, Item.Properties p) {
		super(p);
		this.multiplicateur = multiplicateur;
		this.verrou = verrou;
		this.info = info;
		setRegistryName(nom);
	}

	/** L'amelioration « Acces du fermier » (le squelette fermier peut prendre dans le tiroir). */
	public boolean fermier() {
		return getRegistryName() != null && "amelioration_fermier".equals(getRegistryName().getPath());
	}

	public static ItemStack objet(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
		return i == null ? ItemStack.EMPTY : new ItemStack(i);
	}

	public static ItemStack capacite(int mult) {
		switch (mult) {
			case 2 :
				return objet("amelioration_fer");
			case 4 :
				return objet("amelioration_or");
			case 8 :
				return objet("amelioration_diamant");
			case 16 :
				return objet("amelioration_mithril");
			default :
				return ItemStack.EMPTY;
		}
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GRAY + info));
		t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Clic droit sur un tiroir. Accroupi main vide : la reprendre."));
	}
}
