package net.mcreator.lemopemod.tortue;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Ce que laissent les trois grandes betes du pays des tortues : l'Igrogne, le Beezdardar et la Reine des papillons.
 * Reunis (avec la racine de tige d'or), ils font l'armure papillon ; deux dards font une epee empoisonnee.
 * Textures : outils/butins_sanctuaire/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ButinsSanctuaire extends Lemopemodv2ModElements.ModElement {
	public ButinsSanctuaire(Lemopemodv2ModElements instance) {
		super(instance, 9821);
	}

	@Override
	public void initElements() {
		reste("croc_igrogne");
		reste("dard_beezdardar");
		reste("aile_reine_papillon");
		elements.items.add(Aiguillon::new);
	}

	private void reste(String nom) {
		elements.items.add(() -> new Item(new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.UNCOMMON)).setRegistryName(nom));
	}

	/** Un peu mieux que l'epee de fer (7 degats, plus rapide), et du poison. */
	private static class Aiguillon extends SwordItem {
		Aiguillon() {
			super(ItemTier.IRON, 4, -2.2F, new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.UNCOMMON).maxDamage(500));
			setRegistryName("aiguillon_beezdardar");
		}

		@Override
		public boolean hitEntity(ItemStack pile, LivingEntity cible, LivingEntity porteur) {
			if (!porteur.world.isRemote)
				cible.addPotionEffect(new EffectInstance(Effects.POISON, 80, 0));
			return super.hitEntity(pile, cible, porteur);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.GREEN + "Empoisonne pendant 4 secondes."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Le poison ne fait rien aux squelettes."));
		}
	}
}
