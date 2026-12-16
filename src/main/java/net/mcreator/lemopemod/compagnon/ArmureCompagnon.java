package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;

import java.util.List;

/**
 * Armure de compagnon : un objet qu'on fabrique puis qu'on donne (clic droit) au compagnon a qui elle est destinee.
 * Il la porte (visible sur son modele) et gagne vie, defense et attaque. On la recupere par le menu du Ligavox.
 */
public class ArmureCompagnon extends Item {
	private static ArmureCompagnon dameDeCuivre;
	private final String pour, bonus;

	public ArmureCompagnon(String pour, String bonus) {
		super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC));
		this.pour = pour;
		this.bonus = bonus;
	}

	/** L'armure de dame de cuivre d'Aetheria. */
	public static Item dameDeCuivre() {
		return dameDeCuivre;
	}

	static ArmureCompagnon creerDameDeCuivre() {
		dameDeCuivre = new ArmureCompagnon("Aetheria", "+80 vie, +8 défense, +3 attaque");
		dameDeCuivre.setRegistryName("armure_dame_cuivre");
		return dameDeCuivre;
	}

	@Override
	public boolean hasEffect(ItemStack st) {
		return true;
	}

	@Override
	public void addInformation(ItemStack st, World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GOLD + "Pour " + this.pour));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur elle : la lui faire porter"));
		l.add(new StringTextComponent(TextFormatting.BLUE + this.bonus));
	}
}
